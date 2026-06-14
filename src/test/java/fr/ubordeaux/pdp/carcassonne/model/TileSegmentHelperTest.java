package fr.ubordeaux.pdp.carcassonne.model;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

@SuppressWarnings({ "checkstyle:MissingJavadocType", "checkstyle:MagicNumber" })
class TileSegmentHelperTest {

  @Test
  void centreSegmentReturnedUnchanged() {
    ITile tile = new Tile("CFCF");
    tile.setId(10);
    // param=1 is centre -> always returned as-is
    TileSegment result = TileSegmentHelper.canonicalCorner(tile, 10, 0, 1);
    assertEquals(new TileSegment(10, 0, 1), result);
  }

  @Test
  void monasterySegmentReturnedUnchanged() {
    ITile tile = new Tile("FFFF");
    tile.setId(5);
    // side=4 is monastery -> always returned as-is
    TileSegment result = TileSegmentHelper.canonicalCorner(tile, 5, 4, 0);
    assertEquals(new TileSegment(5, 4, 0), result);
  }

  @Test
  void noRedirectWhenPrimarySideIsNotCity() {
    ITile tile = new Tile("FFFF");
    tile.setId(1);
    // side=0 is FIELD, so no redirect
    TileSegment result = TileSegmentHelper.canonicalCorner(tile, 1, 0, 0);
    assertEquals(new TileSegment(1, 0, 0), result);
  }

  @Test
  void noRedirectWhenBothSidesAreCity() {
    ITile tile = new Tile("CCCC");
    tile.setId(2);
    // Both primary (side=0=CITY) and adjacent (side=3=CITY) are city
    TileSegment result = TileSegmentHelper.canonicalCorner(tile, 2, 0, 0);
    assertEquals(new TileSegment(2, 0, 0), result);
  }

  @Test
  void redirectWhenCityMeetsFieldForParam0() {
    // CFFF: side 0=CITY, side 1=FIELD, side 2=FIELD, side 3=FIELD
    ITile tile = new Tile("CFFF");
    tile.setId(3);
    // param=0 corner: adjacent side for side=0 param=0 is (0+3)%4=3 which is FIELD
    // Primary=CITY, adjacent=FIELD -> redirect to sibling
    // siblingParam = 2, adjacentSide = 3
    TileSegment result = TileSegmentHelper.canonicalCorner(tile, 3, 0, 0);
    assertEquals(new TileSegment(3, 3, 2), result);
  }

  @Test
  void redirectWhenCityMeetsFieldForParam2() {
    // CFFF: side 0=CITY, side 1=FIELD, side 2=FIELD, side 3=FIELD
    ITile tile = new Tile("CFFF");
    tile.setId(4);
    // param=2 corner: adjacent side for side=0 param=2 is (0+1)%4=1 which is FIELD
    // Primary=CITY, adjacent=FIELD -> redirect
    // siblingParam = 0, adjacentSide = 1
    TileSegment result = TileSegmentHelper.canonicalCorner(tile, 4, 0, 2);
    assertEquals(new TileSegment(4, 1, 0), result);
  }

  @Test
  void noRedirectParam2WhenAdjacentIsAlsoCity() {
    // CCFF: side 0=CITY, side 1=CITY, side 2=FIELD, side 3=FIELD
    ITile tile = new Tile("CCFF");
    tile.setId(5);
    // param=2 corner: adjacent for side=0 param=2 is (0+1)%4=1 = CITY
    // Both are CITY -> no redirect
    TileSegment result = TileSegmentHelper.canonicalCorner(tile, 5, 0, 2);
    assertEquals(new TileSegment(5, 0, 2), result);
  }

  @Test
  void redirectForDifferentSides() {
    // FCFF: side 0=FIELD, side 1=CITY, side 2=FIELD, side 3=FIELD
    ITile tile = new Tile("FCFF");
    tile.setId(6);
    // side=1 (CITY), param=0, adjacent = (1+3)%4=0 (FIELD)
    // redirect -> sibling: adjacentSide=0, siblingParam=2
    TileSegment result = TileSegmentHelper.canonicalCorner(tile, 6, 1, 0);
    assertEquals(new TileSegment(6, 0, 2), result);
  }

  @Test
  void param2ForSide2WithCityAndFieldNeighbor() {
    // FFCF: side 0=FIELD, side 1=FIELD, side 2=CITY, side 3=FIELD
    ITile tile = new Tile("FFCF");
    tile.setId(7);
    // side=2 (CITY), param=2, adjacent = (2+1)%4=3 (FIELD)
    // redirect -> sibling: adjacentSide=3, siblingParam=0
    TileSegment result = TileSegmentHelper.canonicalCorner(tile, 7, 2, 2);
    assertEquals(new TileSegment(7, 3, 0), result);
  }
}
