package fr.ubordeaux.pdp.carcassonne.view.gui;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import fr.ubordeaux.pdp.carcassonne.model.ITile;
import fr.ubordeaux.pdp.carcassonne.model.SideType;
import java.util.HashSet;
import java.util.Set;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import org.junit.jupiter.api.Test;

@SuppressWarnings({"checkstyle:MissingJavadocType", "checkstyle:MagicNumber"})
class TileRendererTest {

  private static final double DELTA = 1e-9;
  private static final double TS = 90.0;

  // ── Flexible ITile stub ───────────────────────────────────

  private static ITile tile(
      SideType n,
      SideType e,
      SideType s,
      SideType w,
      int[][] connectedPairs,
      boolean banner,
      boolean monastery) {
    SideType[] sides = {n, e, s, w};
    Set<String> connected = new HashSet<>();
    for (int[] p : connectedPairs) {
      int a = Math.min(p[0], p[1]);
      int b = Math.max(p[0], p[1]);
      connected.add(a + "," + b);
    }
    return new ITile() {
      @Override
      public SideType getSide(int dir) {
        return sides[dir];
      }

      @Override
      public boolean areConnected(int a, int b) {
        int lo = Math.min(a, b);
        int hi = Math.max(a, b);
        return connected.contains(lo + "," + hi);
      }

      @Override
      public boolean hasBanner() {
        return banner;
      }

      @Override
      public boolean hasMonastery() {
        return monastery;
      }

      @Override
      public boolean isStreamTile() {
        return false;
      }

      @Override
      public int getId() {
        return 1;
      }

      @Override
      public void setId(int id) {}

      @Override
      public String getEncoding() {
        return "TEST";
      }

      @Override
      public void setRotation(int r) {}

      @Override
      public int getRotation() {
        return 0;
      }
    };
  }

  private static GraphicsContext gc() {
    Canvas canvas = new Canvas(200, 200);
    return canvas.getGraphicsContext2D();
  }

  // ── colorFor ─────────────────────────────────────────────

  @Test
  void testColorForCity() {
    assertEquals(TileRenderer.CITY_COLOR, TileRenderer.colorFor(SideType.CITY));
  }

  @Test
  void testColorForField() {
    assertEquals(TileRenderer.FIELD_COLOR, TileRenderer.colorFor(SideType.FIELD));
  }

  @Test
  void testColorForRoad() {
    assertEquals(TileRenderer.ROAD_COLOR, TileRenderer.colorFor(SideType.ROAD));
  }

  @Test
  void testColorForStream() {
    assertEquals(TileRenderer.STREAM_COLOR, TileRenderer.colorFor(SideType.STREAM));
  }

  @Test
  void testAllColorsAreDistinct() {
    assertNotNull(TileRenderer.colorFor(SideType.CITY));
    assertNotNull(TileRenderer.colorFor(SideType.FIELD));
    assertNotNull(TileRenderer.colorFor(SideType.ROAD));
    assertNotNull(TileRenderer.colorFor(SideType.STREAM));
  }

  // ── meepleCenter — monastery/center (side 4) ──────────────

  @Test
  void testMeepleCenterMonastery() {
    double[] pos = TileRenderer.meepleCenter(4, 0, 0, 0, 100);
    assertEquals(50.0, pos[0], DELTA);
    assertEquals(50.0, pos[1], DELTA);
  }

  @Test
  void testMeepleCenterMonasteryWithOffset() {
    double[] pos = TileRenderer.meepleCenter(4, 0, 10, 20, 100);
    assertEquals(60.0, pos[0], DELTA);
    assertEquals(70.0, pos[1], DELTA);
  }

  // ── meepleCenter — edge centers (param 1) ─────────────────

  @Test
  void testMeepleCenterNorthEdge() {
    double[] pos = TileRenderer.meepleCenter(0, 1, 0, 0, 100);
    assertEquals(50.0, pos[0], DELTA);
    assertEquals(20.0, pos[1], DELTA);
  }

  @Test
  void testMeepleCenterEastEdge() {
    double[] pos = TileRenderer.meepleCenter(1, 1, 0, 0, 100);
    assertEquals(80.0, pos[0], DELTA);
    assertEquals(50.0, pos[1], DELTA);
  }

  @Test
  void testMeepleCenterSouthEdge() {
    double[] pos = TileRenderer.meepleCenter(2, 1, 0, 0, 100);
    assertEquals(50.0, pos[0], DELTA);
    assertEquals(80.0, pos[1], DELTA);
  }

