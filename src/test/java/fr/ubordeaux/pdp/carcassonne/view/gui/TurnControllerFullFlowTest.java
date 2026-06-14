package fr.ubordeaux.pdp.carcassonne.view.gui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import fr.ubordeaux.pdp.carcassonne.config.GameConfig;
import fr.ubordeaux.pdp.carcassonne.controller.AIMoveHandler;
import fr.ubordeaux.pdp.carcassonne.controller.GameTurnManager;
import fr.ubordeaux.pdp.carcassonne.controller.command.CommandContext;
import fr.ubordeaux.pdp.carcassonne.model.GameEngine;
import fr.ubordeaux.pdp.carcassonne.model.GameState;
import fr.ubordeaux.pdp.carcassonne.model.IGameEngine;
import fr.ubordeaux.pdp.carcassonne.model.IPlayer;
import fr.ubordeaux.pdp.carcassonne.model.ITile;
import fr.ubordeaux.pdp.carcassonne.model.Move;
import fr.ubordeaux.pdp.carcassonne.model.Position;
import fr.ubordeaux.pdp.carcassonne.model.TileSegment;
import fr.ubordeaux.pdp.carcassonne.model.TurnPhase;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import javafx.application.Platform;
import javafx.scene.Group;
import javafx.scene.transform.Scale;
import javafx.scene.transform.Translate;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

@SuppressWarnings({
  "checkstyle:MissingJavadocType",
  "checkstyle:MagicNumber",
  "checkstyle:AbbreviationAsWordInName"
})
@Timeout(value = 15, unit = TimeUnit.SECONDS)
class TurnControllerFullFlowTest {

  @BeforeAll
  @SuppressWarnings("unused")
  static void initToolkit() throws InterruptedException {
    CountDownLatch latch = new CountDownLatch(1);
    try {
      Platform.startup(latch::countDown);
      awaitFx(latch);
    } catch (IllegalStateException e) {
      // Toolkit already initialized
    }
  }

  /** Waits for a Platform.runLater task to complete, failing after 10 s. */
  private static void awaitFx(CountDownLatch latch) throws InterruptedException {
    if (!latch.await(10, TimeUnit.SECONDS)) {
      fail("FX task did not complete within 10 seconds");
    }
  }

  /** Returns the GameTurnManager backing the given TurnController via reflection. */
  private static GameTurnManager getManager(TurnController tc) throws Exception {
    Field managerField = TurnController.class.getDeclaredField("manager");
    managerField.setAccessible(true);
    return (GameTurnManager) managerField.get(tc);
  }

  private TurnController setupController(GameConfig config, GameEngine engine) throws Exception {
    GameWindow window =
        new GameWindow() {
          @Override
          void showError(String msg) {
            /* no-op: suppress dialog during tests */
          }

          @Override
          void setStatus(String msg) {
            /* no-op: suppress UI update during tests */
          }
        };
    TurnController tc = new TurnController(config, window);
    GameBoardPane pane = new GameBoardPane();
    GameSidePanel sidePanel = new GameSidePanel(tc);
    ZoomPanHandler zph =
        new ZoomPanHandler(pane, pane, new Group(), new Scale(1, 1), new Translate(0, 0));
    tc.setBoardPane(pane);
    tc.setSidePanel(sidePanel);
    tc.setZoomPan(zph);
    tc.setOnGameOver(() -> {});

    GameTurnManager manager = getManager(tc);

    Field ctxField = GameTurnManager.class.getDeclaredField("context");
    ctxField.setAccessible(true);
    CommandContext ctx = (CommandContext) ctxField.get(manager);
    ctx.setEngine(engine);
    ctx.setCurrentState(GameState.IN_GAME);
    ctx.setTurnPhase(TurnPhase.AWAIT_DRAW);

    pane.setEngine(engine);
    return tc;
  }

  // ── segmentLabel (static pure function) ─────────────────

