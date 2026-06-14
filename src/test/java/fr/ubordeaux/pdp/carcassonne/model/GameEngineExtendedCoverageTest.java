package fr.ubordeaux.pdp.carcassonne.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import fr.ubordeaux.pdp.carcassonne.config.GameConfig;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

@SuppressWarnings({
  "checkstyle:MissingJavadocType",
  "checkstyle:MagicNumber",
  "checkstyle:AbbreviationAsWordInName"
})
class GameEngineExtendedCoverageTest {

  private GameEngine createEngine(GameConfig config) throws IOException {
    GameEngine engine = new GameEngine(config);
    engine.newGame(Arrays.asList("Alice", "Bob"));
    return engine;
  }

  @Test
  void placeTileAndSkipMeepleFullCycle() throws IOException {
    GameConfig config = new GameConfig.Builder()
        .seed(42)
        .shuffleAlgorithm("fisher-yates")
        .riverMode(false)
        .build();
    GameEngine engine = createEngine(config);

    // Play 5 full turns
    for (int i = 0; i < 5; i++) {
      if (engine.isEndGame()) {
        break;
      }
      engine.drawTile();
      ITile tile = engine.getCurrentTile();
      if (tile == null) {
        break;
      }
      List<Move> moves = engine.getBoard().getPossibleMoves(tile);
      if (!moves.isEmpty()) {
        Move m = moves.get(0);
        tile.setRotation(m.rotation());
        engine.placeTile(m, tile);
      }
      engine.skipMeeple();
    }
    assertTrue(engine.getCurrentTurn() > 0);
  }

  @Test
  void placeMeepleOnValidSegment() throws IOException {
    GameConfig config = new GameConfig.Builder()
        .seed(42)
        .shuffleAlgorithm("fisher-yates")
        .riverMode(false)
        .build();
    GameEngine engine = createEngine(config);

    engine.drawTile();
    ITile tile = engine.getCurrentTile();
    assertNotNull(tile);
    List<Move> moves = engine.getBoard().getPossibleMoves(tile);
    if (!moves.isEmpty()) {
      Move m = moves.get(0);
      tile.setRotation(m.rotation());
      engine.placeTile(m, tile);

      IPlayer player = engine.whoseTurn();
      if (player.hasMeeples()) {
        var segments = engine.getBoard().getSegmentsById(tile.getId());
        for (TileSegment seg : segments) {
          if (engine.getBoard().isValidMeeple(seg, player)) {
            engine.placeMeeple(seg);
            break;
          }
        }
      }
    }
  }

  @Test
  void getPlayerByIndex() throws IOException {
    GameConfig config = new GameConfig.Builder()
        .seed(42)
        .shuffleAlgorithm("fisher-yates")
        .riverMode(false)
        .build();
    GameEngine engine = createEngine(config);
    assertEquals("Alice", engine.getPlayer(0).getUserName());
    assertEquals("Bob", engine.getPlayer(1).getUserName());
  }

  @Test
  void newEngineReplacesConfig() throws IOException {
    GameConfig config1 = new GameConfig.Builder().seed(42).shuffleAlgorithm("fisher-yates").build();
    GameEngine engine = new GameEngine(config1);
    engine.newGame(Arrays.asList("Alice", "Bob"));

    GameConfig config2 = new GameConfig.Builder().seed(99).shuffleAlgorithm("naive").build();
    engine.newEngine(config2);
    engine.newGame(Arrays.asList("Charlie", "Bob"));
    assertEquals("Charlie", engine.getPlayer(0).getUserName());
  }

  @Test
  void blitzModeEngine() throws IOException {
    GameConfig config = new GameConfig.Builder()
        .seed(42)
        .shuffleAlgorithm("fisher-yates")
        .blitzMode(true)
        .blitzTimeMinutes(5)
        .build();
    GameEngine engine = createEngine(config);
    assertNotNull(engine.getBlitzClock());
    // Each player should have 5 minutes = 300000 ms
    long remaining = engine.getBlitzRemainingMs(engine.getPlayer(0));
    assertTrue(remaining > 0);
  }

  @Test
  void threePlayerGame() throws IOException {
    GameConfig config = new GameConfig.Builder()
        .seed(42)
        .shuffleAlgorithm("fisher-yates")
        .numberOfPlayers(3)
        .build();
    GameEngine engine = new GameEngine(config);
    engine.newGame(Arrays.asList("A", "B", "C"));
    assertEquals(3, engine.getPlayerCount());
  }

  @Test
  void getTilesReturnsAllDeckTiles() throws IOException {
    GameConfig config = new GameConfig.Builder().seed(42).shuffleAlgorithm("fisher-yates").build();
    GameEngine engine = createEngine(config);
    assertFalse(engine.getTiles().isEmpty());
    assertTrue(engine.getTiles().size() > 60); // basic deck has 72 tiles
  }

  @Test
  void gameWithAIStrategies() throws IOException {
    GameConfig config = new GameConfig.Builder()
        .seed(42)
        .shuffleAlgorithm("fisher-yates")
        .aiStrategies(Map.of(1, "random"))
        .aiTimeSeconds(2)
        .build();
    GameEngine engine = createEngine(config);
    assertNotNull(engine);
    assertEquals(2, engine.getPlayerCount());
  }
}