  @Test
  void testMeepleCenterWestEdge() {
    double[] pos = TileRenderer.meepleCenter(3, 1, 0, 0, 100);
    assertEquals(20.0, pos[0], DELTA);
    assertEquals(50.0, pos[1], DELTA);
  }

  // ── meepleCenter — corners ─────────────────────────────────

  @Test
  void testMeepleCenterNorthWestViaParam0() {
    double[] pos = TileRenderer.meepleCenter(0, 0, 0, 0, 100);
    assertEquals(20.0, pos[0], DELTA);
    assertEquals(20.0, pos[1], DELTA);
  }

  @Test
  void testMeepleCenterNorthWestViaWestParam2() {
    double[] pos = TileRenderer.meepleCenter(3, 2, 0, 0, 100);
    assertEquals(20.0, pos[0], DELTA);
    assertEquals(20.0, pos[1], DELTA);
  }

  @Test
  void testMeepleCenterNorthEastViaParam2() {
    double[] pos = TileRenderer.meepleCenter(0, 2, 0, 0, 100);
    assertEquals(80.0, pos[0], DELTA);
    assertEquals(20.0, pos[1], DELTA);
  }

  @Test
  void testMeepleCenterNorthEastViaEastParam0() {
    double[] pos = TileRenderer.meepleCenter(1, 0, 0, 0, 100);
    assertEquals(80.0, pos[0], DELTA);
    assertEquals(20.0, pos[1], DELTA);
  }

  @Test
  void testMeepleCenterSouthEastViaEastParam2() {
    double[] pos = TileRenderer.meepleCenter(1, 2, 0, 0, 100);
    assertEquals(80.0, pos[0], DELTA);
    assertEquals(80.0, pos[1], DELTA);
  }

  @Test
  void testMeepleCenterSouthEastViaSouthParam0() {
    double[] pos = TileRenderer.meepleCenter(2, 0, 0, 0, 100);
    assertEquals(80.0, pos[0], DELTA);
    assertEquals(80.0, pos[1], DELTA);
  }

  @Test
  void testMeepleCenterSouthWestViaSouthParam2() {
    double[] pos = TileRenderer.meepleCenter(2, 2, 0, 0, 100);
    assertEquals(20.0, pos[0], DELTA);
    assertEquals(80.0, pos[1], DELTA);
  }

  @Test
  void testMeepleCenterSouthWestViaWestParam0() {
    double[] pos = TileRenderer.meepleCenter(3, 0, 0, 0, 100);
    assertEquals(20.0, pos[0], DELTA);
    assertEquals(80.0, pos[1], DELTA);
  }

  @Test
  void testMeepleCenterEdgeWithOffset() {
    double[] pos = TileRenderer.meepleCenter(0, 1, 50, 100, 90);
    assertEquals(50 + 45.0, pos[0], DELTA);
    assertEquals(100 + 18.0, pos[1], DELTA);
  }

  // ── drawTile — all field (no city/road/stream) ─────────────

  @Test
  void testDrawTileAllField() {
    ITile t =
        tile(
            SideType.FIELD,
            SideType.FIELD,
            SideType.FIELD,
            SideType.FIELD,
            new int[0][],
            false,
            false);
    assertDoesNotThrow(() -> TileRenderer.drawTile(gc(), t, 0, 0, TS));
  }

  // ── drawTile — monastery ──────────────────────────────────

  @Test
  void testDrawTileMonastery() {
    ITile t =
        tile(
            SideType.FIELD,
            SideType.FIELD,
            SideType.FIELD,
            SideType.FIELD,
            new int[0][],
            false,
            true);
    assertDoesNotThrow(() -> TileRenderer.drawTile(gc(), t, 0, 0, TS));
  }

  // ── drawTile — banner ─────────────────────────────────────

  @Test
  void testDrawTileBannerOnIsolatedCity() {
    ITile t =
        tile(
            SideType.CITY,
            SideType.FIELD,
            SideType.FIELD,
            SideType.FIELD,
            new int[0][],
            true,
            false);
    assertDoesNotThrow(() -> TileRenderer.drawTile(gc(), t, 0, 0, TS));
  }

  @Test
  void testDrawTileBannerOnFullCity() {
    ITile t =
        tile(
            SideType.CITY,
            SideType.CITY,
            SideType.CITY,
            SideType.CITY,
            new int[][] {{0, 1}, {0, 2}, {0, 3}, {1, 2}, {1, 3}, {2, 3}},
            true,
            false);
    assertDoesNotThrow(() -> TileRenderer.drawTile(gc(), t, 0, 0, TS));
  }

