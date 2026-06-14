package fr.ubordeaux.pdp.carcassonne.view.gui;

import fr.ubordeaux.pdp.carcassonne.model.ITile;
import fr.ubordeaux.pdp.carcassonne.model.SideType;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

/**
 * Static utility for rendering Carcassonne tiles onto a JavaFX Canvas.
 *
 * <p>Coordinate convention: {@code (px, py)} is the top-left pixel of the tile, and tiles grow
 * right and down. Side {@code 0} is north, {@code 1} is east, {@code 2} is south, and {@code 3} is
 * west.
 */
@SuppressWarnings({
  "checkstyle:Indentation",
  "checkstyle:MagicNumber",
  "checkstyle:MethodLength",
  "checkstyle:CyclomaticComplexity"
})
public final class TileRenderer {

  // ── Terrain colors ──
  static final Color FIELD_COLOR = Color.rgb(100, 155, 60);
  static final Color CITY_COLOR = Color.rgb(195, 140, 55);
  static final Color ROAD_COLOR = Color.rgb(215, 195, 150);
  static final Color STREAM_COLOR = Color.rgb(70, 145, 215);

  // ── Accent colors ──
  private static final Color BORDER_COLOR = Color.rgb(50, 35, 15);
  private static final Color CITY_WALL_COLOR = Color.rgb(130, 85, 25);
  private static final Color ROAD_EDGE_COLOR = Color.rgb(170, 140, 90);
  private static final Color SHIELD_FILL = Color.rgb(35, 75, 170);
  private static final Color SHIELD_STROKE = Color.rgb(210, 190, 60);

  // ── Proportional constants (fraction of ts) ──
  private static final double TRI = 0.25; // city trapezoid depth
  private static final double INN = 0.18; // half-width of inner city edge
  private static final double SAG = 0.06; // Bezier sag for curved city edges
  private static final double HW = 0.13; // half-width of road/stream strip
  private static final double INSET = 0.15; // corner inset for disconnected city edges

  /** Utility class — do not instantiate. */
  private TileRenderer() {}

  /** Draw a tile at canvas position (px, py) with size ts x ts. */
  public static void drawTile(GraphicsContext gc, ITile tile, double px, double py, double ts) {
    drawBackground(gc, tile, px, py, ts);
    drawCityAreas(gc, tile, px, py, ts);
    drawRoadsOrStreams(gc, tile, px, py, ts);
    drawCityWalls(gc, tile, px, py, ts);
    drawRoadEdgeLines(gc, tile, px, py, ts);
    if (tile.hasBanner()) {
      drawBanner(gc, tile, px, py, ts);
    }
    if (tile.hasMonastery()) {
      drawMonastery(gc, px, py, ts);
    }
    drawBorder(gc, px, py, ts);
  }

  // ───────────────────── 1. Background ─────────────────────

  private static void drawBackground(
      GraphicsContext gc, ITile tile, double px, double py, double ts) {
    // Check if all 4 sides are the same type and all connected (full cover)
    SideType side0 = tile.getSide(0);
    boolean singleCover = side0 != SideType.FIELD;
    if (singleCover) {
      for (int s = 1; s < 4; s++) {
        if (tile.getSide(s) != side0 || !tile.areConnected(0, s)) {
          singleCover = false;
          break;
        }
      }
    }
    gc.setFill(singleCover ? colorFor(side0) : FIELD_COLOR);
    gc.fillRect(px, py, ts, ts);
  }

  // ───────────────────── 2. City areas (unified polygons) ─────────────────────

