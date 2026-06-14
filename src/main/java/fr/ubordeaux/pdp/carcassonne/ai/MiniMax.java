package fr.ubordeaux.pdp.carcassonne.ai;

import fr.ubordeaux.pdp.carcassonne.ai.heuristic.Heuristic;
import fr.ubordeaux.pdp.carcassonne.ai.heuristic.HeuristicEvaluator;
import fr.ubordeaux.pdp.carcassonne.model.GameEngine;
import fr.ubordeaux.pdp.carcassonne.model.IBoard;
import fr.ubordeaux.pdp.carcassonne.model.IGameEngine;
import fr.ubordeaux.pdp.carcassonne.model.IPlayer;
import fr.ubordeaux.pdp.carcassonne.model.ITile;
import fr.ubordeaux.pdp.carcassonne.model.Move;
import fr.ubordeaux.pdp.carcassonne.model.TileSegment;
import java.util.ArrayList;
import java.util.List;

/**
 * MiniMax algorithm for the Carcassonne AI.
 *
 * <p>Explores the game tree to a fixed depth, alternating between the maximizing player (the AI)
 * and the minimizing player (the opponent), and returns the best move according to the {@link
 * Heuristic}.
 *
 * <p>The first call uses the tile drawn by the AI. Recursive calls explore all remaining tiles in
 * the deck (exponential complexity).
 *
 * <p>Simulation is performed via {@link IGameEngine#placeTile}, {@link
 * IGameEngine#placeMeeple}/{@link IGameEngine#skipMeeple} and {@link IGameEngine#undo} so that the
 * full game state (board, meeples, turn counter, undo stack) stays consistent.
 */
public class MiniMax {

  private static final int DEFAULT_DEPTH = 2;

  private final HeuristicEvaluator heuristic;

  /** Creates a MiniMax search with the default balanced heuristic. */
  public MiniMax() {
    this(new Heuristic());
  }

  /**
   * Creates a MiniMax search with a specific evaluation heuristic.
   *
   * @param heuristic heuristic to use for terminal and cutoff evaluations
   */
  public MiniMax(HeuristicEvaluator heuristic) {
    this.heuristic = heuristic == null ? new Heuristic() : heuristic;
  }

  /**
   * The best meeple segment found by the last call to {@link #findBestMove}. {@code null} if no
   * meeple should be placed.
   */
  private TileSegment bestMeepleSegment;

  /** The best move explored so far during the last call to {@link #findBestMove}. */
  private Move bestMoveSoFar;

  /** Absolute deadline in nanoseconds for the current search. */
  private long deadlineNs = Long.MAX_VALUE;

  /**
   * Finds the best move for the current player using the MiniMax algorithm with the default search
   * depth. Remaining tiles are retrieved from the game engine.
   *
   * @param engine the game engine
   * @param remainingTiles the tiles remaining in the deck (for recursive exploration)
   * @param tile the tile to place
   * @param player the maximizing player (AI)
   * @param opponent the minimizing player
   * @return the best move found, or {@code null} if no move is possible
   */
  public Move findBestMove(
      IGameEngine engine,
      List<ITile> remainingTiles,
      ITile tile,
      IPlayer player,
      IPlayer opponent) {
    return findBestMove(engine, tile, remainingTiles, player, opponent, DEFAULT_DEPTH);
  }

  /**
   * Finds the best move for the current player using the MiniMax algorithm.
   *
   * @param engine the game engine (used for placeTile/placeMeeple/undo)
   * @param tile the tile to place
   * @param remainingTiles the tiles remaining in the deck (for recursive exploration)
   * @param player the maximizing player (AI)
   * @param opponent the minimizing player
   * @param depth the maximum search depth
   * @return the best move found, or {@code null} if no move is possible
   */
  public Move findBestMove(
      IGameEngine engine,
      ITile tile,
      List<ITile> remainingTiles,
      IPlayer player,
      IPlayer opponent,
      int depth) {
    return findBestMove(engine, tile, remainingTiles, player, opponent, depth, Long.MAX_VALUE);
  }

  /**
   * Finds the best move for the current player using MiniMax with a time deadline.
   *
   * @param engine the game engine (used for placeTile/placeMeeple/undo)
   * @param tile the tile to place
   * @param remainingTiles the tiles remaining in the deck (for recursive exploration)
   * @param player the maximizing player (AI)
   * @param opponent the minimizing player
   * @param depth the maximum search depth
   * @param deadlineNs absolute deadline from {@link System#nanoTime()}
   * @return the best move found, or {@code null} if no move is possible
   */
  public Move findBestMove(
      IGameEngine engine,
      ITile tile,
      List<ITile> remainingTiles,
      IPlayer player,
      IPlayer opponent,
      int depth,
      long deadlineNs) {
    this.deadlineNs = deadlineNs;
    if (engine instanceof GameEngine gameEngine) {
      gameEngine.beginSimulation();
      try {
        if (isTimeUp()) {
          bestMeepleSegment = null;
          bestMoveSoFar = null;
          return null;
        }

        IBoard board = engine.getBoard();
        List<Move> possibleMoves = board.getPossibleMoves(tile);
        if (possibleMoves.isEmpty()) {
          return null;
        }

        double bestScore = Double.NEGATIVE_INFINITY;
        double alpha = Double.NEGATIVE_INFINITY;
        double beta = Double.POSITIVE_INFINITY;
        bestMeepleSegment = null;
        bestMoveSoFar = null;

        for (Move move : possibleMoves) {
          if (isTimeUp()) {
            break;
          }

          engine.placeTile(move, tile);
          final List<TileSegment> validMeepleSegments =
              MeeplePlacementHelper.getValidMeepleSegments(tile, board, player, true);
          engine.skipMeeple();
          double score =
              minimax(engine, remainingTiles, depth - 1, alpha, beta, false, player, opponent);
          engine.undo();

          if (score > bestScore) {
            bestScore = score;
            bestMoveSoFar = move;
            bestMeepleSegment = null;
          }
          alpha = Math.max(alpha, bestScore);

          for (TileSegment segment : validMeepleSegments) {
            if (isTimeUp()) {
              break;
            }

            engine.placeTile(move, tile);
            if (!board.isValidMeeple(segment, engine.whoseTurn())) {
              engine.undo();
              continue;
            }
            engine.placeMeeple(segment);
            score =
                minimax(engine, remainingTiles, depth - 1, alpha, beta, false, player, opponent);
            engine.undo();

            if (score > bestScore) {
              bestScore = score;
              bestMoveSoFar = move;
              bestMeepleSegment = segment;
            }
            alpha = Math.max(alpha, bestScore);
          }
        }

        return bestMoveSoFar;
      } finally {
        this.deadlineNs = Long.MAX_VALUE;
        gameEngine.endSimulation();
      }
    }
    this.deadlineNs = Long.MAX_VALUE;
    IBoard board = engine.getBoard();
    if (board == null) {
      return null;
    }
    List<Move> possibleMoves = board.getPossibleMoves(tile);
    if (possibleMoves.isEmpty()) {
      return null;
    }
    return possibleMoves.getFirst();
  }