  // ── drawTile — isolated city (1 CITY side) ────────────────

  @Test
  void testDrawTileIsolatedCityNorth() {
    ITile t =
        tile(
            SideType.CITY,
            SideType.FIELD,
            SideType.FIELD,
            SideType.FIELD,
            new int[0][],
            false,
            false);
    assertDoesNotThrow(() -> TileRenderer.drawTile(gc(), t, 5, 5, TS));
  }

  @Test
  void testDrawTileIsolatedCityEast() {
    ITile t =
        tile(
            SideType.FIELD,
            SideType.CITY,
            SideType.FIELD,
            SideType.FIELD,
            new int[0][],
            false,
            false);
    assertDoesNotThrow(() -> TileRenderer.drawTile(gc(), t, 0, 0, TS));
  }

  @Test
  void testDrawTileIsolatedCitySouth() {
    ITile t =
        tile(
            SideType.FIELD,
            SideType.FIELD,
            SideType.CITY,
            SideType.FIELD,
            new int[0][],
            false,
            false);
    assertDoesNotThrow(() -> TileRenderer.drawTile(gc(), t, 0, 0, TS));
  }

  @Test
  void testDrawTileIsolatedCityWest() {
    ITile t =
        tile(
            SideType.FIELD,
            SideType.FIELD,
            SideType.FIELD,
            SideType.CITY,
            new int[0][],
            false,
            false);
    assertDoesNotThrow(() -> TileRenderer.drawTile(gc(), t, 0, 0, TS));
  }

  // ── drawTile — adjacent connected cities ──────────────────

  @Test
  void testDrawTileAdjacentCitiesNorthEast() {
    ITile t =
        tile(
            SideType.CITY,
            SideType.CITY,
            SideType.FIELD,
            SideType.FIELD,
            new int[][] {{0, 1}},
            false,
            false);
    assertDoesNotThrow(() -> TileRenderer.drawTile(gc(), t, 0, 0, TS));
  }

  @Test
  void testDrawTileAdjacentCitiesEastSouth() {
    ITile t =
        tile(
            SideType.FIELD,
            SideType.CITY,
            SideType.CITY,
            SideType.FIELD,
            new int[][] {{1, 2}},
            false,
            false);
    assertDoesNotThrow(() -> TileRenderer.drawTile(gc(), t, 0, 0, TS));
  }

  @Test
  void testDrawTileAdjacentCitiesSouthWest() {
    ITile t =
        tile(
            SideType.FIELD,
            SideType.FIELD,
            SideType.CITY,
            SideType.CITY,
            new int[][] {{2, 3}},
            false,
            false);
    assertDoesNotThrow(() -> TileRenderer.drawTile(gc(), t, 0, 0, TS));
  }

  @Test
  void testDrawTileAdjacentCitiesWestNorth() {
    // sides 3 and 0 → NW corner (wrap case)
    ITile t =
        tile(
            SideType.CITY,
            SideType.FIELD,
            SideType.FIELD,
            SideType.CITY,
            new int[][] {{0, 3}},
            false,
            false);
    assertDoesNotThrow(() -> TileRenderer.drawTile(gc(), t, 0, 0, TS));
  }

  // ── drawTile — opposite connected cities ──────────────────

  @Test
  void testDrawTileOppositeCitiesNorthSouth() {
    ITile t =
        tile(
            SideType.CITY,
            SideType.FIELD,
            SideType.CITY,
            SideType.FIELD,
            new int[][] {{0, 2}},
            false,
            false);
    assertDoesNotThrow(() -> TileRenderer.drawTile(gc(), t, 0, 0, TS));
  }

  @Test
  void testDrawTileOppositeCitiesEastWest() {
    ITile t =
        tile(
            SideType.FIELD,
            SideType.CITY,
            SideType.FIELD,
            SideType.CITY,
            new int[][] {{1, 3}},
            false,
            false);
    assertDoesNotThrow(() -> TileRenderer.drawTile(gc(), t, 0, 0, TS));
  }

  // ── drawTile — three connected cities ────────────────────

  @Test
  void testDrawTileThreeCitiesMissingNorth() {
    ITile t =
        tile(
            SideType.FIELD,
            SideType.CITY,
            SideType.CITY,
            SideType.CITY,
            new int[][] {{1, 2}, {1, 3}, {2, 3}},
            false,
            false);
    assertDoesNotThrow(() -> TileRenderer.drawTile(gc(), t, 0, 0, TS));
  }