  private static void drawCityAreas(
      GraphicsContext gc, ITile tile, double px, double py, double ts) {
    boolean[] city = new boolean[4];
    for (int s = 0; s < 4; s++) {
      city[s] = tile.getSide(s) == SideType.CITY;
    }

    gc.setFill(CITY_COLOR);
    boolean[] visited = new boolean[4];

    for (int start = 0; start < 4; start++) {
      if (!city[start] || visited[start]) {
        continue;
      }
      // Flood-fill connected group
      int[] group = new int[4];
      int size = 0;
      group[size++] = start;
      visited[start] = true;
      for (int i = 0; i < size; i++) {
        for (int other = 0; other < 4; other++) {
          if (!visited[other] && city[other] && tile.areConnected(group[i], other)) {
            visited[other] = true;
            group[size++] = other;
          }
        }
      }

      switch (size) {
        case 1 -> drawIsolatedCity(gc, group[0], px, py, ts);
        case 2 -> {
          boolean opposite = Math.abs(group[0] - group[1]) == 2;
          if (opposite) {
            drawOppositeCities(gc, Math.min(group[0], group[1]), px, py, ts);
          } else {
            int first = Math.min(group[0], group[1]);
            int second = Math.max(group[0], group[1]);
            // Handle wrap: sides 3,0 → first=0,second=3 but corner is NW → use s=3
            int s = (first == 0 && second == 3) ? 3 : first;
            drawAdjacentCities(gc, s, px, py, ts);
          }
        }
        case 3 -> {
          boolean[] inGroup = new boolean[4];
          for (int i = 0; i < size; i++) {
            inGroup[group[i]] = true;
          }
          int missing = -1;
          for (int s = 0; s < 4; s++) {
            if (!inGroup[s]) {
              missing = s;
              break;
            }
          }
          drawThreeCities(gc, missing, px, py, ts);
        }
        default -> { }
      }
      // size 4: background already fills entire tile
    }
  }

  /** Single isolated city tongue with both corners inset. */
  private static void drawIsolatedCity(
      GraphicsContext gc, int side, double px, double py, double ts) {
    double cx = px + ts / 2;
    double cy = py + ts / 2;
    double tri = ts * TRI;
    double inn = ts * INN;
    double sag = ts * SAG;
    double ins = ts * INSET;

    gc.beginPath();
    switch (side) {
      case 0 -> {
        gc.moveTo(px + ins, py);
        gc.lineTo(px + ts - ins, py);
        gc.lineTo(cx + inn, py + tri);
        gc.quadraticCurveTo(cx, py + tri + sag, cx - inn, py + tri);
      }
      case 1 -> {
        gc.moveTo(px + ts, py + ins);
        gc.lineTo(px + ts, py + ts - ins);
        gc.lineTo(px + ts - tri, cy + inn);
        gc.quadraticCurveTo(px + ts - tri - sag, cy, px + ts - tri, cy - inn);
      }
      case 2 -> {
        gc.moveTo(px + ts - ins, py + ts);
        gc.lineTo(px + ins, py + ts);
        gc.lineTo(cx - inn, py + ts - tri);
        gc.quadraticCurveTo(cx, py + ts - tri - sag, cx + inn, py + ts - tri);
      }
      default -> {
        gc.moveTo(px, py + ts - ins);
        gc.lineTo(px, py + ins);
        gc.lineTo(px + tri, cy - inn);
        gc.quadraticCurveTo(px + tri + sag, cy, px + tri, cy + inn);
      }
    }
    gc.closePath();
    gc.fill();
  }

