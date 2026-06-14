package fr.ubordeaux.pdp.carcassonne.model;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

@SuppressWarnings("checkstyle:MissingJavadocType")
class MeepleMoveTest {

  @Test
  void testConstructorAndGetters() {
    IPlayer player = new Player("Alice", 0);
    TileSegment segment = new TileSegment(1, 0, 1);
    MeepleMove move = new MeepleMove(segment, player, 5);

    assertEquals(segment, move.getSegment());
    assertEquals(player, move.getPlayer());
    assertEquals(5, move.getPoints());
  }

  @Test
  void testZeroPoints() {
    IPlayer player = new Player("Bob", 1);
    TileSegment segment = new TileSegment(2, 1, 0);
    MeepleMove move = new MeepleMove(segment, player, 0);
    assertEquals(0, move.getPoints());
  }

  @Test
  void testNegativePoints() {
    IPlayer player = new Player("Charlie", 2);
    TileSegment segment = new TileSegment(3, 2, 2);
    MeepleMove move = new MeepleMove(segment, player, -3);
    assertEquals(-3, move.getPoints());
  }

  @Test
  void testNullSegment() {
    IPlayer player = new Player("Dave", 3);
    MeepleMove move = new MeepleMove(null, player, 10);
    assertEquals(null, move.getSegment());
  }

  @Test
  void testNullPlayer() {
    TileSegment segment = new TileSegment(1, 0, 0);
    MeepleMove move = new MeepleMove(segment, null, 10);
    assertEquals(null, move.getPlayer());
  }
}
