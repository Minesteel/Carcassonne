package fr.ubordeaux.pdp.carcassonne.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

@SuppressWarnings("checkstyle:MissingJavadocType")
class SideTypeTest {

  @Test
  void testCityCode() {
    assertEquals('C', SideType.CITY.getCode());
  }

  @Test
  void testFieldCode() {
    assertEquals('F', SideType.FIELD.getCode());
  }

  @Test
  void testRoadCode() {
    assertEquals('R', SideType.ROAD.getCode());
  }

  @Test
  void testStreamCode() {
    assertEquals('S', SideType.STREAM.getCode());
  }

  @Test
  void testFromCharCity() {
    assertEquals(SideType.CITY, SideType.fromChar('C'));
  }

  @Test
  void testFromCharField() {
    assertEquals(SideType.FIELD, SideType.fromChar('F'));
  }

  @Test
  void testFromCharRoad() {
    assertEquals(SideType.ROAD, SideType.fromChar('R'));
  }

  @Test
  void testFromCharStream() {
    assertEquals(SideType.STREAM, SideType.fromChar('S'));
  }

  @Test
  void testFromCharInvalid() {
    assertThrows(IllegalArgumentException.class, () -> SideType.fromChar('X'));
  }

  @Test
  void testFromCharLowercase() {
    assertThrows(IllegalArgumentException.class, () -> SideType.fromChar('c'));
  }

  @Test
  void testValues() {
    SideType[] values = SideType.values();
    assertEquals(4, values.length);
  }
}
