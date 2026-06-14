package fr.ubordeaux.pdp.carcassonne.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

@SuppressWarnings({"checkstyle:MissingJavadocType", "checkstyle:MagicNumber"})
class UndoRedoTest {

  @Test
  void testDefaultValues() {
    UndoRedo ur = new UndoRedo();
    assertNull(ur.getMove());
    assertNull(ur.getTile());
    assertNull(ur.getPreviousCurrentTile());
    assertNull(ur.getSegment());
    assertFalse(ur.isSimulated());
    assertNotNull(ur.getPlayerScores());
    assertTrue(ur.getPlayerScores().isEmpty());
    assertNotNull(ur.getMeeples());
    assertTrue(ur.getMeeples().isEmpty());
  }

  @Test
  void testSetMove() {
    UndoRedo ur = new UndoRedo();
    Move move = new Move(0, 1, 0);
    ur.setMove(move);
    assertEquals(move, ur.getMove());
  }

  @Test
  void testSetSegment() {
    UndoRedo ur = new UndoRedo();
    TileSegment seg = new TileSegment(1, 0, 1);
    ur.setSegment(seg);
    assertEquals(seg, ur.getSegment());
  }

  @Test
  void testSetSimulated() {
    UndoRedo ur = new UndoRedo();
    ur.setSimulated(true);
    assertTrue(ur.isSimulated());
  }

  @Test
  void testAddPlayerScoreNewPlayer() {
    UndoRedo ur = new UndoRedo();
    IPlayer player = new Player("Alice", 0);
    ur.addPlayerScore(player, 10);
    assertEquals(10, ur.getPlayerScores().get(player));
  }

  @Test
  void testAddPlayerScoreAccumulates() {
    UndoRedo ur = new UndoRedo();
    IPlayer player = new Player("Alice", 0);
    ur.addPlayerScore(player, 10);
    ur.addPlayerScore(player, 5);
    assertEquals(15, ur.getPlayerScores().get(player));
  }

  @Test
  void testAddPlayerScoreMultiplePlayers() {
    UndoRedo ur = new UndoRedo();
    IPlayer p1 = new Player("Alice", 0);
    IPlayer p2 = new Player("Bob", 1);
    ur.addPlayerScore(p1, 10);
    ur.addPlayerScore(p2, 20);
    assertEquals(10, ur.getPlayerScores().get(p1));
    assertEquals(20, ur.getPlayerScores().get(p2));
  }

  @Test
  void testAddMeeple() {
    UndoRedo ur = new UndoRedo();
    TileSegment seg = new TileSegment(1, 0, 0);
    IPlayer player = new Player("Alice", 0);
    ur.addMeeple(seg, player);
    assertEquals(player, ur.getMeeples().get(seg));
  }

  @Test
  void testSetTile() {
    UndoRedo ur = new UndoRedo();
    Tile tile = new Tile("CRRF/");
    ur.setTile(tile);
    assertEquals(tile, ur.getTile());
  }

  @Test
  void testSetPreviousCurrentTile() {
    UndoRedo ur = new UndoRedo();
    Tile tile = new Tile("CCFF/");
    ur.setPreviousCurrentTile(tile);
    assertEquals(tile, ur.getPreviousCurrentTile());
  }

  @Test
  void testAddMultipleMeeples() {
    UndoRedo ur = new UndoRedo();
    TileSegment seg1 = new TileSegment(1, 0, 0);
    TileSegment seg2 = new TileSegment(2, 1, 1);
    IPlayer p1 = new Player("Alice", 0);
    IPlayer p2 = new Player("Bob", 1);
    ur.addMeeple(seg1, p1);
    ur.addMeeple(seg2, p2);
    assertEquals(2, ur.getMeeples().size());
  }
}
