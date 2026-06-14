package fr.ubordeaux.pdp.carcassonne.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import fr.ubordeaux.pdp.carcassonne.config.GameConfig;
import fr.ubordeaux.pdp.carcassonne.config.I18n;
import fr.ubordeaux.pdp.carcassonne.model.GameEngine;
import fr.ubordeaux.pdp.carcassonne.model.IGameEngine;
import fr.ubordeaux.pdp.carcassonne.model.IPlayer;
import fr.ubordeaux.pdp.carcassonne.model.ITile;
import fr.ubordeaux.pdp.carcassonne.model.Move;
import fr.ubordeaux.pdp.carcassonne.model.Position;
import fr.ubordeaux.pdp.carcassonne.model.TurnPhase;
import fr.ubordeaux.pdp.carcassonne.net.NetworkService;
import java.io.IOException;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

@SuppressWarnings({
    "checkstyle:MissingJavadocType",
    "checkstyle:MagicNumber",
    "checkstyle:AbbreviationAsWordInName"
})
class NetworkTurnHandlerTest {

  private StubViewCallback view;
  private NetworkTurnHandler handler;

  @BeforeAll
  static void initI18n() {
    I18n.init();
  }

  @BeforeEach
  void setUp() {
    view = new StubViewCallback();
    handler = new NetworkTurnHandler(view);
  }

  private IGameEngine createEngine(GameConfig config) throws IOException {
    GameEngine engine = new GameEngine(config);
    engine.newGame(List.of("Player1", "Player2"));
    return engine;
  }

  // ── initial state ─────────────────────────────────────────

  @Test
  void testInitialNotNetworkMode() {
    assertFalse(handler.isNetworkMode());
  }

  @Test
  void testInitialNetworkServiceNull() {
    assertNull(handler.getNetworkService());
  }

  @Test
  void testInitialPingResultNull() {
    assertNull(handler.getLastPingResult());
  }

  // ── setNetworkMode ────────────────────────────────────────

  @Test
  void testSetNetworkMode() {
    FakeNetworkService service = new FakeNetworkService();
    handler.setNetworkMode(service, 0);
    assertTrue(handler.isNetworkMode());
    assertNotNull(handler.getNetworkService());
  }

  // ── isNetworkOpponentTurn ─────────────────────────────────

  @Test
  void testIsNetworkOpponentTurnWhenNotNetworkMode() {
    assertFalse(handler.isNetworkOpponentTurn());
  }

  @Test
  void testIsNetworkOpponentTurnWithNullEngine() {
    handler.setNetworkMode(new FakeNetworkService(), 0);
    assertFalse(handler.isNetworkOpponentTurn(null));
  }

  @Test
  void testIsNetworkOpponentTurnMyTurn() throws Exception {
    GameConfig config = new GameConfig.Builder().seed(42).shuffleAlgorithm("fisher-yates").build();
    IGameEngine engine = createEngine(config);
    handler.setNetworkMode(new FakeNetworkService(), 0);
    // Player 0's turn, my index is 0 => not opponent turn
    assertFalse(handler.isNetworkOpponentTurn(engine));
  }

  @Test
  void testIsNetworkOpponentTurnOpponentsTurn() throws Exception {
    GameConfig config = new GameConfig.Builder().seed(42).shuffleAlgorithm("fisher-yates").build();
    IGameEngine engine = createEngine(config);
    handler.setNetworkMode(new FakeNetworkService(), 1);
    // Player 0's turn, my index is 1 => opponent turn
    assertTrue(handler.isNetworkOpponentTurn(engine));
  }

  // ── sendMoveToServer ──────────────────────────────────────

  @Test
  void testSendMoveToServerWithNullService() {
    handler.sendMoveToServer("draw"); // should not throw
  }

  @Test
  void testSendMoveToServer() throws InterruptedException {
    FakeNetworkService service = new FakeNetworkService();
    handler.setNetworkMode(service, 0);
    handler.sendMoveToServer("draw");
    Thread.sleep(200);
    assertEquals("draw", service.lastSentMove);
  }

  @Test
  void testSendMoveToServerIOException() throws InterruptedException {
    FakeNetworkService service = new FakeNetworkService();
    service.sendMoveException = new IOException("Connection lost");
    handler.setNetworkMode(service, 0);
    handler.sendMoveToServer("draw");
    Thread.sleep(200);
    assertNotNull(view.lastStatus);
  }

  // ── applyOpponentMove: draw ───────────────────────────────

