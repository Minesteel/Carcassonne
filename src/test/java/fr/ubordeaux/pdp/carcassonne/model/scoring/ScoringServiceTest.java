package fr.ubordeaux.pdp.carcassonne.model.scoring;

import static org.junit.jupiter.api.Assertions.assertEquals;

import fr.ubordeaux.pdp.carcassonne.model.Board;
import fr.ubordeaux.pdp.carcassonne.model.Move;
import fr.ubordeaux.pdp.carcassonne.model.Tile;
import fr.ubordeaux.pdp.carcassonne.model.TileSegment;
import org.junit.jupiter.api.Test;

class ScoringServiceTest {

  /** City: 2 points per tile + 2 per shield. */
  @Test
  void calculateCityPoints_singleTile_returnsTwo() {
    Board board = new Board();

    Tile city = new Tile("CCCC");
    city.setId(1);
    board.initializeBoard(city);

    TileSegment citySeg = new TileSegment(city.getId(), 0, 0);

    ScoringService scoring = new ScoringService(board);
    int points = scoring.calculateCityPoints(citySeg);
    assertEquals(2, points); // 1 tile * 2, no shields
  }

  /** City with shield: 2 per tile + 2 per banner. */
  @Test
  void calculateCityPoints_tileWithBanner_returnsFour() {
    Board board = new Board();

    Tile city = new Tile("CCCC/b");
    city.setId(1);
    board.initializeBoard(city);

    TileSegment citySeg = new TileSegment(city.getId(), 0, 0);

    ScoringService scoring = new ScoringService(board);
    int points = scoring.calculateCityPoints(citySeg);
    assertEquals(4, points); // 1 tile * 2 + 1 banner * 2
  }

  /** Incomplete city: 1 point per tile + 1 per shield. */
  @Test
  void calculateIncompleteCityPoints_singleTile_returnsOne() {
    Board board = new Board();

    Tile city = new Tile("CCCC");
    city.setId(1);
    board.initializeBoard(city);

    TileSegment citySeg = new TileSegment(city.getId(), 0, 0);

    ScoringService scoring = new ScoringService(board);
    int points = scoring.calculateIncompleteCityPoints(citySeg);
    assertEquals(1, points); // 1 tile * 1, no shields
  }

  /** Road: 1 point per tile in the connected component. */
  @Test
  void calculateRoadPoints_singleTile_returnsOne() {
    Board board = new Board();

    Tile road = new Tile("RRFF");
    road.setId(1);
    board.initializeBoard(road);

    TileSegment roadSeg = new TileSegment(road.getId(), 0, 0);

    ScoringService scoring = new ScoringService(board);
    int points = scoring.calculateRoadPoints(roadSeg);
    assertEquals(1, points);
  }

  /** Monastery: 1 (center) + 1 for each surrounding tile (max 9 total). */
  @Test
  void calculateMonasteryPoints_isolated_returnsOne() {
    Board board = new Board();

    Tile monastery = new Tile("FFFF/m");
    monastery.setId(1);
    board.initializeBoard(monastery);

    ScoringService scoring = new ScoringService(board);
    TileSegment monasterySeg = new TileSegment(monastery.getId(), 0, 0);
    int points = scoring.calculateMonasteryPoints(monasterySeg);
    assertEquals(1, points);
  }

  /** Monastery: 1 + 4 neighbors. */
  @Test
  void calculateMonasteryPoints_withFourNeighbors_returnsFive() {
    Board board = new Board();

    Tile monastery = new Tile("FFFF/m");
    monastery.setId(1);
    board.initializeBoard(monastery);

    // Add 4 neighbors (cardinal directions)
    for (int dir = 0; dir < 4; dir++) {
      Tile neighbor = new Tile("FFFF");
      neighbor.setId(10 + dir);
      board.placeTile(neighbor, new Move(monastery.getId(), dir, 0));
    }

    ScoringService scoring = new ScoringService(board);
    TileSegment monasterySeg = new TileSegment(monastery.getId(), 0, 0);
    int points = scoring.calculateMonasteryPoints(monasterySeg);
    assertEquals(5, points);
  }

  /** Monastery: 1 + 8 neighbors = 9. */
  @Test
  void calculateMonasteryPoints_fullySurrounded_returnsNine() {
    Board board = new Board();

    Tile monastery = new Tile("FFFF/m");
    monastery.setId(1);
    board.initializeBoard(monastery);

    // Cardinal neighbors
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

    // Diagonal neighbors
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

    ScoringService scoring = new ScoringService(board);
    TileSegment monasterySeg = new TileSegment(monastery.getId(), 0, 0);
    int points = scoring.calculateMonasteryPoints(monasterySeg);
    assertEquals(9, points);
  }