  /**
   * Two adjacent connected city sides forming a corner. Parameter s is the first side of the pair
   * (s, s+1): 0=NE corner, 1=SE, 2=SW, 3=NW.
   */
  private static void drawAdjacentCities(
      GraphicsContext gc, int s, double px, double py, double ts) {
    double cx = px + ts / 2;
    double cy = py + ts / 2;
    double tri = ts * TRI;
    double inn = ts * INN;
    double sag = ts * SAG;
    double ins = ts * INSET;

    gc.beginPath();
    switch (s) {
      case 0 -> { // N+E, NE corner
        gc.moveTo(px + ins, py);
        gc.lineTo(px + ts, py);
        gc.lineTo(px + ts, py + ts - ins);
        gc.lineTo(px + ts - tri, cy + inn);
        gc.quadraticCurveTo(px + ts - tri - sag, cy, px + ts - tri, cy - inn);
        gc.lineTo(cx + inn, py + tri);
        gc.quadraticCurveTo(cx, py + tri + sag, cx - inn, py + tri);
      }
      case 1 -> { // E+S, SE corner
        gc.moveTo(px + ts, py + ins);
        gc.lineTo(px + ts, py + ts);
        gc.lineTo(px + ins, py + ts);
        gc.lineTo(cx - inn, py + ts - tri);
        gc.quadraticCurveTo(cx, py + ts - tri - sag, cx + inn, py + ts - tri);
        gc.lineTo(px + ts - tri, cy + inn);
        gc.quadraticCurveTo(px + ts - tri - sag, cy, px + ts - tri, cy - inn);
      }
      case 2 -> { // S+W, SW corner
        gc.moveTo(px + ts - ins, py + ts);
        gc.lineTo(px, py + ts);
        gc.lineTo(px, py + ins);
        gc.lineTo(px + tri, cy - inn);
        gc.quadraticCurveTo(px + tri + sag, cy, px + tri, cy + inn);
        gc.lineTo(cx - inn, py + ts - tri);
        gc.quadraticCurveTo(cx, py + ts - tri - sag, cx + inn, py + ts - tri);
      }
      default -> { // W+N, NW corner
        gc.moveTo(px, py + ts - ins);
        gc.lineTo(px, py);
        gc.lineTo(px + ts - ins, py);
        gc.lineTo(cx + inn, py + tri);
        gc.quadraticCurveTo(cx, py + tri + sag, cx - inn, py + tri);
        gc.lineTo(px + tri, cy - inn);
        gc.quadraticCurveTo(px + tri + sag, cy, px + tri, cy + inn);
      }
    }
    gc.closePath();
    gc.fill();
  }

  /**
   * Two opposite connected city sides forming a bridge (hourglass shape). Parameter s is the
   * smaller side: 0 = N+S vertical, 1 = E+W horizontal.
   */
  private static void drawOppositeCities(
      GraphicsContext gc, int s, double px, double py, double ts) {
    double cx = px + ts / 2;
    double cy = py + ts / 2;
    double tri = ts * TRI;
    double inn = ts * INN;
    double ins = ts * INSET;

    gc.beginPath();
    if (s == 0) { // N+S vertical bridge
      gc.moveTo(px + ins, py);
      gc.lineTo(px + ts - ins, py);
      gc.lineTo(cx + inn, py + tri);
      gc.lineTo(cx + inn, py + ts - tri);
      gc.lineTo(px + ts - ins, py + ts);
      gc.lineTo(px + ins, py + ts);
      gc.lineTo(cx - inn, py + ts - tri);
      gc.lineTo(cx - inn, py + tri);
    } else { // E+W horizontal bridge
      gc.moveTo(px + ts, py + ins);
      gc.lineTo(px + ts, py + ts - ins);
      gc.lineTo(px + ts - tri, cy + inn);
      gc.lineTo(px + tri, cy + inn);
      gc.lineTo(px, py + ts - ins);
      gc.lineTo(px, py + ins);
      gc.lineTo(px + tri, cy - inn);
      gc.lineTo(px + ts - tri, cy - inn);
    }
    gc.closePath();
    gc.fill();
  }

  /**
   * Three connected city sides with one missing. The city polygon covers three edges with a curved
   * inner boundary on the missing side.
   */
  private static void drawThreeCities(
      GraphicsContext gc, int missing, double px, double py, double ts) {
    double cx = px + ts / 2;
    double cy = py + ts / 2;
    double tri = ts * TRI;
    double inn = ts * INN;
    double sag = ts * SAG;
    double ins = ts * INSET;

    gc.beginPath();
    switch (missing) {
      case 0 -> { // Missing N, group={E,S,W}
        gc.moveTo(px + ts, py + ins);
        gc.lineTo(px + ts, py + ts);
        gc.lineTo(px, py + ts);
        gc.lineTo(px, py + ins);
        gc.lineTo(cx - inn, py + tri);
        gc.quadraticCurveTo(cx, py + tri + sag, cx + inn, py + tri);
      }
      case 1 -> { // Missing E, group={N,S,W}
        gc.moveTo(px, py);
        gc.lineTo(px + ts - ins, py);
        gc.lineTo(cx + inn, py + tri);
        gc.quadraticCurveTo(cx + inn + sag, cy, cx + inn, py + ts - tri);
        gc.lineTo(px + ts - ins, py + ts);
        gc.lineTo(px, py + ts);
      }
      case 2 -> { // Missing S, group={N,E,W}
        gc.moveTo(px, py);
        gc.lineTo(px + ts, py);
        gc.lineTo(px + ts, py + ts - ins);
        gc.lineTo(cx + inn, py + ts - tri);
        gc.quadraticCurveTo(cx, py + ts - tri - sag, cx - inn, py + ts - tri);
        gc.lineTo(px, py + ts - ins);
      }
      default -> { // Missing W, group={N,E,S}
        gc.moveTo(px + ins, py);
        gc.lineTo(px + ts, py);
        gc.lineTo(px + ts, py + ts);
        gc.lineTo(px + ins, py + ts);
        gc.lineTo(cx - inn, py + ts - tri);
        gc.quadraticCurveTo(cx - inn - sag, cy, cx - inn, py + tri);
      }
    }
    gc.closePath();
    gc.fill();
  }

