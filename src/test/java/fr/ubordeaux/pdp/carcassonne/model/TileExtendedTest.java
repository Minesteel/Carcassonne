package fr.ubordeaux.pdp.carcassonne.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import org.junit.jupiter.api.Test;

@SuppressWarnings({"checkstyle:MissingJavadocType", "checkstyle:MagicNumber"})
class TileExtendedTest {

  @Test
  void testConstructorNullEncoding() {
    assertThrows(IllegalArgumentException.class, () -> new Tile(null));
  }

  @Test
  void testConstructorShortEncoding() {
    assertThrows(IllegalArgumentException.class, () -> new Tile("CC"));
  }

  @Test
  void testGetTileList() {
    Tile tile = new Tile("CRRF/");
    ArrayList<ITile> list = tile.getTileList();
    assertEquals(1, list.size());
    assertEquals(tile, list.get(0));
  }

  @Test
  void testEqualsNull() {
    Tile tile = new Tile("CRRF/");
    assertNotEquals(null, tile);
  }

  @Test
  void testEqualsWrongType() {
    Tile tile = new Tile("CRRF/");
    assertNotEquals("not a tile", tile);
  }

  @Test
  void testEqualsSame() {
    Tile tile = new Tile("CRRF/");
    assertTrue(tile.equals(tile));
  }

  @Test
  void testEqualsSameEncoding() {
    Tile t1 = new Tile("CRRF/");
    Tile t2 = new Tile("CRRF/");
    assertTrue(t1.equals(t2));
  }

  @Test
  void testEqualsDifferentEncoding() {
    Tile t1 = new Tile("CRRF/");
    Tile t2 = new Tile("CCSS/");
    assertFalse(t1.equals(t2));
  }

  @Test
  void testToString() {
    Tile tile = new Tile("CRRF/");
    assertEquals("CRRF/", tile.toString());
  }

  @Test
  void testHasBanner() {
    Tile tile = new Tile("CCCC/b");
    assertTrue(tile.hasBanner());
  }

  @Test
  void testHasMonastery() {
    Tile tile = new Tile("FFFF/m");
    assertTrue(tile.hasMonastery());
  }

  @Test
  void testIsStreamTile() {
    Tile tile = new Tile("FSFS/");
    assertTrue(tile.isStreamTile());
  }

  @Test
  void testIsNotStreamTile() {
    Tile tile = new Tile("CRRF/");
    assertFalse(tile.isStreamTile());
  }

  @Test
  void testSetAndGetRotation() {
    Tile tile = new Tile("CRRF/");
    tile.setRotation(2);
    assertEquals(2, tile.getRotation());
  }

  @Test
  void testGetSideWithRotation() {
    Tile tile = new Tile("CRRF/");
    // N=C, E=R, S=R, W=F at rotation 0
    assertEquals(SideType.CITY, tile.getSide(0));
    tile.setRotation(1);
    // After 1 clockwise rotation: N=F, E=C, S=R, W=R
    assertEquals(SideType.FIELD, tile.getSide(0));
    assertEquals(SideType.CITY, tile.getSide(1));
  }

  @Test
  void testGetEncoding() {
    Tile tile = new Tile("CRRF/");
    assertEquals("CRRF/", tile.getEncoding());
  }

  @Test
  void testSetAndGetId() {
    Tile tile = new Tile("CRRF/");
    tile.setId(42);
    assertEquals(42, tile.getId());
  }

  @Test
  void testAreConnected() {
    Tile tile = new Tile("CCFF/");
    // Sides 0 and 1 are both CITY, should be connected
    assertTrue(tile.areConnected(0, 1));
  }
}
