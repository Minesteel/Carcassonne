package fr.ubordeaux.pdp.carcassonne.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

@SuppressWarnings({"checkstyle:MissingJavadocType", "checkstyle:MagicNumber"})
public class PlayerTest {

  @Test
  public void testPlayer() {
    IPlayer player = new Player("Alice", 1);
    assert player.getUserName().equals("Alice");
    assert player.getScore() == 0;
    assert player.getMeeples() == 7;
    assert player.hasMeeples() == true;

    player.addScore(10);
    assert player.getScore() == 10;

    boolean used = player.useMeeple();
    assert used == true;
    assert player.getMeeples() == 6;

    for (int i = 0; i < 6; i++) {
      player.useMeeple();
    }
    assert player.getMeeples() == 0;
    assert player.hasMeeples() == false;

    player.retrieveMeeple();
    assert player.getMeeples() == 1;
    assert player.hasMeeples() == true;
  }

  // ── additional coverage tests ─────────────────────────────

  @Test
  void testInitialState() {
    Player player = new Player("Bob", 0);
    assertEquals("Bob", player.getUserName());
    assertEquals(0, player.getScore());
    assertEquals(7, player.getMeeples());
    assertTrue(player.hasMeeples());
  }

  @Test
  void testAddScore() {
    Player player = new Player("Charlie", 0);
    player.addScore(5);
    assertEquals(5, player.getScore());
    player.addScore(3);
    assertEquals(8, player.getScore());
  }

  @Test
  void testRemoveScoreNormal() {
    Player player = new Player("Dave", 0);
    player.addScore(10);
    player.removeScore(3);
    assertEquals(7, player.getScore());
  }

  @Test
  void testRemoveScoreToZero() {
    Player player = new Player("Eve", 0);
    player.addScore(10);
    player.removeScore(10);
    assertEquals(0, player.getScore());
  }

  @Test
  void testRemoveScoreClampsAtZero() {
    Player player = new Player("Frank", 0);
    player.addScore(5);
    player.removeScore(100);
    assertEquals(0, player.getScore());
  }

  @Test
  void testRemoveScoreFromZero() {
    Player player = new Player("Grace", 0);
    player.removeScore(5);
    assertEquals(0, player.getScore());
  }

  @Test
  void testUseMeepleFromFull() {
    Player player = new Player("Heidi", 0);
    assertTrue(player.useMeeple());
    assertEquals(6, player.getMeeples());
  }

  @Test
  void testUseMeepleToZero() {
    Player player = new Player("Ivan", 0);
    for (int i = 0; i < 7; i++) {
      assertTrue(player.useMeeple());
    }
    assertEquals(0, player.getMeeples());
    assertFalse(player.hasMeeples());
  }

  @Test
  void testUseMeepleWhenEmpty() {
    Player player = new Player("Judy", 0);
    for (int i = 0; i < 7; i++) {
      player.useMeeple();
    }
    assertFalse(player.useMeeple());
    assertEquals(0, player.getMeeples());
  }

  @Test
  void testRetrieveMeeple() {
    Player player = new Player("Karl", 0);
    player.useMeeple();
    assertEquals(6, player.getMeeples());
    player.retrieveMeeple();
    assertEquals(7, player.getMeeples());
  }

  @Test
  void testRetrieveMeepleAtMax() {
    Player player = new Player("Laura", 0);
    // Already at max (7), should not exceed
    player.retrieveMeeple();
    assertEquals(7, player.getMeeples());
  }

  @Test
  void testRetrieveMeepleFromZero() {
    Player player = new Player("Mike", 0);
    for (int i = 0; i < 7; i++) {
      player.useMeeple();
    }
    assertEquals(0, player.getMeeples());
    player.retrieveMeeple();
    assertEquals(1, player.getMeeples());
    assertTrue(player.hasMeeples());
  }
}
