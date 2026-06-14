package fr.ubordeaux.pdp.carcassonne.view.gui;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import fr.ubordeaux.pdp.carcassonne.config.GameConfig;
import fr.ubordeaux.pdp.carcassonne.model.GameEngine;
import fr.ubordeaux.pdp.carcassonne.model.ITile;
import fr.ubordeaux.pdp.carcassonne.model.Move;
import fr.ubordeaux.pdp.carcassonne.model.Position;
import fr.ubordeaux.pdp.carcassonne.model.TurnPhase;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.Set;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import javafx.application.Platform;
import javafx.event.EventType;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

@SuppressWarnings({"checkstyle:MissingJavadocType", "checkstyle:MagicNumber"})
class GameBoardPaneMouseTest {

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

  private MouseEvent createMouseEvent(
      EventType<MouseEvent> type, double x, double y, MouseButton button) {
    return new MouseEvent(
        type,
        x,
        y,
        x,
        y,
        button,
        1,
        false,
        false,
        false,
        false,
        button == MouseButton.PRIMARY,
        false,
        false,
        false,
        false,
        false,
        null);
  }

  // ── onMouseMoved tests ────────────────────────────────────────────

  @Test
  void testOnMouseMovedNullEngine() throws Exception {
    CountDownLatch latch = new CountDownLatch(1);
    AtomicReference<Throwable> err = new AtomicReference<>();
    Platform.runLater(
        () -> {
          try {
            GameBoardPane pane = new GameBoardPane();
            Method onMouseMoved =
                GameBoardPane.class.getDeclaredMethod("onMouseMoved", MouseEvent.class);
            onMouseMoved.setAccessible(true);
            MouseEvent e = createMouseEvent(MouseEvent.MOUSE_MOVED, 100, 100, MouseButton.NONE);
            onMouseMoved.invoke(pane, e);
            // Should return early without error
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
  void testOnMouseMovedAwaitPlacePhase() throws Exception {
    CountDownLatch latch = new CountDownLatch(1);
    AtomicReference<Throwable> err = new AtomicReference<>();
    Platform.runLater(
        () -> {
          try {
            GameEngine engine = buildEngine();
            engine.drawTile();
            ITile tile = engine.getCurrentTile();

            GameBoardPane pane = new GameBoardPane();
            pane.setEngine(engine);
            pane.setPhase(TurnPhase.AWAIT_PLACE, tile, null);

            Method onMouseMoved =
                GameBoardPane.class.getDeclaredMethod("onMouseMoved", MouseEvent.class);
            onMouseMoved.setAccessible(true);
            MouseEvent e = createMouseEvent(MouseEvent.MOUSE_MOVED, 200, 200, MouseButton.NONE);
            onMouseMoved.invoke(pane, e);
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
  void testOnMouseMovedAwaitMeeplePhase() throws Exception {
    CountDownLatch latch = new CountDownLatch(1);
    AtomicReference<Throwable> err = new AtomicReference<>();
    Platform.runLater(
        () -> {
          try {
            GameEngine engine = buildEngine();
            engine.drawTile();
            ITile tile = engine.getCurrentTile();

            GameBoardPane pane = new GameBoardPane();
            pane.setEngine(engine);

            // Simulate meeple phase at position (0,0)
            Position meeplePos = new Position(0, 0);
            pane.setPhase(TurnPhase.AWAIT_MEEPLE, tile, meeplePos);

            Method onMouseMoved =
                GameBoardPane.class.getDeclaredMethod("onMouseMoved", MouseEvent.class);
            onMouseMoved.setAccessible(true);

            // Move mouse to the meeple position area on the canvas
            BoardCoordinateHelper coords = new BoardCoordinateHelper();
            double cx = coords.toCanvasX(0) + 45; // Center of tile
            double cy = coords.toCanvasY(0) + 45;
            MouseEvent e = createMouseEvent(MouseEvent.MOUSE_MOVED, cx, cy, MouseButton.NONE);
            onMouseMoved.invoke(pane, e);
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
  void testOnMouseMovedAwaitDrawPhase() throws Exception {
    CountDownLatch latch = new CountDownLatch(1);
    AtomicReference<Throwable> err = new AtomicReference<>();
    Platform.runLater(
        () -> {
          try {
            GameEngine engine = buildEngine();
            GameBoardPane pane = new GameBoardPane();
            pane.setEngine(engine);
            pane.setPhase(TurnPhase.AWAIT_DRAW, null, null);

            // Set hoverPos to non-null first
            Field hoverField = GameBoardPane.class.getDeclaredField("hoverPos");
            hoverField.setAccessible(true);
            hoverField.set(pane, new Position(5, 5));

            Method onMouseMoved =
                GameBoardPane.class.getDeclaredMethod("onMouseMoved", MouseEvent.class);
            onMouseMoved.setAccessible(true);
            MouseEvent e = createMouseEvent(MouseEvent.MOUSE_MOVED, 100, 100, MouseButton.NONE);
            onMouseMoved.invoke(pane, e);

            // hoverPos should be cleared
            Position hover = (Position) hoverField.get(pane);
            assertTrue(hover == null);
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

  // ── onMouseClicked tests ──────────────────────────────────────────

  @Test
  void testOnMouseClickedNullEngine() throws Exception {
    CountDownLatch latch = new CountDownLatch(1);
    AtomicReference<Throwable> err = new AtomicReference<>();
    Platform.runLater(
        () -> {
          try {
            GameBoardPane pane = new GameBoardPane();
            Method onMouseClicked =
                GameBoardPane.class.getDeclaredMethod("onMouseClicked", MouseEvent.class);
            onMouseClicked.setAccessible(true);
            MouseEvent e =
                createMouseEvent(MouseEvent.MOUSE_CLICKED, 100, 100, MouseButton.PRIMARY);
            onMouseClicked.invoke(pane, e);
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
  void testOnMouseClickedSecondaryButton() throws Exception {
    CountDownLatch latch = new CountDownLatch(1);
    AtomicReference<Throwable> err = new AtomicReference<>();
    Platform.runLater(
        () -> {
          try {
            GameEngine engine = buildEngine();
            GameBoardPane pane =
                new GameBoardPane(
                    new BoardInteractionListener() {
                      @Override
                      public void onTilePlaced(Move move) {}

                      @Override
                      public void onMeeplePlaced(int side, int param) {}
                    });
            pane.setEngine(engine);
            pane.setPhase(TurnPhase.AWAIT_PLACE, null, null);

            Method onMouseClicked =
                GameBoardPane.class.getDeclaredMethod("onMouseClicked", MouseEvent.class);
            onMouseClicked.setAccessible(true);
            // Non-primary button should be ignored
            MouseEvent e =
                createMouseEvent(MouseEvent.MOUSE_CLICKED, 100, 100, MouseButton.SECONDARY);
            onMouseClicked.invoke(pane, e);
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
  void testOnMouseClickedNoListener() throws Exception {
    CountDownLatch latch = new CountDownLatch(1);
    AtomicReference<Throwable> err = new AtomicReference<>();
    Platform.runLater(
        () -> {
          try {
            GameEngine engine = buildEngine();
            GameBoardPane pane = new GameBoardPane();
            pane.setEngine(engine);
            pane.setPhase(TurnPhase.AWAIT_PLACE, null, null);

            Method onMouseClicked =
                GameBoardPane.class.getDeclaredMethod("onMouseClicked", MouseEvent.class);
            onMouseClicked.setAccessible(true);
            // No listener set, should return early
            MouseEvent e =
                createMouseEvent(MouseEvent.MOUSE_CLICKED, 100, 100, MouseButton.PRIMARY);
            onMouseClicked.invoke(pane, e);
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
  void testOnMouseClickedAwaitPlaceOnValidPosition() throws Exception {
    CountDownLatch latch = new CountDownLatch(1);
    AtomicReference<Throwable> err = new AtomicReference<>();
    Platform.runLater(
        () -> {
          try {
            GameEngine engine = buildEngine();
            engine.drawTile();
            ITile tile = engine.getCurrentTile();

            AtomicReference<Move> capturedMove = new AtomicReference<>();
            GameBoardPane pane =
                new GameBoardPane(
                    new BoardInteractionListener() {
                      @Override
                      public void onTilePlaced(Move move) {
                        capturedMove.set(move);
                      }

                      @Override
                      public void onMeeplePlaced(int side, int param) {}
                    });
            pane.setEngine(engine);
            pane.setPhase(TurnPhase.AWAIT_PLACE, tile, null);

            // Find a valid position
            Field vpField = GameBoardPane.class.getDeclaredField("validPositions");
            vpField.setAccessible(true);
            @SuppressWarnings("unchecked")
            Set<Position> validPositions = (Set<Position>) vpField.get(pane);
            if (!validPositions.isEmpty()) {
              Position target = validPositions.iterator().next();

              // Calculate canvas coords for this position
              BoardCoordinateHelper coords = new BoardCoordinateHelper();
              double cx = coords.toCanvasX(target.x()) + 45;
              double cy = coords.toCanvasY(target.y()) + 45;

              Method onMouseClicked =
                  GameBoardPane.class.getDeclaredMethod("onMouseClicked", MouseEvent.class);
              onMouseClicked.setAccessible(true);
              MouseEvent e =
                  createMouseEvent(MouseEvent.MOUSE_CLICKED, cx, cy, MouseButton.PRIMARY);
              onMouseClicked.invoke(pane, e);

              // Move might be captured if findMoveFor found one
              // (depends on exact board state; we just verify no exception)
            }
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

  // ── Constructor with listener ─────────────────────────────────────

  @Test
  void testConstructorWithListener() throws Exception {
    CountDownLatch latch = new CountDownLatch(1);
    AtomicReference<Throwable> err = new AtomicReference<>();
    Platform.runLater(
        () -> {
          try {
            GameBoardPane pane =
                new GameBoardPane(
                    new BoardInteractionListener() {
                      @Override
                      public void onTilePlaced(Move move) {}

                      @Override
                      public void onMeeplePlaced(int side, int param) {}
                    });
            assertNotNull(pane);
            assertTrue(pane.canvasWidth() > 0);
            assertTrue(pane.canvasHeight() > 0);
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

  // ── findMoveFor fallback path ─────────────────────────────────────

  @Test
  void testFindMoveForNoMatchReturnsNull() throws Exception {
    CountDownLatch latch = new CountDownLatch(1);
    AtomicReference<Throwable> err = new AtomicReference<>();
    Platform.runLater(
        () -> {
          try {
            GameEngine engine = buildEngine();
            engine.drawTile();
            ITile tile = engine.getCurrentTile();

            GameBoardPane pane = new GameBoardPane();
            pane.setEngine(engine);
            pane.setPhase(TurnPhase.AWAIT_PLACE, tile, null);

            Method findMoveFor =
                GameBoardPane.class.getDeclaredMethod("findMoveFor", Position.class);
            findMoveFor.setAccessible(true);
            // Position far away from any valid move
            Object result = findMoveFor.invoke(pane, new Position(999, 999));
            assertTrue(result == null);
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

  // ── Coordinate delegate methods ───────────────────────────────────

  @Test
  void testToCanvasCoordinateValues() throws Exception {
    CountDownLatch latch = new CountDownLatch(1);
    AtomicReference<Throwable> err = new AtomicReference<>();
    Platform.runLater(
        () -> {
          try {
            GameBoardPane pane = new GameBoardPane();
            double x = pane.toCanvasX(0);
            double y = pane.toCanvasY(0);
            // Should match expected values from BoardCoordinateHelper
            BoardCoordinateHelper helper = new BoardCoordinateHelper();
            assertTrue(Math.abs(x - helper.toCanvasX(0)) < 0.001);
            assertTrue(Math.abs(y - helper.toCanvasY(0)) < 0.001);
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
  void testBoardOriginValuesMatch() throws Exception {
    CountDownLatch latch = new CountDownLatch(1);
    AtomicReference<Throwable> err = new AtomicReference<>();
    Platform.runLater(
        () -> {
          try {
            GameBoardPane pane = new GameBoardPane();
            double[] origin = pane.boardOriginOnCanvas();
            assertNotNull(origin);
            assertTrue(origin.length == 2);
            BoardCoordinateHelper helper = new BoardCoordinateHelper();
            double[] expected = helper.boardOriginOnCanvas();
            assertTrue(Math.abs(origin[0] - expected[0]) < 0.001);
            assertTrue(Math.abs(origin[1] - expected[1]) < 0.001);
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
