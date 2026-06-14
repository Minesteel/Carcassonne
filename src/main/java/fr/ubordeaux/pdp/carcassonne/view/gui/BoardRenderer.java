package fr.ubordeaux.pdp.carcassonne.view.gui;

import fr.ubordeaux.pdp.carcassonne.model.IBoard;
import fr.ubordeaux.pdp.carcassonne.model.IGameEngine;
import fr.ubordeaux.pdp.carcassonne.model.IPlayer;
import fr.ubordeaux.pdp.carcassonne.model.ITile;
import fr.ubordeaux.pdp.carcassonne.model.Position;
import fr.ubordeaux.pdp.carcassonne.model.TileSegment;
import fr.ubordeaux.pdp.carcassonne.model.TurnPhase;
import java.util.Map;
import java.util.Set;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;

/** Renders the Carcassonne board onto a JavaFX Canvas. */
public class BoardRenderer {

  private static final Color[] PLAYER_PALETTE = {
    Color.RED, Color.DEEPSKYBLUE, Color.GOLD, Color.LIMEGREEN, Color.PURPLE, Color.SIENNA
  };

  private final Canvas canvas;
  private final Pane pane;
  private final BoardCoordinateHelper coords;

  BoardRenderer(Canvas canvas, Pane pane, BoardCoordinateHelper coords) {
    this.canvas = canvas;
    this.pane = pane;
    this.coords = coords;
  }

  /**
   * Redraws the full board from the current engine state.
   *
   * @param engine the game engine
   * @param phase current turn phase
   * @param phaseTile tile in play
   * @param meepleAreaPos position of just-placed tile for meeple phase
   * @param validPositions valid placement positions
   * @param hoverPos hovered board position
   * @param hoverMeeple hovered meeple zone index
   */
  void render(
      IGameEngine engine,
      TurnPhase phase,
      ITile phaseTile,
      Position meepleAreaPos,
      Set<Position> validPositions,
      Position hoverPos,
      int hoverMeeple,
      Position hintPos) {
    if (engine == null) {
      drawEmptyGrid();
      return;
    }

    final int ts = BoardCoordinateHelper.TILE_SIZE;
    IBoard board = engine.getBoard();
    Map<Position, ITile> tiles = board.getTilesByPosition();

    int minBx = 0;
    int maxBx = 0;
    int minBy = 0;
    int maxBy = 0;
    for (Position p : tiles.keySet()) {
      minBx = Math.min(minBx, p.x());
      maxBx = Math.max(maxBx, p.x());
      minBy = Math.min(minBy, p.y());
      maxBy = Math.max(maxBy, p.y());
    }
    for (Position p : validPositions) {
      minBx = Math.min(minBx, p.x());
      maxBx = Math.max(maxBx, p.x());
      minBy = Math.min(minBy, p.y());
      maxBy = Math.max(maxBy, p.y());
    }
    if (meepleAreaPos != null) {
      minBx = Math.min(minBx, meepleAreaPos.x());
      maxBx = Math.max(maxBx, meepleAreaPos.x());
      minBy = Math.min(minBy, meepleAreaPos.y());
      maxBy = Math.max(maxBy, meepleAreaPos.y());
    }

    minBx -= BoardCoordinateHelper.MARGIN;
    maxBx += BoardCoordinateHelper.MARGIN;
    minBy -= BoardCoordinateHelper.MARGIN;
    maxBy += BoardCoordinateHelper.MARGIN;

    int cols = maxBx - minBx + 1;
    int rows = maxBy - minBy + 1;
    double newW = cols * ts;
    double newH = rows * ts;

    coords.setViewOriginX(-minBx * (double) ts);
    coords.setViewOriginY(maxBy * (double) ts);

    resizeCanvas(newW, newH);

    GraphicsContext gc = canvas.getGraphicsContext2D();
    gc.setFill(Color.rgb(50, 80, 50));
    gc.fillRect(0, 0, newW, newH);

    gc.setStroke(Color.rgb(55, 88, 55));
    gc.setLineWidth(0.5);
    for (int col = 0; col <= cols; col++) {
      gc.strokeLine(col * ts, 0, col * ts, newH);
    }
    for (int row = 0; row <= rows; row++) {
      gc.strokeLine(0, row * ts, newW, row * ts);
    }

    if (phase == TurnPhase.AWAIT_PLACE) {
      for (Position vp : validPositions) {
        double px = coords.toCanvasX(vp.x());
        double py = coords.toCanvasY(vp.y());
        gc.setFill(Color.rgb(255, 255, 80, 0.20));
        gc.fillRect(px, py, ts, ts);
        gc.setStroke(Color.rgb(255, 230, 0, 0.80));
        gc.setLineWidth(2.0);
        gc.strokeRect(px + 1, py + 1, ts - 2, ts - 2);
      }
    }

    if (phase == TurnPhase.AWAIT_PLACE && hintPos != null) {
      double px = coords.toCanvasX(hintPos.x());
      double py = coords.toCanvasY(hintPos.y());
      gc.setFill(Color.rgb(80, 255, 80, 0.35));
      gc.fillRect(px, py, ts, ts);
      gc.setStroke(Color.rgb(0, 220, 0, 0.95));
      gc.setLineWidth(3.0);
      gc.strokeRect(px + 1, py + 1, ts - 2, ts - 2);
    }

    if (phase == TurnPhase.AWAIT_PLACE
        && hoverPos != null
        && validPositions.contains(hoverPos)
        && phaseTile != null) {
      gc.save();
      gc.setGlobalAlpha(0.60);
      TileRenderer.drawTile(
          gc, phaseTile, coords.toCanvasX(hoverPos.x()), coords.toCanvasY(hoverPos.y()), ts);
      gc.restore();
    }

    for (Map.Entry<Position, ITile> e : tiles.entrySet()) {
      TileRenderer.drawTile(
          gc, e.getValue(), coords.toCanvasX(e.getKey().x()), coords.toCanvasY(e.getKey().y()), ts);
    }

    Map<TileSegment, IPlayer> meeples = board.getMeeples();
    for (Map.Entry<TileSegment, IPlayer> e : meeples.entrySet()) {
      TileSegment seg = e.getKey();
      Position pos = board.getTilePositionsById().get(seg.tileId());
      if (pos == null) {
        continue;
      }
      TileRenderer.drawMeeple(
          gc,
          seg.side(),
          seg.param(),
          coords.toCanvasX(pos.x()),
          coords.toCanvasY(pos.y()),
          ts,
          playerColor(engine, e.getValue()));
    }

    if (phase == TurnPhase.AWAIT_MEEPLE && meepleAreaPos != null && phaseTile != null) {
      MeepleZoneHelper.renderMeepleZones(
          gc,
          phaseTile,
          coords.toCanvasX(meepleAreaPos.x()),
          coords.toCanvasY(meepleAreaPos.y()),
          engine,
          hoverMeeple);
    }
  }

