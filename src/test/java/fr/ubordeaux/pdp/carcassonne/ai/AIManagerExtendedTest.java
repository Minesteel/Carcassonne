package fr.ubordeaux.pdp.carcassonne.ai;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import fr.ubordeaux.pdp.carcassonne.config.GameConfig;
import fr.ubordeaux.pdp.carcassonne.model.GameEngine;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

@SuppressWarnings({
  "checkstyle:MissingJavadocType",
  "checkstyle:MagicNumber",
  "checkstyle:AbbreviationAsWordInName"
})
class AIManagerExtendedTest {

  @Test
  void testMinimaxStrategy() throws IOException {
    Map<Integer, String> strats = new HashMap<>();
    strats.put(0, "minimax");
    GameConfig config =
        new GameConfig.Builder().seed(42).numberOfPlayers(2).aiStrategies(strats).build();
    GameEngine engine = new GameEngine(config);
    engine.newGame(List.of("AI", "Human"));

    AIManager mgr = new AIManager();
    mgr.initialize(config, List.of(engine.getPlayer(0), engine.getPlayer(1)));
    assertTrue(mgr.isAI(engine.getPlayer(0)));
    assertNotNull(mgr.getStrategy(engine.getPlayer(0)));
    assertEquals("MiniMax (depth=2)", mgr.getStrategy(engine.getPlayer(0)).getName());
  }

  @Test
  void testIterativeStrategy() throws IOException {
    Map<Integer, String> strats = new HashMap<>();
    strats.put(0, "iterative");
    GameConfig config =
        new GameConfig.Builder().seed(42).numberOfPlayers(2).aiStrategies(strats).build();
    GameEngine engine = new GameEngine(config);
    engine.newGame(List.of("AI", "Human"));

    AIManager mgr = new AIManager();
    mgr.initialize(config, List.of(engine.getPlayer(0), engine.getPlayer(1)));
    assertTrue(mgr.isAI(engine.getPlayer(0)));
    assertTrue(mgr.getStrategy(engine.getPlayer(0)).getName().contains("Iterative"));
  }

  @Test
  void testMultipleAIPlayers() throws IOException {
    Map<Integer, String> strats = new HashMap<>();
    strats.put(0, "random");
    strats.put(1, "minimax");
    GameConfig config =
        new GameConfig.Builder().seed(42).numberOfPlayers(2).aiStrategies(strats).build();
    GameEngine engine = new GameEngine(config);
    engine.newGame(List.of("AI1", "AI2"));

    AIManager mgr = new AIManager();
    mgr.initialize(config, List.of(engine.getPlayer(0), engine.getPlayer(1)));
    assertTrue(mgr.isAI(engine.getPlayer(0)));
    assertTrue(mgr.isAI(engine.getPlayer(1)));
    assertEquals("Random", mgr.getStrategy(engine.getPlayer(0)).getName());
    assertEquals("MiniMax (depth=2)", mgr.getStrategy(engine.getPlayer(1)).getName());
  }

  @Test
  void testReinitializeClearsStrategies() throws IOException {
    Map<Integer, String> strats = new HashMap<>();
    strats.put(0, "random");
    GameConfig config1 =
        new GameConfig.Builder().seed(42).numberOfPlayers(2).aiStrategies(strats).build();
    GameEngine engine1 = new GameEngine(config1);
    engine1.newGame(List.of("AI", "Human"));

    AIManager mgr = new AIManager();
    mgr.initialize(config1, List.of(engine1.getPlayer(0), engine1.getPlayer(1)));
    assertTrue(mgr.isAI(engine1.getPlayer(0)));

    // Re-initialize with no AI
    GameConfig config2 = new GameConfig.Builder().seed(42).build();
    GameEngine engine2 = new GameEngine(config2);
    engine2.newGame(List.of("Human1", "Human2"));
    mgr.initialize(config2, List.of(engine2.getPlayer(0), engine2.getPlayer(1)));
    assertFalse(mgr.isAI(engine2.getPlayer(0)));
    assertFalse(mgr.isAI(engine2.getPlayer(1)));
  }

  @Test
  void testMiniMaxWithTimeVariant() throws IOException {
    Map<Integer, String> strats = new HashMap<>();
    strats.put(0, "minimax-time3-defensive");
    GameConfig config =
        new GameConfig.Builder().seed(42).numberOfPlayers(2).aiStrategies(strats).build();
    GameEngine engine = new GameEngine(config);
    engine.newGame(List.of("AI", "Human"));

    AIManager mgr = new AIManager();
    mgr.initialize(config, List.of(engine.getPlayer(0), engine.getPlayer(1)));
    assertTrue(mgr.isAI(engine.getPlayer(0)));
    assertTrue(mgr.getStrategy(engine.getPlayer(0)).getName().contains("MiniMax"));
    assertTrue(mgr.getStrategy(engine.getPlayer(0)).getName().contains("time=3000ms"));
    assertTrue(mgr.getStrategy(engine.getPlayer(0)).getName().contains("heuristic=defensive"));
  }
}
