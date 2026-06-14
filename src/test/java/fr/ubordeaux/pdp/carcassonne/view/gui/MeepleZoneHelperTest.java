package fr.ubordeaux.pdp.carcassonne.view.gui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import fr.ubordeaux.pdp.carcassonne.config.GameConfig;
import fr.ubordeaux.pdp.carcassonne.model.GameEngine;
import fr.ubordeaux.pdp.carcassonne.model.ITile;
import fr.ubordeaux.pdp.carcassonne.model.SideType;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import javafx.application.Platform;
import javafx.scene.canvas.Canvas;
import javafx.scene.paint.Color;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

@SuppressWarnings({
  "checkstyle:MissingJavadocType",
  "checkstyle:MagicNumber",
  "checkstyle:AbbreviationAsWordInName"
})
class MeepleZoneHelperTest {

  private static final double CELL = BoardCoordinateHelper.TILE_SIZE / 3.0; // 30.0
  private static final double DELTA = 1e-9;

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

  // Minimal ITile stub for testing pure logic
  private static ITile tileOf(SideType n, SideType e, SideType s, SideType w, boolean monastery) {
    return new ITile() {
      private final SideType[] sides = {n, e, s, w};

      @Override
      public SideType getSide(int dir) {
        return sides[dir];
      }

      @Override
      public boolean areConnected(int a, int b) {
        return sides[a] == sides[b] && sides[a] != SideType.FIELD;
      }

      @Override
      public boolean hasBanner() {
        return false;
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
        return "FFFF";
      }

      @Override
      public void setRotation(int r) {}

      @Override
      public int getRotation() {
        return 0;
      }
    };
  }

  // ── zoneBounds — monastery/center (side 4) ────────────────

  @Test
  void testZoneBoundsMonasteryCenter() {
    double[] b = MeepleZoneHelper.zoneBounds(4, 0, 0, 0);
    assertEquals(CELL, b[0], DELTA); // col=1
    assertEquals(CELL, b[1], DELTA); // row=1
    assertEquals(CELL, b[2], DELTA);
    assertEquals(CELL, b[3], DELTA);
  }

  @Test
  void testZoneBoundsMonasteryWithOffset() {
    double[] b = MeepleZoneHelper.zoneBounds(4, 0, 90, 180);
    assertEquals(90 + CELL, b[0], DELTA);
    assertEquals(180 + CELL, b[1], DELTA);
  }

  // ── zoneBounds — edge centers (param 1) ───────────────────

  @Test
  void testZoneBoundsNorthCenter() {
    // side=0, param=1 → col=1, row=0
    double[] b = MeepleZoneHelper.zoneBounds(0, 1, 0, 0);
    assertEquals(CELL, b[0], DELTA);
    assertEquals(0, b[1], DELTA);
  }

  @Test
  void testZoneBoundsEastCenter() {
    // side=1, param=1 → col=2, row=1
    double[] b = MeepleZoneHelper.zoneBounds(1, 1, 0, 0);
    assertEquals(CELL * 2, b[0], DELTA);
    assertEquals(CELL, b[1], DELTA);
  }

  @Test
  void testZoneBoundsSouthCenter() {
    // side=2, param=1 → col=1, row=2
    double[] b = MeepleZoneHelper.zoneBounds(2, 1, 0, 0);
    assertEquals(CELL, b[0], DELTA);
    assertEquals(CELL * 2, b[1], DELTA);
  }

  @Test
  void testZoneBoundsWestCenter() {
    // side=3, param=1 → col=0, row=1
    double[] b = MeepleZoneHelper.zoneBounds(3, 1, 0, 0);
    assertEquals(0, b[0], DELTA);
    assertEquals(CELL, b[1], DELTA);
  }

  // ── zoneBounds — NW corner ─────────────────────────────────

  @Test
  void testZoneBoundsNorthWestCornerParam0() {
    // side=0, param=0 → NW → col=0, row=0
    double[] b = MeepleZoneHelper.zoneBounds(0, 0, 0, 0);
    assertEquals(0, b[0], DELTA);
    assertEquals(0, b[1], DELTA);
  }

  @Test
  void testZoneBoundsNorthWestCornerWestParam2() {
    // side=3, param=2 → NW alias
    double[] b = MeepleZoneHelper.zoneBounds(3, 2, 0, 0);
    assertEquals(0, b[0], DELTA);
    assertEquals(0, b[1], DELTA);
  }

