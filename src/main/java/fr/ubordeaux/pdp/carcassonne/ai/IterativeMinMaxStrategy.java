package fr.ubordeaux.pdp.carcassonne.ai;

import fr.ubordeaux.pdp.carcassonne.ai.heuristic.Heuristic;
import fr.ubordeaux.pdp.carcassonne.ai.heuristic.HeuristicEvaluator;
import fr.ubordeaux.pdp.carcassonne.model.IGameEngine;
import fr.ubordeaux.pdp.carcassonne.model.IPlayer;
import fr.ubordeaux.pdp.carcassonne.model.ITile;
import fr.ubordeaux.pdp.carcassonne.model.Move;
import fr.ubordeaux.pdp.carcassonne.model.TileSegment;
import java.util.List;

/** Iterative deepening MiniMax AI strategy adapter. */
public class IterativeMinMaxStrategy implements AIStrategy {

  private static final long DEFAULT_TIME_BUDGET_MS = 5000L;
  private static final int DEFAULT_MAX_DEPTH = 10;

  private final IterativeMinMax iterativeMinMax;
  private final long timeBudgetMs;
  private final int maxDepth;
  private final String heuristicProfile;

  /** Creates an iterative strategy with default time/depth limits. */
  public IterativeMinMaxStrategy() {
    this(DEFAULT_TIME_BUDGET_MS, DEFAULT_MAX_DEPTH, new Heuristic(), "standard");
  }

  /**
   * Creates an iterative strategy with custom time/depth limits.
   *
   * @param timeBudgetMs maximum search time per move in milliseconds
   * @param maxDepth maximum deepening depth
   */
  public IterativeMinMaxStrategy(long timeBudgetMs, int maxDepth) {
    this(timeBudgetMs, maxDepth, new Heuristic(), "standard");
  }

  /**
   * Creates an iterative strategy with custom limits and heuristic.
   *
   * @param timeBudgetMs maximum search time per move in milliseconds
   * @param maxDepth maximum deepening depth
   * @param heuristic evaluation function used by the delegated search
   * @param heuristicProfile profile label shown in strategy name
   */
  public IterativeMinMaxStrategy(
      long timeBudgetMs, int maxDepth, HeuristicEvaluator heuristic, String heuristicProfile) {
    this.timeBudgetMs = Math.max(1L, timeBudgetMs);
    this.maxDepth = Math.max(1, maxDepth);
    this.heuristicProfile = heuristicProfile == null ? "standard" : heuristicProfile.trim();
    this.iterativeMinMax = new IterativeMinMax(this.timeBudgetMs, this.maxDepth, heuristic);
  }

  @Override
  public Move findBestMove(
      IGameEngine engine,
      List<ITile> remainingTiles,
      ITile tile,
      IPlayer player,
      IPlayer opponent) {
    return iterativeMinMax.findBestMove(engine, tile, remainingTiles, player, opponent);
  }

  @Override
  public TileSegment getBestMeepleSegment() {
    return iterativeMinMax.getBestMeepleSegment();
  }

  @Override
  public Move getBestMoveSoFar() {
    return iterativeMinMax.getBestMoveSoFar();
  }

  @Override
  public String getName() {
    if ("standard".equalsIgnoreCase(heuristicProfile)) {
      return "Iterative MiniMax (time=" + timeBudgetMs + "ms, maxDepth=" + maxDepth + ")";
    }
    return "Iterative MiniMax (time="
        + timeBudgetMs
        + "ms, maxDepth="
        + maxDepth
        + ", heuristic="
        + heuristicProfile
        + ")";
  }
}
