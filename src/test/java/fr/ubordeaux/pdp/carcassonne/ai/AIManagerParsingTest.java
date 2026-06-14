package fr.ubordeaux.pdp.carcassonne.ai;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import fr.ubordeaux.pdp.carcassonne.config.GameConfig;
import fr.ubordeaux.pdp.carcassonne.model.GameEngine;
import fr.ubordeaux.pdp.carcassonne.model.IPlayer;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

@SuppressWarnings({"checkstyle:MissingJavadocType", "checkstyle:AbbreviationAsWordInName"})
class AIManagerParsingTest {

  @Test
  void initializeRejectsRandomVariantToken() throws IOException {
    AIManager manager = new AIManager();
    GameConfig config = new GameConfig.Builder().aiStrategies(Map.of(0, "random-time3")).build();
    GameEngine engine = AITestSupport.newTwoPlayerGame();
    List<IPlayer> players = List.of(engine.getPlayer(0), engine.getPlayer(1));

    assertThrows(IllegalArgumentException.class, () -> manager.initialize(config, players));
  }

  @Test
  void initializeRejectsMissingTimeValue() throws IOException {
    AIManager manager = new AIManager();
    GameConfig config = new GameConfig.Builder().aiStrategies(Map.of(0, "minimax-time")).build();
    GameEngine engine = AITestSupport.newTwoPlayerGame();
    List<IPlayer> players = List.of(engine.getPlayer(0), engine.getPlayer(1));

    assertThrows(IllegalArgumentException.class, () -> manager.initialize(config, players));
  }

  @Test
  void initializeRejectsInvalidTimeValue() throws IOException {
    AIManager manager = new AIManager();
    GameConfig config = new GameConfig.Builder().aiStrategies(Map.of(0, "minimax-timeX")).build();
    GameEngine engine = AITestSupport.newTwoPlayerGame();
    List<IPlayer> players = List.of(engine.getPlayer(0), engine.getPlayer(1));

    assertThrows(IllegalArgumentException.class, () -> manager.initialize(config, players));
  }

  @Test
  void initializeRejectsNonPositiveDepth() throws IOException {
    AIManager manager = new AIManager();
    GameConfig config = new GameConfig.Builder().aiStrategies(Map.of(0, "minimax-0")).build();
    GameEngine engine = AITestSupport.newTwoPlayerGame();
    List<IPlayer> players = List.of(engine.getPlayer(0), engine.getPlayer(1));

    assertThrows(IllegalArgumentException.class, () -> manager.initialize(config, players));
  }

  @Test
  void initializeParsesTimeWithEqualsAndDefaultAlias() throws IOException {
    AIManager manager = new AIManager();
    GameConfig config =
        new GameConfig.Builder().aiStrategies(Map.of(0, "  MINImax-Time=2-DEFAULT  ")).build();
    GameEngine engine = AITestSupport.newTwoPlayerGame();
    List<IPlayer> players = List.of(engine.getPlayer(0), engine.getPlayer(1));

    manager.initialize(config, players);
    AIStrategy strategy = manager.getStrategy(players.get(0));

    assertNotNull(strategy);
    assertTrue(strategy.getName().contains("MiniMax"));
    assertTrue(strategy.getName().contains("time=2000ms"));
    assertTrue(strategy.getName().contains("depth=1"));
  }

  @Test
  void initializeUsesDepth5ForVeryLargeTimeBudget() throws IOException {
    AIManager manager = new AIManager();
    GameConfig config = new GameConfig.Builder().aiStrategies(Map.of(0, "minimax-time21")).build();
    GameEngine engine = AITestSupport.newTwoPlayerGame();
    List<IPlayer> players = List.of(engine.getPlayer(0), engine.getPlayer(1));

    manager.initialize(config, players);
    AIStrategy strategy = manager.getStrategy(players.get(0));

    assertEquals("MiniMax (depth=5, time=21000ms)", strategy.getName());
  }

  @Test
  void initializeKeepsIterativeFallbackDepthAtLeastFive() throws IOException {
    AIManager manager = new AIManager();
    GameConfig config = new GameConfig.Builder().aiStrategies(Map.of(0, "iterative-time1")).build();
    GameEngine engine = AITestSupport.newTwoPlayerGame();
    List<IPlayer> players = List.of(engine.getPlayer(0), engine.getPlayer(1));

    manager.initialize(config, players);
    AIStrategy strategy = manager.getStrategy(players.get(0));

    assertTrue(strategy.getName().contains("Iterative MiniMax"));
    assertTrue(strategy.getName().contains("time=1000ms"));
    assertTrue(strategy.getName().contains("maxDepth=5"));
  }

  @Test
  void initializeParsesMctsMlTokenAndOverridesDefaultSelection() throws IOException {
    AIManager manager = new AIManager();
    GameConfig config =
        new GameConfig.Builder().mctsSelection("UCT").aiStrategies(Map.of(0, "mcts-ml")).build();
    GameEngine engine = AITestSupport.newTwoPlayerGame();
    List<IPlayer> players = List.of(engine.getPlayer(0), engine.getPlayer(1));

    manager.initialize(config, players);
    AIStrategy strategy = manager.getStrategy(players.get(0));

    assertNotNull(strategy);
    assertTrue(strategy.getName().contains("MCTS"));
    assertTrue(strategy.getName().contains("selection=ML"));
  }
}
