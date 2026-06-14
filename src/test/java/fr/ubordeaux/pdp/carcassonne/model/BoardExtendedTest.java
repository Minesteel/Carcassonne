package fr.ubordeaux.pdp.carcassonne.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import fr.ubordeaux.pdp.carcassonne.config.GameConfig;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;

@SuppressWarnings({"checkstyle:MissingJavadocType", "checkstyle:MagicNumber"})
class BoardExtendedTest {

  @Test
  void testInitializeBoardTwiceThrows() {
    Board board = new Board();
    Tile tile = new Tile("CRRF/");
    tile.setId(0);
    board.initializeBoard(tile);
    assertThrows(IllegalStateException.class, () -> board.initializeBoard(tile));
  }

  @Test
  void testInitializeBoardNullThrows() {
    Board board = new Board();
    assertThrows(IllegalArgumentException.class, () -> board.initializeBoard(null));
  }

  @Test
  void testPlaceTileBeforeInitThrows() {
    Board board = new Board();
    Tile tile = new Tile("CRRF/");
    Move move = new Move(0, 0, 0);
    assertThrows(IllegalStateException.class, () -> board.placeTile(tile, move));
  }

  @Test
  void testGetTileAtOrigin() throws IOException {
    GameConfig config = new GameConfig.Builder().seed(42).build();
    GameEngine engine = new GameEngine(config);
    engine.newGame(Arrays.asList("A", "B"));
    ITile tile = engine.getBoard().getTileAt(0, 0);
    assertNotNull(tile);
  }

  @Test
  void testGetTileAtEmpty() throws IOException {
    GameConfig config = new GameConfig.Builder().seed(42).build();
    GameEngine engine = new GameEngine(config);
    engine.newGame(Arrays.asList("A", "B"));
    ITile tile = engine.getBoard().getTileAt(99, 99);
    assertNull(tile);
  }

  @Test
  void testGetSegmentsByIdAfterInit() throws IOException {
    GameConfig config = new GameConfig.Builder().seed(42).build();
    GameEngine engine = new GameEngine(config);
    engine.newGame(Arrays.asList("A", "B"));
    ITile firstTile = engine.getTiles().get(0);
    Set<TileSegment> segments = engine.getBoard().getSegmentsById(firstTile.getId());
    assertFalse(segments.isEmpty());
    assertEquals(12, segments.size()); // 4 sides * 3 params
  }

  @Test
  void testGetSegmentsByIdNonExistent() {
    Board board = new Board();
    Tile tile = new Tile("CRRF/");
    tile.setId(0);
    board.initializeBoard(tile);
    Set<TileSegment> segments = board.getSegmentsById(9999);
    assertTrue(segments.isEmpty());
  }

  @Test
  void testClearBoard() {
    Board board = new Board();
    Tile tile = new Tile("CRRF/");
    tile.setId(0);
    board.initializeBoard(tile);
    board.clearBoard();
    assertTrue(board.getTilesByPosition().isEmpty());
    assertTrue(board.getMeeples().isEmpty());
  }

  @Test
  void testIsValidTileOccupiedPosition() throws IOException {
    GameConfig config = new GameConfig.Builder().seed(42).build();
    GameEngine engine = new GameEngine(config);
    engine.newGame(Arrays.asList("A", "B"));
    engine.drawTile();
    ITile tile = engine.getCurrentTile();
    List<Move> moves = engine.getBoard().getPossibleMoves(tile);
    if (!moves.isEmpty()) {
      engine.placeTile(moves.get(0), tile);
      // Try same position again with a new tile
      engine.drawTile();
      ITile tile2 = engine.getCurrentTile();
      if (tile2 != null) {
        boolean valid = engine.getBoard().isValidTile(tile2, moves.get(0));
        assertFalse(valid);
      }
    }
  }

  @Test
  void testRemoveMeepleWithNullOccupant() {
    Board board = new Board();
    Tile tile = new Tile("CRRF/");
    tile.setId(0);
    board.initializeBoard(tile);
    // Removing a segment that has no meeple should not throw
    TileSegment segment = new TileSegment(0, 0, 0);
    board.removeMeeple(segment);
    assertNull(board.getOccupant(segment));
  }

  @Test
  void testIsZoneOccupied() throws IOException {
    GameConfig config = new GameConfig.Builder().seed(42).build();
    GameEngine engine = new GameEngine(config);
    engine.newGame(Arrays.asList("A", "B"));
    engine.drawTile();
    ITile tile = engine.getCurrentTile();
    List<Move> moves = engine.getBoard().getPossibleMoves(tile);
    if (!moves.isEmpty()) {
      engine.placeTile(moves.get(0), tile);
      TileSegment seg = new TileSegment(tile.getId(), 1, 1);
      if (engine.getBoard().isValidMeeple(seg, engine.whoseTurn())) {
        assertFalse(((Board) engine.getBoard()).isZoneOccupied(seg));
        engine.placeMeeple(seg);
        assertTrue(((Board) engine.getBoard()).isZoneOccupied(seg));
      }
    }
  }

  @Test
  void testPossibleMovesReturnsValidMoves() throws IOException {
    GameConfig config = new GameConfig.Builder().seed(42).build();
    GameEngine engine = new GameEngine(config);
    engine.newGame(Arrays.asList("A", "B"));
    engine.drawTile();
    ITile tile = engine.getCurrentTile();
    List<Move> moves = engine.getBoard().getPossibleMoves(tile);
    // Every returned move should be valid
    for (Move move : moves) {
      assertTrue(engine.getBoard().isValidTile(tile, move));
    }
  }

  @Test
  void testRemoveTile() throws IOException {
    GameConfig config = new GameConfig.Builder().seed(42).build();
    GameEngine engine = new GameEngine(config);
    engine.newGame(Arrays.asList("A", "B"));
    engine.drawTile();
    ITile tile = engine.getCurrentTile();
    List<Move> moves = engine.getBoard().getPossibleMoves(tile);
    if (!moves.isEmpty()) {
      Move move = moves.get(0);
      engine.placeTile(move, tile);
      Position pos = engine.getBoard().getTilePositionsById().get(tile.getId());
      assertNotNull(pos);
      engine.getBoard().removeTile(move);
      assertNull(engine.getBoard().getTilePositionsById().get(tile.getId()));
    }
  }
}