  // ───────────────────── 4. Roads / Streams ─────────────────────

  private static void drawRoadsOrStreams(
      GraphicsContext gc, ITile tile, double px, double py, double ts) {
    // Collect road/stream sides
    int[] roadSides = new int[4];
    int roadCount = 0;
    int[] streamSides = new int[4];
    int streamCount = 0;
    for (int s = 0; s < 4; s++) {
      if (tile.getSide(s) == SideType.ROAD) {
        roadSides[roadCount++] = s;
      } else if (tile.getSide(s) == SideType.STREAM) {
        streamSides[streamCount++] = s;
      }
    }
    if (roadCount > 0) {
      drawClassifiedStrips(gc, tile, roadSides, roadCount, ROAD_COLOR, px, py, ts);
    }
    if (streamCount > 0) {
      drawClassifiedStrips(gc, tile, streamSides, streamCount, STREAM_COLOR, px, py, ts);
    }
  }

  /**
   * Draws road or stream strips classified by count/connectivity: 1 side: dead-end to center; 2
   * opposite: straight through; 2 adjacent: curved; 3-4: strips to center + crossroad circle.
   */
  private static void drawClassifiedStrips(
      GraphicsContext gc,
      ITile tile,
      int[] sides,
      int count,
      Color color,
      double px,
      double py,
      double ts) {
    gc.setFill(color);
    double hw = ts * HW;
    double cx = px + ts / 2;
    double cy = py + ts / 2;

    switch (count) {
      case 1 -> // Dead-end: edge to center
          drawStraightStrip(gc, sides[0], px, py, ts, hw);
      case 2 -> {
        int s1 = sides[0];
        int s2 = sides[1];
        boolean opposite = (s1 + 2) % 4 == s2 || (s2 + 2) % 4 == s1;
        if (opposite && tile.areConnected(s1, s2)) {
          // Straight through-strip
          drawThroughStrip(gc, s1, px, py, ts, hw);
        } else if (!opposite && tile.areConnected(s1, s2)) {
          // Curved quarter-circle arc (adjacent connected)
          drawCurvedRoad(gc, s1, s2, color, px, py, ts, hw);
        } else {
          // Not connected or unusual: draw individual strips to center
          drawStraightStrip(gc, s1, px, py, ts, hw);
          drawStraightStrip(gc, s2, px, py, ts, hw);
        }
      }
      default -> {
        // 3 or 4 roads: all strips to center + crossroad circle
        for (int i = 0; i < count; i++) {
          drawStraightStrip(gc, sides[i], px, py, ts, hw);
        } // Crossroad circle at center
        double r = hw * 1.3;
        gc.fillOval(cx - r, cy - r, r * 2, r * 2);
      }
    }
  }

  /** Draws a straight strip from one edge to the tile center. */
  private static void drawStraightStrip(
      GraphicsContext gc, int side, double px, double py, double ts, double hw) {
    double cx = px + ts / 2;
    double cy = py + ts / 2;
    gc.fillRect(
        side == 1 ? cx - hw : side == 3 ? px : cx - hw,
        side == 0 ? py : side == 2 ? cy - hw : cy - hw,
        side == 1 || side == 3 ? ts / 2 + hw : hw * 2,
        side == 0 || side == 2 ? ts / 2 + hw : hw * 2);
  }