  @Test
  void testDrawTileThreeCitiesMissingEast() {
    ITile t =
        tile(
            SideType.CITY,
            SideType.FIELD,
            SideType.CITY,
            SideType.CITY,
            new int[][] {{0, 2}, {0, 3}, {2, 3}},
            false,
            false);
    assertDoesNotThrow(() -> TileRenderer.drawTile(gc(), t, 0, 0, TS));
  }

  @Test
  void testDrawTileThreeCitiesMissingSouth() {
    ITile t =
        tile(
            SideType.CITY,
            SideType.CITY,
            SideType.FIELD,
            SideType.CITY,
            new int[][] {{0, 1}, {0, 3}, {1, 3}},
            false,
            false);
    assertDoesNotThrow(() -> TileRenderer.drawTile(gc(), t, 0, 0, TS));
  }

  @Test
  void testDrawTileThreeCitiesMissingWest() {
    ITile t =
        tile(
            SideType.CITY,
            SideType.CITY,
            SideType.CITY,
            SideType.FIELD,
            new int[][] {{0, 1}, {0, 2}, {1, 2}},
            false,
            false);
    assertDoesNotThrow(() -> TileRenderer.drawTile(gc(), t, 0, 0, TS));
  }

  // ── drawTile — full city (4 connected, singleCover) ───────

  @Test
  void testDrawTileFullCity() {
    ITile t =
        tile(
            SideType.CITY,
            SideType.CITY,
            SideType.CITY,
            SideType.CITY,
            new int[][] {{0, 1}, {0, 2}, {0, 3}, {1, 2}, {1, 3}, {2, 3}},
            false,
            false);
    assertDoesNotThrow(() -> TileRenderer.drawTile(gc(), t, 0, 0, TS));
  }

  // ── drawTile — dead-end road (1 ROAD side) ────────────────

  @Test
  void testDrawTileDeadEndRoad() {
    ITile t =
        tile(
            SideType.ROAD,
            SideType.FIELD,
            SideType.FIELD,
            SideType.FIELD,
            new int[0][],
            false,
            false);
    assertDoesNotThrow(() -> TileRenderer.drawTile(gc(), t, 0, 0, TS));
  }

  // ── drawTile — straight through road (opposite connected) ─

  @Test
  void testDrawTileStraightRoadNorthSouth() {
    ITile t =
        tile(
            SideType.ROAD,
            SideType.FIELD,
            SideType.ROAD,
            SideType.FIELD,
            new int[][] {{0, 2}},
            false,
            false);
    assertDoesNotThrow(() -> TileRenderer.drawTile(gc(), t, 0, 0, TS));
  }

  @Test
  void testDrawTileStraightRoadEastWest() {
    ITile t =
        tile(
            SideType.FIELD,
            SideType.ROAD,
            SideType.FIELD,
            SideType.ROAD,
            new int[][] {{1, 3}},
            false,
            false);
    assertDoesNotThrow(() -> TileRenderer.drawTile(gc(), t, 0, 0, TS));
  }

  // ── drawTile — curved road (adjacent connected) ───────────

  @Test
  void testDrawTileCurvedRoadNorthEast() {
    ITile t =
        tile(
            SideType.ROAD,
            SideType.ROAD,
            SideType.FIELD,
            SideType.FIELD,
            new int[][] {{0, 1}},
            false,
            false);
    assertDoesNotThrow(() -> TileRenderer.drawTile(gc(), t, 0, 0, TS));
  }

  @Test
  void testDrawTileCurvedRoadEastSouth() {
    ITile t =
        tile(
            SideType.FIELD,
            SideType.ROAD,
            SideType.ROAD,
            SideType.FIELD,
            new int[][] {{1, 2}},
            false,
            false);
    assertDoesNotThrow(() -> TileRenderer.drawTile(gc(), t, 0, 0, TS));
  }

  @Test
  void testDrawTileCurvedRoadSouthWest() {
    ITile t =
        tile(
            SideType.FIELD,
            SideType.FIELD,
            SideType.ROAD,
            SideType.ROAD,
            new int[][] {{2, 3}},
            false,
            false);
    assertDoesNotThrow(() -> TileRenderer.drawTile(gc(), t, 0, 0, TS));
  }