  /** Field: 0 points if not end-game. */
  @Test
  void calculateFieldPoints_notEndGame_returnsZero() {
    Board board = new Board();

    Tile field = new Tile("FFFF");
    field.setId(1);
    board.initializeBoard(field);

    TileSegment fieldSeg = new TileSegment(field.getId(), 0, 0);

    // isEndGame = false (default), so should return 0
    ScoringService scoring = new ScoringService(board);
    int points = scoring.calculateFieldPoints(fieldSeg);
    assertEquals(0, points);
  }

  /**
   * Field: 3 points per adjacent completed city. Single city case: field adjacent to a completed
   * single-tile city.
   */
  @Test
  void calculateFieldPoints_oneCompletedCity_returnsThree() {
    Board board = new Board();

    // Field at origin - all sides are fields
    Tile center = new Tile("FCFC");
    center.setId(0);
    board.initializeBoard(center);

    // City tile NORTH of field
    Tile city = new Tile("CFFF");
    city.setId(1);
    board.placeTile(city, new Move(center.getId(), 1, 3));

    TileSegment fieldSeg = new TileSegment(center.getId(), 0, 0);

    ScoringService scoring = new ScoringService(board, true, new CompletionChecker(board));
    int points = scoring.calculateFieldPoints(fieldSeg);
    assertEquals(3, points); // 1 completed city * 3 points
  }

  /**
   * Field: no points if adjacent city is incomplete. A single tile with only CITY sides (CCCC) is
   * incomplete because all sides are open.
   */
  @Test
  void calculateFieldPoints_incompleteCity_returnsZero() {
    Board board = new Board();

    // Field at origin
    Tile field = new Tile("FFFF");
    field.setId(1);
    board.initializeBoard(field);

    // Incomplete city: all CITY sides (CCCC) North of the field
    Tile city = new Tile("CCCC");
    city.setId(2);
    board.placeTile(city, new Move(field.getId(), 0, 0));

    TileSegment fieldSeg = new TileSegment(field.getId(), 0, 0);

    ScoringService scoring = new ScoringService(board, true, new CompletionChecker(board));
    int points = scoring.calculateFieldPoints(fieldSeg);
    assertEquals(0, points); // Incomplete city = no points
  }

  /**
   * Field: 3 points per adjacent completed city (two adjacent cities). Each city is fully closed:
   * single-tile cities with all CITY sides surrounded by neighbors.
   */
  @Test
  void calculateFieldPoints_twoCompletedCities_returnsSix() {
    Board board = new Board();

    // Field at origin - all sides are fields
    Tile center = new Tile("FCFC");
    center.setId(0);
    board.initializeBoard(center);

    // City tile NORTH of field
    Tile city = new Tile("CFFF");
    city.setId(1);
    board.placeTile(city, new Move(center.getId(), 1, 3));

    // City tile EAST of field
    Tile city2 = new Tile("CFFF");
    city2.setId(2);
    board.placeTile(city2, new Move(center.getId(), 3, 1));

    TileSegment fieldSeg = new TileSegment(center.getId(), 0, 0);

    ScoringService scoring = new ScoringService(board, true, new CompletionChecker(board));
    int points = scoring.calculateFieldPoints(fieldSeg);
    assertEquals(6, points); // 2 completed cities * 3 points each
  }

  /**
   * Field: 3 points per adjacent completed city (three adjacent cities in this setup). Setup: 1
   * field with 3 nearby completed cities (two tiles each). Expected: 9 points (3 cities * 3 points
   * each).
   */
  @Test
  void calculateFieldPoints_threeCompletedCities_returnsNine() {
    Board board = new Board();

    // Field at origin - all sides are fields
    Tile center = new Tile("FCFC");
    center.setId(0);
    board.initializeBoard(center);

    // City tile EAST
    Tile city = new Tile("CFFF");
    city.setId(1);
    board.placeTile(city, new Move(center.getId(), 1, 3));

    // City tile WEST
    Tile city2 = new Tile("CFFF");
    city2.setId(2);
    board.placeTile(city2, new Move(center.getId(), 3, 1));

    // City tile NORTH
    Tile city3 = new Tile("CFFF");
    city3.setId(3);
    board.placeTile(city3, new Move(center.getId(), 0, 0));

    // City tile NORTH of city3 to complete it
    Tile city4 = new Tile("CFFF");
    city4.setId(4);
    board.placeTile(city4, new Move(city3.getId(), 0, 2));

    // City tile WEST of city3 to have uncomplete city there (should not count for
    // points)
    Tile city5 = new Tile("CFFF");
    city5.setId(5);
    board.placeTile(city5, new Move(city3.getId(), 3, 0));

    TileSegment fieldSeg = new TileSegment(center.getId(), 0, 0);

    ScoringService scoring = new ScoringService(board, true, new CompletionChecker(board));
    int points = scoring.calculateFieldPoints(fieldSeg);
    assertEquals(9, points); // 3 completed cities * 3 points each
  }
}
