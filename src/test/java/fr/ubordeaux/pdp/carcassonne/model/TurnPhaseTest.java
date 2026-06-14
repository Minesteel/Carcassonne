package fr.ubordeaux.pdp.carcassonne.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.junit.jupiter.api.Test;

@SuppressWarnings({"checkstyle:MissingJavadocType", "checkstyle:MagicNumber"})
class TurnPhaseTest {

  @Test
  void testAllValues() {
    assertEquals(3, TurnPhase.values().length);
  }

  @Test
  void testAwaitDraw() {
    assertNotNull(TurnPhase.AWAIT_DRAW);
    assertEquals("AWAIT_DRAW", TurnPhase.AWAIT_DRAW.name());
  }

  @Test
  void testAwaitPlace() {
    assertNotNull(TurnPhase.AWAIT_PLACE);
    assertEquals("AWAIT_PLACE", TurnPhase.AWAIT_PLACE.name());
  }

  @Test
  void testAwaitMeeple() {
    assertNotNull(TurnPhase.AWAIT_MEEPLE);
    assertEquals("AWAIT_MEEPLE", TurnPhase.AWAIT_MEEPLE.name());
  }

  @Test
  void testValueOf() {
    assertEquals(TurnPhase.AWAIT_DRAW, TurnPhase.valueOf("AWAIT_DRAW"));
    assertEquals(TurnPhase.AWAIT_PLACE, TurnPhase.valueOf("AWAIT_PLACE"));
    assertEquals(TurnPhase.AWAIT_MEEPLE, TurnPhase.valueOf("AWAIT_MEEPLE"));
  }
}