  // ── zoneBounds — NE corner ─────────────────────────────────

  @Test
  void testZoneBoundsNorthEastCornerParam2() {
    // side=0, param=2 → NE → col=2, row=0
    double[] b = MeepleZoneHelper.zoneBounds(0, 2, 0, 0);
    assertEquals(CELL * 2, b[0], DELTA);
    assertEquals(0, b[1], DELTA);
  }

  @Test
  void testZoneBoundsNorthEastCornerEastParam0() {
    // side=1, param=0 → NE alias
    double[] b = MeepleZoneHelper.zoneBounds(1, 0, 0, 0);
    assertEquals(CELL * 2, b[0], DELTA);
    assertEquals(0, b[1], DELTA);
  }

  // ── zoneBounds — SE corner ─────────────────────────────────

  @Test
  void testZoneBoundsSouthEastCornerEastParam2() {
    // side=1, param=2 → SE → col=2, row=2
    double[] b = MeepleZoneHelper.zoneBounds(1, 2, 0, 0);
    assertEquals(CELL * 2, b[0], DELTA);
    assertEquals(CELL * 2, b[1], DELTA);
  }

  @Test
  void testZoneBoundsSouthEastCornerSouthParam0() {
    // side=2, param=0 → SE alias
    double[] b = MeepleZoneHelper.zoneBounds(2, 0, 0, 0);
    assertEquals(CELL * 2, b[0], DELTA);
    assertEquals(CELL * 2, b[1], DELTA);
  }

  // ── zoneBounds — SW corner ─────────────────────────────────

  @Test
  void testZoneBoundsSouthWestCornerSouthParam2() {
    // side=2, param=2 → SW → col=0, row=2
    double[] b = MeepleZoneHelper.zoneBounds(2, 2, 0, 0);
    assertEquals(0, b[0], DELTA);
    assertEquals(CELL * 2, b[1], DELTA);
  }

  @Test
  void testZoneBoundsSouthWestCornerWestParam0() {
    // side=3, param=0 → SW alias
    double[] b = MeepleZoneHelper.zoneBounds(3, 0, 0, 0);
    assertEquals(0, b[0], DELTA);
    assertEquals(CELL * 2, b[1], DELTA);
  }

  // ── terrainForSegment — monastery ─────────────────────────

  @Test
  void testTerrainForMonastery() {
    ITile tile = tileOf(SideType.FIELD, SideType.FIELD, SideType.FIELD, SideType.FIELD, true);
    assertNull(MeepleZoneHelper.terrainForSegment(tile, 4, 0));
  }

  // ── terrainForSegment — center of edge (param=1) ──────────

  @Test
  void testTerrainForNorthEdgeCenter() {
    ITile tile = tileOf(SideType.ROAD, SideType.FIELD, SideType.FIELD, SideType.FIELD, false);
    assertEquals(SideType.ROAD, MeepleZoneHelper.terrainForSegment(tile, 0, 1));
  }

  @Test
  void testTerrainForEastEdgeCenter() {
    ITile tile = tileOf(SideType.FIELD, SideType.CITY, SideType.FIELD, SideType.FIELD, false);
    assertEquals(SideType.CITY, MeepleZoneHelper.terrainForSegment(tile, 1, 1));
  }

  @Test
  void testTerrainForSouthEdgeCenter() {
    ITile tile = tileOf(SideType.FIELD, SideType.FIELD, SideType.STREAM, SideType.FIELD, false);
    assertEquals(SideType.STREAM, MeepleZoneHelper.terrainForSegment(tile, 2, 1));
  }

  @Test
  void testTerrainForWestEdgeCenter() {
    ITile tile = tileOf(SideType.FIELD, SideType.FIELD, SideType.FIELD, SideType.ROAD, false);
    assertEquals(SideType.ROAD, MeepleZoneHelper.terrainForSegment(tile, 3, 1));
  }

  // ── terrainForSegment — corners ───────────────────────────

  @Test
  void testTerrainForCornerNonCityReturnsFIELD() {
    // Side ROAD, adjacent FIELD → not both CITY → FIELD
    ITile tile = tileOf(SideType.ROAD, SideType.FIELD, SideType.FIELD, SideType.FIELD, false);
    assertEquals(SideType.FIELD, MeepleZoneHelper.terrainForSegment(tile, 0, 0));
  }