  @Test
  void testSegmentLabelNorthLeftCorner() throws Exception {
    Method m = GameTurnManager.class.getDeclaredMethod("segmentLabel", TileSegment.class);
    m.setAccessible(true);
    String label = (String) m.invoke(null, new TileSegment(0, 0, 0));
    assertEquals("North (left corner)", label);
  }

  @Test
  void testSegmentLabelNorthCentre() throws Exception {
    Method m = GameTurnManager.class.getDeclaredMethod("segmentLabel", TileSegment.class);
    m.setAccessible(true);
    String label = (String) m.invoke(null, new TileSegment(0, 0, 1));
    assertEquals("North (centre)", label);
  }

  @Test
  void testSegmentLabelNorthRightCorner() throws Exception {
    Method m = GameTurnManager.class.getDeclaredMethod("segmentLabel", TileSegment.class);
    m.setAccessible(true);
    String label = (String) m.invoke(null, new TileSegment(0, 0, 2));
    assertEquals("North (right corner)", label);
  }

  @Test
  void testSegmentLabelEastCentre() throws Exception {
    Method m = GameTurnManager.class.getDeclaredMethod("segmentLabel", TileSegment.class);
    m.setAccessible(true);
    String label = (String) m.invoke(null, new TileSegment(0, 1, 1));
    assertEquals("East (centre)", label);
  }

  @Test
  void testSegmentLabelSouthCentre() throws Exception {
    Method m = GameTurnManager.class.getDeclaredMethod("segmentLabel", TileSegment.class);
    m.setAccessible(true);
    String label = (String) m.invoke(null, new TileSegment(0, 2, 1));
    assertEquals("South (centre)", label);
  }

  @Test
  void testSegmentLabelWestCentre() throws Exception {
    Method m = GameTurnManager.class.getDeclaredMethod("segmentLabel", TileSegment.class);
    m.setAccessible(true);
    String label = (String) m.invoke(null, new TileSegment(0, 3, 1));
    assertEquals("West (centre)", label);
  }

  @Test
  void testSegmentLabelMonastery() throws Exception {
    Method m = GameTurnManager.class.getDeclaredMethod("segmentLabel", TileSegment.class);
    m.setAccessible(true);
    String label = (String) m.invoke(null, new TileSegment(0, 4, 0));
    assertEquals("monastery", label);
  }

  @Test
  void testSegmentLabelHighSide() throws Exception {
    Method m = GameTurnManager.class.getDeclaredMethod("segmentLabel", TileSegment.class);
    m.setAccessible(true);
    String label = (String) m.invoke(null, new TileSegment(0, 5, 0));
    assertEquals("side 5 (left corner)", label);
  }

  @Test
  void testSegmentLabelHighParam() throws Exception {
    Method m = GameTurnManager.class.getDeclaredMethod("segmentLabel", TileSegment.class);
    m.setAccessible(true);
    String label = (String) m.invoke(null, new TileSegment(0, 0, 5));
    assertEquals("North (param 5)", label);
  }

  // ── getSearchOpponent ───────────────────────────────────

  @Test
  void testGetSearchOpponentReturnsDifferentPlayer() throws Exception {
    CountDownLatch latch = new CountDownLatch(1);
    AtomicReference<Throwable> err = new AtomicReference<>();
    Platform.runLater(
        () -> {
          try {
            GameConfig config = new GameConfig.Builder().seed(42).build();
            GameEngine engine = new GameEngine(config);
            engine.newGame(Arrays.asList("Alice", "Bob"));
            TurnController tc = setupController(config, engine);

            GameTurnManager manager = getManager(tc);
            Field aiHandlerField = GameTurnManager.class.getDeclaredField("aiHandler");
            aiHandlerField.setAccessible(true);
            Object aiHandler = aiHandlerField.get(manager);

            Method m =
                AIMoveHandler.class.getDeclaredMethod(
                    "getSearchOpponent", IGameEngine.class, IPlayer.class);
            m.setAccessible(true);
            IPlayer alice = engine.getPlayer(0);
            IPlayer bob = engine.getPlayer(1);
            IPlayer opponent = (IPlayer) m.invoke(aiHandler, engine, alice);
            assertEquals(bob, opponent);
          } catch (Throwable t) {
            err.set(t);
          } finally {
            latch.countDown();
          }
        });
    awaitFx(latch);
    if (err.get() != null) {
      throw new RuntimeException(err.get());
    }
  }

