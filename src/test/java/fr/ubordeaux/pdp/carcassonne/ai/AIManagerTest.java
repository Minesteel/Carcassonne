package fr.ubordeaux.pdp.carcassonne.ai;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import fr.ubordeaux.pdp.carcassonne.config.GameConfig;
import fr.ubordeaux.pdp.carcassonne.model.GameEngine;
import fr.ubordeaux.pdp.carcassonne.model.IPlayer;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

@SuppressWarnings("checkstyle:AbbreviationAsWordInName")
class AIManagerTest {

  @Test
  void initializeAssignsConfiguredStrategies() throws IOException {
    Map<Integer, String> aiStrategies = Map.of(0, "minimax");
    GameConfig config = new GameConfig.Builder().aiStrategies(aiStrategies).build();
    GameEngine engine = AITestSupport.newTwoPlayerGame();
    List<IPlayer> players = List.of(engine.getPlayer(0), engine.getPlayer(1));

    AIManager manager = new AIManager();
    manager.initialize(config, players);

    assertTrue(manager.isAI(players.get(0)));
    assertFalse(manager.isAI(players.get(1)));
    assertInstanceOf(MiniMaxStrategy.class, manager.getStrategy(players.get(0)));
  }

  @Test
  void initializeRejectsUnknownStrategy() throws IOException {
    Map<Integer, String> aiStrategies = Map.of(0, "unknown");
    GameConfig config = new GameConfig.Builder().aiStrategies(aiStrategies).build();
    GameEngine engine = AITestSupport.newTwoPlayerGame();
    List<IPlayer> players = List.of(engine.getPlayer(0), engine.getPlayer(1));

    AIManager manager = new AIManager();
    assertThrows(IllegalArgumentException.class, () -> manager.initialize(config, players));
  }

  @Test
  void initializeSupportsNullStrategyName() throws IOException {
    Map<Integer, String> aiStrategies = new HashMap<>();
    aiStrategies.put(0, null);
    GameConfig config = new GameConfig.Builder().aiStrategies(aiStrategies).build();
    GameEngine engine = AITestSupport.newTwoPlayerGame();
    List<IPlayer> players = List.of(engine.getPlayer(0), engine.getPlayer(1));

    AIManager manager = new AIManager();
    manager.initialize(config, players);

    assertTrue(manager.isAI(players.get(0)));
    assertNull(manager.getStrategy(players.get(0)));
  }

  @Test
  void initializeAssignsRandomStrategy() throws IOException {
    Map<Integer, String> aiStrategies = Map.of(0, "random");
    GameConfig config = new GameConfig.Builder().aiStrategies(aiStrategies).build();
    GameEngine engine = AITestSupport.newTwoPlayerGame();
    List<IPlayer> players = List.of(engine.getPlayer(0), engine.getPlayer(1));

    AIManager manager = new AIManager();
    manager.initialize(config, players);

    assertInstanceOf(RandomStrategy.class, manager.getStrategy(players.get(0)));
  }

  @Test
  void initializeAssignsIterativeStrategy() throws IOException {
    Map<Integer, String> aiStrategies = Map.of(0, "iterative");
    GameConfig config = new GameConfig.Builder().aiStrategies(aiStrategies).build();
    GameEngine engine = AITestSupport.newTwoPlayerGame();
    List<IPlayer> players = List.of(engine.getPlayer(0), engine.getPlayer(1));

    AIManager manager = new AIManager();
    manager.initialize(config, players);

    assertInstanceOf(IterativeMinMaxStrategy.class, manager.getStrategy(players.get(0)));
  }

  @Test
  void initializeAssignsAggressiveMiniMaxStrategy() throws IOException {
    Map<Integer, String> aiStrategies = Map.of(0, "minimax-3-aggressive");
    GameConfig config = new GameConfig.Builder().aiStrategies(aiStrategies).build();
    GameEngine engine = AITestSupport.newTwoPlayerGame();
    List<IPlayer> players = List.of(engine.getPlayer(0), engine.getPlayer(1));

    AIManager manager = new AIManager();
    manager.initialize(config, players);

    assertInstanceOf(MiniMaxStrategy.class, manager.getStrategy(players.get(0)));
    assertNotNull(manager.getStrategy(players.get(0)));
    assertTrue(manager.getStrategy(players.get(0)).getName().contains("heuristic=aggressive"));
  }

  @Test
  void initializeAssignsDefensiveMiniMaxStrategy() throws IOException {
    Map<Integer, String> aiStrategies = Map.of(0, "minimax-defensive");
    GameConfig config = new GameConfig.Builder().aiStrategies(aiStrategies).build();
    GameEngine engine = AITestSupport.newTwoPlayerGame();
    List<IPlayer> players = List.of(engine.getPlayer(0), engine.getPlayer(1));

    AIManager manager = new AIManager();
    manager.initialize(config, players);

    assertInstanceOf(MiniMaxStrategy.class, manager.getStrategy(players.get(0)));
    assertTrue(manager.getStrategy(players.get(0)).getName().contains("heuristic=defensive"));
  }

  @Test
  void initializeAssignsTimedIterativeStrategy() throws IOException {
    Map<Integer, String> aiStrategies = Map.of(0, "iterative-time3-defensive");
    GameConfig config = new GameConfig.Builder().aiStrategies(aiStrategies).build();
    GameEngine engine = AITestSupport.newTwoPlayerGame();
    List<IPlayer> players = List.of(engine.getPlayer(0), engine.getPlayer(1));

    AIManager manager = new AIManager();
    manager.initialize(config, players);

    assertInstanceOf(IterativeMinMaxStrategy.class, manager.getStrategy(players.get(0)));
    assertTrue(manager.getStrategy(players.get(0)).getName().contains("time=3000ms"));
    assertTrue(manager.getStrategy(players.get(0)).getName().contains("heuristic=defensive"));
  }

  @Test
  void initializeAssignsTimedMctsStrategy() throws IOException {
    Map<Integer, String> aiStrategies = Map.of(0, "mcts-time3-defensive");
    GameConfig config = new GameConfig.Builder().aiStrategies(aiStrategies).build();
    GameEngine engine = AITestSupport.newTwoPlayerGame();
    List<IPlayer> players = List.of(engine.getPlayer(0), engine.getPlayer(1));

    AIManager manager = new AIManager();
    manager.initialize(config, players);

    assertInstanceOf(MCTSStrategy.class, manager.getStrategy(players.get(0)));
    assertTrue(manager.getStrategy(players.get(0)).getName().contains("time=3000ms"));
    assertTrue(manager.getStrategy(players.get(0)).getName().contains("heuristic=defensive"));
  }
}
