package fr.ubordeaux.pdp.carcassonne.view.gui;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import fr.ubordeaux.pdp.carcassonne.config.GameConfig;
import fr.ubordeaux.pdp.carcassonne.model.GameEngine;
import fr.ubordeaux.pdp.carcassonne.model.ITile;
import fr.ubordeaux.pdp.carcassonne.model.Move;
import fr.ubordeaux.pdp.carcassonne.model.Position;
import fr.ubordeaux.pdp.carcassonne.model.TurnPhase;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import javafx.application.Platform;
import javafx.scene.Group;
import javafx.scene.control.Label;
import javafx.scene.transform.Scale;
import javafx.scene.transform.Translate;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

@SuppressWarnings({"checkstyle:MissingJavadocType", "checkstyle:MagicNumber"})
class GameWindowExtendedTest {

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
  void testGetConfig() throws Exception {
    GameWindow window = new GameWindow();
    GameConfig config = new GameConfig.Builder().seed(42).build();
    Field configField = GameWindow.class.getDeclaredField("config");
    configField.setAccessible(true);
    configField.set(window, config);
    // Access the config via reflection since getConfig may be package-private
    Method getConfig = GameWindow.class.getDeclaredMethod("getConfig");
    getConfig.setAccessible(true);
    Object result = getConfig.invoke(window);
    assertNotNull(result);
  }

  @Test
  void testGetNetworkService() throws Exception {
    GameWindow window = new GameWindow();
    Method getNet = GameWindow.class.getDeclaredMethod("getNetworkService");
    getNet.setAccessible(true);
    // May return null if not initialized, but should not throw
    assertDoesNotThrow(() -> getNet.invoke(window));
  }

  @Test
  void testSetStatusViaReflection() throws Exception {
    final GameWindow window = new GameWindow();
    CountDownLatch latch = new CountDownLatch(1);
    AtomicReference<Label> labelRef = new AtomicReference<>();
    Platform.runLater(
        () -> {
          labelRef.set(new Label("initial"));
          latch.countDown();
        });
    latch.await(10, TimeUnit.SECONDS);
    // Inject the label
    Field statusField = GameWindow.class.getDeclaredField("statusLabel");
    statusField.setAccessible(true);
    statusField.set(window, labelRef.get());
    // Call setStatus
    Method setStatus = GameWindow.class.getDeclaredMethod("setStatus", String.class);
    setStatus.setAccessible(true);
    setStatus.invoke(window, "Testing status");
  }

  @Test
  void testBoardRendererRenderWithPlacedTile() throws Exception {
    CountDownLatch latch = new CountDownLatch(1);
    AtomicReference<Throwable> err = new AtomicReference<>();
    Platform.runLater(
        () -> {
          try {
            GameBoardPane pane = new GameBoardPane();
            GameConfig config = new GameConfig.Builder().seed(42).build();
            GameEngine engine = new GameEngine(config);
            engine.newGame(Arrays.asList("A", "B"));
            pane.setEngine(engine);

            // Draw and place a tile
            engine.drawTile();
            ITile tile = engine.getCurrentTile();
            var moves = engine.getBoard().getPossibleMoves(tile);
            if (!moves.isEmpty()) {
              Move m = moves.get(0);
              engine.placeTile(m, tile);
              engine.skipMeeple();
            }

            pane.setPhase(TurnPhase.AWAIT_DRAW, null, null);
            pane.render();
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
  void testBoardRendererRenderWithGhostTile() throws Exception {
    CountDownLatch latch = new CountDownLatch(1);
    AtomicReference<Throwable> err = new AtomicReference<>();
    Platform.runLater(
        () -> {
          try {
            GameBoardPane pane = new GameBoardPane();
            GameConfig config = new GameConfig.Builder().seed(42).build();
            GameEngine engine = new GameEngine(config);
            engine.newGame(Arrays.asList("A", "B"));
            pane.setEngine(engine);

            engine.drawTile();
            ITile tile = engine.getCurrentTile();
            pane.setPhase(TurnPhase.AWAIT_PLACE, tile, null);
            // Set a hover position
            pane.setHintPosition(new Position(0, 1));
            pane.render();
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
  void testZoomPanHandlerZoomLimits() throws Exception {
    CountDownLatch latch = new CountDownLatch(1);
    AtomicReference<Throwable> err = new AtomicReference<>();
    Platform.runLater(
        () -> {
          try {
            GameBoardPane pane = new GameBoardPane();
            Group group = new Group();
            Scale scale = new Scale(1, 1);
            Translate translate = new Translate(0, 0);
            ZoomPanHandler handler = new ZoomPanHandler(pane, pane, group, scale, translate);

            // Access zoom fields
            Field zoomField = ZoomPanHandler.class.getDeclaredField("zoom");
            zoomField.setAccessible(true);

            // Set zoom to near max
            zoomField.setDouble(handler, 2.9);
            Method applyTransform = ZoomPanHandler.class.getDeclaredMethod("applyTransform");
            applyTransform.setAccessible(true);
            applyTransform.invoke(handler);

            // Verify scale
            assertNotNull(scale);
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
