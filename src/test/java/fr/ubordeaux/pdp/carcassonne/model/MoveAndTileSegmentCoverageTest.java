package fr.ubordeaux.pdp.carcassonne.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.junit.jupiter.api.Test;

@SuppressWarnings({ "checkstyle:MissingJavadocType", "checkstyle:MagicNumber" })
class MoveAndTileSegmentCoverageTest {

  @Test
  void moveRecordFields() {
    Move move = new Move(1, 2, 3);
    assertEquals(1, move.idTile());
    assertEquals(2, move.side());
    assertEquals(3, move.rotation());
  }

  @Test
  void tileSegmentRecordFields() {
    TileSegment segment = new TileSegment(10, 2, 1);
    assertEquals(10, segment.tileId());
    assertEquals(2, segment.side());
    assertEquals(1, segment.param());
  }

  @Test
  void moveEquality() {
    Move a = new Move(1, 2, 3);
    Move b = new Move(1, 2, 3);
    assertEquals(a, b);
    assertEquals(a.hashCode(), b.hashCode());
  }

  @Test
  void tileSegmentEquality() {
    TileSegment a = new TileSegment(10, 2, 1);
    TileSegment b = new TileSegment(10, 2, 1);
    assertEquals(a, b);
    assertEquals(a.hashCode(), b.hashCode());
  }

  @Test
  void tileSegmentToString() {
    TileSegment segment = new TileSegment(10, 2, 1);
    assertNotNull(segment.toString());
  }

  @Test
  void moveToString() {
    Move move = new Move(1, 2, 3);
    assertNotNull(move.toString());
  }
}
