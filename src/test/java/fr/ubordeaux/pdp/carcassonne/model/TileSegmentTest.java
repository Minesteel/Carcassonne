package fr.ubordeaux.pdp.carcassonne.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.junit.jupiter.api.Test;

@SuppressWarnings({"checkstyle:MissingJavadocType", "checkstyle:MagicNumber"})
class TileSegmentTest {

  @Test
  void testAccessors() {
    TileSegment seg = new TileSegment(1, 2, 3);
    assertEquals(1, seg.tileId());
    assertEquals(2, seg.side());
    assertEquals(3, seg.param());
  }

  @Test
  void testEquality() {
    TileSegment a = new TileSegment(1, 2, 3);
    TileSegment b = new TileSegment(1, 2, 3);
    assertEquals(a, b);
    assertEquals(a.hashCode(), b.hashCode());
  }

  @Test
  void testInequality() {
    TileSegment a = new TileSegment(1, 2, 3);
    assertNotEquals(a, new TileSegment(2, 2, 3));
    assertNotEquals(a, new TileSegment(1, 0, 3));
    assertNotEquals(a, new TileSegment(1, 2, 0));
  }

  @Test
  void testToString() {
    TileSegment seg = new TileSegment(5, 0, 1);
    String s = seg.toString();
    assertNotNull(s);
    // Records produce "TileSegment[tileId=5, side=0, param=1]"
    assert s.contains("5");
    assert s.contains("0");
    assert s.contains("1");
  }
}
