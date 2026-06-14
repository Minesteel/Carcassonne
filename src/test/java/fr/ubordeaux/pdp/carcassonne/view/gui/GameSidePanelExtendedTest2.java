package fr.ubordeaux.pdp.carcassonne.view.gui;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import fr.ubordeaux.pdp.carcassonne.config.GameConfig;
import fr.ubordeaux.pdp.carcassonne.model.GameEngine;
import fr.ubordeaux.pdp.carcassonne.model.GameState;
import fr.ubordeaux.pdp.carcassonne.model.ITile;
import fr.ubordeaux.pdp.carcassonne.model.TurnPhase;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import javafx.application.Platform;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

@SuppressWarnings({"checkstyle:MissingJavadocType", "checkstyle:MagicNumber"})
class GameSidePanelExtendedTest2 {

  @BeforeAll
  @SuppressWarnings("unused")
  static void initToolkit() throws InterruptedException {
    CountDownLatch latch = new CountDownLatch(1);
    try {
      Platform.startup(latch::countDown);
      latch.await(10, TimeUnit.SECONDS);
    } catch (IllegalStateException e) {
      // Toolkit already initialized
    }
  }

  @Test
  void testUpdatePlayerInfoWithEngine() throws Exception {
    CountDownLatch latch = new CountDownLatch(1);
    AtomicReference<Throwable> err = new AtomicReference<>();
    Platform.runLater(
        () -> {
          try {
            GameConfig config = new GameConfig.Builder().seed(42).build();
            TurnController tc = new TurnController(config, new GameWindow());
            GameSidePanel panel = new GameSidePanel(tc);

            GameEngine engine = new GameEngine(config);
            engine.newGame(Arrays.asList("Alice", "Bob"));

            panel.updatePlayerInfo(engine, GameState.IN_GAME, TurnPhase.AWAIT_DRAW, null);
            // Check label text via reflection
            Field labelField = GameSidePanel.class.getDeclaredField("playerInfoLabel");
            labelField.setAccessible(true);
            var label = (javafx.scene.control.Label) labelField.get(panel);
            String text = label.getText();
            assertTrue(text.contains("Alice"));
            assertTrue(text.contains("Bob"));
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
  void testUpdateButtonsAllStates() throws Exception {
    CountDownLatch latch = new CountDownLatch(1);
    AtomicReference<Throwable> err = new AtomicReference<>();
    Platform.runLater(
        () -> {
          try {
            GameConfig config = new GameConfig.Builder().seed(42).build();
            TurnController tc = new TurnController(config, new GameWindow());
            GameSidePanel panel = new GameSidePanel(tc);

            panel.updateButtons(GameState.IN_GAME, TurnPhase.AWAIT_DRAW);
            panel.updateButtons(GameState.IN_GAME, TurnPhase.AWAIT_PLACE);
            panel.updateButtons(GameState.IN_GAME, TurnPhase.AWAIT_MEEPLE);
            panel.updateButtons(GameState.GAME_OVER, TurnPhase.AWAIT_DRAW);
            panel.updateButtons(GameState.INIT, null);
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
  void testUpdateNetworkStatusAllBranches() throws Exception {
    CountDownLatch latch = new CountDownLatch(1);
    AtomicReference<Throwable> err = new AtomicReference<>();
    Platform.runLater(
        () -> {
          try {
            GameConfig config = new GameConfig.Builder().seed(42).build();
            TurnController tc = new TurnController(config, new GameWindow());
            GameSidePanel panel = new GameSidePanel(tc);

            // all 4 branches
            panel.updateNetworkStatus(true, true); // Connected + Server
            panel.updateNetworkStatus(true, false); // Connected
            panel.updateNetworkStatus(false, true); // Server only
            panel.updateNetworkStatus(false, false); // Local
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
            GameConfig config = new GameConfig.Builder().seed(42).build();
            TurnController tc = new TurnController(config, new GameWindow());
            GameSidePanel panel = new GameSidePanel(tc);

            GameEngine engine = new GameEngine(config);
            engine.newGame(Arrays.asList("A", "B"));
            engine.drawTile();
            ITile tile = engine.getCurrentTile();

            panel.updateTilePreview(tile);
            assertNotNull(panel);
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
            TurnController tc = new TurnController(config, new GameWindow());
            GameSidePanel panel = new GameSidePanel(tc);
            panel.clearTilePreview();
            assertNotNull(panel);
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
  void testStyledBtnViaReflection() throws Exception {
    CountDownLatch latch = new CountDownLatch(1);
    AtomicReference<Throwable> err = new AtomicReference<>();
    Platform.runLater(
        () -> {
          try {
            GameConfig config = new GameConfig.Builder().seed(42).build();
            TurnController tc = new TurnController(config, new GameWindow());
            GameSidePanel panel = new GameSidePanel(tc);
            Method styledBtn =
                GameSidePanel.class.getDeclaredMethod("styledBtn", String.class, String.class);
            styledBtn.setAccessible(true);
            Object btn = styledBtn.invoke(panel, "Test", "#336699");
            assertNotNull(btn);
            assertTrue(btn instanceof javafx.scene.control.Button);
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
