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
 * MiniMax with iterative deepening.
 *
 * <p>Re-runs MiniMax from depth 1 upward while there is still thinking time. The last fully
 * completed depth is kept as the result, which gives a valid fallback move even when deeper
 * searches cannot finish.
 */
public class IterativeMinMax {

  private static final long DEFAULT_TIME_BUDGET_MS = 5000L;
  private static final int DEFAULT_MAX_DEPTH = 10;

  private final MiniMax miniMax;
  private final long timeBudgetMs;
  private final int maxDepth;

  private TileSegment bestMeepleSegment;
  private Move bestMoveSoFar;

  /** Creates an iterative-deepening MiniMax with default budget/depth limits. */
  public IterativeMinMax() {
    this(DEFAULT_TIME_BUDGET_MS, DEFAULT_MAX_DEPTH, new Heuristic());
  }

  /**
   * Creates an iterative-deepening MiniMax.
   *
   * @param timeBudgetMs maximum thinking time per move in milliseconds
   * @param maxDepth maximum depth attempted by deepening
   */
  public IterativeMinMax(long timeBudgetMs, int maxDepth) {
    this(timeBudgetMs, maxDepth, new Heuristic());
  }

  /**
   * Creates an iterative-deepening search using MiniMax.
   *
   * @param timeBudgetMs maximum thinking time per move in milliseconds
   * @param maxDepth maximum depth attempted by deepening
   * @param heuristic evaluation function used by the delegated search
   */
  public IterativeMinMax(long timeBudgetMs, int maxDepth, HeuristicEvaluator heuristic) {
    HeuristicEvaluator evaluator = heuristic == null ? new Heuristic() : heuristic;
    this.miniMax = new MiniMax(evaluator);
    this.timeBudgetMs = Math.max(1L, timeBudgetMs);
    this.maxDepth = Math.max(1, maxDepth);
  }

  /**
   * Finds the best move by increasing the search depth progressively.
   *
   * @param engine game engine
   * @param tile tile to place
   * @param remainingTiles remaining tiles used by search simulation
   * @param player maximizing player (AI)
   * @param opponent minimizing player
   * @return best move found before timeout/depth limit, or {@code null}
   */
  public Move findBestMove(
      IGameEngine engine,
      ITile tile,
      List<ITile> remainingTiles,
      IPlayer player,
      IPlayer opponent) {
    if (tile == null) {
      bestMoveSoFar = null;
      bestMeepleSegment = null;
      return null;
    }

    long deadlineNs = System.nanoTime() + (timeBudgetMs * 1_000_000);
    bestMoveSoFar = null;
    bestMeepleSegment = null;

    for (int depth = 1; depth <= maxDepth; depth++) {
      if (System.nanoTime() >= deadlineNs) {
        break;
      }

      Move candidate =
          miniMax.findBestMove(engine, tile, remainingTiles, player, opponent, depth, deadlineNs);
      if (candidate != null) {
        bestMoveSoFar = candidate;
        bestMeepleSegment = miniMax.getBestMeepleSegment();
      }
    }

    return bestMoveSoFar;
  }

  /**
   * Returns the best meeple segment found during the last iterative search.
   *
   * @return best meeple segment, or {@code null}
   */
  public TileSegment getBestMeepleSegment() {
    return bestMeepleSegment;
  }

  /**
   * Returns the best move explored so far during the last iterative search.
   *
   * @return last best move, or {@code null}
   */
  public Move getBestMoveSoFar() {
    return bestMoveSoFar;
  }
}
