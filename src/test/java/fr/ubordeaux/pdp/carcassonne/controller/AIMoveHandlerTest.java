package fr.ubordeaux.pdp.carcassonne.controller;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import fr.ubordeaux.pdp.carcassonne.config.GameConfig;
import fr.ubordeaux.pdp.carcassonne.config.I18n;
import fr.ubordeaux.pdp.carcassonne.model.GameEngine;
import fr.ubordeaux.pdp.carcassonne.model.IGameEngine;
import fr.ubordeaux.pdp.carcassonne.model.IPlayer;
import fr.ubordeaux.pdp.carcassonne.model.ITile;
import fr.ubordeaux.pdp.carcassonne.model.Position;
import fr.ubordeaux.pdp.carcassonne.model.TurnPhase;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

@SuppressWarnings({
  "checkstyle:MissingJavadocType",
  "checkstyle:MagicNumber",
  "checkstyle:AbbreviationAsWordInName"
})
class AIMoveHandlerTest {

  private StubViewCallback view;
  private AIMoveHandler handler;

  @BeforeAll
  static void initI18n() {
    I18n.init();
  }

  @BeforeEach
  void setUp() {
    view = new StubViewCallback();
    handler = new AIMoveHandler(view);
  }

  private GameEngine createEngine(GameConfig config) throws IOException {
    GameEngine engine = new GameEngine(config);
    engine.newGame(List.of("Player1", "Player2"));
    return engine;
  }

  // ── isAI before initialize ────────────────────────────────

  @Test
  void testIsAIReturnsFalseBeforeInit() throws IOException {
    GameConfig config = new GameConfig.Builder().seed(42).shuffleAlgorithm("fisher-yates").build();
    GameEngine engine = createEngine(config);
    assertFalse(handler.isAI(engine.getPlayer(0)));
  }

  // ── initialize with no AI ─────────────────────────────────

  @Test
  void testInitializeWithNoAI() throws IOException {
    GameConfig config = new GameConfig.Builder().seed(42).shuffleAlgorithm("fisher-yates").build();
    GameEngine engine = createEngine(config);
    handler.initialize(config, engine, 2);
    assertFalse(handler.isAI(engine.getPlayer(0)));
    assertFalse(handler.isAI(engine.getPlayer(1)));
  }

  // ── initialize with AI ────────────────────────────────────

  @Test
  void testInitializeWithAIStrategy() throws IOException {
    GameConfig config =
        new GameConfig.Builder()
            .seed(42)
            .shuffleAlgorithm("fisher-yates")
            .aiStrategies(Map.of(1, "random"))
            .build();
    GameEngine engine = createEngine(config);
    handler.initialize(config, engine, 2);
    assertFalse(handler.isAI(engine.getPlayer(0)));
    assertTrue(handler.isAI(engine.getPlayer(1)));
  }

  // ── clearAI ───────────────────────────────────────────────

  @Test
  void testClearAI() throws IOException {
    GameConfig config =
        new GameConfig.Builder()
            .seed(42)
            .shuffleAlgorithm("fisher-yates")
            .aiStrategies(Map.of(1, "random"))
            .build();
    GameEngine engine = createEngine(config);
    handler.initialize(config, engine, 2);
    assertTrue(handler.isAI(engine.getPlayer(1)));
    handler.clearAI();
    assertFalse(handler.isAI(engine.getPlayer(1)));
  }

  // ── executeAITurn with human (immediate return) ───────────

  @Test
  void testExecuteAITurnWithHumanReturnsQuickly() throws Exception {
    GameConfig config = new GameConfig.Builder().seed(42).shuffleAlgorithm("fisher-yates").build();
    GameEngine engine = createEngine(config);
    handler.initialize(config, engine, 2);

    AtomicBoolean advanceCalled = new AtomicBoolean(false);
    AIMoveHandler.TurnCallback callback =
        new AIMoveHandler.TurnCallback() {
          @Override
          public IGameEngine getEngine() {
            return engine;
          }

          @Override
          public void setCurrentTile(ITile tile) {}

          @Override
          public void setLastPlacedPos(Position pos) {}

          @Override
          public void advanceTurn() {
            advanceCalled.set(true);
          }

          @Override
          public void endGame() {}
        };

    handler.executeAITurn(callback);
    Thread.sleep(300);
    assertFalse(advanceCalled.get());
  }

