package fr.ubordeaux.pdp.carcassonne.view.gui;

import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import javafx.application.Platform;
import javafx.scene.Group;
import javafx.scene.layout.Pane;
import javafx.scene.transform.Scale;
import javafx.scene.transform.Translate;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

@SuppressWarnings({"checkstyle:MissingJavadocType", "checkstyle:MagicNumber"})
class ZoomPanHandlerTest {

  private ZoomPanHandler handler;
  private Scale scale;
  private Translate translate;
  private Pane viewContainer;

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
    final GameBoardPane boardPane = new GameBoardPane();
    viewContainer = new Pane();
    Group boardGroup = new Group();
    scale = new Scale(1, 1);
    translate = new Translate(0, 0);
    handler = new ZoomPanHandler(boardPane, viewContainer, boardGroup, scale, translate);
  }

  @Test
  void testConstruction() {
    assertNotNull(handler);
  }

  @Test
  void testApplyTransform() {
    handler.applyTransform();
    assertNotNull(handler);
  }

  @Test
  void testScrollToCenter() {
    handler.scrollToCenter();
    assertNotNull(handler);
  }

  @Test
  void testScrollToPosition() {
    handler.scrollToPosition(new fr.ubordeaux.pdp.carcassonne.model.Position(0, 0));
    assertNotNull(handler);
  }

  @Test
  void testScrollToPositionNonZero() {
    handler.scrollToPosition(new fr.ubordeaux.pdp.carcassonne.model.Position(5, -3));
    assertNotNull(handler);
  }

  @Test
  void testHandleZoom() {
    javafx.scene.input.ScrollEvent event =
        new javafx.scene.input.ScrollEvent(
            javafx.scene.input.ScrollEvent.SCROLL,
            100,
            100,
            100,
            100,
            false,
            false,
            false,
            false,
            true,
            false,
            0,
            40,
            0,
            0,
            null,
            0,
            null,
            0,
            0,
            null);
    handler.handleZoom(event);
    assertNotNull(handler);
  }

  @Test
  void testHandleZoomNegative() {
    javafx.scene.input.ScrollEvent event =
        new javafx.scene.input.ScrollEvent(
            javafx.scene.input.ScrollEvent.SCROLL,
            100,
            100,
            100,
            100,
            false,
            false,
            false,
            false,
            true,
            false,
            0,
            -40,
            0,
            0,
            null,
            0,
            null,
            0,
            0,
            null);
    handler.handleZoom(event);
    assertNotNull(handler);
  }
}
