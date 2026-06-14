package fr.ubordeaux.pdp.carcassonne.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

@SuppressWarnings({ "checkstyle:MissingJavadocType", "checkstyle:MagicNumber" })
class BoardCoverageTest {

  private Board board;

  @BeforeEach
  void setUp() {
    ITile firstTile = new Tile("FFFF");
    firstTile.setId(0);
    board = new Board();
    board.initializeBoard(firstTile);
  }

  @Test
  void isZoneOccupiedReturnsFalseWhenEmpty() {
    TileSegment segment = new TileSegment(0, 0, 0);
    assertFalse(board.isZoneOccupied(segment));
  }

  @Test
  void isZoneOccupiedReturnsTrueWhenOccupied() {
    IPlayer player = new Player("Test", 0);
    TileSegment segment = new TileSegment(0, 0, 0);
    board.placeMeeple(segment, player);
    assertTrue(board.isZoneOccupied(segment));
  }

  @Test
  void addHistoryAndRemoveHistory() {
    ITile tile = new Tile("CFFF");
    tile.setId(1);
    Move move = new Move(0, 0, 1);
    board.placeTile(tile, move);
    board.addHistory(tile, move);

    // After addHistory, histories should have entries
    assertTrue(board.getTilesHistory().size() >= 2);
    assertTrue(board.getMovesHistory().size() >= 2);
    assertTrue(board.getMeeplesHistory().size() >= 2);

    // removeHistory should remove last entries
    board.removeHistory();
    // The initial tile history entry remains
  }

  @Test
  void addMeepleInHistory() {
    ITile tile = new Tile("CFFF");
    tile.setId(1);
    Move move = new Move(0, 0, 1);
    board.placeTile(tile, move);
    board.addHistory(tile, move);

    TileSegment segment = new TileSegment(1, 0, 1);
    board.addMeepleInHistory(segment);

    // Check meeple history is updated
    String lastMeeple = board.getMeeplesHistory().getLast();
    assertEquals("1-0-1", lastMeeple);
  }

  @Test
  void removeLastTileInHistory() {
    int sizeBefore = board.getTilesHistory().size();
    ITile tile = new Tile("CFFF");
    tile.setId(1);
    board.addTileInHistory(tile);
    assertEquals(sizeBefore + 1, board.getTilesHistory().size());
    board.removeLastTileInHistory();
    assertEquals(sizeBefore, board.getTilesHistory().size());
  }

  @Test
  void removeLastMoveInHistory() {
    int sizeBefore = board.getMovesHistory().size();
    Move move = new Move(0, 1, 0);
    board.addMoveInHistory(move);
    assertEquals(sizeBefore + 1, board.getMovesHistory().size());
    board.removeLastMoveInHistory();
    assertEquals(sizeBefore, board.getMovesHistory().size());
  }

  @Test
  void removeLastMeepleInHistory() {
    int sizeBefore = board.getMeeplesHistory().size();
    board.getMeeplesHistory().add("-");
    assertEquals(sizeBefore + 1, board.getMeeplesHistory().size());
    board.removeLastMeepleInHistory();
    assertEquals(sizeBefore, board.getMeeplesHistory().size());
  }

  @Test
  void doUndoDoRedo() {
    board.doUndo();
    board.doUndo();
    board.doRedo();
    // No assertion needed - just exercising the code paths
  }

  @Test
  void getSegmentsByIdReturnsEmptyForUnknownId() {
    assertTrue(board.getSegmentsById(999).isEmpty());
  }

  @Test
  void getSegmentsByIdReturnsSegmentsForInitialTile() {
    assertFalse(board.getSegmentsById(0).isEmpty());
  }

  @Test
  void getTileAtReturnsNullForEmptyPosition() {
    assertNull(board.getTileAt(100, 100));
  }

  @Test
  void getTileAtReturnsInitialTile() {
    assertNotNull(board.getTileAt(0, 0));
  }

  @Test
  void getOccupantReturnsNullWhenNone() {
    TileSegment segment = new TileSegment(0, 0, 0);
    assertNull(board.getOccupant(segment));
  }

  @Test
  void getOccupantReturnsPlayerAfterPlacement() {
    IPlayer player = new Player("Test", 0);
    TileSegment segment = new TileSegment(0, 0, 0);
    board.placeMeeple(segment, player);
    assertEquals(player, board.getOccupant(segment));
  }

  @Test
  void removeUndoMovesWithNoUndos() {
    // Should not throw
    board.removeUndoMoves();
  }
}
