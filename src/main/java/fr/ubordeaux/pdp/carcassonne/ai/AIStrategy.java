package fr.ubordeaux.pdp.carcassonne.ai;

import fr.ubordeaux.pdp.carcassonne.model.IGameEngine;
import fr.ubordeaux.pdp.carcassonne.model.IPlayer;
import fr.ubordeaux.pdp.carcassonne.model.ITile;
import fr.ubordeaux.pdp.carcassonne.model.Move;
import fr.ubordeaux.pdp.carcassonne.model.TileSegment;
import java.util.List;

/**
 * Interface for AI strategies in Carcassonne.
 *
 * <p>Implementations provide automatic move selection for AI players.
 */
@SuppressWarnings("checkstyle:AbbreviationAsWordInName")
public interface AIStrategy {

  /**
   * Finds the best move for the given player using this AI strategy.
   *
   * @param engine the game engine
   * @param remainingTiles the tiles remaining in the deck
   * @param tile the tile to place
   * @param player the player making the move (AI)
   * @param opponent the opponent player
   * @return the best move found, or {@code null} if no move is possible
   */
  Move findBestMove(
      IGameEngine engine, List<ITile> remainingTiles, ITile tile, IPlayer player, IPlayer opponent);

  /**
   * Returns the best meeple segment for the last move, or {@code null} if no meeple should be
   * placed.
   *
   * @return the optimal meeple placement, or {@code null}
   */
  TileSegment getBestMeepleSegment();

  /**
   * Returns the best move explored so far during the last search.
   *
   * <p>This can be used as a fallback if a strategy stops early.
   *
   * @return the best move candidate already explored, or {@code null}
   */
  Move getBestMoveSoFar();

  /**
   * Returns a human-readable name for this AI strategy.
   *
   * @return the strategy name
   */
  String getName();
}
