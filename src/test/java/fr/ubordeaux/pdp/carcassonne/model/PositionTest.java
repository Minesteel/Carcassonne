package fr.ubordeaux.pdp.carcassonne.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

@SuppressWarnings({"checkstyle:MissingJavadocType", "checkstyle:MagicNumber"})
class PositionTest {

  @Test
  void testAccessors() {
    Position p = new Position(3, 5);
    assertEquals(3, p.x());
    assertEquals(5, p.y());
  }

  @Test
  void testEquality() {
    Position p1 = new Position(1, 2);
    Position p2 = new Position(1, 2);
    assertEquals(p1, p2);
  }

  @Test
  void testInequality() {
    Position p1 = new Position(1, 2);
    Position p2 = new Position(1, 3);
    assertNotEquals(p1, p2);
  }

  @Test
  void testHashCodeEqual() {
    Position p1 = new Position(1, 2);
    Position p2 = new Position(1, 2);
    assertEquals(p1.hashCode(), p2.hashCode());
  }

  @Test
  void testToString() {
    Position p = new Position(1, 2);
    String s = p.toString();
    assertTrue(s.contains("1"));
    assertTrue(s.contains("2"));
  }

  @Test
  void testGetNeighborNorth() {
    Position p = new Position(0, 0);
    Position n = p.getNeighbor(0);
    assertEquals(new Position(0, 1), n);
  }

  @Test
  void testGetNeighborEast() {
    Position p = new Position(0, 0);
    Position n = p.getNeighbor(1);
    assertEquals(new Position(1, 0), n);
  }

  @Test
  void testGetNeighborSouth() {
    Position p = new Position(0, 0);
    Position n = p.getNeighbor(2);
    assertEquals(new Position(0, -1), n);
  }

  @Test
  void testGetNeighborWest() {
    Position p = new Position(0, 0);
    Position n = p.getNeighbor(3);
    assertEquals(new Position(-1, 0), n);
  }

  @Test
  void testGetNeighborInvalidPositive() {
    Position p = new Position(0, 0);
    assertThrows(IllegalArgumentException.class, () -> p.getNeighbor(4));
  }

  @Test
  void testGetNeighborInvalidNegative() {
    Position p = new Position(0, 0);
    assertThrows(IllegalArgumentException.class, () -> p.getNeighbor(-1));
  }

  @Test
  void testGetNeighborFromNonOrigin() {
    Position p = new Position(5, -3);
    assertEquals(new Position(5, -2), p.getNeighbor(0)); // North
    assertEquals(new Position(6, -3), p.getNeighbor(1)); // East
    assertEquals(new Position(5, -4), p.getNeighbor(2)); // South
    assertEquals(new Position(4, -3), p.getNeighbor(3)); // West
  }
}
