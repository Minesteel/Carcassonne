package fr.ubordeaux.pdp.carcassonne.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

@SuppressWarnings({"checkstyle:MissingJavadocType", "checkstyle:MagicNumber"})
class PlayerExtendedTest {

  @Test
  void testInitialState() {
    Player player = new Player("Alice", 0);
    assertEquals("Alice", player.getUserName());
    assertEquals(0, player.getScore());
    assertEquals(7, player.getMeeples());
    assertTrue(player.hasMeeples());
  }

  @Test
  void testAddAndGetScore() {
    Player player = new Player("Alice", 0);
    player.addScore(10);
    assertEquals(10, player.getScore());
    player.addScore(5);
    assertEquals(15, player.getScore());
  }

  @Test
  void testRemoveScore() {
    Player player = new Player("Alice", 0);
    player.addScore(10);
    player.removeScore(3);
    assertEquals(7, player.getScore());
  }

  @Test
  void testRemoveScoreDoesNotGoNegative() {
    Player player = new Player("Alice", 0);
    player.addScore(5);
    player.removeScore(10);
    assertEquals(0, player.getScore());
  }

  @Test
  void testUseMeeple() {
    Player player = new Player("Alice", 0);
    assertTrue(player.useMeeple());
    assertEquals(6, player.getMeeples());
  }

  @Test
  void testUseAllMeeples() {
    Player player = new Player("Alice", 0);
    for (int i = 0; i < 7; i++) {
      assertTrue(player.useMeeple());
    }
    assertFalse(player.hasMeeples());
    assertFalse(player.useMeeple());
    assertEquals(0, player.getMeeples());
  }

  @Test
  void testRetrieveMeeple() {
    Player player = new Player("Alice", 0);
    player.useMeeple();
    assertEquals(6, player.getMeeples());
    player.retrieveMeeple();
    assertEquals(7, player.getMeeples());
  }

  @Test
  void testRetrieveMeepleMaxCapped() {
    Player player = new Player("Alice", 0);
    // Already at max (7), retrieval should not exceed
    player.retrieveMeeple();
    assertEquals(7, player.getMeeples());
  }
}
