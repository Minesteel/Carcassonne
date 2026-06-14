package fr.ubordeaux.pdp.carcassonne.view.gui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.Test;

@SuppressWarnings({ "checkstyle:MissingJavadocType", "checkstyle:MagicNumber" })
class GameSetupResultCoverageTest {

  @Test
  void constructorSetsFields() {
    GameSetupResult result = new GameSetupResult(
        3, List.of(false, true, false), Arrays.asList(null, "random", null));
    assertEquals(3, result.numPlayers);
    assertEquals(3, result.aiPlayers.size());
    assertEquals(3, result.strategies.size());
  }

  @Test
  void aiPlayersFlags() {
    GameSetupResult result = new GameSetupResult(
        2, List.of(false, true), Arrays.asList(null, "minimax"));
    assertFalse(result.aiPlayers.get(0));
    assertTrue(result.aiPlayers.get(1));
  }

  @Test
  void strategiesValues() {
    GameSetupResult result = new GameSetupResult(
        2, List.of(false, true), Arrays.asList(null, "mcts"));
    assertEquals(null, result.strategies.get(0));
    assertEquals("mcts", result.strategies.get(1));
  }

  @Test
  void allHuman() {
    GameSetupResult result = new GameSetupResult(
        2, List.of(false, false), Arrays.asList(null, null));
    assertEquals(2, result.numPlayers);
    assertNotNull(result.aiPlayers);
    assertNotNull(result.strategies);
  }
}
