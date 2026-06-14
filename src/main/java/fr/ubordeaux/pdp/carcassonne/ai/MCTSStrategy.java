package fr.ubordeaux.pdp.carcassonne.ai;

import fr.ubordeaux.pdp.carcassonne.ai.heuristic.Heuristic;
import fr.ubordeaux.pdp.carcassonne.ai.heuristic.HeuristicEvaluator;
import fr.ubordeaux.pdp.carcassonne.ai.mcts.SelectionStrategy;
import fr.ubordeaux.pdp.carcassonne.ai.mcts.UCTSelector;
import fr.ubordeaux.pdp.carcassonne.model.IGameEngine;
import fr.ubordeaux.pdp.carcassonne.model.IPlayer;
import fr.ubordeaux.pdp.carcassonne.model.ITile;
import fr.ubordeaux.pdp.carcassonne.model.Move;
import fr.ubordeaux.pdp.carcassonne.model.TileSegment;
import java.util.List;

/** Strategy adapter exposing MCTS through the {@link AIStrategy} interface. */
@SuppressWarnings("checkstyle:AbbreviationAsWordInName")
public class MCTSStrategy implements AIStrategy {

  private static final long DEFAULT_TIME_BUDGET_MS = 5000L;

  private final MCTS mcts;
  private final long timeBudgetMs;
  private final String heuristicProfile;
  private final SelectionStrategy selectionStrategy;

  /** Creates an MCTS strategy with a default 5-second budget and UCT selection. */
  public MCTSStrategy() {
    this(DEFAULT_TIME_BUDGET_MS, new Heuristic(), "standard", new UCTSelector());
  }

  /**
   * Creates an MCTS strategy with custom budget.
   *
   * @param timeBudgetMs maximum search time in milliseconds
   * @param heuristic heuristic used to score rollout terminal states
   * @param heuristicProfile profile label shown in strategy name
   */
  public MCTSStrategy(long timeBudgetMs, HeuristicEvaluator heuristic, String heuristicProfile) {
    this(timeBudgetMs, heuristic, heuristicProfile, new UCTSelector());
  }

  /**
   * Creates an MCTS strategy with custom budget and selection strategy.
   *
   * @param timeBudgetMs maximum search time in milliseconds
   * @param heuristic heuristic used to score rollout terminal states
   * @param heuristicProfile profile label shown in strategy name
   * @param selectionStrategy selection strategy for action choice (UCT, ML, etc.)
   */
  public MCTSStrategy(
      long timeBudgetMs,
      HeuristicEvaluator heuristic,
      String heuristicProfile,
      SelectionStrategy selectionStrategy) {
    this.timeBudgetMs = Math.max(1L, timeBudgetMs);
    this.heuristicProfile = heuristicProfile == null ? "standard" : heuristicProfile.trim();
    this.selectionStrategy = selectionStrategy == null ? new UCTSelector() : selectionStrategy;
    this.mcts = new MCTS(this.timeBudgetMs, heuristic, this.selectionStrategy);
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
    return mcts.findBestMove(engine, tile, remainingTiles, player, opponent);
  }

  @Override
  public TileSegment getBestMeepleSegment() {
    return mcts.getBestMeepleSegment();
  }

  @Override
  public Move getBestMoveSoFar() {
    return mcts.getBestMoveSoFar();
  }

  @Override
  public String getName() {
    String base = "MCTS (time=" + timeBudgetMs + "ms";
    if (!"standard".equalsIgnoreCase(heuristicProfile)) {
      base += ", heuristic=" + heuristicProfile;
    }
    base += ", selection=" + selectionStrategy.getName();
    return base + ")";
  }
}
