package fr.ubordeaux.pdp.carcassonne.view.gui;

import fr.ubordeaux.pdp.carcassonne.model.IGameEngine;
import fr.ubordeaux.pdp.carcassonne.model.IPlayer;
import fr.ubordeaux.pdp.carcassonne.model.ITile;
import fr.ubordeaux.pdp.carcassonne.model.SideType;
import fr.ubordeaux.pdp.carcassonne.model.TileSegment;
import fr.ubordeaux.pdp.carcassonne.model.TileSegmentHelper;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.TextAlignment;

/** Handles meeple zone geometry, hit-testing, and rendering on the board. */
@SuppressWarnings({"checkstyle:Indentation", "checkstyle:MagicNumber"})
public class MeepleZoneHelper {

  /** Standard 8 meeple zones (side, param) for non-monastery placement. */
  static final int[][] ZONES = {{0, 0}, {0, 1}, {0, 2}, {1, 1}, {2, 0}, {2, 1}, {2, 2}, {3, 1}};

  /**
   * Returns [rectX, rectY, rectW, rectH] for a meeple zone. The tile is divided into a uniform 3x3
   * grid; each zone occupies one cell.
   */
  static double[] zoneBounds(int side, int param, double px, double py) {
    double c = BoardCoordinateHelper.TILE_SIZE / 3.0;
    int col;
    int row;
    if (side == 4) {
      col = 1;
      row = 1;
    } else if (param == 1) {
      switch (side) {
        case 0 -> col = 1;
        case 1 -> col = 2;
        case 2 -> col = 1;
        default -> col = 0;
      }
      switch (side) {
        case 0 -> row = 0;
        case 1 -> row = 1;
        case 2 -> row = 2;
        default -> row = 1;
      }
    } else if (side < 4) {
      boolean nw = (side == 0 && param == 0) || (side == 3 && param == 2);
      boolean ne = (side == 0 && param == 2) || (side == 1 && param == 0);
      boolean se = (side == 1 && param == 2) || (side == 2 && param == 0);
      if (nw) {
        col = 0;
        row = 0;
      } else if (ne) {
        col = 2;
        row = 0;
      } else if (se) {
        col = 2;
        row = 2;
      } else {
        col = 0;
        row = 2;
      }
    } else {
      col = 1;
      row = 1;
    }
    return new double[] {px + col * c, py + row * c, c, c};
  }

  /**
   * Hit-test: returns side*3+param of the zone under (lx, ly), or -1. Monastery = 12.
   *
   * @param lx local X within the tile
   * @param ly local Y within the tile
   * @param phaseTile the tile being tested
   * @return zone index or -1
   */
  static int hitZone(double lx, double ly, ITile phaseTile) {
    if (phaseTile != null && phaseTile.hasMonastery()) {
      double[] b = zoneBounds(4, 0, 0, 0);
      if (lx >= b[0] && lx < b[0] + b[2] && ly >= b[1] && ly < b[1] + b[3]) {
        return 12;
      }
    }
    for (int[] z : ZONES) {
      double[] b = zoneBounds(z[0], z[1], 0, 0);
      if (lx >= b[0] && lx < b[0] + b[2] && ly >= b[1] && ly < b[1] + b[3]) {
        return z[0] * 3 + z[1];
      }
    }
    return -1;
  }

  /**
   * Returns the terrain type for a segment (side, param) on the given tile. param=1 (center of
   * edge) returns the side's terrain type. param=0,2 (corners) are CITY only when both flanking
   * sides are CITY and form the same connected city; otherwise FIELD. side=4 (monastery) returns
   * null.
   */
  static SideType terrainForSegment(ITile tile, int side, int param) {
    if (side == 4) {
      return null; // monastery
    }
    if (param == 1) {
      return tile.getSide(side);
    }
    // Corner: CITY only if both sides meeting at this corner are CITY and
    // connected.
    int adjacentSide = (param == 0) ? (side + 3) % 4 : (side + 1) % 4;
    if (tile.getSide(side) == SideType.CITY
        && tile.getSide(adjacentSide) == SideType.CITY
        && tile.areConnected(side, adjacentSide)) {
      return SideType.CITY;
    }
    return SideType.FIELD;
  }

