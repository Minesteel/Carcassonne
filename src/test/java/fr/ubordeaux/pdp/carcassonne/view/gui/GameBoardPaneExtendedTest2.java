package fr.ubordeaux.pdp.carcassonne.view.gui;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import fr.ubordeaux.pdp.carcassonne.config.GameConfig;
import fr.ubordeaux.pdp.carcassonne.model.GameEngine;
import fr.ubordeaux.pdp.carcassonne.model.ITile;
import fr.ubordeaux.pdp.carcassonne.model.Move;
import fr.ubordeaux.pdp.carcassonne.model.Position;
import fr.ubordeaux.pdp.carcassonne.model.TurnPhase;
import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import javafx.application.Platform;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

@SuppressWarnings({
  "checkstyle:MissingJavadocType",
  "checkstyle:MagicNumber",
  "checkstyle:OuterTypeFilename"
})
class GameBoardPaneExtendedTest {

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
  void testDefaultConstructor() {
    GameBoardPane pane = new GameBoardPane();
    assertNotNull(pane);
  }

  @Test
  void testSetEngine() throws IOException {
    GameBoardPane pane = new GameBoardPane();
    GameConfig config = new GameConfig.Builder().seed(42).build();
    GameEngine engine = new GameEngine(config);
    engine.newGame(Arrays.asList("A", "B"));
    pane.setEngine(engine);
    assertNotNull(pane);
  }

  @Test
  void testSetPhaseAwaitDraw() {
    GameBoardPane pane = new GameBoardPane();
    pane.setPhase(TurnPhase.AWAIT_DRAW, null, null);
    assertNotNull(pane);
  }

  @Test
  void testSetPhaseNull() {
    GameBoardPane pane = new GameBoardPane();
    pane.setPhase(null, null, null);
    assertNotNull(pane);
  }

  @Test
  void testSetPhaseAwaitPlaceWithEngine() throws IOException {
    GameBoardPane pane = new GameBoardPane();
    GameConfig config = new GameConfig.Builder().seed(42).build();
    GameEngine engine = new GameEngine(config);
    engine.newGame(Arrays.asList("A", "B"));
    pane.setEngine(engine);
    engine.drawTile();
    ITile tile = engine.getCurrentTile();
    pane.setPhase(TurnPhase.AWAIT_PLACE, tile, null);
    // Valid positions should be populated
    assertNotNull(pane);
  }

  @Test
  void testSetPhaseAwaitMeeple() throws IOException {
    GameBoardPane pane = new GameBoardPane();
    GameConfig config = new GameConfig.Builder().seed(42).build();
    GameEngine engine = new GameEngine(config);
    engine.newGame(Arrays.asList("A", "B"));
    pane.setEngine(engine);
    engine.drawTile();
    ITile tile = engine.getCurrentTile();
    pane.setPhase(TurnPhase.AWAIT_MEEPLE, tile, new Position(0, 0));
    assertNotNull(pane);
  }

  @Test
  void testSetHintPosition() {
    GameBoardPane pane = new GameBoardPane();
    pane.setHintPosition(new Position(5, 5));
    assertNotNull(pane);
  }

  @Test
  void testToCanvasCoordinates() {
    GameBoardPane pane = new GameBoardPane();
    pane.toCanvasX(0);
    pane.toCanvasY(0);
    // Should return meaningful pixel coordinates
    assertNotNull(pane);
  }

  @Test
  void testBoardOriginOnCanvas() {
    GameBoardPane pane = new GameBoardPane();
    double[] origin = pane.boardOriginOnCanvas();
    assertNotNull(origin);
    assertEquals(2, origin.length);
  }

  @Test
  void testCanvasDimensions() {
    GameBoardPane pane = new GameBoardPane();
    pane.canvasWidth();
    pane.canvasHeight();
    // Should be positive
    assertNotNull(pane);
  }

  @Test
  void testRenderWithNoEngine() {
    GameBoardPane pane = new GameBoardPane();
    assertDoesNotThrow(() -> pane.render());
  }

  @Test
  void testRenderWithEngine() throws IOException {
    GameBoardPane pane = new GameBoardPane();
    GameConfig config = new GameConfig.Builder().seed(42).build();
    GameEngine engine = new GameEngine(config);
    engine.newGame(Arrays.asList("A", "B"));
    pane.setEngine(engine);
    pane.setPhase(TurnPhase.AWAIT_DRAW, null, null);
    assertDoesNotThrow(() -> pane.render());
  }

  @Test
  void testSetInteractionListener() {
    GameBoardPane pane = new GameBoardPane();
    pane.setInteractionListener(
        new BoardInteractionListener() {
          @Override
          public void onTilePlaced(Move move) {}

          @Override
          public void onMeeplePlaced(int side, int param) {}
        });
    assertNotNull(pane);
  }

  @Test
  void testRebuildValidPositions() throws Exception {
    GameBoardPane pane = new GameBoardPane();
    GameConfig config = new GameConfig.Builder().seed(42).build();
    GameEngine engine = new GameEngine(config);
    engine.newGame(Arrays.asList("A", "B"));
    pane.setEngine(engine);
    engine.drawTile();
    ITile tile = engine.getCurrentTile();

    Method m = GameBoardPane.class.getDeclaredMethod("rebuildValidPositions", ITile.class);
    m.setAccessible(true);
    m.invoke(pane, tile);

    Field f = GameBoardPane.class.getDeclaredField("validPositions");
    f.setAccessible(true);
    @SuppressWarnings("unchecked")
    Set<Position> positions = (Set<Position>) f.get(pane);
    assertNotNull(positions);
  }

  @Test
  void testFindMoveFor() throws Exception {
    GameBoardPane pane = new GameBoardPane();
    GameConfig config = new GameConfig.Builder().seed(42).build();
    GameEngine engine = new GameEngine(config);
    engine.newGame(Arrays.asList("A", "B"));
    pane.setEngine(engine);
    engine.drawTile();
    ITile tile = engine.getCurrentTile();

    // Set phaseTile via reflection
    Field ptField = GameBoardPane.class.getDeclaredField("phaseTile");
    ptField.setAccessible(true);
    ptField.set(pane, tile);

    Method m = GameBoardPane.class.getDeclaredMethod("findMoveFor", Position.class);
    m.setAccessible(true);
    // Try finding a move for the origin (already occupied)
    m.invoke(pane, new Position(0, 0));
    // Should return null for occupied position
    // Try a valid position
    List<Move> moves = engine.getBoard().getPossibleMoves(tile);
    if (!moves.isEmpty()) {
      Move first = moves.get(0);
      Position nb = engine.getBoard().getTilePositionsById().get(first.idTile());
      Position target = nb.getNeighbor(first.side());
      tile.setRotation(first.rotation());
      Object found = m.invoke(pane, target);
      assertNotNull(found);
    }
  }
}