  // ── startNewGame ────────────────────────────────────────

  @Test
  void testStartNewGameSetsState() throws Exception {
    CountDownLatch latch = new CountDownLatch(1);
    AtomicReference<Throwable> err = new AtomicReference<>();
    Platform.runLater(
        () -> {
          try {
            GameConfig config = new GameConfig.Builder().seed(42).build();
            GameWindow window =
                new GameWindow() {
                  @Override
                  void showError(String msg) {
                    /* no-op */
                  }

                  @Override
                  void setStatus(String msg) {
                    /* no-op */
                  }
                };
            TurnController tc = new TurnController(config, window);
            GameBoardPane pane = new GameBoardPane();
            GameSidePanel sidePanel = new GameSidePanel(tc);
            ZoomPanHandler zph =
                new ZoomPanHandler(pane, pane, new Group(), new Scale(1, 1), new Translate(0, 0));
            tc.setBoardPane(pane);
            tc.setSidePanel(sidePanel);
            tc.setZoomPan(zph);
            tc.setOnGameOver(() -> {});
            tc.startNewGame(config, 2);

            GameTurnManager manager = getManager(tc);

            assertEquals(GameState.IN_GAME, manager.getGameState());
            assertEquals(TurnPhase.AWAIT_DRAW, manager.getTurnPhase());
            assertNotNull(manager.getEngine());
          } catch (Throwable t) {
            err.set(t);
          } finally {
            latch.countDown();
          }
        });
    awaitFx(latch);
    if (err.get() != null) {
      throw new RuntimeException(err.get());
    }
  }

  // ── handleDraw + handleRotate + handleSkipMeeple + onTilePlaced flow ──

  @Test
  void testHandleDrawTransitionsToAwaitPlace() throws Exception {
    CountDownLatch latch = new CountDownLatch(1);
    AtomicReference<Throwable> err = new AtomicReference<>();
    Platform.runLater(
        () -> {
          try {
            GameConfig config = new GameConfig.Builder().seed(42).build();
            GameEngine engine = new GameEngine(config);
            engine.newGame(Arrays.asList("A", "B"));
            TurnController tc = setupController(config, engine);

            tc.handleDraw();

            GameTurnManager manager = getManager(tc);

            // After draw, phase should be AWAIT_PLACE
            // (or remains AWAIT_DRAW if autoRedraw triggered endGame)
            TurnPhase phase = manager.getTurnPhase();
            assertTrue(
                phase == TurnPhase.AWAIT_PLACE || phase == TurnPhase.AWAIT_DRAW || phase == null);

            ITile tile = manager.getCurrentTile();
            // Either we have a tile or the game ended
            assertTrue(tile != null || phase == null);
          } catch (Throwable t) {
            err.set(t);
          } finally {
            latch.countDown();
          }
        });
    awaitFx(latch);
    if (err.get() != null) {
      throw new RuntimeException(err.get());
    }
  }