  /** Draws a straight through-strip across the whole tile (two opposite sides). */
  private static void drawThroughStrip(
      GraphicsContext gc, int s1, double px, double py, double ts, double hw) {
    double cx = px + ts / 2;
    double cy = py + ts / 2;
    boolean vertical = s1 == 0 || s1 == 2;
    if (vertical) {
      gc.fillRect(cx - hw, py, hw * 2, ts);
    } else {
      gc.fillRect(px, cy - hw, ts, hw * 2);
    }
  }

  /**
   * Draws a curved road (annular sector) between two adjacent sides. The curve pivots around their
   * shared corner.
   */
  private static void drawCurvedRoad(
      GraphicsContext gc, int s1, int s2, Color color, double px, double py, double ts, double hw) {
    // Normalize so a < b
    int a = Math.min(s1, s2);
    int b = Math.max(s1, s2);
    // Handle wrap-around: sides 0 and 3 share NW corner
    if (a == 0 && b == 3) {
      a = 3;
      b = 4; // treat as 3,4 for corner calc (NW)
    }

    // Determine the pivot corner
    double cornerX;
    double cornerY;
    double startAngle;
    // a,b pairs: 0,1=NE 1,2=SE 2,3=SW 3,4(0)=NW
    if (a == 0 && b == 1) {
      cornerX = px + ts;
      cornerY = py;
      startAngle = 180;
    } else if (a == 1 && b == 2) {
      cornerX = px + ts;
      cornerY = py + ts;
      startAngle = 90;
    } else if (a == 2 && b == 3) {
      cornerX = px;
      cornerY = py + ts;
      startAngle = 0;
    } else {
      // NW: sides 3 and 0
      cornerX = px;
      cornerY = py;
      startAngle = 270;
    }

    double outerRadius = ts / 2 + hw;
    double innerRadius = ts / 2 - hw;
    int segments = 16;

    gc.setFill(color);
    // Build the annular sector path
    double[] pointsX = new double[segments * 2 + 2];
    double[] pointsY = new double[segments * 2 + 2];

    // Outer arc (startAngle to startAngle+90)
    for (int i = 0; i <= segments; i++) {
      double angle = Math.toRadians(startAngle + 90.0 * i / segments);
      pointsX[i] = cornerX + outerRadius * Math.cos(angle);
      pointsY[i] = cornerY - outerRadius * Math.sin(angle);
    }
    // Inner arc (startAngle+90 back to startAngle)
    for (int i = 0; i <= segments; i++) {
      double angle = Math.toRadians(startAngle + 90.0 - 90.0 * i / segments);
      pointsX[segments + 1 + i] = cornerX + innerRadius * Math.cos(angle);
      pointsY[segments + 1 + i] = cornerY - innerRadius * Math.sin(angle);
    }
    gc.fillPolygon(pointsX, pointsY, pointsX.length);
  }

  // ───────────────────── 5. City wall strokes ─────────────────────

  private static void drawCityWalls(
      GraphicsContext gc, ITile tile, double px, double py, double ts) {
    gc.setStroke(CITY_WALL_COLOR);
    gc.setLineWidth(Math.max(1.0, ts * 0.02));

    for (int side = 0; side < 4; side++) {
      if (tile.getSide(side) != SideType.CITY) {
        continue;
      }
      // Skip wall if connected to any other city side
      boolean connectedToOther = false;
      for (int other = 0; other < 4; other++) {
        if (other != side
            && tile.getSide(other) == SideType.CITY
            && tile.areConnected(side, other)) {
          connectedToOther = true;
          break;
        }
      }
      if (connectedToOther) {
        continue;
      }
      drawCityWallArc(gc, side, px, py, ts);
    }
  }