  @Test
  void testApplyOpponentDrawMove() throws Exception {
    GameConfig config = new GameConfig.Builder().seed(42).shuffleAlgorithm("fisher-yates").build();
    IGameEngine engine = createEngine(config);

    AtomicReference<ITile> tileRef = new AtomicReference<>();
    AtomicReference<TurnPhase> phaseRef = new AtomicReference<>();

    NetworkTurnHandler.TurnCallback callback = createCallback(engine, tileRef, phaseRef);

    handler.applyOpponentMove("draw", callback);
    assertNotNull(tileRef.get());
    assertEquals(TurnPhase.AWAIT_PLACE, phaseRef.get());
  }

  // ── applyOpponentMove: place ──────────────────────────────

  @Test
  void testApplyOpponentPlaceMove() throws Exception {
    GameConfig config = new GameConfig.Builder().seed(42).shuffleAlgorithm("fisher-yates").build();
    IGameEngine engine = createEngine(config);

    // Draw a tile first
    engine.drawTile();
    ITile tile = engine.getCurrentTile();
    AtomicReference<ITile> tileRef = new AtomicReference<>(tile);
    AtomicReference<TurnPhase> phaseRef = new AtomicReference<>();

    NetworkTurnHandler.TurnCallback callback = createCallback(engine, tileRef, phaseRef);

    // Find a valid move to use
    List<Move> moves = engine.getBoard().getPossibleMoves(tile);
    if (!moves.isEmpty()) {
      Move move = moves.get(0);
      String cmd = "place " + move.idTile() + " " + move.side() + " " + move.rotation();
      handler.applyOpponentMove(cmd, callback);
      assertEquals(TurnPhase.AWAIT_MEEPLE, phaseRef.get());
    }
  }

  // ── applyOpponentMove: meeple skip ───────────────────────

  @Test
  void testApplyOpponentMeepleSkip() throws Exception {
    GameConfig config = new GameConfig.Builder().seed(42).shuffleAlgorithm("fisher-yates").build();
    IGameEngine engine = createEngine(config);

    engine.drawTile();
    ITile tile = engine.getCurrentTile();
    List<Move> moves = engine.getBoard().getPossibleMoves(tile);
    if (!moves.isEmpty()) {
      Move move = moves.get(0);
      tile.setRotation(move.rotation());
      engine.placeTile(move, tile);

      AtomicReference<ITile> tileRef = new AtomicReference<>(tile);
      AtomicReference<TurnPhase> phaseRef = new AtomicReference<>();
      AtomicBoolean advanceCalled = new AtomicBoolean(false);
      NetworkTurnHandler.TurnCallback callback = new NetworkTurnHandler.TurnCallback() {
        @Override
        public IGameEngine getEngine() {
          return engine;
        }

        @Override
        public ITile getCurrentTile() {
          return tileRef.get();
        }

        @Override
        public void setCurrentTile(ITile t) {
          tileRef.set(t);
        }

        @Override
        public void setLastPlacedPos(Position pos) {
        }

        @Override
        public void setTurnPhase(TurnPhase p) {
          phaseRef.set(p);
        }

        @Override
        public void advanceTurn() {
          advanceCalled.set(true);
        }

        @Override
        public void endGame() {
        }

        @Override
        public boolean isInGame() {
          return true;
        }
      };

      handler.applyOpponentMove("meeple skip", callback);
      assertTrue(advanceCalled.get());
      assertNull(tileRef.get());
    }
  }

  // ── applyOpponentMove: not in game ────────────────────────

  @Test
  void testApplyOpponentMoveWhenNotInGame() throws Exception {
    GameConfig config = new GameConfig.Builder().seed(42).shuffleAlgorithm("fisher-yates").build();
    IGameEngine engine = createEngine(config);

    AtomicReference<ITile> tileRef = new AtomicReference<>();
    AtomicReference<TurnPhase> phaseRef = new AtomicReference<>();

    NetworkTurnHandler.TurnCallback callback = new NetworkTurnHandler.TurnCallback() {
      @Override
      public IGameEngine getEngine() {
        return engine;
      }

      @Override
      public ITile getCurrentTile() {
        return tileRef.get();
      }

      @Override
      public void setCurrentTile(ITile t) {
        tileRef.set(t);
      }

      @Override
      public void setLastPlacedPos(Position pos) {
      }

      @Override
      public void setTurnPhase(TurnPhase p) {
        phaseRef.set(p);
      }

      @Override
      public void advanceTurn() {
      }

      @Override
      public void endGame() {
      }

      @Override
      public boolean isInGame() {
        return false;
      }
    };

    handler.applyOpponentMove("draw", callback);
    assertNull(tileRef.get()); // Should have been ignored
  }

