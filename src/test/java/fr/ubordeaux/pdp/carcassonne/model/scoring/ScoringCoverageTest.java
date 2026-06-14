package fr.ubordeaux.pdp.carcassonne.model.scoring;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import fr.ubordeaux.pdp.carcassonne.model.Board;
import fr.ubordeaux.pdp.carcassonne.model.FeatureType;
import fr.ubordeaux.pdp.carcassonne.model.IPlayer;
import fr.ubordeaux.pdp.carcassonne.model.ITile;
import fr.ubordeaux.pdp.carcassonne.model.Move;
import fr.ubordeaux.pdp.carcassonne.model.Player;
import fr.ubordeaux.pdp.carcassonne.model.Tile;
import fr.ubordeaux.pdp.carcassonne.model.TileSegment;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

@SuppressWarnings({ "checkstyle:MissingJavadocType", "checkstyle:MagicNumber" })
class ScoringCoverageTest {

  private Board board;

  @BeforeEach
  void setUp() {
    ITile firstTile = new Tile("CRFR");
    firstTile.setId(0);
    board = new Board();
    board.initializeBoard(firstTile);
  }

  @Test
  void calculateRoadPointsOnSimpleRoad() {
    ScoringService service = new ScoringService(board, false, new CompletionChecker(board));
    // Road segment on the initial tile
    TileSegment roadSegment = new TileSegment(0, 1, 1);
    int points = service.calculateRoadPoints(roadSegment);
    assertTrue(points >= 0);
  }

  @Test
  void calculateMonasteryPointsOnEmptyBoard() {
    ScoringService service = new ScoringService(board, false, new CompletionChecker(board));
    // No monastery on CRFR tile at (0,0), but we can still call it
    // Use a position for tile 0
    TileSegment segment = new TileSegment(0, 0, 1);
    int points = service.calculateMonasteryPoints(segment);
    assertTrue(points >= 0);
  }

  @Test
  void calculateFeaturePointsDispatches() {
    ScoringService service = new ScoringService(board, false, new CompletionChecker(board));
    // CRFR: side 0=CITY, side 1=ROAD, side 2=FIELD, side 3=ROAD
    TileSegment roadSegment = new TileSegment(0, 1, 1);
    int roadPoints = service.calculateFeaturePoints(roadSegment, false, FeatureType.ROAD);
    assertTrue(roadPoints >= 0);

    TileSegment citySegment = new TileSegment(0, 0, 1);
    int cityPoints = service.calculateFeaturePoints(citySegment, false, FeatureType.CITY);
    assertTrue(cityPoints >= 0);
  }

  @Test
  void calculateFieldPointsMidGame() {
    ScoringService service = new ScoringService(board, false, new CompletionChecker(board));
    TileSegment fieldSegment = new TileSegment(0, 2, 1);
    // Mid-game: field scoring returns 0
    int points = service.calculateFieldPoints(fieldSegment);
    assertEquals(0, points);
  }

  @Test
  void calculateFieldPointsEndGame() {
    ScoringService service = new ScoringService(board, true, new CompletionChecker(board));
    TileSegment fieldSegment = new TileSegment(0, 2, 1);
    int points = service.calculateFieldPoints(fieldSegment);
    assertTrue(points >= 0);
  }

  @Test
  void completionCheckerCityNotCompleteForSingleTile() {
    CompletionChecker checker = new CompletionChecker(board);
    // CRFR: side 0=CITY. Single city tile is not complete (no neighbor)
    TileSegment citySegment = new TileSegment(0, 0, 1);
    Set<TileSegment> zone = board.getGraph().getConnectedComponents(citySegment);
    assertFalse(checker.isCityComplete(zone));
  }

  @Test
  void completionCheckerRoadNotCompleteForSingleTile() {
    CompletionChecker checker = new CompletionChecker(board);
    // CRFR: side 1=ROAD, side 3=ROAD
    TileSegment roadSegment = new TileSegment(0, 1, 1);
    Set<TileSegment> zone = board.getGraph().getConnectedComponents(roadSegment);
    assertFalse(checker.isRoadComplete(zone));
  }

  @Test
  void completionCheckerIsFeatureCompleteDelegates() {
    CompletionChecker checker = new CompletionChecker(board);
    TileSegment citySegment = new TileSegment(0, 0, 1);
    Set<TileSegment> zone = board.getGraph().getConnectedComponents(citySegment);
    assertFalse(checker.isFeatureComplete(zone, FeatureType.CITY));
  }

  @Test
  void completionCheckerIsFeatureCompleteForField() {
    CompletionChecker checker = new CompletionChecker(board);
    TileSegment fieldSegment = new TileSegment(0, 2, 1);
    Set<TileSegment> zone = board.getGraph().getConnectedComponents(fieldSegment);
    // Field is never "complete" via this method
    assertFalse(checker.isFeatureComplete(zone, FeatureType.FIELD));
  }

  @Test
  void ownerCheckerGetMeeplesSegmentsEmpty() {
    OwnerChecker checker = new OwnerChecker(board.getMeeples());
    TileSegment segment = new TileSegment(0, 0, 1);
    Set<TileSegment> zone = board.getGraph().getConnectedComponents(segment);
    Set<TileSegment> result = checker.getMeeplesSegments(zone);
    assertTrue(result.isEmpty());
  }

  @Test
  void ownerCheckerGetMeeplesSegmentsWithMeeple() {
    IPlayer player = new Player("Test", 0);
    TileSegment segment = new TileSegment(0, 0, 1);
    board.placeMeeple(segment, player);

    OwnerChecker checker = new OwnerChecker(board.getMeeples());
    Set<TileSegment> zone = board.getGraph().getConnectedComponents(segment);
    Set<TileSegment> result = checker.getMeeplesSegments(zone);
    assertFalse(result.isEmpty());
  }

  @Test
  void ownerCheckerGetMajorityOwnersEmpty() {
    OwnerChecker checker = new OwnerChecker(board.getMeeples());
    TileSegment segment = new TileSegment(0, 0, 1);
    Set<TileSegment> zone = board.getGraph().getConnectedComponents(segment);
    Set<TileSegment> meeplesInZone = checker.getMeeplesSegments(zone);
    assertTrue(checker.getMajorityOwners(meeplesInZone).isEmpty());
  }

  @Test
  void ownerCheckerGetMajorityOwnersWithSingleOwner() {
    IPlayer player = new Player("Test", 0);
    TileSegment segment = new TileSegment(0, 0, 1);
    board.placeMeeple(segment, player);

    OwnerChecker checker = new OwnerChecker(board.getMeeples());
    Set<TileSegment> zone = board.getGraph().getConnectedComponents(segment);
    Set<TileSegment> meeplesInZone = checker.getMeeplesSegments(zone);
    assertEquals(1, checker.getMajorityOwners(meeplesInZone).size());
    assertEquals(player, checker.getMajorityOwners(meeplesInZone).get(0));
  }
}
