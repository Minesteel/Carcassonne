package fr.ubordeaux.pdp.carcassonne.ai;

import fr.ubordeaux.pdp.carcassonne.ai.heuristic.Heuristic;
import fr.ubordeaux.pdp.carcassonne.ai.heuristic.HeuristicEvaluator;
import fr.ubordeaux.pdp.carcassonne.model.IGameEngine;
import fr.ubordeaux.pdp.carcassonne.model.IPlayer;
import fr.ubordeaux.pdp.carcassonne.model.ITile;
import fr.ubordeaux.pdp.carcassonne.model.Move;
import fr.ubordeaux.pdp.carcassonne.model.TileSegment;
import java.util.List;

/**
 * MiniMax AI strategy adapter.
 *
 * <p>Wraps the {@link MiniMax} algorithm to implement the {@link AIStrategy} interface.
 */
public class MiniMaxStrategy implements AIStrategy {

  private static final long DEFAULT_TIME_BUDGET_MS = 5000L;

  private final MiniMax minimax;
  private final int depth;
  private final long timeBudgetMs;
  private final String heuristicProfile;

  /** Creates a MiniMax strategy with a GUI-friendly default depth. */
  public MiniMaxStrategy() {
    this(2, DEFAULT_TIME_BUDGET_MS, new Heuristic(), "standard");
  }

  /**
   * Creates a MiniMax strategy with a specific search depth.
   *
   * @param depth the maximum search depth
   */
  public MiniMaxStrategy(int depth) {
    this(depth, DEFAULT_TIME_BUDGET_MS, new Heuristic(), "standard");
  }

  /**
   * Creates a MiniMax strategy with a specific search depth and time budget.
   *
   * @param depth the maximum search depth
   * @param timeBudgetMs maximum search time per move in milliseconds
   */
  public MiniMaxStrategy(int depth, long timeBudgetMs) {
    this(depth, timeBudgetMs, new Heuristic(), "standard");
  }

  /**
   * Creates a MiniMax strategy with a specific depth and heuristic.
   *
   * @param depth the maximum search depth
   * @param heuristic evaluation function used by the search
   * @param heuristicProfile profile label shown in strategy name
   */
  public MiniMaxStrategy(int depth, HeuristicEvaluator heuristic, String heuristicProfile) {
    this(depth, DEFAULT_TIME_BUDGET_MS, heuristic, heuristicProfile);
  }

  /**
   * Creates a MiniMax strategy with specific depth, time budget and heuristic.
   *
   * @param depth the maximum search depth
   * @param timeBudgetMs maximum search time per move in milliseconds
   * @param heuristic evaluation function used by the search
   * @param heuristicProfile profile label shown in strategy name
   */
  public MiniMaxStrategy(
      int depth, long timeBudgetMs, HeuristicEvaluator heuristic, String heuristicProfile) {
    this.depth = depth;
    this.timeBudgetMs = Math.max(1L, timeBudgetMs);
    this.minimax = new MiniMax(heuristic);
    this.heuristicProfile = heuristicProfile == null ? "standard" : heuristicProfile.trim();
  }

  @Override
  public Move findBestMove(
      IGameEngine engine,
      List<ITile> remainingTiles,
      ITile tile,
      IPlayer player,
      IPlayer opponent) {
    if (tile == null) {
      return null;
    }
    long deadlineNs = System.nanoTime() + (timeBudgetMs * 1_000_000L);
    Move bestMove =
        minimax.findBestMove(engine, tile, remainingTiles, player, opponent, depth, deadlineNs);
    return bestMove != null ? bestMove : minimax.getBestMoveSoFar();
  }

  @Override
  public TileSegment getBestMeepleSegment() {
    return minimax.getBestMeepleSegment();
  }

  @Override
  public Move getBestMoveSoFar() {
    return minimax.getBestMoveSoFar();
  }

  @Override
  public String getName() {
    if ("standard".equalsIgnoreCase(heuristicProfile)) {
      if (timeBudgetMs == DEFAULT_TIME_BUDGET_MS) {
        return "MiniMax (depth=" + depth + ")";
      }
      return "MiniMax (depth=" + depth + ", time=" + timeBudgetMs + "ms)";
    }
    if (timeBudgetMs == DEFAULT_TIME_BUDGET_MS) {
      return "MiniMax (depth=" + depth + ", heuristic=" + heuristicProfile + ")";
    }
    return "MiniMax (depth="
        + depth
        + ", time="
        + timeBudgetMs
        + "ms, heuristic="
        + heuristicProfile
        + ")";
  }
}
