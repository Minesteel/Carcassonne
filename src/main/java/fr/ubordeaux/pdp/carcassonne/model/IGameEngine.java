package fr.ubordeaux.pdp.carcassonne.model;

import fr.ubordeaux.pdp.carcassonne.config.GameConfig;
import java.io.IOException;
import java.util.List;

/**
 * Defines the contract for the Carcassonne game engine managing game flow and state.
 *
 * <p><<<<<<< HEAD
 *
 * <p>Extends {@link ISubject} so that observers can be {@link #attach(IObserver) attached} and
 * =======
 *
 * <p>Extends {@link ISubject} so that observers can be {@link #attach(IObserver) attached} and
 * >>>>>>> refs/remotes/origin/main {@link #detach(IObserver) detached} via the canonical Subject
 * API.
 */
@SuppressWarnings("checkstyle:AbbreviationAsWordInName")
public interface IGameEngine extends ISubject {

  /**
   * Recreates the engine using a new configuration.
   *
   * @param config the configuration to load
   * @throws IOException if tile resources cannot be loaded
   */
  void newEngine(GameConfig config) throws IOException;

  /**
   * Initializes the game, resets instances, registers players, and places the first tile on the.
   * board.
   *
   * @param playerNames list of player names
   */
  void newGame(List<String> playerNames);

  /**
   * Returns the player identified by the given ID.
   *
   * @param playerId the ID of the player to retrieve
   * @return the player with the specified ID
   */
  IPlayer getPlayer(int playerId);

  /**
   * Returns the game board containing tiles, meeples, and the adjacency graph.
   *
   * @return the current game board
   */
  IBoard getBoard();

  /**
   * Places the given tile on the board according to the specified move.
   *
   * @param move the move describing where and how to place the tile
   * @param tile the tile to place
   */
  void placeTile(Move move, ITile tile);

  /**
   * Places the current player's meeple on the specified tile segment.
   *
   * @param segment the segment on which to place the meeple
   */
  void placeMeeple(TileSegment segment);

  /**
   * Returns the player whose turn it currently is.
   *
   * @return the current player
   */
  IPlayer whoseTurn();

  /** Draws the next tile from the stack and makes it the current tile. */
  void drawTile();

  /** Resets all arrays and clears all instances to restart the game. */
  void restartGame();

  /** Undoes the last move. */
  void undo();

  /** Redoes the previously undone move. */
  void redo();

  /**
   * Returns the tile currently in hand (the last drawn tile).
   *
   * @return the current tile
   */
  ITile getCurrentTile();

  /** Shuffles the tile deck using the configured algorithm and seed. */
  void shuffleDeck();

  /** Skips meeple placement and advances to the next player's turn. */
  void skipMeeple();

  /**
   * Returns the number of players in the current game.
   *
   * @return the player count
   */
  int getPlayerCount();

  /**
   * Returns true if no tiles remain in the tile stack.
   *
   * @return true if the game has ended
   */
  boolean isEndGame();

  /**
   * Returns the list of tiles remaining in the deck (not yet drawn).
   *
   * @return list of remaining tiles
   */
  List<ITile> getRemainingTiles();

  /**
   * Returns a list of remaining tiles with a probability above the specified threshold.
   *
   * @param proba the probability threshold
   * @return list of remaining tiles above the given probability
   */
  List<ITile> getRemainingTilesAboveProba(float proba);

  /**
   * Returns the seed value used for shuffling the tile deck.
   *
   * @return the game seed
   */
  int getGameSeed();

  /**
   * Saves the current game state to a file, optionally resetting the game.
   *
   * @param restartGame whether to reset the game state after saving
   * @param saveFileName the file path to save the game to
   * @throws IOException if an I/O error occurs during saving
   */
  void saveGame(boolean restartGame, String saveFileName) throws IOException;

  /**
   * Saves the current game state to a file, optionally resetting the game and add a message to the
   * save metadata.
   *
   * @param restartGame whether to reset the game state after saving
   * @param saveFileName the file path to save the game to
   * @param message an optional message to include in the save metadata
   * @throws IOException if an I/O error occurs during saving
   */
  void saveGame(boolean restartGame, String saveFileName, String message) throws IOException;

  /**
   * Loads a game state from the given save file.
   *
   * @param loadFileName the save file to load
   * @throws IOException if loading fails
   */
  void loadGame(String loadFileName) throws IOException;

  /** Ends the current game, scores remaining meeples, and notifies observers. */
  void endGame();

  /** Returns the blitz clock for managing player timers. */
  BlitzClock getBlitzClock();

  /** Returns the winner of the game. */
  List<IPlayer> getWinners();

  /**
   * Returns the blitz-mode remaining time in milliseconds for the given player. Returns {@code -1}
   * when blitz mode is not active.
   *
   * @return remaining ms, or -1 if not in blitz mode
   */
  int getCurrentTurn();

  /**
   * Returns the remaining blitz time for the given player.
   *
   * @param player the player to query
   * @return the remaining time in milliseconds, or {@code -1} when blitz mode is disabled
   */
  default long getBlitzRemainingMs(IPlayer player) {
    return -1L;
  }

  /**
   * Returns the configured save file path.
   *
   * @return the current save file path
   */
  String getSaveFilepath();
}
