package fr.ubordeaux.pdp.carcassonne.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.Test;

@SuppressWarnings({"checkstyle:MissingJavadocType", "checkstyle:MagicNumber"})
class GameConfigExtendedTest {

  @Test
  void testSetSeedValid() {
    GameConfig config = new GameConfig.Builder().seed(42).build();
    assertTrue(config.setSeed(100));
    assertEquals(100, config.getSeed());
  }

  @Test
  void testSetSeedInvalid() {
    GameConfig config = new GameConfig.Builder().seed(42).build();
    assertFalse(config.setSeed(-999));
    assertEquals(42, config.getSeed());
  }

  @Test
  void testSetNetworkServer() {
    GameConfig config = new GameConfig.Builder().build();
    assertNull(config.getNetworkServer());
    config.setNetworkServer(null);
    assertNull(config.getNetworkServer());
  }

  @Test
  void testGetAiStrategyNull() {
    GameConfig config = new GameConfig.Builder().build();
    assertNull(config.getAiStrategy(0));
    assertFalse(config.isAiPlayer(0));
  }

  @Test
  void testGetAiStrategySet() {
    Map<Integer, String> strategies = new HashMap<>();
    strategies.put(0, "minimax");
    strategies.put(1, "random");
    GameConfig config = new GameConfig.Builder().aiStrategies(strategies).build();
    assertEquals("minimax", config.getAiStrategy(0));
    assertEquals("random", config.getAiStrategy(1));
    assertTrue(config.isAiPlayer(0));
    assertTrue(config.isAiPlayer(1));
    assertFalse(config.isAiPlayer(2));
  }

  @Test
  void testSetSaveFilePath() {
    GameConfig config = new GameConfig.Builder().build();
    assertTrue(config.setSaveFilePath("games_save/test.json"));
    assertEquals("games_save/test.json", config.getSaveFilePath());
  }

  @Test
  void testBlitzMode() {
    GameConfig config = new GameConfig.Builder().blitzMode(true).blitzTimeMinutes(10).build();
    assertTrue(config.isBlitzMode());
    assertEquals(10, config.getBlitzTimeMinutes());
  }

  @Test
  void testContestMode() {
    GameConfig config = new GameConfig.Builder().contestMode(true).build();
    assertTrue(config.isContestMode());
  }

  @Test
  void testRiverMode() {
    GameConfig config = new GameConfig.Builder().riverMode(true).build();
    assertTrue(config.isRiverMode());
  }

  @Test
  void testGuiMode() {
    GameConfig config = new GameConfig.Builder().guiMode(true).build();
    assertTrue(config.isGuiMode());
  }

  @Test
  void testDebugMode() {
    GameConfig config = new GameConfig.Builder().debug(true).build();
    assertTrue(config.isDebug());
  }

  @Test
  void testVerboseMode() {
    GameConfig config = new GameConfig.Builder().verbose(true).build();
    assertTrue(config.isVerbose());
  }

  @Test
  void testPathOfDeck() {
    GameConfig config = new GameConfig.Builder().pathOfDeck("json/custom_deck.json").build();
    assertEquals("json/custom_deck.json", config.getPathOfDeck());
  }

  @Test
  void testNumberOfPlayers() {
    GameConfig config = new GameConfig.Builder().numberOfPlayers(4).build();
    assertEquals(4, config.getNumberOfPlayers());
  }

  @Test
  void testShuffleAlgorithm() {
    GameConfig config = new GameConfig.Builder().shuffleAlgorithm("naive").build();
    assertEquals("naive", config.getShuffleAlgorithm());
  }

  @Test
  void testDefaultValues() {
    GameConfig config = new GameConfig.Builder().build();
    assertEquals(-1, config.getSeed());
    assertFalse(config.isVerbose());
    assertFalse(config.isDebug());
    assertFalse(config.isGuiMode());
    assertFalse(config.isBlitzMode());
    assertEquals(30, config.getBlitzTimeMinutes());
    assertFalse(config.isContestMode());
    assertEquals("fisher-yates", config.getShuffleAlgorithm());
    assertEquals(2, config.getNumberOfPlayers());
    assertFalse(config.isRiverMode());
    assertEquals("json/basic_deck.json", config.getPathOfDeck());
    assertEquals("games_save/lastSave.json", config.getSaveFilePath());
  }
}
