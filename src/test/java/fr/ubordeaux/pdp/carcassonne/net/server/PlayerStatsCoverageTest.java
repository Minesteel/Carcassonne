package fr.ubordeaux.pdp.carcassonne.net.server;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

@SuppressWarnings({ "checkstyle:MissingJavadocType", "checkstyle:MagicNumber" })
class PlayerStatsCoverageTest {

  @Test
  void constructorSetsIdAndName() {
    PlayerStats stats = new PlayerStats("id1", "Alice");
    assertEquals("id1", stats.getPlayerId());
    assertEquals("Alice", stats.getPlayerName());
  }

  @Test
  void initialCountersAreZero() {
    PlayerStats stats = new PlayerStats("id1", "Alice");
    assertEquals(0, stats.getWins());
    assertEquals(0, stats.getLosses());
    assertEquals(0, stats.getGamesPlayed());
  }

  @Test
  void incrementWinsUpdatesCounters() {
    PlayerStats stats = new PlayerStats("id1", "Alice");
    stats.incrementWins();
    assertEquals(1, stats.getWins());
    assertEquals(0, stats.getLosses());
    assertEquals(1, stats.getGamesPlayed());
  }

  @Test
  void incrementLossesUpdatesCounters() {
    PlayerStats stats = new PlayerStats("id1", "Alice");
    stats.incrementLosses();
    assertEquals(0, stats.getWins());
    assertEquals(1, stats.getLosses());
    assertEquals(1, stats.getGamesPlayed());
  }

  @Test
  void multipleIncrements() {
    PlayerStats stats = new PlayerStats("id1", "Alice");
    stats.incrementWins();
    stats.incrementWins();
    stats.incrementLosses();
    assertEquals(2, stats.getWins());
    assertEquals(1, stats.getLosses());
    assertEquals(3, stats.getGamesPlayed());
  }

  @Test
  void setPlayerNameUpdatesName() {
    PlayerStats stats = new PlayerStats("id1", "Alice");
    stats.setPlayerName("Bob");
    assertEquals("Bob", stats.getPlayerName());
  }
}
