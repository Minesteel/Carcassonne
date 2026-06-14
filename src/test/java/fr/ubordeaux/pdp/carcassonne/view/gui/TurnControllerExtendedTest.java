package fr.ubordeaux.pdp.carcassonne.view.gui;

import static org.junit.jupiter.api.Assertions.assertNotNull;

import fr.ubordeaux.pdp.carcassonne.config.GameConfig;
import fr.ubordeaux.pdp.carcassonne.controller.AIMoveHandler;
import fr.ubordeaux.pdp.carcassonne.model.IGameEngine;
import fr.ubordeaux.pdp.carcassonne.model.IPlayer;
import java.lang.reflect.Method;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import javafx.application.Platform;
import javafx.scene.Group;
import javafx.scene.transform.Scale;
import javafx.scene.transform.Translate;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

@SuppressWarnings({"checkstyle:MissingJavadocType", "checkstyle:MagicNumber"})
class TurnControllerExtendedTest {

  private TurnController tc;
  private GameConfig config;
  private GameWindow window;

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

  @BeforeEach
  void setUp() {
    config = new GameConfig.Builder().seed(42).build();
    window = new GameWindow();
    tc = new TurnController(config, window);
  }

  @Test
  void testSetZoomPan() {
    GameBoardPane pane = new GameBoardPane();
    ZoomPanHandler zph =
        new ZoomPanHandler(pane, pane, new Group(), new Scale(1, 1), new Translate(0, 0));
    tc.setZoomPan(zph);
    assertNotNull(tc);
  }

  @Test
  void testHandleDrawBeforeGame() {
    tc.handleDraw();
    assertNotNull(tc);
  }

  @Test
  void testHandleRotateClockwiseBeforeGame() {
    tc.handleRotateClockwise();
    assertNotNull(tc);
  }

  @Test
  void testHandleRotateCounterClockwiseBeforeGame() {
    tc.handleRotateCounterClockwise();
    assertNotNull(tc);
  }

  @Test
  void testHandleSkipMeepleBeforeGame() {
    tc.handleSkipMeeple();
    assertNotNull(tc);
  }

  @Test
  void testHandleUndoBeforeGame() {
    tc.handleUndo();
    assertNotNull(tc);
  }

  @Test
  void testHandleRedoBeforeGame() {
    tc.handleRedo();
    assertNotNull(tc);
  }

  @Test
  void testOnTileDrawnDoesNotThrow() {
    tc.onTileDrawn(null, null);
    assertNotNull(tc);
  }

  @Test
  void testOnTilePlacedDoesNotThrow() {
    tc.onTilePlaced(null, null, null);
    assertNotNull(tc);
  }

  @Test
  void testOnMeepleSkippedDoesNotThrow() {
    tc.onMeepleSkipped(null);
    assertNotNull(tc);
  }

  @Test
  void testOnGameEndedDoesNotThrow() {
    tc.onGameEnded(null);
    assertNotNull(tc);
  }

  @Test
  void testGetSearchOpponentMethodExists() throws Exception {
    Method m =
        AIMoveHandler.class.getDeclaredMethod(
            "getSearchOpponent", IGameEngine.class, IPlayer.class);
    m.setAccessible(true);
    assertNotNull(m);
  }
}
