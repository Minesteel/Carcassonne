package fr.ubordeaux.pdp.carcassonne.model;

import fr.ubordeaux.pdp.carcassonne.model.graph.IAdjacencyList;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Interface representing the game board for Carcassonne. Manages tile placement, meeple placement,.
 * and validation of moves on the board.
 */
@SuppressWarnings("checkstyle:AbbreviationAsWordInName")
public interface IBoard {

  /**
   * Initializes the board with the given initial tile.
   *
   * <p>This method sets up the board state by placing the provided initial tile at the starting
   * position. This is typically called once at the beginning of a game to establish the board's
   * foundation.
   *
   * @param initialTile the initial tile to place on the board. Must not be null.
   * @throws IllegalArgumentException if initialTile is null
   * @throws IllegalStateException if the board has already been initialized
   */
  void initializeBoard(ITile initialTile);

  /**
   * Places a tile on the board at the specified move location.
   *
   * @param tile the tile to place on the board
   * @param move the move indicating where to place the tile
   */
  void placeTile(ITile tile, Move move);

  /**
   * Places a meeple on the specified tile segment for a player.
   *
   * @param segment the tile segment where the meeple will be placed
   * @param player the player who owns the meeple
   */
  void placeMeeple(TileSegment segment, IPlayer player);

  /**
   * Removes a tile from the board at the specified move location.
   *
   * @param move the move indicating which tile to remove
   */
  void removeTile(Move move);

  /**
   * Removes a meeple from the specified tile segment.
   *
   * @param segment the tile segment from which to remove the meeple
   */
  void removeMeeple(TileSegment segment);

  /**
   * Validates whether a tile can be placed at the specified move location.
   *
   * @param tile the tile to validate
   * @param move the move location to validate
   * @return true if the tile can be placed at the move location, false otherwise
   */
  boolean isValidTile(ITile tile, Move move);

  /**
   * Validates whether a meeple can be placed on the specified tile segment by a player.
   *
   * @param segment the tile segment to validate
   * @param player the player attempting to place the meeple
   * @return true if the meeple can be placed, false otherwise
   */
  boolean isValidMeeple(TileSegment segment, IPlayer player);

  /**
   * Retrieves all possible valid moves for placing a given tile on the board.
   *
   * @param tile the tile for which to find possible moves
   * @return a list of valid move locations for the tile
   */
  List<Move> getPossibleMoves(ITile tile);

  /** Clears all tiles and meeples from the board, resetting it to an empty state. */
  void clearBoard();

  /**
   * Returns the graph representing tile segment adjacencies.
   *
   * @return the adjacency list graph of tile segments
   */
  IAdjacencyList<TileSegment> getGraph();

  /**
   * Returns the map of meeple placements.
   *
   * @return a map from tile segments to the player who placed a meeple there
   */
  Map<TileSegment, IPlayer> getMeeples();

  /**
   * Returns the map of tile positions indexed by tile id.
   *
   * @return a map from tile id to board position
   */
  Map<Integer, Position> getTilePositionsById();

  /**
   * Returns the map of tiles indexed by their board position.
   *
   * @return a map from board position to tile
   */
  Map<Position, ITile> getTilesByPosition();

  /**
   * Retrieves the tile located at the specified board coordinates.
   *
   * @param x the x-coordinate of the tile's position
   * @param y the y-coordinate of the tile's position
   * @return the tile at the given coordinates, or null if no tile is present
   */
  public ITile getTileAt(int x, int y);

  /**
   * Retrieves the set of tile segments associated with a given tile id.
   *
   * @param tileId the id of the tile for which to retrieve segments
   * @return a set of tile segments corresponding to the specified tile id, or an empty set if no
   *     segments are found
   */
  public Set<TileSegment> getSegmentsById(int tileId);

  /**
   * Retrieves the player who has placed a meeple on the specified tile segment.
   *
   * @param segment the tile segment to check for occupant
   * @return the player occupying the segment, or null if no meeple is placed
   */
  public IPlayer getOccupant(TileSegment segment);

  /**
   * Returns the history of tiles placed on the board as a list of strings.
   *
   * @return an ArrayList containing the history of tiles
   */
  ArrayList<String> getTilesHistory();

  /**
   * Returns the history of moves made on the board as a list of strings.
   *
   * @return an ArrayList containing the history of moves
   */
  ArrayList<String> getMovesHistory();

  /**
   * Returns the history of meeple placements on the board as a list of strings.
   *
   * @return an ArrayList containing the history of meeple placements
   */
  ArrayList<String> getMeeplesHistory();

  void doUndo();

  void doRedo();

  void removeUndoMoves();

  void addHistory(ITile tile, Move move);

  void addMeepleInHistory(TileSegment segment);
}
