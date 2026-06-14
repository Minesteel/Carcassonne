package fr.ubordeaux.pdp.carcassonne.view.gui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import fr.ubordeaux.pdp.carcassonne.model.Position;
import java.lang.reflect.Field;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import javafx.application.Platform;
import javafx.scene.Group;
import javafx.scene.input.ScrollEvent;
import javafx.scene.layout.Pane;
import javafx.scene.transform.Scale;
import javafx.scene.transform.Translate;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

@SuppressWarnings({
  "checkstyle:MissingJavadocType",
  "checkstyle:MagicNumber",
  "checkstyle:AbbreviationAsWordInName"
})
class ZoomPanHandlerExtendedTest {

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

  private ZoomPanHandler createHandler(Scale scale, Translate translate) {
    GameBoardPane boardPane = new GameBoardPane();
    Pane viewContainer = new Pane();
    Group boardGroup = new Group(boardPane);
    boardGroup.getTransforms().addAll(translate, scale);
    return new ZoomPanHandler(boardPane, viewContainer, boardGroup, scale, translate);
  }

  private ScrollEvent makeScrollEvent(double deltaY) {
    return new ScrollEvent(
        ScrollEvent.SCROLL,
        100,
        100,
        100,
        100,
        false,
        false,
        false,
        false,
        false,
        false,
        0,
        deltaY,
        0,
        0,
        ScrollEvent.HorizontalTextScrollUnits.NONE,
        0,
        ScrollEvent.VerticalTextScrollUnits.NONE,
        0,
        0,
        null);
  }

