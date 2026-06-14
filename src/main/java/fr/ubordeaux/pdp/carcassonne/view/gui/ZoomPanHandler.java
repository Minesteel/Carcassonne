package fr.ubordeaux.pdp.carcassonne.view.gui;

import javafx.application.Platform;
import javafx.scene.Group;
import javafx.scene.input.ScrollEvent;
import javafx.scene.layout.Pane;
import javafx.scene.transform.Scale;
import javafx.scene.transform.Translate;

/**
 * Handles zoom and pan gestures for the board viewport. The board group is transformed via {@link
 * Scale} and {@link Translate}, keeping the point under the cursor fixed during zoom.
 */
class ZoomPanHandler {

  private static final double MIN_ZOOM = 0.12;
  private static final double MAX_ZOOM = 3.0;

  private final GameBoardPane boardPane;
  private final Pane viewContainer;
  private final Scale boardScale;
  private final Translate boardTranslate;

  private double zoom = 1.0;
  private double panX = 0;
  private double panY = 0;
  private double dragAnchorX;
  private double dragAnchorY;
  private double dragStartPanX;
  private double dragStartPanY;

  ZoomPanHandler(
      GameBoardPane boardPane,
      Pane viewContainer,
      Group boardGroup,
      Scale boardScale,
      Translate boardTranslate) {
    this.boardPane = boardPane;
    this.viewContainer = viewContainer;
    this.boardScale = boardScale;
    this.boardTranslate = boardTranslate;

    viewContainer.setOnScroll(this::handleZoom);

    boardGroup.setOnMousePressed(
        e -> {
          if (e.isSecondaryButtonDown()) {
            dragAnchorX = e.getSceneX();
            dragAnchorY = e.getSceneY();
            dragStartPanX = panX;
            dragStartPanY = panY;
            e.consume();
          }
        });
    boardGroup.setOnMouseDragged(
        e -> {
          if (e.isSecondaryButtonDown()) {
            panX = dragStartPanX + (e.getSceneX() - dragAnchorX);
            panY = dragStartPanY + (e.getSceneY() - dragAnchorY);
            applyTransform();
            e.consume();
          }
        });
  }

  /** Zoom around the cursor, keeping the point under the mouse fixed. */
  void handleZoom(ScrollEvent e) {
    double dy = e.getDeltaY();
    if (dy == 0.0) {
      dy = -e.getTextDeltaY();
    }
    if (dy == 0.0) {
      return;
    }
    double factor = dy > 0.0 ? 1.15 : 1.0 / 1.15;
    double newZoom = Math.max(MIN_ZOOM, Math.min(MAX_ZOOM, zoom * factor));
    double ratio = newZoom / zoom;
    double mx = e.getX();
    double my = e.getY();
    panX = mx - ratio * (mx - panX);
    panY = my - ratio * (my - panY);
    zoom = newZoom;
    applyTransform();
    e.consume();
  }

  /** Applies the current zoom/pan to the board transform objects. */
  void applyTransform() {
    boardTranslate.setX(panX);
    boardTranslate.setY(panY);
    boardScale.setX(zoom);
    boardScale.setY(zoom);
  }

  /** Center the viewport on board coordinate (bx, by). */
  void centerOnBoard(int bx, int by) {
    Platform.runLater(
        () -> {
          double cx = boardPane.toCanvasX(bx) + BoardCoordinateHelper.TILE_SIZE / 2.0;
          double cy = boardPane.toCanvasY(by) + BoardCoordinateHelper.TILE_SIZE / 2.0;
          double vw = viewContainer.getWidth();
          double vh = viewContainer.getHeight();
          if (vw > 0 && vh > 0) {
            panX = vw / 2.0 - zoom * cx;
            panY = vh / 2.0 - zoom * cy;
            applyTransform();
          }
        });
  }

  /** Scrolls the viewport to the board origin (0, 0). */
  void scrollToCenter() {
    centerOnBoard(0, 0);
  }

  /** Center the viewport on a placed board position. */
  void scrollToPosition(fr.ubordeaux.pdp.carcassonne.model.Position pos) {
    centerOnBoard(pos.x(), pos.y());
  }
}
