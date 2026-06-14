package fr.ubordeaux.pdp.carcassonne.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

@SuppressWarnings("checkstyle:MissingJavadocType")
public class BoardTest {

  private Board board;

  @BeforeEach
  void setUp() throws Exception {
    ITile firstTile = new Tile("FFFF");
    firstTile.setId(0);
    board = new Board();
    board.initializeBoard(firstTile);
  }

  @AfterEach
  void tearDown() throws Exception {
    board.clearBoard();
  }

  @Test
  void testIsValidTile() {
    // Valid tile with correct side types
    ITile tile = new Tile("CFCF");
    tile.setId(99);
    assertTrue(
        board.isValidTile(tile, new Move(0, 0, 1)), "Tile with valid sides should be accepted");

    // // Invalid tile with incorrect side types
    assertFalse(
        board.isValidTile(tile, new Move(0, 0, 0)), "Tile with invalid sides should be rejected");
  }

  // -------------------------------------------------------------------------
  // All-field tiles – every rotation is valid at every adjacent empty cell
  // -------------------------------------------------------------------------

  @Test
  void testSinglePlacedTileAllFieldReturns16Moves() {
    // FFFF tile placed at origin; FFFF candidate fits in all 4 rotations on all 4 sides

    ITile candidate = new Tile("FFFF");
    candidate.setId(99);
    List<Move> moves = board.getPossibleMoves(candidate);

    // 4 neighboring empty cells × 4 rotations = 16
    assertEquals(
        16, moves.size(), "4 neighbors × 4 rotations should yield 16 moves for an all-field tile");
  }

  // -------------------------------------------------------------------------
  // Incompatible tile – no valid placement exists
  // -------------------------------------------------------------------------

  @Test
  void testIncompatibleTileReturnsNoMoves() {
    // All-field tile on board; all-city candidate cannot match any field side

    ITile cityTile = new Tile("CCCC");
    cityTile.setId(99);
    List<Move> moves = board.getPossibleMoves(cityTile);

    assertTrue(moves.isEmpty(), "CCCC tile cannot be placed adjacent to any FFFF tile");
  }

  // -------------------------------------------------------------------------
  // Rotation filtering – only rotations that satisfy all side constraints
  // -------------------------------------------------------------------------

  @Test
  void testOnlyValidRotationsIncluded() {
    // Place a tile with mixed sides to create specific constraints

    ITile candidate = new Tile("CCCF");
    candidate.setId(99);
    List<Move> moves = board.getPossibleMoves(candidate);

    // Only the rotation that matches CITY to FIELD and ROAD to FIELD should be valid
    assertEquals(
        4,
        moves.size(),
        "Only 4 valid moves should be available for the CCCF tile adjacent to FFFF");
  }

  @Test
  void testValidPlacementBetweenTiles() {

    ITile baseTile = new Tile("FFFF");
    baseTile.setId(1);
    board.placeTile(baseTile, new Move(0, 3, 0)); // Place to the left of the initial tile

    ITile cityTile = new Tile("CFFF");
    cityTile.setId(2);
    board.placeTile(cityTile, new Move(1, 0, 1)); // Place to the top of the second tile

    ITile candidate = new Tile("CFFF");
    candidate.setId(99);

    assertFalse(
        board.isValidTile(candidate, new Move(0, 0, 2)),
        "CFFF tile should not be valid when placed to the left of the initial tile");

    // Only placements that match ROAD to ROAD and CITY to FIELD should be valid
    assertTrue(
        board.isValidTile(candidate, new Move(0, 0, 3)),
        "CFFF tile should be valid when placed to the left of the initial tile");
  }

  @Test
  void testRemoveTile() {
    ITile tile = new Tile("CFFF");
    tile.setId(99);
    Move move = new Move(0, 0, 1);

    board.placeTile(tile, move);
    // Verify tile is placed
    assertFalse(board.isValidTile(tile, move), "Tile should not be valid after placement");

    // Remove the tile
    board.removeTile(move);

    // Verify tile is removed
    assertTrue(board.isValidTile(tile, move), "Tile should be valid after removal");
  }

  @Test
  void testMeeplePlacementAndRemoval() {
    ITile tile = new Tile("CFFF");
    tile.setId(1);
    Move move = new Move(0, 0, 1);
    board.placeTile(tile, move);

    TileSegment segment = new TileSegment(tile.getId(), 0, 0); // Example segment
    IPlayer player = new Player("TestPlayer", 7);

    board.placeMeeple(segment, player);
    // Verify meeple is placed
    assertFalse(board.isValidMeeple(segment, player), "Meeple should not be valid after placement");

    // Remove the meeple
    board.removeMeeple(segment);

    // Verify meeple is removed
    assertTrue(board.isValidMeeple(segment, player), "Meeple should be valid after removal");
  }

  @Test
  void testMeeplePlacementOnField() {
    // Place a tile with fields
    ITile tile = new Tile("FRRR");
    tile.setId(1);
    Move move = new Move(0, 0, 2); // Place to the top of the initial tile
    board.placeTile(tile, move);

    ITile tile2 = new Tile("FRFR");
    tile2.setId(2);
    Move move2 = new Move(1, 0, 1); // Place to the top of the initial tile
    board.placeTile(tile2, move2);

    // Create a segment for a field (side 0 is north, which is FIELD)
    TileSegment fieldSegment1 = new TileSegment(1, 2, 1);
    IPlayer player1 = new Player("TestPlayer", 7);

    // Verify the segment is valid for meeple placement
    assertTrue(
        board.isValidMeeple(fieldSegment1, player1),
        "Field segment should be valid for meeple placement");

    // Place the meeple on the field
    board.placeMeeple(fieldSegment1, player1);

    // Create a segment for a field (side 0 is north, which is FIELD)
    TileSegment fieldSegment2 = new TileSegment(2, 1, 1);
    IPlayer player2 = new Player("TestPlayer", 7);

    // Verify the segment is valid for meeple placement
    assertTrue(
        board.isValidMeeple(fieldSegment2, player2),
        "Field segment should be valid for meeple placement");

    // Place the meeple on the field
    board.placeMeeple(fieldSegment2, player2);

    // Verify meeple is placed
    assertEquals(
        player1,
        board.getOccupant(fieldSegment1),
        "Player should be the occupant of the field segment");
    assertFalse(
        board.isValidMeeple(fieldSegment1, player1),
        "Field segment should not be valid after meeple placement");

    // Verify player has one less meeple
    assertEquals(6, player1.getMeeples(), "Player should have 6 meeples after placing one");
  }
}