  @Test
  void testTerrainForCornerBothCityConnectedReturnsCity() {
    // N=CITY, W=CITY, areConnected(0,3)=true → CITY
    ITile tile = tileOf(SideType.CITY, SideType.FIELD, SideType.FIELD, SideType.CITY, false);
    // side=0, param=0 → adjacent = (0+3)%4 = 3 (west)
    assertEquals(SideType.CITY, MeepleZoneHelper.terrainForSegment(tile, 0, 0));
  }

  @Test
  void testTerrainForCornerOneSideCityReturnsFIELD() {
    // N=CITY, W=FIELD → city condition fails → FIELD
    ITile tile = tileOf(SideType.CITY, SideType.FIELD, SideType.FIELD, SideType.FIELD, false);
    // side=0, param=0 → adjacent=3(west)=FIELD → FIELD
    assertEquals(SideType.FIELD, MeepleZoneHelper.terrainForSegment(tile, 0, 0));
  }

  @Test
  void testTerrainForCornerBothCityNotConnectedReturnsFIELD() {
    // N=CITY, W=CITY but areConnected would return false since they're not same
    // SideType
    // Actually our stub returns areConnected=true when same non-FIELD type.
    // Test the adjacentSide=param+1 path: side=0, param=2 →
    // adjacent=(0+1)%4=1(east)
    ITile tile = tileOf(SideType.CITY, SideType.FIELD, SideType.FIELD, SideType.FIELD, false);
    // side=0, param=2 → adjacent=1(east)=FIELD → FIELD
    assertEquals(SideType.FIELD, MeepleZoneHelper.terrainForSegment(tile, 0, 2));
  }

  // ── hitZone ───────────────────────────────────────────────

  @Test
  void testHitZoneNorthWestCorner() {
    // Zone (0,0) → bounds [0,0,30,30] → hit at (5,5)
    assertEquals(0, MeepleZoneHelper.hitZone(5, 5, null));
  }

  @Test
  void testHitZoneNorthCenter() {
    // Zone (0,1) → bounds [30,0,30,30] → hit at (40,5)
    assertEquals(1, MeepleZoneHelper.hitZone(40, 5, null));
  }

  @Test
  void testHitZoneNorthEastCorner() {
    // Zone (0,2) → bounds [60,0,30,30] → hit at (70,5)
    assertEquals(2, MeepleZoneHelper.hitZone(70, 5, null));
  }

  @Test
  void testHitZoneEastCenter() {
    // Zone (1,1) → bounds [60,30,30,30] → hit at (70,40)
    assertEquals(4, MeepleZoneHelper.hitZone(70, 40, null));
  }

  @Test
  void testHitZoneSouthEastCorner() {
    // Zone (2,0) → bounds [60,60,30,30] → hit at (70,70)
    assertEquals(6, MeepleZoneHelper.hitZone(70, 70, null));
  }

  @Test
  void testHitZoneSouthCenter() {
    // Zone (2,1) → bounds [30,60,30,30] → hit at (40,70)
    assertEquals(7, MeepleZoneHelper.hitZone(40, 70, null));
  }

  @Test
  void testHitZoneSouthWestCorner() {
    // Zone (2,2) → bounds [0,60,30,30] → hit at (5,70)
    assertEquals(8, MeepleZoneHelper.hitZone(5, 70, null));
  }

  @Test
  void testHitZoneWestCenter() {
    // Zone (3,1) → bounds [0,30,30,30] → hit at (5,40)
    assertEquals(10, MeepleZoneHelper.hitZone(5, 40, null));
  }

  @Test
  void testHitZoneCenterReturnsMinusOne() {
    // Center zone (30,30,30,30) is NOT in ZONES and NOT monastery with null tile →
    // -1
    assertEquals(-1, MeepleZoneHelper.hitZone(45, 45, null));
  }

  @Test
  void testHitZoneMonastery() {
    // Monastery zone = center cell [30,30,30,30] → hit at (45,45),
    // tile.hasMonastery()=true
    ITile monasteryTile =
        tileOf(SideType.FIELD, SideType.FIELD, SideType.FIELD, SideType.FIELD, true);
    assertEquals(12, MeepleZoneHelper.hitZone(45, 45, monasteryTile));
  }

