package fr.ubordeaux.pdp.carcassonne.model;

import java.util.List;

/**
 * Domain-specific Observer interface for game state changes.
 *
 * <p>Extends {@link IObserver} to participate in the canonical Observer pattern. Concrete observers
 * that only need coarse-grained notifications may override {@link #update(ISubject)} directly;
 * those that need fine-grained event semantics override the individual {@code onXxx} methods.
 *
 * <p>Both the GUI ({@code TurnController}) and CLI ({@code CLIGameObserver}) views implement this
 * (via {@link GameObserverAdapter}) to receive notifications from the game engine.
 */
public interface GameEventListener extends IObserver {

  /**
   * Generic notification entry-point (pull model). Called by {@link ISubject#notifyObservers()}.
   * The default implementation is a no-op; concrete observers may override this to query the
   * subject's current state directly instead of relying on fine-grained event methods.
   *
   * @param subject the subject that changed state; can be cast to {@link IGameEngine}
   */
  @Override
  default void update(ISubject subject) {
    // Default: observers that need rich events rely on the onXxx callbacks below.
  }

  /**
   * Called when a new game starts.
   *
   * @param players the list of players
   * @param firstTile the first tile placed on the board
   */
  void onGameStarted(List<IPlayer> players, ITile firstTile);

  /**
   * Called when a player draws a tile.
   *
   * @param player the player who drew
   * @param tile the drawn tile
   */
  void onTileDrawn(IPlayer player, ITile tile);

  /**
   * Called when a tile is placed on the board.
   *
   * @param player the player who placed the tile
   * @param tile the placed tile
   * @param pos the board position
   */
  void onTilePlaced(IPlayer player, ITile tile, Position pos);

  /**
   * Called when a meeple is placed on a tile segment.
   *
   * @param player the player who placed the meeple
   * @param segment the tile segment
   */
  void onMeeplePlaced(IPlayer player, TileSegment segment);

  /**
   * Called when a player skips meeple placement.
   *
   * @param player the player who skipped
   */
  void onMeepleSkipped(IPlayer player);

  /**
   * Called when the turn advances to the next player.
   *
   * @param nextPlayer the player whose turn it now is
   */
  void onTurnAdvanced(IPlayer nextPlayer);

  /**
   * Called when a player's score changes.
   *
   * @param player the player whose score changed
   * @param newScore the new total score
   */
  void onScoreUpdated(IPlayer player, int newScore);

  /**
   * Called when the game ends.
   *
   * @param finalScores the list of players with their final scores
   */
  void onGameEnded(List<IPlayer> finalScores);

  /** Called after an undo operation is performed. */
  void onUndoPerformed();

  /** Called after a redo operation is performed. */
  void onRedoPerformed();

  /**
   * Called when an error occurs in the engine.
   *
   * @param message the error description
   */
  void onError(String message);

  void onPlayerTimedOut(IPlayer player);
}
