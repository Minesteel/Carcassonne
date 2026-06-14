package fr.ubordeaux.pdp.carcassonne.view.gui;

import fr.ubordeaux.pdp.carcassonne.model.Position;

/**
 * Converts between board coordinates and canvas pixel coordinates.
 *
 * <p>Board position (bx, by): x increases East, y increases North. Canvas pixel (cx, cy): cx =
 * viewOriginX + bx*TILE_SIZE, cy = viewOriginY - by*TILE_SIZE (y inverted).
 */
public class BoardCoordinateHelper {

  static final int TILE_SIZE = 90;
  static final int MARGIN = 5;
  static final int INITIAL_DIM = 10;

  private double viewOriginX;
  private double viewOriginY;

  /** Creates a helper with default origin at the center of an initial-size canvas. */
  BoardCoordinateHelper() {
    this.viewOriginX = (INITIAL_DIM / 2.0) * TILE_SIZE;
    this.viewOriginY = (INITIAL_DIM / 2.0) * TILE_SIZE;
  }

  /** Board bx to canvas pixel X (tile top-left). */
  double toCanvasX(int bx) {
    return viewOriginX + (double) bx * TILE_SIZE;
  }

  /** Board by to canvas pixel Y (tile top-left). Y is inverted. */
  double toCanvasY(int by) {
    return viewOriginY - (double) by * TILE_SIZE;
  }

  /** Canvas coordinate to board position. */
  Position canvasToBoard(double cx, double cy) {
    int bx = (int) Math.floor((cx - viewOriginX) / (double) TILE_SIZE);
    int by = -(int) Math.floor((cy - viewOriginY) / (double) TILE_SIZE);
    return new Position(bx, by);
  }

  /**
   * Returns the canvas pixel (top-left of tile) at board position (0,0).
   *
   * @return [x, y] array
   */
  double[] boardOriginOnCanvas() {
    return new double[] {viewOriginX, viewOriginY};
  }

  double getViewOriginX() {
    return viewOriginX;
  }

  void setViewOriginX(double viewOriginX) {
    this.viewOriginX = viewOriginX;
  }

  double getViewOriginY() {
    return viewOriginY;
  }

  void setViewOriginY(double viewOriginY) {
    this.viewOriginY = viewOriginY;
  }
}