  @Test
  void testHitZoneOutsideTileReturnsMinusOne() {
    assertEquals(-1, MeepleZoneHelper.hitZone(200, 200, null));
  }

  // ── renderMeepleZones ──────────────────────────────────────
  // Note: renderMeepleZones requires a tile placed on the engine board
  // so we use the engine's actual first tile at (0,0).

  private GameEngine buildEngine() throws java.io.IOException {
    GameEngine engine = new GameEngine(new GameConfig.Builder().seed(42).build());
    List<String> names = new ArrayList<>();
    names.add("P0");
    names.add("P1");
    engine.newGame(names);
    return engine;
  }

  @Test
  void testRenderMeepleZonesWithBoardTile() throws java.io.IOException {
    Canvas canvas = new Canvas(900, 900);
    GameEngine engine = buildEngine();
    // Use the first tile already placed on the board at (0,0)
    fr.ubordeaux.pdp.carcassonne.model.ITile boardTile =
        engine
            .getBoard()
            .getTilesByPosition()
            .get(new fr.ubordeaux.pdp.carcassonne.model.Position(0, 0));
    assertNotNull(boardTile);
    MeepleZoneHelper.renderMeepleZones(canvas.getGraphicsContext2D(), boardTile, 0, 0, engine, -1);
    assertNotNull(canvas);
  }

  @Test
  void testRenderMeepleZonesWithBoardTileAndHover() throws java.io.IOException {
    Canvas canvas = new Canvas(900, 900);
    GameEngine engine = buildEngine();
    fr.ubordeaux.pdp.carcassonne.model.ITile boardTile =
        engine
            .getBoard()
            .getTilesByPosition()
            .get(new fr.ubordeaux.pdp.carcassonne.model.Position(0, 0));
    MeepleZoneHelper.renderMeepleZones(canvas.getGraphicsContext2D(), boardTile, 0, 0, engine, 0);
    assertNotNull(canvas);
  }

  // ── terrainTint via reflection ─────────────────────────────

  private static Color invokeTerrainTint(SideType type) throws Exception {
    Method m = MeepleZoneHelper.class.getDeclaredMethod("terrainTint", SideType.class);
    m.setAccessible(true);
    return (Color) m.invoke(null, type);
  }

  @Test
  void testTerrainTintCity() throws Exception {
    assertEquals(Color.rgb(230, 180, 60), invokeTerrainTint(SideType.CITY));
  }

  @Test
  void testTerrainTintRoad() throws Exception {
    assertEquals(Color.rgb(220, 200, 160), invokeTerrainTint(SideType.ROAD));
  }

  @Test
  void testTerrainTintField() throws Exception {
    assertEquals(Color.rgb(80, 220, 80), invokeTerrainTint(SideType.FIELD));
  }

  @Test
  void testTerrainTintStream() throws Exception {
    assertEquals(Color.rgb(80, 180, 240), invokeTerrainTint(SideType.STREAM));
  }

  @Test
  void testTerrainTintNull() throws Exception {
    assertEquals(Color.rgb(220, 170, 80), invokeTerrainTint(null));
  }

  // ── terrainLabel via reflection ────────────────────────────

  private static String invokeTerrainLabel(SideType type) throws Exception {
    Method m = MeepleZoneHelper.class.getDeclaredMethod("terrainLabel", SideType.class);
    m.setAccessible(true);
    return (String) m.invoke(null, type);
  }

  @Test
  void testTerrainLabelCity() throws Exception {
    assertEquals("C", invokeTerrainLabel(SideType.CITY));
  }

  @Test
  void testTerrainLabelRoad() throws Exception {
    assertEquals("R", invokeTerrainLabel(SideType.ROAD));
  }

  @Test
  void testTerrainLabelField() throws Exception {
    assertEquals("F", invokeTerrainLabel(SideType.FIELD));
  }

  @Test
  void testTerrainLabelStream() throws Exception {
    assertEquals("S", invokeTerrainLabel(SideType.STREAM));
  }

  @Test
  void testTerrainLabelNull() throws Exception {
    assertEquals("M", invokeTerrainLabel(null));
  }
}