  /** Draws an empty green grid at the initial canvas size. */
  void drawEmptyGrid() {
    int ts = BoardCoordinateHelper.TILE_SIZE;
    int initSz = BoardCoordinateHelper.INITIAL_DIM * ts;
    resizeCanvas(initSz, initSz);
    coords.setViewOriginX((BoardCoordinateHelper.INITIAL_DIM / 2.0) * ts);
    coords.setViewOriginY((BoardCoordinateHelper.INITIAL_DIM / 2.0) * ts);
    GraphicsContext gc = canvas.getGraphicsContext2D();
    gc.setFill(Color.rgb(50, 80, 50));
    gc.fillRect(0, 0, initSz, initSz);
    gc.setStroke(Color.rgb(55, 88, 55));
    gc.setLineWidth(0.5);
    for (int i = 0; i <= BoardCoordinateHelper.INITIAL_DIM; i++) {
      gc.strokeLine(i * ts, 0, i * ts, initSz);
      gc.strokeLine(0, i * ts, initSz, i * ts);
    }
    gc.setStroke(Color.rgb(200, 200, 100, 0.5));
    gc.setLineWidth(2.0);
    double cx = coords.toCanvasX(0);
    double cy = coords.toCanvasY(0);
    gc.strokeRect(cx, cy, ts, ts);
  }

  /** Returns the display color for a player. */
  static Color playerColor(IGameEngine engine, IPlayer player) {
    for (int i = 0; i < engine.getPlayerCount(); i++) {
      if (engine.getPlayer(i) == player) {
        return PLAYER_PALETTE[i % PLAYER_PALETTE.length];
      }
    }
    return Color.WHITE;
  }

  private void resizeCanvas(double w, double h) {
    if ((int) canvas.getWidth() != (int) w || (int) canvas.getHeight() != (int) h) {
      canvas.setWidth(w);
      canvas.setHeight(h);
      pane.setMinSize(w, h);
      pane.setPrefSize(w, h);
    }
  }
}