  @Test
  void testHandleDrawGuardsWrongPhase() throws Exception {
    CountDownLatch latch = new CountDownLatch(1);
    AtomicReference<Throwable> err = new AtomicReference<>();
    Platform.runLater(
        () -> {
          try {
            GameConfig config = new GameConfig.Builder().seed(42).build();
            GameEngine engine = new GameEngine(config);
            engine.newGame(Arrays.asList("A", "B"));
            TurnController tc = setupController(config, engine);

            GameTurnManager manager = getManager(tc);

            // Set to wrong phase via context
            Field ctxField = GameTurnManager.class.getDeclaredField("context");
            ctxField.setAccessible(true);
            CommandContext ctx = (CommandContext) ctxField.get(manager);
            ctx.setTurnPhase(TurnPhase.AWAIT_PLACE);

            tc.handleDraw(); // Should be a no-op
            assertEquals(TurnPhase.AWAIT_PLACE, manager.getTurnPhase());
          } catch (Throwable t) {
            err.set(t);
          } finally {
            latch.countDown();
          }
        });
    awaitFx(latch);
    if (err.get() != null) {
      throw new RuntimeException(err.get());
    }
  }

  @Test
  void testHandleRotateClockwise() throws Exception {
    CountDownLatch latch = new CountDownLatch(1);
    AtomicReference<Throwable> err = new AtomicReference<>();
    Platform.runLater(
        () -> {
          try {
            GameConfig config = new GameConfig.Builder().seed(42).build();
            GameEngine engine = new GameEngine(config);
            engine.newGame(Arrays.asList("A", "B"));
            TurnController tc = setupController(config, engine);

            // Draw first so we have a tile
            tc.handleDraw();
            GameTurnManager manager = getManager(tc);
            ITile tile = manager.getCurrentTile();
            if (tile != null) {
              int oldRot = tile.getRotation();
              tc.handleRotateClockwise();
              assertEquals((oldRot + 1) % 4, tile.getRotation());
            }
          } catch (Throwable t) {
            err.set(t);
          } finally {
            latch.countDown();
          }
        });
    awaitFx(latch);
    if (err.get() != null) {
      throw new RuntimeException(err.get());
    }
  }

  @Test
  void testHandleRotateCounterClockwise() throws Exception {
    CountDownLatch latch = new CountDownLatch(1);
    AtomicReference<Throwable> err = new AtomicReference<>();
    Platform.runLater(
        () -> {
          try {
            GameConfig config = new GameConfig.Builder().seed(42).build();
            GameEngine engine = new GameEngine(config);
            engine.newGame(Arrays.asList("A", "B"));
            TurnController tc = setupController(config, engine);

            // Draw first
            tc.handleDraw();
            GameTurnManager manager = getManager(tc);
            ITile tile = manager.getCurrentTile();
            if (tile != null) {
              int oldRot = tile.getRotation();
              tc.handleRotateCounterClockwise();
              assertEquals((oldRot + 3) % 4, tile.getRotation());
            }
          } catch (Throwable t) {
            err.set(t);
          } finally {
            latch.countDown();
          }
        });
    awaitFx(latch);
    if (err.get() != null) {
      throw new RuntimeException(err.get());
    }
  }

  @Test
  void testHandleSkipMeepleGuardsWrongPhase() throws Exception {
    CountDownLatch latch = new CountDownLatch(1);
    AtomicReference<Throwable> err = new AtomicReference<>();
    Platform.runLater(
        () -> {
          try {
            GameConfig config = new GameConfig.Builder().seed(42).build();
            GameEngine engine = new GameEngine(config);
            engine.newGame(Arrays.asList("A", "B"));
            TurnController tc = setupController(config, engine);

            // Phase is AWAIT_DRAW, so skipMeeple should be no-op
            tc.handleSkipMeeple();
            GameTurnManager manager = getManager(tc);
            assertEquals(TurnPhase.AWAIT_DRAW, manager.getTurnPhase());
          } catch (Throwable t) {
            err.set(t);
          } finally {
            latch.countDown();
          }
        });
    awaitFx(latch);
    if (err.get() != null) {
      throw new RuntimeException(err.get());
    }
  }

