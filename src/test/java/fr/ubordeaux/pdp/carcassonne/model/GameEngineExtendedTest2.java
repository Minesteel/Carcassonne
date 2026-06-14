package fr.ubordeaux.pdp.carcassonne.model;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import fr.ubordeaux.pdp.carcassonne.config.GameConfig;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.Test;

@SuppressWarnings({"checkstyle:MissingJavadocType", "checkstyle:MagicNumber"})
class GameEngineExtendedTest2 {

  private GameEngine buildEngine(int seed) throws Exception {
    GameConfig config = new GameConfig.Builder().seed(seed).build();
    GameEngine engine = new GameEngine(config);
    engine.newGame(Arrays.asList("Alice", "Bob"));
    return engine;
  }

  // ── shuffleDeck ───────────────────────────────────────────────────

  @Test
  void testShuffleDeckFisherYates() throws Exception {
    GameConfig config = new GameConfig.Builder().seed(42).shuffleAlgorithm("fisher-yates").build();
    GameEngine engine = new GameEngine(config);
    engine.newGame(Arrays.asList("A", "B"));
    int tileCountBefore = engine.getTiles().size();
    assertDoesNotThrow(() -> engine.shuffleDeck());
    assertEquals(tileCountBefore, engine.getTiles().size());
  }

  @Test
  void testShuffleDeckNaive() throws Exception {
    GameConfig config = new GameConfig.Builder().seed(42).shuffleAlgorithm("naive").build();
    GameEngine engine = new GameEngine(config);
    engine.newGame(Arrays.asList("A", "B"));
    int tileCountBefore = engine.getTiles().size();
    assertDoesNotThrow(() -> engine.shuffleDeck());
    assertEquals(tileCountBefore, engine.getTiles().size());
  }

  // ── Additional GameEngine edge cases ──────────────────────────────

  @Test
  void testGetRemainingTilesInitial() throws Exception {
    GameEngine engine = buildEngine(42);
    List<ITile> remaining = engine.getRemainingTiles();
    assertNotNull(remaining);
    assertTrue(remaining.size() > 0);
  }

  @Test
  void testGetRemainingTilesAfterDraw() throws Exception {
    GameEngine engine = buildEngine(42);
    int before = engine.getRemainingTiles().size();
    engine.drawTile();
    int after = engine.getRemainingTiles().size();
    assertEquals(before - 1, after);
  }

  @Test
  void testBeginAndEndSimulation() throws Exception {
    GameEngine engine = buildEngine(42);
    engine.beginSimulation();
    engine.drawTile();
    engine.endSimulation();
    // After ending simulation, the engine should be usable again
    assertNotNull(engine.getBoard());
  }

  @Test
  void testGetPlayerCountAfterInit() throws Exception {
    GameEngine engine = buildEngine(42);
    assertEquals(2, engine.getPlayerCount());
  }

  @Test
  void testGetBoardNotNull() throws Exception {
    GameEngine engine = buildEngine(42);
    assertNotNull(engine.getBoard());
  }

  @Test
  void testGetGameSeed() throws Exception {
    GameEngine engine = buildEngine(42);
    assertEquals(42, engine.getGameSeed());
  }

  @Test
  void testWhoseTurn() throws Exception {
    GameEngine engine = buildEngine(42);
    IPlayer first = engine.whoseTurn();
    assertNotNull(first);
    assertEquals("Alice", first.getUserName());
  }

  @Test
  void testDrawAndGetCurrentTile() throws Exception {
    GameEngine engine = buildEngine(42);
    engine.drawTile();
    ITile tile = engine.getCurrentTile();
    assertNotNull(tile);
  }

  @Test
  void testIsEndGameInitially() throws Exception {
    GameEngine engine = buildEngine(42);
    assertFalse(engine.isEndGame());
  }

  @Test
  void testGetPlayerByIndex() throws Exception {
    GameEngine engine = buildEngine(42);
    IPlayer p0 = engine.getPlayer(0);
    IPlayer p1 = engine.getPlayer(1);
    assertEquals("Alice", p0.getUserName());
    assertEquals("Bob", p1.getUserName());
  }

  @Test
  void testMultipleTurnsFlow() throws Exception {
    GameEngine engine = buildEngine(42);
    // Play a few turns
    for (int i = 0; i < 3; i++) {
      engine.drawTile();
      ITile tile = engine.getCurrentTile();
      List<Move> moves = engine.getBoard().getPossibleMoves(tile);
      if (!moves.isEmpty()) {
        Move m = moves.get(0);
        tile.setRotation(m.rotation());
        engine.placeTile(m, tile);
        engine.skipMeeple();
      }
    }
    // Ensure scores are defined
    assertTrue(engine.getPlayer(0).getScore() >= 0);
    assertTrue(engine.getPlayer(1).getScore() >= 0);
  }

  @Test
  void testThreePlayerGame() throws Exception {
    GameConfig config = new GameConfig.Builder().seed(42).build();
    GameEngine engine = new GameEngine(config);
    engine.newGame(Arrays.asList("A", "B", "C"));
    assertEquals(3, engine.getPlayerCount());
    assertEquals("A", engine.getPlayer(0).getUserName());
    assertEquals("B", engine.getPlayer(1).getUserName());
    assertEquals("C", engine.getPlayer(2).getUserName());
  }

  @Test
  void testFourPlayerGame() throws Exception {
    GameConfig config = new GameConfig.Builder().seed(42).build();
    GameEngine engine = new GameEngine(config);
    engine.newGame(Arrays.asList("A", "B", "C", "D"));
    assertEquals(4, engine.getPlayerCount());
  }

  @Test
  void testAttachDetachObserver() throws Exception {
    GameEngine engine = buildEngine(42);
    IObserver obs = subject -> {};
    engine.attach(obs);
    engine.detach(obs);
    // Should not throw
  }

  @Test
  void testRestartGame() throws Exception {
    GameEngine engine = buildEngine(42);
    engine.drawTile();
    engine.restartGame();
    // After restart, scores should be 0
    assertEquals(0, engine.getPlayer(0).getScore());
    assertEquals(0, engine.getPlayer(1).getScore());
  }
}