  // ── applyOpponentMove: place with null tile ───────────────

  @Test
  void testApplyOpponentPlaceWithNoTile() throws Exception {
    GameConfig config = new GameConfig.Builder().seed(42).shuffleAlgorithm("fisher-yates").build();
    IGameEngine engine = createEngine(config);

    AtomicReference<ITile> tileRef = new AtomicReference<>(null);
    AtomicReference<TurnPhase> phaseRef = new AtomicReference<>();

    NetworkTurnHandler.TurnCallback callback = createCallback(engine, tileRef, phaseRef);
    handler.applyOpponentMove("place 0 0 0", callback); // no tile => ignored
    assertNull(phaseRef.get());
  }

  // ── triggerPing ───────────────────────────────────────────

  @Test
  void testTriggerPingWithNullService() {
    handler.triggerPing(); // should not throw
  }

  @Test
  void testTriggerPingSuccess() throws InterruptedException {
    FakeNetworkService service = new FakeNetworkService();
    service.pingResponse = "PONG TIME=42";
    handler.setNetworkMode(service, 0);
    handler.triggerPing();
    Thread.sleep(200);
    assertEquals("42", handler.getLastPingResult());
  }

  @Test
  void testTriggerPingTimeout() throws InterruptedException {
    FakeNetworkService service = new FakeNetworkService();
    service.pingException = new IOException("timeout");
    handler.setNetworkMode(service, 0);
    handler.triggerPing();
    Thread.sleep(200);
    assertEquals("timeout", handler.getLastPingResult());
  }

  @Test
  void testTriggerPingNoTimePrefix() throws InterruptedException {
    FakeNetworkService service = new FakeNetworkService();
    service.pingResponse = "PONG 42ms";
    handler.setNetworkMode(service, 0);
    handler.triggerPing();
    Thread.sleep(200);
    assertEquals("PONG 42ms", handler.getLastPingResult());
  }

  // ── Helper: create simple TurnCallback ────────────────────

  private NetworkTurnHandler.TurnCallback createCallback(
      IGameEngine engine, AtomicReference<ITile> tileRef, AtomicReference<TurnPhase> phaseRef) {
    return new NetworkTurnHandler.TurnCallback() {
      @Override
      public IGameEngine getEngine() {
        return engine;
      }

      @Override
      public ITile getCurrentTile() {
        return tileRef.get();
      }

      @Override
      public void setCurrentTile(ITile t) {
        tileRef.set(t);
      }

      @Override
      public void setLastPlacedPos(Position pos) {
      }

      @Override
      public void setTurnPhase(TurnPhase p) {
        phaseRef.set(p);
      }

      @Override
      public void advanceTurn() {
      }

      @Override
      public void endGame() {
      }

      @Override
      public boolean isInGame() {
        return true;
      }
    };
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
    }

    @Override
    public void setBoardPhase(TurnPhase phase, ITile tile, Position pos) {
    }

    @Override
    public void setEngineOnBoard(IGameEngine engine) {
    }

    @Override
    public void renderBoard() {
    }

    @Override
    public void scrollToCenter() {
    }

    @Override
    public void setHintPosition(Position pos) {
    }

    @Override
    public void updateTilePreview(ITile tile) {
    }

    @Override
    public void refreshAll() {
    }

    @Override
    public void showGameOverDialog(String scores, String status) {
    }

    @Override
    public void showTimeoutAlert(IPlayer player) {
    }

    @Override
    public void runOnUiThread(Runnable action) {
      action.run();
    }

    @Override
    public void startBlitzRefresh() {
    }

    @Override
    public void stopBlitzRefresh() {
    }

    @Override
    public void setupPingAction(Runnable action) {
    }

    @Override
    public void startPingTimer() {
    }

    @Override
    public void stopPingTimer() {
    }

    @Override
    public void fireGameOverCallback() {
    }
  }

  // ── Fake NetworkService ───────────────────────────────────

  private static class FakeNetworkService extends NetworkService {
    String lastSentMove;
    IOException sendMoveException;
    String pingResponse = "PONG TIME=10";
    IOException pingException;

    FakeNetworkService() {
      super();
    }

    @Override
    public boolean isConnected() {
      return true;
    }

    @Override
    public synchronized String sendMove(String move) throws IOException {
      if (sendMoveException != null) {
        throw sendMoveException;
      }
      lastSentMove = move;
      return "OK";
    }

    @Override
    public synchronized String ping() throws IOException {
      if (pingException != null) {
        throw pingException;
      }
      return pingResponse;
    }
  }
}
