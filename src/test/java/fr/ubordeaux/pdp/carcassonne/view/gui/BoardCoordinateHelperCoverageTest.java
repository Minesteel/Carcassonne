package fr.ubordeaux.pdp.carcassonne.view.gui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import fr.ubordeaux.pdp.carcassonne.model.Position;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

@SuppressWarnings({
  "checkstyle:MissingJavadocType",
  "checkstyle:MagicNumber",
  "checkstyle:AbbreviationAsWordInName"
})
class BoardCoordinateHelperCoverageTest {

  private BoardCoordinateHelper helper;

  @BeforeEach
  void setUp() {
    helper = new BoardCoordinateHelper();
  }

  @Test
  void defaultOriginIsCenter() {
    double[] origin = helper.boardOriginOnCanvas();
    assertNotNull(origin);
    assertEquals(2, origin.length);
    // INITIAL_DIM=10, TILE_SIZE=90, so origin = 5*90 = 450
    assertEquals(450.0, origin[0], 0.001);
    assertEquals(450.0, origin[1], 0.001);
  }

  @Test
  void toCanvasXAtOrigin() {
    assertEquals(450.0, helper.toCanvasX(0), 0.001);
  }

  @Test
  void toCanvasXPositive() {
    // bx=1 => 450 + 1*90 = 540
    assertEquals(540.0, helper.toCanvasX(1), 0.001);
  }

  @Test
  void toCanvasXNegative() {
    // bx=-1 => 450 + (-1)*90 = 360
    assertEquals(360.0, helper.toCanvasX(-1), 0.001);
  }

  @Test
  void toCanvasYAtOrigin() {
    assertEquals(450.0, helper.toCanvasY(0), 0.001);
  }

  @Test
  void toCanvasYPositive() {
    // by=1 => 450 - 1*90 = 360 (Y inverted)
    assertEquals(360.0, helper.toCanvasY(1), 0.001);
  }

  @Test
  void toCanvasYNegative() {
    // by=-1 => 450 - (-1)*90 = 540
    assertEquals(540.0, helper.toCanvasY(-1), 0.001);
  }

  @Test
  void canvasToBoardAtOrigin() {
    Position pos = helper.canvasToBoard(450.0, 450.0);
    assertEquals(0, pos.x());
    assertEquals(0, pos.y());
  }

  @Test
  void canvasToBoardRoundTrip() {
    // Board (2, 3) -> canvas -> board should give back (2, 3)
    double cx = helper.toCanvasX(2);
    double cy = helper.toCanvasY(3);
    Position pos = helper.canvasToBoard(cx, cy);
    assertEquals(2, pos.x());
    assertEquals(3, pos.y());
  }

  @Test
  void canvasToBoardNegativeCoords() {
    double cx = helper.toCanvasX(-3);
    double cy = helper.toCanvasY(-2);
    Position pos = helper.canvasToBoard(cx, cy);
    assertEquals(-3, pos.x());
    assertEquals(-2, pos.y());
  }

  @Test
  void setViewOriginXUpdateOrigin() {
    helper.setViewOriginX(100.0);
    assertEquals(100.0, helper.getViewOriginX(), 0.001);
    assertEquals(100.0, helper.toCanvasX(0), 0.001);
  }

  @Test
  void setViewOriginYUpdateOrigin() {
    helper.setViewOriginY(200.0);
    assertEquals(200.0, helper.getViewOriginY(), 0.001);
    assertEquals(200.0, helper.toCanvasY(0), 0.001);
  }

  @Test
  void boardOriginOnCanvasReflectsSetters() {
    helper.setViewOriginX(100.0);
    helper.setViewOriginY(200.0);
    double[] origin = helper.boardOriginOnCanvas();
    assertEquals(100.0, origin[0], 0.001);
    assertEquals(200.0, origin[1], 0.001);
  }

  @Test
  void tileSizeConstant() {
    assertEquals(90, BoardCoordinateHelper.TILE_SIZE);
  }
}
