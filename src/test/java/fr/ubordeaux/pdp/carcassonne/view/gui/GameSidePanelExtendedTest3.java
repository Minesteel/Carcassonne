package fr.ubordeaux.pdp.carcassonne.view.gui;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import fr.ubordeaux.pdp.carcassonne.config.GameConfig;
import fr.ubordeaux.pdp.carcassonne.model.GameEngine;
import fr.ubordeaux.pdp.carcassonne.model.GameState;
import fr.ubordeaux.pdp.carcassonne.model.ITile;
import fr.ubordeaux.pdp.carcassonne.model.TurnPhase;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import javafx.application.Platform;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

@SuppressWarnings({"checkstyle:MissingJavadocType", "checkstyle:MagicNumber"})
class GameSidePanelExtendedTest3 {

  @BeforeAll
  @SuppressWarnings("unused")
  static void initToolkit() throws InterruptedException {
    CountDownLatch latch = new CountDownLatch(1);
    try {
      Platform.startup(latch::countDown);
      latch.await(10, TimeUnit.SECONDS);
    } catch (IllegalStateException e) {
      // Already initialized
    }
  }

  private GameEngine buildEngine() throws Exception {
    GameConfig config = new GameConfig.Builder().seed(42).build();
    GameEngine engine = new GameEngine(config);
    engine.newGame(Arrays.asList("P1", "P2"));
    return engine;
  }

  @Test
  void testUpdatePlayerInfoNullEngine() throws Exception {
    CountDownLatch latch = new CountDownLatch(1);
    AtomicReference<Throwable> err = new AtomicReference<>();
    Platform.runLater(
        () -> {
          try {
            GameConfig config = new GameConfig.Builder().seed(42).build();
            GameWindow window = new GameWindow();
            TurnController tc = new TurnController(config, window);
            GameSidePanel sp = new GameSidePanel(tc);
            sp.updatePlayerInfo(null, GameState.INIT, TurnPhase.AWAIT_DRAW, null);
            // Should not throw; playerInfoLabel should show "No game in progress"
          } catch (Throwable t) {
            err.set(t);
          } finally {
            latch.countDown();
          }
        });
    latch.await(10, TimeUnit.SECONDS);
    if (err.get() != null) {
      throw new RuntimeException(err.get());
    }
  }

  @Test
  void testUpdatePlayerInfoWithEngine() throws Exception {
    CountDownLatch latch = new CountDownLatch(1);
    AtomicReference<Throwable> err = new AtomicReference<>();
    Platform.runLater(
        () -> {
          try {
            GameEngine engine = buildEngine();
            GameConfig config = new GameConfig.Builder().seed(42).build();
            GameWindow window = new GameWindow();
            TurnController tc = new TurnController(config, window);
            GameSidePanel sp = new GameSidePanel(tc);
            sp.updatePlayerInfo(engine, GameState.IN_GAME, TurnPhase.AWAIT_DRAW, null);
          } catch (Throwable t) {
            err.set(t);
          } finally {
            latch.countDown();
          }
        });
    latch.await(10, TimeUnit.SECONDS);
    if (err.get() != null) {
      throw new RuntimeException(err.get());
    }
  }

  @Test
  void testUpdateButtonsInit() throws Exception {
    CountDownLatch latch = new CountDownLatch(1);
    AtomicReference<Throwable> err = new AtomicReference<>();
    Platform.runLater(
        () -> {
          try {
            GameConfig config = new GameConfig.Builder().seed(42).build();
            GameWindow window = new GameWindow();
            TurnController tc = new TurnController(config, window);
            GameSidePanel sp = new GameSidePanel(tc);
            sp.updateButtons(GameState.INIT, TurnPhase.AWAIT_DRAW);
            // All buttons should be disabled for INIT state
          } catch (Throwable t) {
            err.set(t);
          } finally {
            latch.countDown();
          }
        });
    latch.await(10, TimeUnit.SECONDS);
    if (err.get() != null) {
      throw new RuntimeException(err.get());
    }
  }

  @Test
  void testUpdateButtonsInGameAwaitDraw() throws Exception {
    CountDownLatch latch = new CountDownLatch(1);
    AtomicReference<Throwable> err = new AtomicReference<>();
    Platform.runLater(
        () -> {
          try {
            GameConfig config = new GameConfig.Builder().seed(42).build();
            GameWindow window = new GameWindow();
            TurnController tc = new TurnController(config, window);
            GameSidePanel sp = new GameSidePanel(tc);
            sp.updateButtons(GameState.IN_GAME, TurnPhase.AWAIT_DRAW);
          } catch (Throwable t) {
            err.set(t);
          } finally {
            latch.countDown();
          }
        });
    latch.await(10, TimeUnit.SECONDS);
    if (err.get() != null) {
      throw new RuntimeException(err.get());
    }
  }

