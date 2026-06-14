package fr.ubordeaux.pdp.carcassonne.view.gui;

import static org.junit.jupiter.api.Assertions.assertEquals;

import fr.ubordeaux.pdp.carcassonne.model.Position;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

@SuppressWarnings({
  "checkstyle:MissingJavadocType",
  "checkstyle:MagicNumber",
  "checkstyle:AbbreviationAsWordInName"
})
class BoardCoordinateHelperTest {

  private static final double DELTA = 1e-9;

  private BoardCoordinateHelper coords;

  @BeforeEach
  void setUp() {
    coords = new BoardCoordinateHelper();
  }

  // ── default origin ────────────────────────────────────────

  @Test
  void testDefaultOriginX() {
    double expected = (BoardCoordinateHelper.INITIAL_DIM / 2.0) * BoardCoordinateHelper.TILE_SIZE;
    assertEquals(expected, coords.getViewOriginX(), DELTA);
  }

  @Test
  void testDefaultOriginY() {
    double expected = (BoardCoordinateHelper.INITIAL_DIM / 2.0) * BoardCoordinateHelper.TILE_SIZE;
    assertEquals(expected, coords.getViewOriginY(), DELTA);
  }

  @Test
  void testBoardOriginOnCanvasReturnsOriginCoords() {
    double[] origin = coords.boardOriginOnCanvas();
    assertEquals(coords.getViewOriginX(), origin[0], DELTA);
    assertEquals(coords.getViewOriginY(), origin[1], DELTA);
  }

  // ── toCanvasX ────────────────────────────────────────────

  @Test
  void testToCanvasXAtZero() {
    assertEquals(coords.getViewOriginX(), coords.toCanvasX(0), DELTA);
  }

  @Test
  void testToCanvasXPositive() {
    int bx = 2;
    double expected = coords.getViewOriginX() + bx * BoardCoordinateHelper.TILE_SIZE;
    assertEquals(expected, coords.toCanvasX(bx), DELTA);
  }

  @Test
  void testToCanvasXNegative() {
    int bx = -3;
    double expected = coords.getViewOriginX() + bx * BoardCoordinateHelper.TILE_SIZE;
    assertEquals(expected, coords.toCanvasX(bx), DELTA);
  }

  // ── toCanvasY (Y-inverted) ────────────────────────────────

  @Test
  void testToCanvasYAtZero() {
    assertEquals(coords.getViewOriginY(), coords.toCanvasY(0), DELTA);
  }

  @Test
  void testToCanvasYNorthIsUp() {
    // board y=1 (north) → canvas y decreases (up)
    double canvasY1 = coords.toCanvasY(1);
    double canvasY0 = coords.toCanvasY(0);
    assertEquals(canvasY0 - BoardCoordinateHelper.TILE_SIZE, canvasY1, DELTA);
  }

  @Test
  void testToCanvasYSouthIsDown() {
    // board y=-1 (south) → canvas y increases (down)
    double canvasYNeg1 = coords.toCanvasY(-1);
    double canvasY0 = coords.toCanvasY(0);
    assertEquals(canvasY0 + BoardCoordinateHelper.TILE_SIZE, canvasYNeg1, DELTA);
  }

  // ── canvasToBoard ─────────────────────────────────────────

  @Test
  void testCanvasToBoardOrigin() {
    Position pos = coords.canvasToBoard(coords.getViewOriginX(), coords.getViewOriginY());
    assertEquals(0, pos.x());
    assertEquals(0, pos.y());
  }

  @Test
  void testRoundTripPositive() {
    int bx = 3;
    int by = 2;
    double cx = coords.toCanvasX(bx);
    double cy = coords.toCanvasY(by);
    Position pos = coords.canvasToBoard(cx, cy);
    assertEquals(bx, pos.x());
    assertEquals(by, pos.y());
  }

  @Test
  void testRoundTripNegative() {
    int bx = -2;
    int by = -4;
    double cx = coords.toCanvasX(bx);
    double cy = coords.toCanvasY(by);
    Position pos = coords.canvasToBoard(cx, cy);
    assertEquals(bx, pos.x());
    assertEquals(by, pos.y());
  }

  @Test
  void testCanvasToBoardInsideTileCell() {
    // Any point in the tile at (1,1) should map to board(1,1)
    double cx = coords.toCanvasX(1) + BoardCoordinateHelper.TILE_SIZE / 2.0;
    double cy = coords.toCanvasY(1) + BoardCoordinateHelper.TILE_SIZE / 2.0;
    Position pos = coords.canvasToBoard(cx, cy);
    assertEquals(1, pos.x());
    assertEquals(1, pos.y());
  }

  // ── setters / getters ─────────────────────────────────────

  @Test
  void testSetViewOriginX() {
    coords.setViewOriginX(123.5);
    assertEquals(123.5, coords.getViewOriginX(), DELTA);
  }

  @Test
  void testSetViewOriginY() {
    coords.setViewOriginY(456.0);
    assertEquals(456.0, coords.getViewOriginY(), DELTA);
  }

  @Test
  void testToCanvasXAfterSetOrigin() {
    coords.setViewOriginX(100.0);
    double expected = 100.0 + 1 * BoardCoordinateHelper.TILE_SIZE;
    assertEquals(expected, coords.toCanvasX(1), DELTA);
  }

  // ── constants ─────────────────────────────────────────────

  @Test
  void testTileSizeConstant() {
    assertEquals(90, BoardCoordinateHelper.TILE_SIZE);
  }

  @Test
  void testMarginConstant() {
    assertEquals(5, BoardCoordinateHelper.MARGIN);
  }
}