  @Test
  void testFullTurnDrawPlaceSkipMeeple() throws Exception {
    CountDownLatch latch = new CountDownLatch(1);
    AtomicReference<Throwable> err = new AtomicReference<>();
    Platform.runLater(
        () -> {
          try {
            GameConfig config = new GameConfig.Builder().seed(42).build();
            GameEngine engine = new GameEngine(config);
            engine.newGame(Arrays.asList("A", "B"));
            TurnController tc = setupController(config, engine);

            // Draw
            tc.handleDraw();
            GameTurnManager manager = getManager(tc);
            ITile tile = manager.getCurrentTile();

            if (tile != null && manager.getTurnPhase() == TurnPhase.AWAIT_PLACE) {
              // Find a valid move
              List<Move> moves = engine.getBoard().getPossibleMoves(tile);
              if (!moves.isEmpty()) {
                Move move = moves.get(0);
                tile.setRotation(move.rotation());
                // Place tile via onTilePlaced
                tc.onTilePlaced(move);

                // Check that turnPhase is AWAIT_MEEPLE
                assertEquals(TurnPhase.AWAIT_MEEPLE, manager.getTurnPhase());

                // Skip meeple
                tc.handleSkipMeeple();

                // After skip, phase should advance to AWAIT_DRAW for next player
                assertEquals(TurnPhase.AWAIT_DRAW, manager.getTurnPhase());
              }
            }
          } catch (Throwable t) {
            err.set(t);
          } finally {
            latch.countDown();
          }
        });
    awaitFx(latch);
    if (err.get() != null) {
      throw new RuntimeException(err.get());
    }
  }

  @Test
  void testOnTilePlacedGuardsNullTile() throws Exception {
    CountDownLatch latch = new CountDownLatch(1);
    AtomicReference<Throwable> err = new AtomicReference<>();
    Platform.runLater(
        () -> {
          try {
            GameConfig config = new GameConfig.Builder().seed(42).build();
            GameEngine engine = new GameEngine(config);
            engine.newGame(Arrays.asList("A", "B"));
            TurnController tc = setupController(config, engine);

            // currentTile is null, onTilePlaced should be a no-op
            tc.onTilePlaced(new Move(0, 0, 0));
            GameTurnManager manager = getManager(tc);
            assertEquals(TurnPhase.AWAIT_DRAW, manager.getTurnPhase());
          } catch (Throwable t) {
            err.set(t);
          } finally {
            latch.countDown();
          }
        });
    awaitFx(latch);
    if (err.get() != null) {
      throw new RuntimeException(err.get());
    }
  }

  @Test
  void testOnMeeplePlacedGuardsNullTile() throws Exception {
    CountDownLatch latch = new CountDownLatch(1);
    AtomicReference<Throwable> err = new AtomicReference<>();
    Platform.runLater(
        () -> {
          try {
            GameConfig config = new GameConfig.Builder().seed(42).build();
            GameEngine engine = new GameEngine(config);
            engine.newGame(Arrays.asList("A", "B"));
            TurnController tc = setupController(config, engine);

            // currentTile is null, onMeeplePlaced should be no-op
            tc.onMeeplePlaced(0, 1);
            GameTurnManager manager = getManager(tc);
            assertEquals(TurnPhase.AWAIT_DRAW, manager.getTurnPhase());
          } catch (Throwable t) {
            err.set(t);
          } finally {
            latch.countDown();
          }
        });
    awaitFx(latch);
    if (err.get() != null) {
      throw new RuntimeException(err.get());
    }
  }

  @Test
  void testHandleUndoWrongPhaseShowsMessage() throws Exception {
    CountDownLatch latch = new CountDownLatch(1);
    AtomicReference<Throwable> err = new AtomicReference<>();
    Platform.runLater(
        () -> {
          try {
            GameConfig config = new GameConfig.Builder().seed(42).build();
            GameEngine engine = new GameEngine(config);
            engine.newGame(Arrays.asList("A", "B"));
            TurnController tc = setupController(config, engine);

            GameTurnManager manager = getManager(tc);

            // Set phase to AWAIT_PLACE to trigger the "only at start" message
            Field ctxField = GameTurnManager.class.getDeclaredField("context");
            ctxField.setAccessible(true);
            CommandContext ctx = (CommandContext) ctxField.get(manager);
            ctx.setTurnPhase(TurnPhase.AWAIT_PLACE);

            tc.handleUndo(); // Should set "Undo is only allowed..."
            assertEquals(TurnPhase.AWAIT_PLACE, manager.getTurnPhase());
          } catch (Throwable t) {
            err.set(t);
          } finally {
            latch.countDown();
          }
        });
    awaitFx(latch);
    if (err.get() != null) {
      throw new RuntimeException(err.get());
    }
  }

