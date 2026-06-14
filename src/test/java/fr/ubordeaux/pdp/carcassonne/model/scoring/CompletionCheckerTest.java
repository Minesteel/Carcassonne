package fr.ubordeaux.pdp.carcassonne.model.scoring;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import fr.ubordeaux.pdp.carcassonne.model.Board;
import fr.ubordeaux.pdp.carcassonne.model.IBoard;
import fr.ubordeaux.pdp.carcassonne.model.Move;
import fr.ubordeaux.pdp.carcassonne.model.Tile;
import fr.ubordeaux.pdp.carcassonne.model.TileSegment;
import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class CompletionCheckerTest {

  IBoard board = new Board();

  @BeforeEach
  void setup() {
    // Reset the board before each test
    board = new Board();

    // Create a city tile in the center
    Tile center = new Tile("CCCC");
    center.setId(0);
    board.initializeBoard(center);
  }

  /** City is complete when all city sides have neighboring tiles with matching city sides. */
  @Test
  void isCityComplete_fullyEnclosed_shouldReturnTrue() {
    // Surround with tiles that have matching city sides
    String[] neighborPatterns = {"CFFF", "FCFF", "FFCF", "FFFC"};
    for (int side = 0; side < 4; side++) {
      Tile neighbor = new Tile(neighborPatterns[side]);
      neighbor.setId(1 + side);
      // Place neighbor relative to the center tile (id 0)
      Move move = new Move(0, side, 2);
      board.placeTile(neighbor, move);
    }

    CompletionChecker checker = new CompletionChecker(board);
    // include all four city sides so completion is verified for every edge
    Set<TileSegment> segments = new HashSet<>();
    for (int side = 0; side < 4; side++) {
      segments.add(new TileSegment(0, side, 0));
    }
    assertTrue(checker.isCityComplete(segments));
  }

  /**
   * City is incomplete when at least one city side lacks a neighboring tile with matching city
   * side.
   */
  @Test
  void isCityComplete_openSide_shouldReturnFalse() {
    // Only add 3 neighbors, leave north open
    String[] neighborPatterns = {"FFFF", "FCFF", "FFCF"};
    for (int side = 1; side < 4; side++) {
      Tile neighbor = new Tile(neighborPatterns[side - 1]);
      neighbor.setId(1 + side);
      // Place neighbor relative to the center tile (id 0)
      Move move = new Move(0, side, 2);
      board.placeTile(neighbor, move);
    }

    CompletionChecker checker = new CompletionChecker(board);
    TileSegment citySeg = new TileSegment(0, 0, 0);
    assertFalse(checker.isCityComplete(Set.of(citySeg)));
  }

  /**
   * Multi-tile city is complete when all city sides have neighboring tiles with matching city
   * sides.
   */
  @Test
  void isCityComplete_multiTileComplete_shouldReturnTrue() {
    // Create a 2-tile city: tile1 has a city on its NORTH side, tile2 on its SOUTH
    // side
    Tile city1 = new Tile("CFFF"); // City on NORTH side (first char)
    city1.setId(1);
    board.clearBoard();
    board.initializeBoard(city1);

    Tile city2 = new Tile("FFCF"); // City on SOUTH side (third char)
    city2.setId(2);
    // Place city2 to the north of city1 so their city sides connect
    board.placeTile(city2, new Move(city1.getId(), 0, 0));

    CompletionChecker checker = new CompletionChecker(board);
    Set<TileSegment> citySegments = new HashSet<>();
    // segments denote the sides that are part of the same city structure
    citySegments.add(new TileSegment(city1.getId(), 0, 0)); // NORTH side of city1
    citySegments.add(new TileSegment(city2.getId(), 2, 0)); // SOUTH side of city2
    assertTrue(checker.isCityComplete(citySegments));
  }

  /**
   * Multi-tile city is incomplete when at least one city side lacks a neighboring tile with
   * matching city side.
   */
  @Test
  void isCityComplete_multiTileIncomplete_shouldReturnFalse() {
    // Create a 2-tile city; city1 has CITY on NORTH and EAST sides
    Tile city1 = new Tile("CCFF"); // Cities on NORTH and EAST sides
    city1.setId(1);
    board.clearBoard();
    board.initializeBoard(city1);

    Tile city2 = new Tile("FFCF"); // City on SOUTH side
    city2.setId(2);
    // Place city2 to the north of city1 so their cities connect
    board.placeTile(city2, new Move(city1.getId(), 0, 0));

    // Do NOT add a neighbor to the EAST of city1 to simulate an open side
    final CompletionChecker checker = new CompletionChecker(board);
    Set<TileSegment> citySegments = new HashSet<>();
    citySegments.add(new TileSegment(city1.getId(), 0, 0)); // NORTH side of city1
    citySegments.add(new TileSegment(city2.getId(), 2, 0)); // SOUTH side of city2
    // also include the problematic east side of city1 to catch the missing neighbor
    citySegments.add(new TileSegment(city1.getId(), 1, 0)); // EAST side with no neighbor
    assertFalse(checker.isCityComplete(citySegments));
  }

  /** Road is complete when both endpoints have neighbors. */
  @Test
  void isRoadComplete_bothEndsConnected_shouldReturnTrue() {
    // Place a road tile with connections to the north and east
    Tile road = new Tile("RRFF");
    road.setId(1);
    board.clearBoard();
    board.initializeBoard(road);

    Tile north = new Tile("FFFF");
    north.setId(2);
    board.placeTile(north, new Move(road.getId(), 0, 0));

    Tile east = new Tile("FFFF");
    east.setId(3);
    board.placeTile(east, new Move(road.getId(), 1, 0));

    CompletionChecker checker = new CompletionChecker(board);
    TileSegment roadSeg = new TileSegment(road.getId(), 0, 0);
    assertTrue(checker.isRoadComplete(Set.of(roadSeg)));
  }

  /** Road is incomplete when one endpoint lacks a neighbor. */
  @Test
  void isRoadComplete_oneEndOpen_shouldReturnFalse() {
    // Place a road tile without a northern neighbor (north should be open)
    Tile road = new Tile("RRFF");
    road.setId(1);
    board.clearBoard();
    board.initializeBoard(road);

    Tile south = new Tile("FFFF");
    south.setId(3);
    board.placeTile(south, new Move(road.getId(), 2, 0));

    CompletionChecker checker = new CompletionChecker(board);
    TileSegment roadSeg = new TileSegment(road.getId(), 0, 0);
    assertFalse(checker.isRoadComplete(Set.of(roadSeg)));
  }

  /** Multi-tile road is complete when both endpoints have neighbors. */
  @Test
  void isRoadComplete_multiTileComplete_shouldReturnTrue() {
    // Create a 2-tile road and connect both endpoints
    Tile road1 = new Tile("RRFF");
    road1.setId(1);
    board.clearBoard();
    board.initializeBoard(road1);

    Tile road2 = new Tile("FFRR");
    road2.setId(2);
    // Place road2 to the east of road1
    board.placeTile(road2, new Move(road1.getId(), 1, 0));

    // Add neighbors to close the road endpoints
    Tile road1North = new Tile("FFFF");
    road1North.setId(10);
    board.placeTile(road1North, new Move(road1.getId(), 0, 0));

    Tile road2South = new Tile("FFFF");
    road2South.setId(11);
    board.placeTile(road2South, new Move(road2.getId(), 2, 0));

    CompletionChecker checker = new CompletionChecker(board);
    Set<TileSegment> roadSegments = new HashSet<>();
    roadSegments.add(new TileSegment(road1.getId(), 0, 0)); // NORTH side of road1
    roadSegments.add(new TileSegment(road2.getId(), 2, 0)); // SOUTH side of road2
    assertTrue(checker.isRoadComplete(roadSegments));
  }

  /** Multi-tile road is incomplete when one endpoint lacks a neighbor. */
  @Test
  void isRoadComplete_multiTileIncomplete_shouldReturnFalse() {
    // Create a 2-tile road with one open endpoint
    Tile road1 = new Tile("RRFF");
    road1.setId(1);
    board.clearBoard();
    board.initializeBoard(road1);

    Tile road2 = new Tile("FFRR");
    road2.setId(2);
    // Place road2 to the east of road1
    board.placeTile(road2, new Move(road1.getId(), 1, 0));

    // Only close the south endpoint (leave north open)
    Tile road2South = new Tile("FFFF");
    road2South.setId(11);
    board.placeTile(road2South, new Move(road2.getId(), 2, 0));

    CompletionChecker checker = new CompletionChecker(board);
    Set<TileSegment> roadSegments = new HashSet<>();
    roadSegments.add(new TileSegment(road1.getId(), 0, 0)); // NORTH side of road1
    roadSegments.add(new TileSegment(road2.getId(), 2, 0)); // SOUTH side of road2
    assertFalse(checker.isRoadComplete(roadSegments));
  }

  /** Monastery is complete when surrounded by 8 tiles. */
  @Test
  void isMonasteryComplete_fullyEnclosed_shouldReturnTrue() {
    // Initialize the board with the monastery tile at the center
    Tile monastery = new Tile("FFFF/m");
    monastery.setId(1);
    board.clearBoard();
    board.initializeBoard(monastery);

    // Place all 8 surrounding tiles
    Tile north = new Tile("FFFF");
    north.setId(2);
    board.placeTile(north, new Move(monastery.getId(), 0, 0));

    Tile south = new Tile("FFFF");
    south.setId(3);
    board.placeTile(south, new Move(monastery.getId(), 2, 0));

    Tile east = new Tile("FFFF");
    east.setId(4);
    board.placeTile(east, new Move(monastery.getId(), 1, 0));

    Tile west = new Tile("FFFF");
    west.setId(5);
    board.placeTile(west, new Move(monastery.getId(), 3, 0));

    Tile northwest = new Tile("FFFF");
    northwest.setId(6);
    board.placeTile(northwest, new Move(north.getId(), 3, 0));

    Tile northeast = new Tile("FFFF");
    northeast.setId(7);
    board.placeTile(northeast, new Move(north.getId(), 1, 0));

    Tile southwest = new Tile("FFFF");
    southwest.setId(8);
    board.placeTile(southwest, new Move(south.getId(), 3, 0));

    Tile southeast = new Tile("FFFF");
    southeast.setId(9);
    board.placeTile(southeast, new Move(south.getId(), 1, 0));

    CompletionChecker checker = new CompletionChecker(board);
    TileSegment monasterySeg = new TileSegment(monastery.getId(), 0, 0);
    assertTrue(checker.isMonasteryComplete(monasterySeg));
  }

  /** Monastery is incomplete when missing any surrounding tile. */
  @Test
  void isMonasteryComplete_missingOne_shouldReturnFalse() {
    // Initialize the board with the monastery tile at the center
    Tile monastery = new Tile("FFFF/m");
    monastery.setId(1);
    board.clearBoard();
    board.initializeBoard(monastery);

    // Place 7 of 8 surrounding tiles (skip northeast)
    Tile north = new Tile("FFFF");
    north.setId(2);
    board.placeTile(north, new Move(monastery.getId(), 0, 0));

    Tile south = new Tile("FFFF");
    south.setId(3);
    board.placeTile(south, new Move(monastery.getId(), 2, 0));

    Tile east = new Tile("FFFF");
    east.setId(4);
    board.placeTile(east, new Move(monastery.getId(), 1, 0));

    Tile west = new Tile("FFFF");
    west.setId(5);
    board.placeTile(west, new Move(monastery.getId(), 3, 0));

    Tile northwest = new Tile("FFFF");
    northwest.setId(6);
    board.placeTile(northwest, new Move(north.getId(), 3, 0));

    // Skip northeast (no tile placed at (1, 1))

    Tile southwest = new Tile("FFFF");
    southwest.setId(8);
    board.placeTile(southwest, new Move(south.getId(), 3, 0));

    Tile southeast = new Tile("FFFF");
    southeast.setId(9);
    board.placeTile(southeast, new Move(south.getId(), 1, 0));

    CompletionChecker checker = new CompletionChecker(board);
    TileSegment monasterySeg = new TileSegment(monastery.getId(), 0, 0);
    assertFalse(checker.isMonasteryComplete(monasterySeg));
  }
}
