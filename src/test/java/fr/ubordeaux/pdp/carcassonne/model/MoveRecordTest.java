package fr.ubordeaux.pdp.carcassonne.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.junit.jupiter.api.Test;

@SuppressWarnings({
  "checkstyle:MissingJavadocType",
  "checkstyle:MagicNumber",
  "checkstyle:OuterTypeFilename"
})
class MoveTest {

  @Test
  void testAccessors() {
    Move m = new Move(1, 2, 3);
    assertEquals(1, m.idTile());
    assertEquals(2, m.side());
    assertEquals(3, m.rotation());
  }

  @Test
  void testEquality() {
    Move a = new Move(1, 2, 3);
    Move b = new Move(1, 2, 3);
    assertEquals(a, b);
    assertEquals(a.hashCode(), b.hashCode());
  }

  @Test
  void testInequality() {
    Move a = new Move(1, 2, 3);
    assertNotEquals(a, new Move(0, 2, 3));
    assertNotEquals(a, new Move(1, 0, 3));
    assertNotEquals(a, new Move(1, 2, 0));
  }

  @Test
  void testToString() {
    Move m = new Move(5, 1, 2);
    String s = m.toString();
    assertNotNull(s);
    assert s.contains("5");
  }

  @Test
  void testZeroValues() {
    Move m = new Move(0, 0, 0);
    assertEquals(0, m.idTile());
    assertEquals(0, m.side());
    assertEquals(0, m.rotation());
  }
}