  /** Strokes the curved inner edge of a city sector. */
  private static void drawCityWallArc(
      GraphicsContext gc, int side, double px, double py, double ts) {
    double cx = px + ts / 2;
    double cy = py + ts / 2;
    double tri = ts * TRI;
    double inn = ts * INN;
    double sag = ts * SAG;

    gc.beginPath();
    switch (side) {
      case 0 -> {
        gc.moveTo(cx + inn, py + tri);
        gc.quadraticCurveTo(cx, py + tri + sag, cx - inn, py + tri);
      }
      case 1 -> {
        gc.moveTo(px + ts - tri, cy + inn);
        gc.quadraticCurveTo(px + ts - tri - sag, cy, px + ts - tri, cy - inn);
      }
      case 2 -> {
        gc.moveTo(cx - inn, py + ts - tri);
        gc.quadraticCurveTo(cx, py + ts - tri - sag, cx + inn, py + ts - tri);
      }
      default -> {
        gc.moveTo(px + tri, cy - inn);
        gc.quadraticCurveTo(px + tri + sag, cy, px + tri, cy + inn);
      }
    }
    gc.stroke();
  }

  // ───────────────────── 6. Road edge lines ─────────────────────

  private static void drawRoadEdgeLines(
      GraphicsContext gc, ITile tile, double px, double py, double ts) {
    gc.setStroke(ROAD_EDGE_COLOR);
    gc.setLineWidth(Math.max(0.8, ts * 0.015));

    int[] roadSides = new int[4];
    int roadCount = 0;
    for (int s = 0; s < 4; s++) {
      if (tile.getSide(s) == SideType.ROAD) {
        roadSides[roadCount++] = s;
      }
    }
    if (roadCount == 0) {
      return;
    }

    double hw = ts * HW;

    if (roadCount == 2) {
      int s1 = roadSides[0];
      int s2 = roadSides[1];
      boolean opposite = (s1 + 2) % 4 == s2 || (s2 + 2) % 4 == s1;
      if (opposite && tile.areConnected(s1, s2)) {
        // Through-strip edge lines
        drawThroughStripEdges(gc, s1, px, py, ts, hw);
        return;
      }
      if (!opposite && tile.areConnected(s1, s2)) {
        // Curved road edge lines
        drawCurvedRoadEdges(gc, s1, s2, px, py, ts, hw);
        return;
      }
    }

    // Default: straight strip edges for each road side
    for (int i = 0; i < roadCount; i++) {
      drawStraightStripEdges(gc, roadSides[i], px, py, ts, hw);
    }
  }

  private static void drawStraightStripEdges(
      GraphicsContext gc, int side, double px, double py, double ts, double hw) {
    double cx = px + ts / 2;
    double cy = py + ts / 2;
    switch (side) {
      case 0 -> {
        gc.strokeLine(cx - hw, py, cx - hw, cy);
        gc.strokeLine(cx + hw, py, cx + hw, cy);
      }
      case 1 -> {
        gc.strokeLine(cx, cy - hw, px + ts, cy - hw);
        gc.strokeLine(cx, cy + hw, px + ts, cy + hw);
      }
      case 2 -> {
        gc.strokeLine(cx - hw, cy, cx - hw, py + ts);
        gc.strokeLine(cx + hw, cy, cx + hw, py + ts);
      }
      default -> {
        gc.strokeLine(px, cy - hw, cx, cy - hw);
        gc.strokeLine(px, cy + hw, cx, cy + hw);
      }
    }
  }

  private static void drawThroughStripEdges(
      GraphicsContext gc, int s1, double px, double py, double ts, double hw) {
    double cx = px + ts / 2;
    double cy = py + ts / 2;
    boolean vertical = s1 == 0 || s1 == 2;
    if (vertical) {
      gc.strokeLine(cx - hw, py, cx - hw, py + ts);
      gc.strokeLine(cx + hw, py, cx + hw, py + ts);
    } else {
      gc.strokeLine(px, cy - hw, px + ts, cy - hw);
      gc.strokeLine(px, cy + hw, px + ts, cy + hw);
    }
  }