  /**
   * Draws the 8 clickable meeple zones on the just-placed tile.
   *
   * @param gc graphics context
   * @param tile the placed tile
   * @param px canvas X of the tile
   * @param py canvas Y of the tile
   * @param engine the game engine
   * @param hoverMeeple the currently hovered zone index (-1 if none)
   */
  static void renderMeepleZones(
      GraphicsContext gc, ITile tile, double px, double py, IGameEngine engine, int hoverMeeple) {
    gc.setStroke(Color.YELLOW);
    gc.setLineWidth(3.0);
    int ts = BoardCoordinateHelper.TILE_SIZE;
    gc.strokeRect(px + 1, py + 1, ts - 2, ts - 2);

    IPlayer current = engine.whoseTurn();
    for (int[] z : ZONES) {
      int side = z[0];
      int param = z[1];
      TileSegment seg = TileSegmentHelper.canonicalCorner(tile, tile.getId(), side, param);
      boolean valid = current.hasMeeples() && engine.getBoard().isValidMeeple(seg, current);
      boolean hover = hoverMeeple == side * 3 + param;
      SideType terrain = terrainForSegment(tile, side, param);
      drawZone(gc, zoneBounds(side, param, px, py), valid, hover, terrain);
    }

    if (tile.hasMonastery()) {
      TileSegment monSeg = new TileSegment(tile.getId(), 4, 0);
      boolean valid = current.hasMeeples() && engine.getBoard().isValidMeeple(monSeg, current);
      boolean hover = hoverMeeple == 12;
      drawZone(gc, zoneBounds(4, 0, px, py), valid, hover, null);
    }
  }

  private static void drawZone(
      GraphicsContext gc, double[] b, boolean valid, boolean hover, SideType terrain) {
    Color baseColor = terrainTint(terrain);
    Color fill;
    if (hover && valid) {
      fill = Color.color(baseColor.getRed(), baseColor.getGreen(), baseColor.getBlue(), 0.55);
    } else if (hover) {
      fill = Color.rgb(255, 80, 80, 0.55);
    } else if (valid) {
      fill = Color.color(baseColor.getRed(), baseColor.getGreen(), baseColor.getBlue(), 0.25);
    } else {
      fill = Color.rgb(255, 80, 80, 0.12);
    }
    gc.setFill(fill);
    gc.fillRect(b[0], b[1], b[2], b[3]);
    gc.setStroke(
        valid
            ? Color.color(baseColor.getRed(), baseColor.getGreen(), baseColor.getBlue(), 0.75)
            : Color.rgb(200, 80, 80, 0.50));
    gc.setLineWidth(1.0);
    gc.strokeRect(b[0], b[1], b[2], b[3]);

    // Terrain label letter in corner
    String label = terrainLabel(terrain);
    if (label != null) {
      gc.setFont(Font.font("monospace", Math.max(8, b[2] * 0.35)));
      gc.setTextAlign(TextAlignment.LEFT);
      gc.setFill(Color.color(1, 1, 1, 0.75));
      gc.fillText(label, b[0] + 2, b[1] + b[3] - 2);
    }
  }

  /** Returns a bright tint color for the given terrain type (used for zone overlays). */
  private static Color terrainTint(SideType terrain) {
    if (terrain == null) {
      // Monastery: warm amber tint
      return Color.rgb(220, 170, 80);
    }
    return switch (terrain) {
      case CITY -> Color.rgb(230, 180, 60);
      case ROAD -> Color.rgb(220, 200, 160);
      case FIELD -> Color.rgb(80, 220, 80);
      case STREAM -> Color.rgb(80, 180, 240);
    };
  }

  /** Returns a short label letter for the terrain type, or null for field. */
  private static String terrainLabel(SideType terrain) {
    if (terrain == null) {
      return "M";
    }
    return switch (terrain) {
      case CITY -> "C";
      case ROAD -> "R";
      case FIELD -> "F";
      case STREAM -> "S";
    };
  }
}
