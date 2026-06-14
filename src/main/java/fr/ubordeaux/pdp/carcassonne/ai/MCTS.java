package fr.ubordeaux.pdp.carcassonne.ai;

import fr.ubordeaux.pdp.carcassonne.ai.heuristic.Heuristic;
import fr.ubordeaux.pdp.carcassonne.ai.heuristic.HeuristicEvaluator;
import fr.ubordeaux.pdp.carcassonne.ai.mcts.SelectionStrategy;
import fr.ubordeaux.pdp.carcassonne.ai.mcts.SelectionStrategy.ActionStatistics;
import fr.ubordeaux.pdp.carcassonne.ai.mcts.UCTSelector;
import fr.ubordeaux.pdp.carcassonne.model.GameEngine;
import fr.ubordeaux.pdp.carcassonne.model.IBoard;
import fr.ubordeaux.pdp.carcassonne.model.IGameEngine;
import fr.ubordeaux.pdp.carcassonne.model.IPlayer;
import fr.ubordeaux.pdp.carcassonne.model.ITile;
import fr.ubordeaux.pdp.carcassonne.model.Move;
import fr.ubordeaux.pdp.carcassonne.model.TileSegment;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;

/** Monte Carlo Tree Search implementation with pluggable selection strategy (UCT or ML). */
@SuppressWarnings("checkstyle:AbbreviationAsWordInName")
public class MCTS {

  private static final long DEFAULT_TIME_BUDGET_MS = 5000L;
  private static final int DEFAULT_ROLLOUT_DEPTH = 40;
  private static final double REWARD_SCALE = 12.0;
  private static final long NANOS_PER_MS = 1_000_000L;

  private final long timeBudgetMs;
  private final int rolloutDepth;
  private final HeuristicEvaluator heuristic;
  private final Random random;
  private final SelectionStrategy selectionStrategy;

  private Move bestMoveSoFar;
  private TileSegment bestMeepleSegment;

  /** Creates MCTS with default 5-second budget and UCT selection. */
  public MCTS() {
    this(
        DEFAULT_TIME_BUDGET_MS,
        DEFAULT_ROLLOUT_DEPTH,
        new Heuristic(),
        new Random(),
        new UCTSelector());
  }

  /**
   * Creates MCTS with custom budget.
   *
   * @param timeBudgetMs thinking time budget (milliseconds)
   * @param heuristic board evaluator used for rollout terminal scoring
   */
  public MCTS(long timeBudgetMs, HeuristicEvaluator heuristic) {
    this(timeBudgetMs, DEFAULT_ROLLOUT_DEPTH, heuristic, new Random(), new UCTSelector());
  }

  /**
   * Creates MCTS with custom selection strategy.
   *
   * @param timeBudgetMs thinking time budget (milliseconds)
   * @param heuristic board evaluator used for rollout terminal scoring
   * @param selectionStrategy strategy for selecting actions (UCT, ML, etc.)
   */
  public MCTS(
      long timeBudgetMs, HeuristicEvaluator heuristic, SelectionStrategy selectionStrategy) {
    this(timeBudgetMs, DEFAULT_ROLLOUT_DEPTH, heuristic, new Random(), selectionStrategy);
  }

  MCTS(long timeBudgetMs, int rolloutDepth, HeuristicEvaluator heuristic, Random random) {
    this(timeBudgetMs, rolloutDepth, heuristic, random, new UCTSelector());
  }

  MCTS(
      long timeBudgetMs,
      int rolloutDepth,
      HeuristicEvaluator heuristic,
      Random random,
      SelectionStrategy selectionStrategy) {
    this.timeBudgetMs = Math.max(1L, timeBudgetMs);
    this.rolloutDepth = Math.max(1, rolloutDepth);
    this.heuristic = heuristic == null ? new Heuristic() : heuristic;
    this.random = random == null ? new Random() : random;
    this.selectionStrategy =
        selectionStrategy == null ? new UCTSelector(random) : selectionStrategy;
  }

  /**
   * Finds the best move for the given tile and player using bounded-time MCTS.
   *
   * @param engine game engine
   * @param tile tile to place
   * @param remainingTiles remaining deck tiles used during rollouts
   * @param player maximizing player
   * @param opponent minimizing player
   * @return best move found before timeout, or {@code null} if no move is legal
   */
  public Move findBestMove(
      IGameEngine engine,
      ITile tile,
      List<ITile> remainingTiles,
      IPlayer player,
      IPlayer opponent) {
    if (engine == null || tile == null || player == null || opponent == null) {
      bestMoveSoFar = null;
      bestMeepleSegment = null;
      return null;
    }

    IBoard board = engine.getBoard();
    if (board == null) {
      bestMoveSoFar = null;
      bestMeepleSegment = null;
      return null;
    }

    List<Action> actions = enumerateActions(tile, board, player);
    if (actions.isEmpty()) {
      bestMoveSoFar = null;
      bestMeepleSegment = null;
      return null;
    }

    Map<Action, ActionStatistics> stats = new HashMap<>();
    for (Action action : actions) {
      stats.put(action, new ActionStatistics(0, 0.0));
    }

    // Safe fallback as soon as we have legal actions.
    Action firstAction = actions.getFirst();
    bestMoveSoFar = firstAction.move();
    bestMeepleSegment = firstAction.meepleSegment();

    long deadlineNs = System.nanoTime() + (timeBudgetMs * NANOS_PER_MS);
    if (engine instanceof GameEngine gameEngine) {
      gameEngine.beginSimulation();
      try {
        while (System.nanoTime() < deadlineNs) {
          Action selected = selectionStrategy.selectAction(actions, stats);
          double reward =
              rollout(engine, tile, remainingTiles, selected, player, opponent, deadlineNs);
          // Update stats map with new values
          ActionStatistics oldStats = stats.get(selected);
          stats.put(
              selected,
              new ActionStatistics(oldStats.visits() + 1, oldStats.totalReward() + reward));
          selectionStrategy.recordOutcome(selected, reward);
          updateBest(stats);
        }
      } finally {
        gameEngine.endSimulation();
      }
    }

    return bestMoveSoFar;
  }