  private static void drawCurvedRoadEdges(
      GraphicsContext gc, int s1, int s2, double px, double py, double ts, double hw) {
    int a = Math.min(s1, s2);
    int b = Math.max(s1, s2);
    if (a == 0 && b == 3) {
      a = 3;
      b = 4;
    }

    double cornerX;
    double cornerY;
    double startAngle;
    if (a == 0 && b == 1) {
      cornerX = px + ts;
      cornerY = py;
      startAngle = 180;
    } else if (a == 1 && b == 2) {
      cornerX = px + ts;
      cornerY = py + ts;
      startAngle = 90;
    } else if (a == 2 && b == 3) {
      cornerX = px;
      cornerY = py + ts;
      startAngle = 0;
    } else {
      cornerX = px;
      cornerY = py;
      startAngle = 270;
    }

    double outerRadius = ts / 2 + hw;
    final double innerRadius = ts / 2 - hw;
    int segments = 16;

    // Outer edge arc
    gc.beginPath();
    for (int i = 0; i <= segments; i++) {
      double angle = Math.toRadians(startAngle + 90.0 * i / segments);
      double x = cornerX + outerRadius * Math.cos(angle);
      double y = cornerY - outerRadius * Math.sin(angle);
      if (i == 0) {
        gc.moveTo(x, y);
      } else {
        gc.lineTo(x, y);
      }
    }
    gc.stroke();

    // Inner edge arc
    gc.beginPath();
    for (int i = 0; i <= segments; i++) {
      double angle = Math.toRadians(startAngle + 90.0 * i / segments);
      double x = cornerX + innerRadius * Math.cos(angle);
      double y = cornerY - innerRadius * Math.sin(angle);
      if (i == 0) {
        gc.moveTo(x, y);
      } else {
        gc.lineTo(x, y);
      }
    }
    gc.stroke();
  }

  // ───────────────────── 7. Banner/Shield ─────────────────────

  private static void drawBanner(GraphicsContext gc, ITile tile, double px, double py, double ts) {
    // Position the shield at the centroid of the city area
    double bx = px + ts / 2;
    double by = py + ts / 2;

    // Shift toward the city mass
    int citySides = 0;
    double dx = 0;
    double dy = 0;
    for (int s = 0; s < 4; s++) {
      if (tile.getSide(s) == SideType.CITY) {
        citySides++;
        switch (s) {
          case 0 -> dy -= 1;
          case 1 -> dx += 1;
          case 2 -> dy += 1;
          default -> dx -= 1;
        }
      }
    }
    if (citySides > 0 && citySides < 4) {
      double shift = ts * 0.18;
      double len = Math.sqrt(dx * dx + dy * dy);
      if (len > 0) {
        bx += shift * dx / len;
        by += shift * dy / len;
      }
    }

    double sw = ts * 0.10;
    double sh = ts * 0.12;

    // Shield shape: rectangle with pointed bottom
    gc.setFill(SHIELD_FILL);
    gc.beginPath();
    gc.moveTo(bx - sw, by - sh);
    gc.lineTo(bx + sw, by - sh);
    gc.lineTo(bx + sw, by + sh * 0.3);
    gc.lineTo(bx, by + sh);
    gc.lineTo(bx - sw, by + sh * 0.3);
    gc.closePath();
    gc.fill();

    gc.setStroke(SHIELD_STROKE);
    gc.setLineWidth(Math.max(0.8, ts * 0.015));
    gc.beginPath();
    gc.moveTo(bx - sw, by - sh);
    gc.lineTo(bx + sw, by - sh);
    gc.lineTo(bx + sw, by + sh * 0.3);
    gc.lineTo(bx, by + sh);
    gc.lineTo(bx - sw, by + sh * 0.3);
    gc.closePath();
    gc.stroke();
  }

  // ───────────────────── 8. Monastery ─────────────────────

