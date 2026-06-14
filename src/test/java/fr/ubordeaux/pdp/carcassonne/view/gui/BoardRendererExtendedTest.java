package fr.ubordeaux.pdp.carcassonne.view.gui;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import fr.ubordeaux.pdp.carcassonne.config.GameConfig;
import fr.ubordeaux.pdp.carcassonne.model.GameEngine;
import fr.ubordeaux.pdp.carcassonne.model.IPlayer;
import fr.ubordeaux.pdp.carcassonne.model.ITile;
import fr.ubordeaux.pdp.carcassonne.model.Move;
import fr.ubordeaux.pdp.carcassonne.model.Position;
import fr.ubordeaux.pdp.carcassonne.model.TurnPhase;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import javafx.application.Platform;
import javafx.scene.canvas.Canvas;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

@SuppressWarnings({"checkstyle:MissingJavadocType", "checkstyle:MagicNumber"})
class BoardRendererExtendedTest {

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
  void testPlayerColorFirstPlayer() throws Exception {
    CountDownLatch latch = new CountDownLatch(1);
    AtomicReference<Throwable> err = new AtomicReference<>();
    Platform.runLater(
        () -> {
          try {
            GameEngine engine = buildEngine();
            IPlayer p0 = engine.getPlayer(0);
            Color c = BoardRenderer.playerColor(engine, p0);
            assertNotNull(c);
            assertFalse(c.equals(Color.WHITE));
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
  void testPlayerColorSecondPlayer() throws Exception {
    CountDownLatch latch = new CountDownLatch(1);
    AtomicReference<Throwable> err = new AtomicReference<>();
    Platform.runLater(
        () -> {
          try {
            GameEngine engine = buildEngine();
            IPlayer p1 = engine.getPlayer(1);
            Color c = BoardRenderer.playerColor(engine, p1);
            assertNotNull(c);
            assertFalse(c.equals(Color.WHITE));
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
  void testPlayerColorUnknownPlayerReturnsWhite() throws Exception {
    CountDownLatch latch = new CountDownLatch(1);
    AtomicReference<Throwable> err = new AtomicReference<>();
    Platform.runLater(
        () -> {
          try {
            GameEngine engine = buildEngine();
            // Create a dummy player not in engine
            IPlayer unknown =
                new IPlayer() {
                  @Override
                  public String getUserName() {
                    return "Unknown";
                  }

                  @Override
                  public int getScore() {
                    return 0;
                  }

                  @Override
                  public void addScore(int s) {}

                  @Override
                  public void removeScore(int s) {}

                  @Override
                  public int getMeeples() {
                    return 7;
                  }

                  @Override
                  public boolean hasMeeples() {
                    return true;
                  }

                  @Override
                  public boolean useMeeple() {
                    return true;
                  }

                  @Override
                  public void retrieveMeeple() {}
                };
            Color c = BoardRenderer.playerColor(engine, unknown);
            assertTrue(c.equals(Color.WHITE));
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
  void testDrawEmptyGrid() throws Exception {
    CountDownLatch latch = new CountDownLatch(1);
    AtomicReference<Throwable> err = new AtomicReference<>();
    Platform.runLater(
        () -> {
          try {
            Canvas canvas = new Canvas(900, 900);
            Pane pane = new Pane(canvas);
            BoardCoordinateHelper coords = new BoardCoordinateHelper();
            BoardRenderer renderer = new BoardRenderer(canvas, pane, coords);
            renderer.drawEmptyGrid();
            assertTrue(canvas.getWidth() > 0);
            assertTrue(canvas.getHeight() > 0);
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
  void testRenderNullEngine() throws Exception {
    CountDownLatch latch = new CountDownLatch(1);
    AtomicReference<Throwable> err = new AtomicReference<>();
    Platform.runLater(
        () -> {
          try {
            Canvas canvas = new Canvas(900, 900);
            Pane pane = new Pane(canvas);
            BoardCoordinateHelper coords = new BoardCoordinateHelper();
            BoardRenderer renderer = new BoardRenderer(canvas, pane, coords);
            renderer.render(null, TurnPhase.AWAIT_DRAW, null, null, null, null, -1, null);
            // Should fall through to drawEmptyGrid without exception
            assertTrue(canvas.getWidth() > 0);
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
  void testRenderWithEngineAwaitDraw() throws Exception {
    CountDownLatch latch = new CountDownLatch(1);
    AtomicReference<Throwable> err = new AtomicReference<>();
    Platform.runLater(
        () -> {
          try {
            GameEngine engine = buildEngine();
            Canvas canvas = new Canvas(900, 900);
            Pane pane = new Pane(canvas);
            BoardCoordinateHelper coords = new BoardCoordinateHelper();
            BoardRenderer renderer = new BoardRenderer(canvas, pane, coords);
            renderer.render(
                engine,
                TurnPhase.AWAIT_DRAW,
                null,
                null,
                new java.util.HashSet<>(),
                null,
                -1,
                null);
            assertTrue(canvas.getWidth() > 0);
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
  void testRenderWithEngineAwaitPlaceAndValidPositions() throws Exception {
    CountDownLatch latch = new CountDownLatch(1);
    AtomicReference<Throwable> err = new AtomicReference<>();
    Platform.runLater(
        () -> {
          try {
            GameEngine engine = buildEngine();
            engine.drawTile();
            ITile tile = engine.getCurrentTile();
            List<Move> moves = engine.getBoard().getPossibleMoves(tile);
            java.util.Set<Position> validPositions = new java.util.HashSet<>();
            for (Move m : moves) {
              Position nb = engine.getBoard().getTilePositionsById().get(m.idTile());
              if (nb != null) {
                validPositions.add(nb.getNeighbor(m.side()));
              }
            }

            Canvas canvas = new Canvas(900, 900);
            Pane paneFx = new Pane(canvas);
            BoardCoordinateHelper coords = new BoardCoordinateHelper();
            BoardRenderer renderer = new BoardRenderer(canvas, paneFx, coords);
            renderer.render(
                engine, TurnPhase.AWAIT_PLACE, tile, null, validPositions, null, -1, null);
            assertTrue(canvas.getWidth() > 0);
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
  void testRenderWithHintPosition() throws Exception {
    CountDownLatch latch = new CountDownLatch(1);
    AtomicReference<Throwable> err = new AtomicReference<>();
    Platform.runLater(
        () -> {
          try {
            GameEngine engine = buildEngine();
            engine.drawTile();
            ITile tile = engine.getCurrentTile();

            Canvas canvas = new Canvas(900, 900);
            Pane paneFx = new Pane(canvas);
            BoardCoordinateHelper coords = new BoardCoordinateHelper();
            BoardRenderer renderer = new BoardRenderer(canvas, paneFx, coords);
            java.util.Set<Position> validPos = new java.util.HashSet<>();
            validPos.add(new Position(1, 0));
            renderer.render(
                engine, TurnPhase.AWAIT_PLACE, tile, null, validPos, null, -1, new Position(1, 0));
            assertTrue(canvas.getWidth() > 0);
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
  void testRenderWithGhostTileHover() throws Exception {
    CountDownLatch latch = new CountDownLatch(1);
    AtomicReference<Throwable> err = new AtomicReference<>();
    Platform.runLater(
        () -> {
          try {
            GameEngine engine = buildEngine();
            engine.drawTile();
            ITile tile = engine.getCurrentTile();
            List<Move> moves = engine.getBoard().getPossibleMoves(tile);
            java.util.Set<Position> validPositions = new java.util.HashSet<>();
            Position hoverPos = null;
            for (Move m : moves) {
              Position nb = engine.getBoard().getTilePositionsById().get(m.idTile());
              if (nb != null) {
                Position target = nb.getNeighbor(m.side());
                validPositions.add(target);
                if (hoverPos == null) {
                  hoverPos = target;
                }
              }
            }

            Canvas canvas = new Canvas(900, 900);
            Pane paneFx = new Pane(canvas);
            BoardCoordinateHelper coords = new BoardCoordinateHelper();
            BoardRenderer renderer = new BoardRenderer(canvas, paneFx, coords);
            renderer.render(
                engine, TurnPhase.AWAIT_PLACE, tile, null, validPositions, hoverPos, -1, null);
            assertTrue(canvas.getWidth() > 0);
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
  void testRenderWithMeeplePhase() throws Exception {
    CountDownLatch latch = new CountDownLatch(1);
    AtomicReference<Throwable> err = new AtomicReference<>();
    Platform.runLater(
        () -> {
          try {
            GameEngine engine = buildEngine();
            engine.drawTile();
            ITile tile = engine.getCurrentTile();
            List<Move> moves = engine.getBoard().getPossibleMoves(tile);
            if (!moves.isEmpty()) {
              Move m = moves.get(0);
              tile.setRotation(m.rotation());
              engine.placeTile(m, tile);
              Position nb = engine.getBoard().getTilePositionsById().get(m.idTile());
              Position placedPos = nb.getNeighbor(m.side());

              Canvas canvas = new Canvas(900, 900);
              Pane paneFx = new Pane(canvas);
              BoardCoordinateHelper coords = new BoardCoordinateHelper();
              BoardRenderer renderer = new BoardRenderer(canvas, paneFx, coords);
              renderer.render(
                  engine,
                  TurnPhase.AWAIT_MEEPLE,
                  tile,
                  placedPos,
                  new java.util.HashSet<>(),
                  null,
                  1,
                  null);
              assertTrue(canvas.getWidth() > 0);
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
}