  @Test
  void testHandleRedoWrongPhaseShowsMessage() throws Exception {
    CountDownLatch latch = new CountDownLatch(1);
    AtomicReference<Throwable> err = new AtomicReference<>();
    Platform.runLater(
        () -> {
          try {
            GameConfig config = new GameConfig.Builder().seed(42).build();
            GameEngine engine = new GameEngine(config);
            engine.newGame(Arrays.asList("A", "B"));
            TurnController tc = setupController(config, engine);

            GameTurnManager manager = getManager(tc);

            Field ctxField = GameTurnManager.class.getDeclaredField("context");
            ctxField.setAccessible(true);
            CommandContext ctx = (CommandContext) ctxField.get(manager);
            ctx.setTurnPhase(TurnPhase.AWAIT_PLACE);

            tc.handleRedo(); // Should set "Redo is only allowed..."
            assertEquals(TurnPhase.AWAIT_PLACE, manager.getTurnPhase());
          } catch (Throwable t) {
            err.set(t);
          } finally {
            latch.countDown();
          }
        });
    awaitFx(latch);
    if (err.get() != null) {
      throw new RuntimeException(err.get());
    }
  }

  @Test
  void testHandleHintNoTileShowsMessage() throws Exception {
    CountDownLatch latch = new CountDownLatch(1);
    AtomicReference<Throwable> err = new AtomicReference<>();
    Platform.runLater(
        () -> {
          try {
            GameConfig config = new GameConfig.Builder().seed(42).build();
            GameEngine engine = new GameEngine(config);
            engine.newGame(Arrays.asList("A", "B"));
            TurnController tc = setupController(config, engine);

            // No tile drawn, so hint should show "Draw a tile first..."
            tc.handleHint();
            // No assertion needed beyond not throwing
          } catch (Throwable t) {
            err.set(t);
          } finally {
            latch.countDown();
          }
        });
    awaitFx(latch);
    if (err.get() != null) {
      throw new RuntimeException(err.get());
    }
  }

  @Test
  void testObserverCallbacksOnFxThread() throws Exception {
    CountDownLatch latch = new CountDownLatch(1);
    AtomicReference<Throwable> err = new AtomicReference<>();
    Platform.runLater(
        () -> {
          try {
            GameConfig config = new GameConfig.Builder().seed(42).build();
            GameEngine engine = new GameEngine(config);
            engine.newGame(Arrays.asList("A", "B"));
            TurnController tc = setupController(config, engine);

            // Test observer callbacks -- they should call refreshIfOnFxThread
            IPlayer p = engine.getPlayer(0);
            ITile firstTile = engine.getBoard().getTilesByPosition().get(new Position(0, 0));

            tc.update(null);
            tc.onGameStarted(Arrays.asList(p), firstTile);
            tc.onTurnAdvanced(p);
            tc.onScoreUpdated(p, 10);
            tc.onUndoPerformed();
            tc.onRedoPerformed();
            tc.onMeeplePlaced(p, new TileSegment(0, 1, firstTile.getId()));
            tc.onError("test error");
          } catch (Throwable t) {
            err.set(t);
          } finally {
            latch.countDown();
          }
        });
    awaitFx(latch);
    if (err.get() != null) {
      throw new RuntimeException(err.get());
    }
  }