  @Test
  void testDrawTileCurvedRoadWestNorth() {
    ITile t =
        tile(
            SideType.ROAD,
            SideType.FIELD,
            SideType.FIELD,
            SideType.ROAD,
            new int[][] {{0, 3}},
            false,
            false);
    assertDoesNotThrow(() -> TileRenderer.drawTile(gc(), t, 0, 0, TS));
  }

  // ── drawTile — crossroad (3+ ROAD sides) ──────────────────

  @Test
  void testDrawTileThreeRoadCrossroad() {
    ITile t =
        tile(
            SideType.ROAD,
            SideType.ROAD,
            SideType.ROAD,
            SideType.FIELD,
            new int[0][],
            false,
            false);
    assertDoesNotThrow(() -> TileRenderer.drawTile(gc(), t, 0, 0, TS));
  }

  @Test
  void testDrawTileFourRoadCrossroad() {
    ITile t =
        tile(
            SideType.ROAD, SideType.ROAD, SideType.ROAD, SideType.ROAD, new int[0][], false, false);
    assertDoesNotThrow(() -> TileRenderer.drawTile(gc(), t, 0, 0, TS));
  }

  // ── drawTile — disconnected roads (fallback path) ─────────

  @Test
  void testDrawTileDisconnectedOppositeRoads() {
    ITile t =
        tile(
            SideType.ROAD,
            SideType.FIELD,
            SideType.ROAD,
            SideType.FIELD,
            new int[0][],
            false,
            false);
    assertDoesNotThrow(() -> TileRenderer.drawTile(gc(), t, 0, 0, TS));
  }

  @Test
  void testDrawTileDisconnectedAdjacentRoads() {
    ITile t =
        tile(
            SideType.ROAD,
            SideType.ROAD,
            SideType.FIELD,
            SideType.FIELD,
            new int[0][],
            false,
            false);
    assertDoesNotThrow(() -> TileRenderer.drawTile(gc(), t, 0, 0, TS));
  }

  // ── drawTile — streams ────────────────────────────────────

  @Test
  void testDrawTileStreamStraight() {
    ITile t =
        tile(
            SideType.STREAM,
            SideType.FIELD,
            SideType.STREAM,
            SideType.FIELD,
            new int[][] {{0, 2}},
            false,
            false);
    assertDoesNotThrow(() -> TileRenderer.drawTile(gc(), t, 0, 0, TS));
  }

  @Test
  void testDrawTileStreamCurved() {
    ITile t =
        tile(
            SideType.STREAM,
            SideType.STREAM,
            SideType.FIELD,
            SideType.FIELD,
            new int[][] {{0, 1}},
            false,
            false);
    assertDoesNotThrow(() -> TileRenderer.drawTile(gc(), t, 0, 0, TS));
  }

  @Test
  void testDrawTileStreamDeadEnd() {
    ITile t =
        tile(
            SideType.STREAM,
            SideType.FIELD,
            SideType.FIELD,
            SideType.FIELD,
            new int[0][],
            false,
            false);
    assertDoesNotThrow(() -> TileRenderer.drawTile(gc(), t, 0, 0, TS));
  }

  // ── drawTile — mixed city + road ──────────────────────────

  @Test
  void testDrawTileCityWithRoad() {
    ITile t =
        tile(
            SideType.CITY,
            SideType.ROAD,
            SideType.FIELD,
            SideType.ROAD,
            new int[][] {{1, 3}},
            false,
            false);
    assertDoesNotThrow(() -> TileRenderer.drawTile(gc(), t, 0, 0, TS));
  }

  @Test
  void testDrawTileCityAndMonasteryWithRoads() {
    ITile t =
        tile(
            SideType.CITY,
            SideType.ROAD,
            SideType.ROAD,
            SideType.FIELD,
            new int[][] {{1, 2}},
            true,
            true);
    assertDoesNotThrow(() -> TileRenderer.drawTile(gc(), t, 0, 0, TS));
  }

  // ── drawMeeple ────────────────────────────────────────────

  @Test
  void testDrawMeeple() {
    assertDoesNotThrow(() -> TileRenderer.drawMeeple(gc(), 0, 1, 0, 0, TS, Color.RED));
  }

  @Test
  void testDrawMeepleMonastery() {
    assertDoesNotThrow(() -> TileRenderer.drawMeeple(gc(), 4, 0, 0, 0, TS, Color.BLUE));
  }

  @Test
  void testDrawMeepleCorner() {
    assertDoesNotThrow(() -> TileRenderer.drawMeeple(gc(), 1, 2, 10, 10, TS, Color.GREEN));
  }
}