  /** Returns the best move explored so far in the last MCTS search. */
  public Move getBestMoveSoFar() {
    return bestMoveSoFar;
  }

  /** Returns the associated meeple segment for the last best move. */
  public TileSegment getBestMeepleSegment() {
    return bestMeepleSegment;
  }

  private List<Action> enumerateActions(ITile tile, IBoard board, IPlayer player) {
    List<Action> actions = new ArrayList<>();
    Set<Action> seen = new HashSet<>();
    List<Move> possibleMoves = board.getPossibleMoves(tile);

    for (Move move : possibleMoves) {
      Action withoutMeeple = new Action(move, null);
      if (seen.add(withoutMeeple)) {
        actions.add(withoutMeeple);
      }

      tile.setRotation(move.rotation());
      board.placeTile(tile, move);
      List<TileSegment> validMeeples =
          MeeplePlacementHelper.getValidMeepleSegments(tile, board, player, true);
      board.removeTile(move);

      for (TileSegment segment : validMeeples) {
        Action withMeeple = new Action(move, segment);
        if (seen.add(withMeeple)) {
          actions.add(withMeeple);
        }
      }
    }

    return actions;
  }

  private double rollout(
      IGameEngine engine,
      ITile rootTile,
      List<ITile> remainingTiles,
      Action action,
      IPlayer player,
      IPlayer opponent,
      long deadlineNs) {
    int appliedTurns = 0;
    try {
      applyAction(engine, rootTile, action);
      appliedTurns++;

      List<ITile> rolloutPool =
          remainingTiles == null ? new ArrayList<>() : new ArrayList<>(remainingTiles);

      int turns = 0;
      while (turns < rolloutDepth && !rolloutPool.isEmpty() && System.nanoTime() < deadlineNs) {
        ITile tile = rolloutPool.remove(random.nextInt(rolloutPool.size()));
        List<Move> moves = engine.getBoard().getPossibleMoves(tile);
        if (moves.isEmpty()) {
          continue;
        }

        Move move = moves.get(random.nextInt(moves.size()));
        engine.placeTile(move, tile);

        IPlayer current = engine.whoseTurn();
        TileSegment candidateMeeple = randomMeeplePlacement(tile, engine.getBoard(), current);

        if (candidateMeeple != null
            && current.hasMeeples()
            && random.nextBoolean()
            && engine.getBoard().isValidMeeple(candidateMeeple, current)) {
          engine.placeMeeple(candidateMeeple);
        } else {
          engine.skipMeeple();
        }

        turns++;
        appliedTurns++;
      }

      double rawScore = heuristic.evaluate(engine.getBoard(), player, opponent);
      return normalizeReward(rawScore);
    } catch (RuntimeException ignored) {
      return 0.5;
    } finally {
      for (int i = 0; i < appliedTurns; i++) {
        engine.undo();
      }
    }
  }

  private void applyAction(IGameEngine engine, ITile tile, Action action) {
    engine.placeTile(action.move(), tile);
    IPlayer current = engine.whoseTurn();
    TileSegment segment = action.meepleSegment();
    if (segment != null
        && current.hasMeeples()
        && engine.getBoard().isValidMeeple(segment, current)) {
      engine.placeMeeple(segment);
    } else {
      engine.skipMeeple();
    }
  }

  private TileSegment randomMeeplePlacement(ITile tile, IBoard board, IPlayer player) {
    List<TileSegment> segments =
        MeeplePlacementHelper.getValidMeepleSegments(tile, board, player, true);
    if (segments.isEmpty()) {
      return null;
    }
    return segments.get(random.nextInt(segments.size()));
  }

  private static double normalizeReward(double rawScore) {
    double scaled = rawScore / REWARD_SCALE;
    if (scaled >= 0.0) {
      double z = Math.exp(-scaled);
      return 1.0 / (1.0 + z);
    }
    double z = Math.exp(scaled);
    return z / (1.0 + z);
  }

  private void updateBest(Map<Action, ActionStatistics> stats) {
    Action bestAction = null;
    double bestReward = Double.NEGATIVE_INFINITY;

    for (Map.Entry<Action, ActionStatistics> entry : stats.entrySet()) {
      ActionStatistics actionStats = entry.getValue();
      if (actionStats.visits() == 0) {
        continue;
      }
      double mean = actionStats.meanReward();
      if (mean > bestReward) {
        bestReward = mean;
        bestAction = entry.getKey();
      }
    }

    if (bestAction != null) {
      bestMoveSoFar = bestAction.move();
      bestMeepleSegment = bestAction.meepleSegment();
    }
  }

  private record Action(Move move, TileSegment meepleSegment) {}
}