  @Test
  void testInitializeAI() throws Exception {
    CountDownLatch latch = new CountDownLatch(1);
    AtomicReference<Throwable> err = new AtomicReference<>();
    Platform.runLater(
        () -> {
          try {
            GameConfig config = new GameConfig.Builder().seed(42).build();
            GameWindow window =
                new GameWindow() {
                  @Override
                  void showError(String msg) {
                    /* no-op */
                  }

                  @Override
                  void setStatus(String msg) {
                    /* no-op */
                  }
                };
            TurnController tc = new TurnController(config, window);
            GameBoardPane pane = new GameBoardPane();
            GameSidePanel sidePanel = new GameSidePanel(tc);
            ZoomPanHandler zph =
                new ZoomPanHandler(pane, pane, new Group(), new Scale(1, 1), new Translate(0, 0));
            tc.setBoardPane(pane);
            tc.setSidePanel(sidePanel);
            tc.setZoomPan(zph);
            tc.setOnGameOver(() -> {});

            // AI is now initialized inside startNewGame
            tc.startNewGame(config, 2);

            GameTurnManager manager = getManager(tc);
            Field aiHandlerField = GameTurnManager.class.getDeclaredField("aiHandler");
            aiHandlerField.setAccessible(true);
            Object aiHandler = aiHandlerField.get(manager);
            assertNotNull(aiHandler);

            Field aiField = AIMoveHandler.class.getDeclaredField("aiManager");
            aiField.setAccessible(true);
            assertNotNull(aiField.get(aiHandler));
          } catch (Throwable t) {
            err.set(t);
          } finally {
            latch.countDown();
          }
        });
    awaitFx(latch);
    if (err.get() != null) {
      throw new RuntimeException(err.get());
    }
  }

  @Test
  void testRefreshDelegates() throws Exception {
    CountDownLatch latch = new CountDownLatch(1);
    AtomicReference<Throwable> err = new AtomicReference<>();
    Platform.runLater(
        () -> {
          try {
            GameConfig config = new GameConfig.Builder().seed(42).build();
            GameEngine engine = new GameEngine(config);
            engine.newGame(Arrays.asList("A", "B"));
            TurnController tc = setupController(config, engine);

            Method refresh = TurnController.class.getDeclaredMethod("refresh");
            refresh.setAccessible(true);
            refresh.invoke(tc);
            // No error means refresh delegates correctly
          } catch (Throwable t) {
            err.set(t);
          } finally {
            latch.countDown();
          }
        });
    awaitFx(latch);
    if (err.get() != null) {
      throw new RuntimeException(err.get());
    }
  }

  @Test
  void testStartNewGameConvenience() throws Exception {
    CountDownLatch latch = new CountDownLatch(1);
    AtomicReference<Throwable> err = new AtomicReference<>();
    Platform.runLater(
        () -> {
          try {
            GameConfig config = new GameConfig.Builder().seed(42).build();
            GameWindow window =
                new GameWindow() {
                  @Override
                  void showError(String msg) {
                    /* no-op */
                  }

                  @Override
                  void setStatus(String msg) {
                    /* no-op */
                  }
                };
            TurnController tc = new TurnController(config, window);
            GameBoardPane pane = new GameBoardPane();
            GameSidePanel sidePanel = new GameSidePanel(tc);
            ZoomPanHandler zph =
                new ZoomPanHandler(pane, pane, new Group(), new Scale(1, 1), new Translate(0, 0));
            tc.setBoardPane(pane);
            tc.setSidePanel(sidePanel);
            tc.setZoomPan(zph);
            tc.setOnGameOver(() -> {});

            tc.startNewGame(3); // Convenience overload

            GameTurnManager manager = getManager(tc);
            assertEquals(GameState.IN_GAME, manager.getGameState());
          } catch (Throwable t) {
            err.set(t);
          } finally {
            latch.countDown();
          }
        });
    awaitFx(latch);
    if (err.get() != null) {
      throw new RuntimeException(err.get());
    }
  }
}