  @Test
  void testUpdateButtonsInGameAwaitPlace() throws Exception {
    CountDownLatch latch = new CountDownLatch(1);
    AtomicReference<Throwable> err = new AtomicReference<>();
    Platform.runLater(
        () -> {
          try {
            GameConfig config = new GameConfig.Builder().seed(42).build();
            GameWindow window = new GameWindow();
            TurnController tc = new TurnController(config, window);
            GameSidePanel sp = new GameSidePanel(tc);
            sp.updateButtons(GameState.IN_GAME, TurnPhase.AWAIT_PLACE);
          } catch (Throwable t) {
            err.set(t);
          } finally {
            latch.countDown();
          }
        });
    latch.await(10, TimeUnit.SECONDS);
    if (err.get() != null) {
      throw new RuntimeException(err.get());
    }
  }

  @Test
  void testUpdateButtonsInGameAwaitMeeple() throws Exception {
    CountDownLatch latch = new CountDownLatch(1);
    AtomicReference<Throwable> err = new AtomicReference<>();
    Platform.runLater(
        () -> {
          try {
            GameConfig config = new GameConfig.Builder().seed(42).build();
            GameWindow window = new GameWindow();
            TurnController tc = new TurnController(config, window);
            GameSidePanel sp = new GameSidePanel(tc);
            sp.updateButtons(GameState.IN_GAME, TurnPhase.AWAIT_MEEPLE);
          } catch (Throwable t) {
            err.set(t);
          } finally {
            latch.countDown();
          }
        });
    latch.await(10, TimeUnit.SECONDS);
    if (err.get() != null) {
      throw new RuntimeException(err.get());
    }
  }

  @Test
  void testUpdateButtonsGameOver() throws Exception {
    CountDownLatch latch = new CountDownLatch(1);
    AtomicReference<Throwable> err = new AtomicReference<>();
    Platform.runLater(
        () -> {
          try {
            GameConfig config = new GameConfig.Builder().seed(42).build();
            GameWindow window = new GameWindow();
            TurnController tc = new TurnController(config, window);
            GameSidePanel sp = new GameSidePanel(tc);
            sp.updateButtons(GameState.GAME_OVER, TurnPhase.AWAIT_DRAW);
          } catch (Throwable t) {
            err.set(t);
          } finally {
            latch.countDown();
          }
        });
    latch.await(10, TimeUnit.SECONDS);
    if (err.get() != null) {
      throw new RuntimeException(err.get());
    }
  }

  @Test
  void testUpdateTilePreviewNull() throws Exception {
    CountDownLatch latch = new CountDownLatch(1);
    AtomicReference<Throwable> err = new AtomicReference<>();
    Platform.runLater(
        () -> {
          try {
            GameConfig config = new GameConfig.Builder().seed(42).build();
            GameWindow window = new GameWindow();
            TurnController tc = new TurnController(config, window);
            GameSidePanel sp = new GameSidePanel(tc);
            sp.updateTilePreview(null);
          } catch (Throwable t) {
            err.set(t);
          } finally {
            latch.countDown();
          }
        });
    latch.await(10, TimeUnit.SECONDS);
    if (err.get() != null) {
      throw new RuntimeException(err.get());
    }
  }

  @Test
  void testUpdateTilePreviewWithTile() throws Exception {
    CountDownLatch latch = new CountDownLatch(1);
    AtomicReference<Throwable> err = new AtomicReference<>();
    Platform.runLater(
        () -> {
          try {
            GameEngine engine = buildEngine();
            engine.drawTile();
            ITile tile = engine.getCurrentTile();
            GameConfig config = new GameConfig.Builder().seed(42).build();
            GameWindow window = new GameWindow();
            TurnController tc = new TurnController(config, window);
            GameSidePanel sp = new GameSidePanel(tc);
            sp.updateTilePreview(tile);
          } catch (Throwable t) {
            err.set(t);
          } finally {
            latch.countDown();
          }
        });
    latch.await(10, TimeUnit.SECONDS);
    if (err.get() != null) {
      throw new RuntimeException(err.get());
    }
  }

  @Test
  void testClearTilePreview() throws Exception {
    CountDownLatch latch = new CountDownLatch(1);
    AtomicReference<Throwable> err = new AtomicReference<>();
    Platform.runLater(
        () -> {
          try {
            GameConfig config = new GameConfig.Builder().seed(42).build();
            GameWindow window = new GameWindow();
            TurnController tc = new TurnController(config, window);
            GameSidePanel sp = new GameSidePanel(tc);
            sp.clearTilePreview();
          } catch (Throwable t) {
            err.set(t);
          } finally {
            latch.countDown();
          }
        });
    latch.await(10, TimeUnit.SECONDS);
    if (err.get() != null) {
      throw new RuntimeException(err.get());
    }
  }

  @Test
  void testUpdateNetworkStatusOffline() throws Exception {
    CountDownLatch latch = new CountDownLatch(1);
    AtomicReference<Throwable> err = new AtomicReference<>();
    Platform.runLater(
        () -> {
          try {
            GameConfig config = new GameConfig.Builder().seed(42).build();
            GameWindow window = new GameWindow();
            TurnController tc = new TurnController(config, window);
            GameSidePanel sp = new GameSidePanel(tc);
            sp.updateNetworkStatus(false, false);
          } catch (Throwable t) {
            err.set(t);
          } finally {
            latch.countDown();
          }
        });
    latch.await(10, TimeUnit.SECONDS);
    if (err.get() != null) {
      throw new RuntimeException(err.get());
    }
  }