  // ── executeAITurn with AI player ──────────────────────────

  @Test
  void testExecuteAITurnWithAIPlayer() throws Exception {
    GameConfig config =
        new GameConfig.Builder()
            .seed(42)
            .shuffleAlgorithm("fisher-yates")
            .aiStrategies(Map.of(0, "random"))
            .build();
    GameEngine engine = createEngine(config);
    handler.initialize(config, engine, 2);

    if (!handler.isAI(engine.whoseTurn())) {
      return;
    }

    CountDownLatch latch = new CountDownLatch(1);
    AtomicBoolean advanceCalled = new AtomicBoolean(false);
    AIMoveHandler.TurnCallback callback =
        new AIMoveHandler.TurnCallback() {
          @Override
          public IGameEngine getEngine() {
            return engine;
          }

          @Override
          public void setCurrentTile(ITile tile) {}

          @Override
          public void setLastPlacedPos(Position pos) {}

          @Override
          public void advanceTurn() {
            advanceCalled.set(true);
            latch.countDown();
          }

          @Override
          public void endGame() {
            latch.countDown();
          }
        };

    handler.executeAITurn(callback);
    latch.await(5, TimeUnit.SECONDS);
    assertTrue(advanceCalled.get());
  }

  // ── handleHint ────────────────────────────────────────────

  @Test
  void testHandleHintWithNullEngine() {
    handler.handleHint(null, null);
    assertNotNull(view.lastStatus);
  }

  @Test
  void testHandleHintWithNullTile() throws IOException {
    GameConfig config = new GameConfig.Builder().seed(42).shuffleAlgorithm("fisher-yates").build();
    GameEngine engine = createEngine(config);
    handler.handleHint(engine, null);
    assertNotNull(view.lastStatus);
  }

  @Test
  void testHandleHintWithTile() throws Exception {
    GameConfig config = new GameConfig.Builder().seed(42).shuffleAlgorithm("fisher-yates").build();
    GameEngine engine = createEngine(config);
    engine.drawTile();
    ITile tile = engine.getCurrentTile();
    if (tile != null) {
      handler.handleHint(engine, tile);
      Thread.sleep(500);
      assertNotNull(view.lastStatus);
    }
  }

  // ── Stub ViewCallback ─────────────────────────────────────

  private static class StubViewCallback implements GameTurnManager.ViewCallback {
    String lastStatus;

    @Override
    public void setStatus(String message) {
      lastStatus = message;
    }

    @Override
    public void showError(String message) {
      lastStatus = message;
    }

    @Override
    public void setBoardPhase(TurnPhase phase, ITile tile, Position pos) {}

    @Override
    public void setEngineOnBoard(IGameEngine engine) {}

    @Override
    public void renderBoard() {}

    @Override
    public void scrollToCenter() {}

    @Override
    public void setHintPosition(Position pos) {}

    @Override
    public void updateTilePreview(ITile tile) {}

    @Override
    public void refreshAll() {}

    @Override
    public void showGameOverDialog(String scores, String status) {}

    @Override
    public void showTimeoutAlert(IPlayer player) {}

    @Override
    public void runOnUiThread(Runnable action) {
      action.run();
    }

    @Override
    public void startBlitzRefresh() {}

    @Override
    public void stopBlitzRefresh() {}

    @Override
    public void setupPingAction(Runnable action) {}

    @Override
    public void startPingTimer() {}

    @Override
    public void stopPingTimer() {}

    @Override
    public void fireGameOverCallback() {}
  }
}
