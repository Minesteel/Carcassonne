package fr.ubordeaux.pdp.carcassonne.model;

import org.junit.jupiter.api.Test;

@SuppressWarnings("checkstyle:MissingJavadocType")
public class TileTest {

  @Test
  public void testTileMonastery() {
    ITile tile = new Tile("FFFR/m");
    assert tile.hasMonastery() == true;
    assert tile.hasBanner() == false;
    assert tile.getSide(0) == SideType.FIELD;
    assert tile.getSide(1) == SideType.FIELD;
    assert tile.getSide(2) == SideType.FIELD;
    assert tile.getSide(3) == SideType.ROAD;
  }

  @Test
  public void testTileCityWithBanner() {
    ITile tile = new Tile("CFCF/b");
    assert tile.hasMonastery() == false;
    assert tile.hasBanner() == true;
    assert tile.getSide(0) == SideType.CITY;
    assert tile.getSide(1) == SideType.FIELD;
    assert tile.getSide(2) == SideType.CITY;
    assert tile.getSide(3) == SideType.FIELD;
    assert tile.areConnected(0, 2) == true;
    assert tile.areConnected(1, 3) == false;
  }

  @Test
  public void testTileRoad() {
    ITile tile = new Tile("RFRF");
    assert tile.hasMonastery() == false;
    assert tile.hasBanner() == false;
    assert tile.getSide(0) == SideType.ROAD;
    assert tile.getSide(1) == SideType.FIELD;
    assert tile.getSide(2) == SideType.ROAD;
    assert tile.getSide(3) == SideType.FIELD;
    assert tile.areConnected(0, 2) == true;
    assert tile.areConnected(1, 3) == false;
  }

  @Test
  public void testTileStream() {
    ITile tile = new Tile("FFSS");
    assert tile.isStreamTile() == true;
    assert tile.getSide(0) == SideType.FIELD;
    assert tile.getSide(1) == SideType.FIELD;
    assert tile.getSide(2) == SideType.STREAM;
    assert tile.getSide(3) == SideType.STREAM;
    assert tile.areConnected(2, 3) == true; // Streams are connected
    assert tile.areConnected(0, 1) == true; // Fields are connected
  }

  @Test
  public void testTileField() {
    ITile tile = new Tile("FCFC/f");
    assert tile.getSide(0) == SideType.FIELD;
    assert tile.getSide(1) == SideType.CITY;
    assert tile.getSide(2) == SideType.FIELD;
    assert tile.getSide(3) == SideType.CITY;
    assert tile.areConnected(0, 2) == true; // Fields are connected
    assert tile.areConnected(1, 3) == false; // Cities are not connected
  }

  @Test
  public void testTileField2() {
    ITile tile = new Tile("FRFR");
    assert tile.getSide(0) == SideType.FIELD;
    assert tile.getSide(1) == SideType.ROAD;
    assert tile.getSide(2) == SideType.FIELD;
    assert tile.getSide(3) == SideType.ROAD;
    assert tile.areConnected(0, 2) == false; // Fields are connected
    assert tile.areConnected(1, 3) == true; // Cities are not connected
  }

  @Test
  public void testTileRoads() {
    ITile tile = new Tile("RRRR");
    assert tile.getSide(0) == SideType.ROAD;
    assert tile.getSide(1) == SideType.ROAD;
    assert tile.getSide(2) == SideType.ROAD;
    assert tile.getSide(3) == SideType.ROAD;
    assert tile.areConnected(0, 1) == false; // Roads are not connected
    assert tile.areConnected(0, 2) == false; // Roads are not connected
    assert tile.areConnected(0, 3) == false; // Roads are not connected
    assert tile.areConnected(1, 2) == false; // Roads are not connected
    assert tile.areConnected(1, 3) == false; // Roads are not connected
    assert tile.areConnected(2, 3) == false; // Roads are not connected
  }
}
