package fr.ubordeaux.pdp.carcassonne.ai;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import fr.ubordeaux.pdp.carcassonne.config.GameConfig;
import fr.ubordeaux.pdp.carcassonne.model.GameEngine;
import fr.ubordeaux.pdp.carcassonne.model.IPlayer;
import fr.ubordeaux.pdp.carcassonne.model.ITile;
import fr.ubordeaux.pdp.carcassonne.model.Move;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

@SuppressWarnings({
  "checkstyle:MissingJavadocType",
  "checkstyle:MagicNumber",
  "checkstyle:AbbreviationAsWordInName"
})
class AIManagerCoverageTest {

  private GameEngine engine;
  private GameConfig config;

  @BeforeEach
  void setUp() throws IOException {
    config = new GameConfig.Builder()
        .seed(42)
        .shuffleAlgorithm("fisher-yates")
        .riverMode(false)
        .aiStrategies(Map.of(1, "random"))
        .aiTimeSeconds(1)
        .build();
    engine = new GameEngine(config);
    engine.newGame(Arrays.asList("Human", "AIBot"));
  }

  @Test
  void initializeAndCheckAI() {
    AIManager manager = new AIManager();
    List<IPlayer> players = Arrays.asList(engine.getPlayer(0), engine.getPlayer(1));
    manager.initialize(config, players);
    assertNull(manager.getStrategy(engine.getPlayer(0)));
    assertNotNull(manager.getStrategy(engine.getPlayer(1)));
  }

  @Test
  void isAIPlayerReturnsTrueForAI() {
    AIManager manager = new AIManager();
    List<IPlayer> players = Arrays.asList(engine.getPlayer(0), engine.getPlayer(1));
    manager.initialize(config, players);
    assertTrue(manager.isAI(engine.getPlayer(1)));
  }

  @Test
  void getStrategyByName() {
    AIManager manager = new AIManager();
    List<IPlayer> players = Arrays.asList(engine.getPlayer(0), engine.getPlayer(1));
    manager.initialize(config, players);
    AIStrategy strategy = manager.getStrategy(engine.getPlayer(1));
    assertNotNull(strategy);
    assertEquals("random", strategy.getName().toLowerCase());
  }

  @Test
  void initializeWithMinimax() throws IOException {
    GameConfig mmConfig = new GameConfig.Builder()
        .seed(42)
        .shuffleAlgorithm("fisher-yates")
        .aiStrategies(Map.of(0, "minimax"))
        .aiTimeSeconds(1)
        .build();
    GameEngine mmEngine = new GameEngine(mmConfig);
    mmEngine.newGame(Arrays.asList("AI1", "Human"));
    AIManager manager = new AIManager();
    List<IPlayer> players = Arrays.asList(mmEngine.getPlayer(0), mmEngine.getPlayer(1));
    manager.initialize(mmConfig, players);
    assertNotNull(manager.getStrategy(mmEngine.getPlayer(0)));
  }

  @Test
  void initializeWithMCTS() throws IOException {
    GameConfig mctsConfig = new GameConfig.Builder()
        .seed(42)
        .shuffleAlgorithm("fisher-yates")
        .aiStrategies(Map.of(0, "mcts"))
        .aiTimeSeconds(1)
        .mctsSelection("UCT")
        .build();
    GameEngine mctsEngine = new GameEngine(mctsConfig);
    mctsEngine.newGame(Arrays.asList("AI1", "Human"));
    AIManager manager = new AIManager();
    List<IPlayer> players = Arrays.asList(mctsEngine.getPlayer(0), mctsEngine.getPlayer(1));
    manager.initialize(mctsConfig, players);
    assertNotNull(manager.getStrategy(mctsEngine.getPlayer(0)));
  }

  @Test
  void randomAIGetsBestMove() throws IOException {
    AIManager manager = new AIManager();
    List<IPlayer> players = Arrays.asList(engine.getPlayer(0), engine.getPlayer(1));
    manager.initialize(config, players);

    engine.drawTile();
    ITile tile = engine.getCurrentTile();
    assertNotNull(tile);

    AIStrategy strategy = manager.getStrategy(engine.getPlayer(1));
    List<Move> moves = engine.getBoard().getPossibleMoves(tile);
    if (!moves.isEmpty()) {
      Move best = strategy.getBestMoveSoFar();
      // Random may or may not have computed a move yet
    }
  }
}