  /**
   * Returns the best meeple segment found by the last call to {@link #findBestMove}, or {@code
   * null} if no meeple should be placed.
   *
   * @return the optimal meeple placement, or {@code null}
   */
  public TileSegment getBestMeepleSegment() {
    return bestMeepleSegment;
  }

  /**
   * Returns the best move explored so far in the last search.
   *
   * @return the best move candidate already explored, or {@code null}
   */
  public Move getBestMoveSoFar() {
    return bestMoveSoFar;
  }

  /**
   * Recursive MiniMax algorithm.
   *
   * <p>At each recursive level every remaining tile in the deck is tried, producing an exponential
   * search tree. Alpha-beta bounds are used to prune branches that cannot improve the final
   * decision.
   *
   * @param engine the game engine
   * @param remainingTiles the tiles still available in the deck
   * @param depth the remaining depth
   * @param isMaximizing {@code true} if it is the maximizing player's turn
   * @param player the maximizing player (AI)
   * @param opponent the minimizing player
   * @return the evaluated score
   */
  private double minimax(
      IGameEngine engine,
      List<ITile> remainingTiles,
      int depth,
      double alpha,
      double beta,
      boolean isMaximizing,
      IPlayer player,
      IPlayer opponent) {

    IBoard board = engine.getBoard();

    if (isTimeUp()) {
      return heuristic.evaluate(board, player, opponent);
    }

    // Terminal condition: depth reached or no tiles left
    if (depth == 0 || remainingTiles.isEmpty()) {
      return heuristic.evaluate(board, player, opponent);
    }

    IPlayer currentPlayer = isMaximizing ? player : opponent;
    double bestScore = isMaximizing ? Double.NEGATIVE_INFINITY : Double.POSITIVE_INFINITY;
    boolean pruned = false;

    // Try every remaining tile
    for (int i = 0; i < remainingTiles.size() && !pruned; i++) {
      if (isTimeUp()) {
        break;
      }

      ITile tile = remainingTiles.get(i);
      List<Move> possibleMoves = board.getPossibleMoves(tile);
      if (possibleMoves.isEmpty()) {
        continue;
      }

      // Build the sub-list of remaining tiles without the current one
      List<ITile> nextRemaining = new ArrayList<>(remainingTiles);
      nextRemaining.remove(i);

      for (Move move : possibleMoves) {
        if (isTimeUp()) {
          break;
        }

        // Without meeple
        engine.placeTile(move, tile);
        final List<TileSegment> validMeepleSegments =
            MeeplePlacementHelper.getValidMeepleSegments(tile, board, currentPlayer, true);
        engine.skipMeeple();
        double score =
            minimax(engine, nextRemaining, depth - 1, alpha, beta, !isMaximizing, player, opponent);
        engine.undo();
        if (isMaximizing) {
          bestScore = Math.max(bestScore, score);
          alpha = Math.max(alpha, score);
        } else {
          bestScore = Math.min(bestScore, score);
          beta = Math.min(beta, score);
        }
        if (beta <= alpha) {
          pruned = true;
          break;
        }

        // With each valid meeple placement
        for (TileSegment segment : validMeepleSegments) {
          if (isTimeUp()) {
            break;
          }

          engine.placeTile(move, tile);
          if (!board.isValidMeeple(segment, engine.whoseTurn())) {
            engine.undo();
            continue;
          }
          engine.placeMeeple(segment);
          score =
              minimax(
                  engine, nextRemaining, depth - 1, alpha, beta, !isMaximizing, player, opponent);
          engine.undo();
          if (isMaximizing) {
            bestScore = Math.max(bestScore, score);
            alpha = Math.max(alpha, score);
          } else {
            bestScore = Math.min(bestScore, score);
            beta = Math.min(beta, score);
          }
          if (beta <= alpha) {
            pruned = true;
            break;
          }
        }
        if (pruned) {
          break;
        }
      }
    }

    // If no tile could be placed at all, evaluate the current state
    if (bestScore == Double.NEGATIVE_INFINITY || bestScore == Double.POSITIVE_INFINITY) {
      return heuristic.evaluate(board, player, opponent);
    }

    return bestScore;
  }

  private boolean isTimeUp() {
    return System.nanoTime() >= deadlineNs;
  }
}
