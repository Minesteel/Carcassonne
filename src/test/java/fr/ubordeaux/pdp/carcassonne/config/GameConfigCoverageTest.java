package fr.ubordeaux.pdp.carcassonne.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

@SuppressWarnings({
  "checkstyle:MissingJavadocType",
  "checkstyle:MagicNumber",
  "checkstyle:AbbreviationAsWordInName"
})
class GameConfigCoverageTest {

  @Test
  void builderAiTimeSeconds() {
    GameConfig config = new GameConfig.Builder().aiTimeSeconds(10).build();
    assertEquals(10, config.getAiTimeSeconds());
  }

  @Test
  void defaultAiTimeSeconds() {
    GameConfig config = new GameConfig.Builder().build();
    assertEquals(5, config.getAiTimeSeconds());
  }

  @Test
  void builderMctsSelection() {
    GameConfig config = new GameConfig.Builder().mctsSelection("ml").build();
    assertEquals("ML", config.getMctsSelection());
  }

  @Test
  void defaultMctsSelection() {
    GameConfig config = new GameConfig.Builder().build();
    assertEquals("UCT", config.getMctsSelection());
  }

  @Test
  void mctsSelectionNullDefaultsToUCT() {
    GameConfig config = new GameConfig.Builder().mctsSelection(null).build();
    assertEquals("UCT", config.getMctsSelection());
  }

  @Test
  void mctsSelectionBlankDefaultsToUCT() {
    GameConfig config = new GameConfig.Builder().mctsSelection("  ").build();
    assertEquals("UCT", config.getMctsSelection());
  }

  @Test
  void mctsSelectionTrimsAndUppercases() {
    GameConfig config = new GameConfig.Builder().mctsSelection("  uct  ").build();
    assertEquals("UCT", config.getMctsSelection());
  }

  @Test
  void builderPlayerNames() {
    GameConfig config = new GameConfig.Builder().playerNames(List.of("Alice", "Bob")).build();
    assertEquals(2, config.getPlayerNames().size());
    assertEquals("Alice", config.getPlayerNames().get(0));
    assertEquals("Bob", config.getPlayerNames().get(1));
  }

  @Test
  void defaultPlayerNamesEmpty() {
    GameConfig config = new GameConfig.Builder().build();
    assertNotNull(config.getPlayerNames());
    assertTrue(config.getPlayerNames().isEmpty());
  }

  @Test
  void playerNamesNullDefaultsToEmpty() {
    GameConfig config = new GameConfig.Builder().playerNames(null).build();
    assertNotNull(config.getPlayerNames());
    assertTrue(config.getPlayerNames().isEmpty());
  }

  @Test
  void builderSaveFilePath() {
    GameConfig config = new GameConfig.Builder().saveFilePath("custom/path.json").build();
    assertEquals("custom/path.json", config.getSaveFilePath());
  }

  @Test
  void setSeedValid() {
    GameConfig config = new GameConfig.Builder().build();
    assertTrue(config.setSeed(100));
    assertEquals(100, config.getSeed());
  }

  @Test
  void setSeedInvalid() {
    GameConfig config = new GameConfig.Builder().build();
    boolean result = config.setSeed(-999);
    assertFalse(result);
  }

  @Test
  void isAiPlayerFalseForHuman() {
    GameConfig config = new GameConfig.Builder().build();
    assertFalse(config.isAiPlayer(0));
  }

  @Test
  void isAiPlayerTrueForAI() {
    GameConfig config = new GameConfig.Builder().aiStrategies(Map.of(0, "random")).build();
    assertTrue(config.isAiPlayer(0));
    assertEquals("random", config.getAiStrategy(0));
  }

  @Test
  void getAiStrategyNullForHuman() {
    GameConfig config = new GameConfig.Builder().build();
    assertEquals(null, config.getAiStrategy(0));
  }
}
