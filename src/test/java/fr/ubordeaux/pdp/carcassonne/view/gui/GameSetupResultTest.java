package fr.ubordeaux.pdp.carcassonne.view.gui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.Test;

@SuppressWarnings("checkstyle:MissingJavadocType")
public class GameSetupResultTest {

  @Test
  void testNumPlayers() {
    GameSetupResult r = new GameSetupResult(4, List.of(), List.of());
    assertEquals(4, r.numPlayers);
  }

  @Test
  void testAiPlayersStored() {
    List<Boolean> ai = List.of(true, false, true);
    GameSetupResult r = new GameSetupResult(3, ai, List.of());
    assertEquals(ai, r.aiPlayers);
  }

  @Test
  void testStrategiesStored() {
    List<String> strats = Arrays.asList("MiniMax", null, "Random");
    GameSetupResult r = new GameSetupResult(3, List.of(), strats);
    assertEquals(strats, r.strategies);
  }

  @Test
  void testTwoPlayersAllHuman() {
    GameSetupResult r = new GameSetupResult(2, List.of(false, false), Arrays.asList(null, null));
    assertEquals(2, r.numPlayers);
    assertFalse(r.aiPlayers.get(0));
    assertFalse(r.aiPlayers.get(1));
    assertNull(r.strategies.get(0));
    assertNull(r.strategies.get(1));
  }

  @Test
  void testMixedPlayersData() {
    GameSetupResult r =
        new GameSetupResult(
            3, List.of(true, false, true), Arrays.asList("MiniMax", null, "Random"));
    assertEquals(3, r.numPlayers);
    assertTrue(r.aiPlayers.get(0));
    assertFalse(r.aiPlayers.get(1));
    assertTrue(r.aiPlayers.get(2));
    assertEquals("MiniMax", r.strategies.get(0));
    assertNull(r.strategies.get(1));
    assertEquals("Random", r.strategies.get(2));
  }

  @Test
  void testMinimalSinglePlayer() {
    GameSetupResult r = new GameSetupResult(1, List.of(false), Arrays.asList((String) null));
    assertEquals(1, r.numPlayers);
  }
}