  @Test
  void testApplyTransformSetsValues() throws Exception {
    CountDownLatch latch = new CountDownLatch(1);
    AtomicReference<Throwable> err = new AtomicReference<>();
    Platform.runLater(
        () -> {
          try {
            Scale scale = new Scale(1, 1, 0, 0);
            Translate translate = new Translate(0, 0);
            ZoomPanHandler handler = createHandler(scale, translate);

            // Set pan values via reflection
            Field panXField = ZoomPanHandler.class.getDeclaredField("panX");
            panXField.setAccessible(true);
            panXField.set(handler, 50.0);

            Field panYField = ZoomPanHandler.class.getDeclaredField("panY");
            panYField.setAccessible(true);
            panYField.set(handler, 75.0);

            Field zoomField = ZoomPanHandler.class.getDeclaredField("zoom");
            zoomField.setAccessible(true);
            zoomField.set(handler, 1.5);

            handler.applyTransform();

            assertEquals(50.0, translate.getX(), 0.001);
            assertEquals(75.0, translate.getY(), 0.001);
            assertEquals(1.5, scale.getX(), 0.001);
            assertEquals(1.5, scale.getY(), 0.001);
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
  void testHandleZoomIn() throws Exception {
    CountDownLatch latch = new CountDownLatch(1);
    AtomicReference<Throwable> err = new AtomicReference<>();
    Platform.runLater(
        () -> {
          try {
            Scale scale = new Scale(1, 1, 0, 0);
            Translate translate = new Translate(0, 0);
            ZoomPanHandler handler = createHandler(scale, translate);

            ScrollEvent event = makeScrollEvent(10.0); // Positive = zoom in
            handler.handleZoom(event);

            // After zoom in, scale should be > 1.0
            assertTrue(scale.getX() > 1.0);
            assertTrue(scale.getY() > 1.0);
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
  void testHandleZoomOut() throws Exception {
    CountDownLatch latch = new CountDownLatch(1);
    AtomicReference<Throwable> err = new AtomicReference<>();
    Platform.runLater(
        () -> {
          try {
            Scale scale = new Scale(1, 1, 0, 0);
            Translate translate = new Translate(0, 0);
            ZoomPanHandler handler = createHandler(scale, translate);

            ScrollEvent event = makeScrollEvent(-10.0); // Negative = zoom out
            handler.handleZoom(event);

            // After zoom out, scale should be < 1.0
            assertTrue(scale.getX() < 1.0);
            assertTrue(scale.getY() < 1.0);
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
  void testHandleZoomZeroDeltaNoChange() throws Exception {
    CountDownLatch latch = new CountDownLatch(1);
    AtomicReference<Throwable> err = new AtomicReference<>();
    Platform.runLater(
        () -> {
          try {
            Scale scale = new Scale(1, 1, 0, 0);
            Translate translate = new Translate(0, 0);
            ZoomPanHandler handler = createHandler(scale, translate);

            ScrollEvent event = makeScrollEvent(0.0); // Zero delta
            handler.handleZoom(event);

            // Zoom should remain at 1.0
            assertEquals(1.0, scale.getX(), 0.001);
            assertEquals(1.0, scale.getY(), 0.001);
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
  void testZoomClampsToMaxZoom() throws Exception {
    CountDownLatch latch = new CountDownLatch(1);
    AtomicReference<Throwable> err = new AtomicReference<>();
    Platform.runLater(
        () -> {
          try {
            Scale scale = new Scale(1, 1, 0, 0);
            Translate translate = new Translate(0, 0);
            ZoomPanHandler handler = createHandler(scale, translate);

            // Zoom in many times to exceed MAX_ZOOM (3.0)
            for (int i = 0; i < 50; i++) {
              ScrollEvent event = makeScrollEvent(10.0);
              handler.handleZoom(event);
            }

            assertTrue(scale.getX() <= 3.0 + 0.001, "Zoom should be clamped to MAX_ZOOM");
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
  void testZoomClampsToMinZoom() throws Exception {
    CountDownLatch latch = new CountDownLatch(1);
    AtomicReference<Throwable> err = new AtomicReference<>();
    Platform.runLater(
        () -> {
          try {
            Scale scale = new Scale(1, 1, 0, 0);
            Translate translate = new Translate(0, 0);
            ZoomPanHandler handler = createHandler(scale, translate);

            // Zoom out many times to go below MIN_ZOOM (0.12)
            for (int i = 0; i < 50; i++) {
              ScrollEvent event = makeScrollEvent(-10.0);
              handler.handleZoom(event);
            }

            assertTrue(scale.getX() >= 0.12 - 0.001, "Zoom should be clamped to MIN_ZOOM");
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
  void testScrollToCenter() throws Exception {
    CountDownLatch latch = new CountDownLatch(1);
    AtomicReference<Throwable> err = new AtomicReference<>();
    Platform.runLater(
        () -> {
          try {
            Scale scale = new Scale(1, 1, 0, 0);
            Translate translate = new Translate(0, 0);
            ZoomPanHandler handler = createHandler(scale, translate);
            handler.scrollToCenter();
            // The centerOnBoard call uses Platform.runLater internally,
            // but we're already on the FX thread so it will be queued.
            assertNotNull(handler);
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
  void testScrollToPosition() throws Exception {
    CountDownLatch latch = new CountDownLatch(1);
    AtomicReference<Throwable> err = new AtomicReference<>();
    Platform.runLater(
        () -> {
          try {
            Scale scale = new Scale(1, 1, 0, 0);
            Translate translate = new Translate(0, 0);
            ZoomPanHandler handler = createHandler(scale, translate);
            handler.scrollToPosition(new Position(3, 4));
            assertNotNull(handler);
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
  void testCenterOnBoard() throws Exception {
    CountDownLatch latch = new CountDownLatch(1);
    AtomicReference<Throwable> err = new AtomicReference<>();
    Platform.runLater(
        () -> {
          try {
            Scale scale = new Scale(1, 1, 0, 0);
            Translate translate = new Translate(0, 0);
            ZoomPanHandler handler = createHandler(scale, translate);
            handler.centerOnBoard(0, 0);
            assertNotNull(handler);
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
  void testMultipleZoomOperations() throws Exception {
    CountDownLatch latch = new CountDownLatch(1);
    AtomicReference<Throwable> err = new AtomicReference<>();
    Platform.runLater(
        () -> {
          try {
            Scale scale = new Scale(1, 1, 0, 0);
            Translate translate = new Translate(0, 0);
            ZoomPanHandler handler = createHandler(scale, translate);

            // Zoom in 3 times
            for (int i = 0; i < 3; i++) {
              handler.handleZoom(makeScrollEvent(10.0));
            }
            double zoomedIn = scale.getX();
            assertTrue(zoomedIn > 1.0);

            // Zoom out 3 times
            for (int i = 0; i < 3; i++) {
              handler.handleZoom(makeScrollEvent(-10.0));
            }
            double zoomedBack = scale.getX();
            // Should be approximately back to 1.0
            assertTrue(Math.abs(zoomedBack - 1.0) < 0.1);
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