  @Test
  void testUpdateNetworkStatusServerOn() throws Exception {
    CountDownLatch latch = new CountDownLatch(1);
    AtomicReference<Throwable> err = new AtomicReference<>();
    Platform.runLater(
        () -> {
          try {
            GameConfig config = new GameConfig.Builder().seed(42).build();
            GameWindow window = new GameWindow();
            TurnController tc = new TurnController(config, window);
            GameSidePanel sp = new GameSidePanel(tc);
            sp.updateNetworkStatus(true, false);
          } catch (Throwable t) {
            err.set(t);
          } finally {
            latch.countDown();
          }
        });
    latch.await(10, TimeUnit.SECONDS);
    if (err.get() != null) {
      throw new RuntimeException(err.get());
    }
  }

  @Test
  void testUpdateNetworkStatusClientConnected() throws Exception {
    CountDownLatch latch = new CountDownLatch(1);
    AtomicReference<Throwable> err = new AtomicReference<>();
    Platform.runLater(
        () -> {
          try {
            GameConfig config = new GameConfig.Builder().seed(42).build();
            GameWindow window = new GameWindow();
            TurnController tc = new TurnController(config, window);
            GameSidePanel sp = new GameSidePanel(tc);
            sp.updateNetworkStatus(false, true);
          } catch (Throwable t) {
            err.set(t);
          } finally {
            latch.countDown();
          }
        });
    latch.await(10, TimeUnit.SECONDS);
    if (err.get() != null) {
      throw new RuntimeException(err.get());
    }
  }

  @Test
  void testUpdateNetworkStatusBoth() throws Exception {
    CountDownLatch latch = new CountDownLatch(1);
    AtomicReference<Throwable> err = new AtomicReference<>();
    Platform.runLater(
        () -> {
          try {
            GameConfig config = new GameConfig.Builder().seed(42).build();
            GameWindow window = new GameWindow();
            TurnController tc = new TurnController(config, window);
            GameSidePanel sp = new GameSidePanel(tc);
            sp.updateNetworkStatus(true, true);
          } catch (Throwable t) {
            err.set(t);
          } finally {
            latch.countDown();
          }
        });
    latch.await(10, TimeUnit.SECONDS);
    if (err.get() != null) {
      throw new RuntimeException(err.get());
    }
  }

  @Test
  void testGetPanel() throws Exception {
    CountDownLatch latch = new CountDownLatch(1);
    AtomicReference<Throwable> err = new AtomicReference<>();
    Platform.runLater(
        () -> {
          try {
            GameConfig config = new GameConfig.Builder().seed(42).build();
            GameWindow window = new GameWindow();
            TurnController tc = new TurnController(config, window);
            GameSidePanel sp = new GameSidePanel(tc);
            assertNotNull(sp.getPanel());
            assertTrue(sp.getPanel().getChildren().size() > 0);
          } catch (Throwable t) {
            err.set(t);
          } finally {
            latch.countDown();
          }
        });
    latch.await(10, TimeUnit.SECONDS);
    if (err.get() != null) {
      throw new RuntimeException(err.get());
    }
  }

  @Test
  void testPhaseLabelViaReflection() throws Exception {
    CountDownLatch latch = new CountDownLatch(1);
    AtomicReference<Throwable> err = new AtomicReference<>();
    Platform.runLater(
        () -> {
          try {
            GameConfig config = new GameConfig.Builder().seed(42).build();
            GameWindow window = new GameWindow();
            TurnController tc = new TurnController(config, window);
            GameSidePanel sp = new GameSidePanel(tc);

            Method phaseLabel =
                GameSidePanel.class.getDeclaredMethod(
                    "phaseLabel", GameState.class, TurnPhase.class);
            phaseLabel.setAccessible(true);

            String init = (String) phaseLabel.invoke(sp, GameState.INIT, TurnPhase.AWAIT_DRAW);
            assertTrue(init.contains("new game"));

            String over = (String) phaseLabel.invoke(sp, GameState.GAME_OVER, TurnPhase.AWAIT_DRAW);
            assertTrue(over.contains("Game Over"));

            String draw = (String) phaseLabel.invoke(sp, GameState.IN_GAME, TurnPhase.AWAIT_DRAW);
            assertTrue(draw.contains("Draw"));

            String place = (String) phaseLabel.invoke(sp, GameState.IN_GAME, TurnPhase.AWAIT_PLACE);
            assertTrue(place.contains("Place"));

            String meeple =
                (String) phaseLabel.invoke(sp, GameState.IN_GAME, TurnPhase.AWAIT_MEEPLE);
            assertTrue(meeple.contains("meeple") || meeple.contains("Meeple"));
          } catch (Throwable t) {
            err.set(t);
          } finally {
            latch.countDown();
          }
        });
    latch.await(10, TimeUnit.SECONDS);
    if (err.get() != null) {
      throw new RuntimeException(err.get());
    }
  }
}