  private static void drawMonastery(GraphicsContext gc, double px, double py, double ts) {
    double cx = px + ts / 2;
    double cy = py + ts / 2;
    double bw = ts * 0.18; // building half-width
    double bh = ts * 0.12; // building half-height (body)
    double rh = ts * 0.10; // roof height

    // Building body (brown rectangle)
    gc.setFill(Color.rgb(160, 82, 45));
    gc.fillRect(cx - bw, cy - bh + rh * 0.3, bw * 2, bh * 2);

    // Roof (dark red triangle)
    gc.setFill(Color.rgb(140, 30, 30));
    gc.beginPath();
    gc.moveTo(cx - bw - ts * 0.04, cy - bh + rh * 0.3);
    gc.lineTo(cx + bw + ts * 0.04, cy - bh + rh * 0.3);
    gc.lineTo(cx, cy - bh - rh * 0.7);
    gc.closePath();
    gc.fill();

    // Door (dark arch)
    gc.setFill(Color.rgb(60, 30, 10));
    double dw = ts * 0.05;
    double dh = ts * 0.08;
    gc.fillRect(cx - dw, cy + bh * 2 + rh * 0.3 - bh * 2 + bh * 0.5, dw * 2, dh);

    // Cross on roof
    gc.setStroke(Color.rgb(220, 200, 50));
    gc.setLineWidth(Math.max(1.0, ts * 0.02));
    double crossY = cy - bh - rh * 0.7 - ts * 0.04;
    gc.strokeLine(cx, crossY - ts * 0.05, cx, crossY + ts * 0.03);
    gc.strokeLine(cx - ts * 0.03, crossY - ts * 0.02, cx + ts * 0.03, crossY - ts * 0.02);

    // Outline
    gc.setStroke(Color.rgb(80, 40, 20));
    gc.setLineWidth(Math.max(0.6, ts * 0.012));
    gc.strokeRect(cx - bw, cy - bh + rh * 0.3, bw * 2, bh * 2);
  }

  // ───────────────────── 9. Border ─────────────────────

  private static void drawBorder(GraphicsContext gc, double px, double py, double ts) {
    gc.setStroke(BORDER_COLOR);
    gc.setLineWidth(1.5);
    gc.strokeRect(px + 0.75, py + 0.75, ts - 1.5, ts - 1.5);
  }

  // ───────────────────── Utilities ─────────────────────

  /** Returns the color for a terrain type. */
  static Color colorFor(SideType type) {
    return switch (type) {
      case CITY -> CITY_COLOR;
      case FIELD -> FIELD_COLOR;
      case ROAD -> ROAD_COLOR;
      case STREAM -> STREAM_COLOR;
    };
  }

  /** Draw a meeple disc for a player at segment (side, param) on the tile at (px, py). */
  public static void drawMeeple(
      GraphicsContext gc, int side, int param, double px, double py, double ts, Color playerColor) {
    double[] pos = meepleCenter(side, param, px, py, ts);
    double r = ts * 0.11;
    gc.setFill(playerColor);
    gc.fillOval(pos[0] - r, pos[1] - r, r * 2, r * 2);
    gc.setStroke(Color.BLACK);
    gc.setLineWidth(1.2);
    gc.strokeOval(pos[0] - r, pos[1] - r, r * 2, r * 2);
  }

  /**
   * Returns the pixel centre for a meeple at the given segment.
   *
   * <p>The tile's top-left corner is {@code (px, py)} and its size is {@code ts}.
   *
   * <p>Segment layout:
   *
   * <pre>
   *  (0,0)NW -- (0,1)N  -- (0,2)NE
   *  (3,1)W  --  center -- (1,1)E
   *  (2,2)SW -- (2,1)S  -- (2,0)SE
   * </pre>
   *
   * <p>Corners are shared: NW=(0,0)=(3,2), NE=(0,2)=(1,0), SE=(1,2)=(2,0), SW=(2,2)=(3,0).
   */
  public static double[] meepleCenter(int side, int param, double px, double py, double ts) {
    double m = ts * 0.5;
    double eo = ts * 0.2;
    double co = ts * 0.2;

    if (side == 4) {
      return new double[] {px + m, py + m};
    }

    if (param == 1) {
      return switch (side) {
        case 0 -> new double[] {px + m, py + eo};
        case 1 -> new double[] {px + ts - eo, py + m};
        case 2 -> new double[] {px + m, py + ts - eo};
        default -> new double[] {px + eo, py + m};
      };
    }

    boolean northWestCorner = (side == 0 && param == 0) || (side == 3 && param == 2);
    boolean northEastCorner = (side == 0 && param == 2) || (side == 1 && param == 0);
    boolean southEastCorner = (side == 1 && param == 2) || (side == 2 && param == 0);

    if (northWestCorner) {
      return new double[] {px + co, py + co};
    }
    if (northEastCorner) {
      return new double[] {px + ts - co, py + co};
    }
    if (southEastCorner) {
      return new double[] {px + ts - co, py + ts - co};
    }
    return new double[] {px + co, py + ts - co}; // SW
  }
}
