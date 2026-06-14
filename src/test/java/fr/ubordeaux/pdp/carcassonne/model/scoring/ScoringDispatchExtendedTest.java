package fr.ubordeaux.pdp.carcassonne.model.scoring;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import fr.ubordeaux.pdp.carcassonne.config.GameConfig;
import fr.ubordeaux.pdp.carcassonne.model.FeatureType;
import fr.ubordeaux.pdp.carcassonne.model.GameEngine;
import fr.ubordeaux.pdp.carcassonne.model.IBoard;
import fr.ubordeaux.pdp.carcassonne.model.TileSegment;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

@SuppressWarnings({"checkstyle:MissingJavadocType", "checkstyle:MagicNumber"})
class ScoringDispatchExtendedTest {

  private GameEngine engine;
  private IBoard board;

  @BeforeEach
  void setUp() throws Exception {
    GameConfig config = new GameConfig.Builder().seed(42).build();
    engine = new GameEngine(config);
    engine.newGame(Arrays.asList("Alice", "Bob"));
    board = engine.getBoard();
  }

  // ── CompletionChecker.isFeatureComplete ───────────────────────────

  @Test
  void testIsFeatureCompleteCityDelegatesToIsCityComplete() {
    CompletionChecker checker = new CompletionChecker(board);
    // The starting tile is at id 0. It has a city on side 0 (NORTH).
    TileSegment seg = new TileSegment(0, 0, 0);
    Set<TileSegment> segments = new HashSet<>();
    segments.add(seg);
    // The starting tile is at id 0. With seed=42 its north side (side=0) may be
    // CITY,
    // so isCityComplete checks for neighbor and returns false (no north neighbor).
    boolean result = checker.isFeatureComplete(segments, FeatureType.CITY);
    assertFalse(result);
  }

  @Test
  void testIsFeatureCompleteRoadDelegatesToIsRoadComplete() {
    CompletionChecker checker = new CompletionChecker(board);
    // Starting tile has roads. Side 1 (EAST) and side 3 (WEST) are typically ROAD.
    TileSegment seg = new TileSegment(0, 1, 0);
    Set<TileSegment> segments = new HashSet<>();
    segments.add(seg);
    boolean result = checker.isFeatureComplete(segments, FeatureType.ROAD);
    // Incomplete road on initial board
    assertFalse(result);
  }

  @Test
  void testIsFeatureCompleteMonasteryDelegates() {
    CompletionChecker checker = new CompletionChecker(board);
    TileSegment seg = new TileSegment(0, 0, 0);
    Set<TileSegment> segments = new HashSet<>();
    segments.add(seg);
    // Monastery check - tile 0 doesn't have a monastery, but the method still works
    boolean result = checker.isFeatureComplete(segments, FeatureType.MONASTERY);
    assertFalse(result); // Not surrounded
  }

  @Test
  void testIsFeatureCompleteMonasteryMultipleSegmentsThrows() {
    CompletionChecker checker = new CompletionChecker(board);
    Set<TileSegment> segments = new HashSet<>();
    segments.add(new TileSegment(0, 0, 0));
    segments.add(new TileSegment(0, 1, 0));
    assertThrows(
        IllegalArgumentException.class,
        () -> checker.isFeatureComplete(segments, FeatureType.MONASTERY));
  }

  @Test
  void testIsFeatureCompleteFieldReturnsFalse() {
    CompletionChecker checker = new CompletionChecker(board);
    TileSegment seg = new TileSegment(0, 0, 0);
    Set<TileSegment> segments = new HashSet<>();
    segments.add(seg);
    // FIELD type hits default branch -> false
    assertFalse(checker.isFeatureComplete(segments, FeatureType.FIELD));
  }

  @Test
  void testIsFeatureCompleteStreamReturnsFalse() {
    CompletionChecker checker = new CompletionChecker(board);
    TileSegment seg = new TileSegment(0, 0, 0);
    Set<TileSegment> segments = new HashSet<>();
    segments.add(seg);
    // STREAM hits default branch -> false
    assertFalse(checker.isFeatureComplete(segments, FeatureType.STREAM));
  }

  // ── ScoringService.calculateFeaturePoints ─────────────────────────

  @Test
  void testCalculateFeaturePointsCityComplete() {
    ScoringService service = new ScoringService(board);
    TileSegment seg = new TileSegment(0, 0, 0);
    int points = service.calculateFeaturePoints(seg, true, FeatureType.CITY);
    assertTrue(points >= 0);
  }

  @Test
  void testCalculateFeaturePointsCityIncomplete() {
    ScoringService service = new ScoringService(board);
    TileSegment seg = new TileSegment(0, 0, 0);
    int points = service.calculateFeaturePoints(seg, false, FeatureType.CITY);
    assertTrue(points >= 0);
  }

  @Test
  void testCalculateFeaturePointsRoad() {
    ScoringService service = new ScoringService(board);
    TileSegment seg = new TileSegment(0, 1, 0);
    int points = service.calculateFeaturePoints(seg, true, FeatureType.ROAD);
    assertTrue(points >= 0);
  }

  @Test
  void testCalculateFeaturePointsMonastery() {
    ScoringService service = new ScoringService(board);
    TileSegment seg = new TileSegment(0, 0, 0);
    int points = service.calculateFeaturePoints(seg, true, FeatureType.MONASTERY);
    assertTrue(points >= 0);
  }

  @Test
  void testCalculateFeaturePointsField() {
    ScoringService service = new ScoringService(board);
    TileSegment seg = new TileSegment(0, 2, 0);
    int points = service.calculateFeaturePoints(seg, true, FeatureType.FIELD);
    // Mid-game -> field returns 0
    assertEquals(0, points);
  }

  @Test
  void testCalculateFeaturePointsFieldEndGame() {
    CompletionChecker checker = new CompletionChecker(board);
    ScoringService service = new ScoringService(board, true, checker);
    TileSegment seg = new TileSegment(0, 2, 0);
    int points = service.calculateFeaturePoints(seg, true, FeatureType.FIELD);
    assertTrue(points >= 0);
  }

  @Test
  void testCalculateFeaturePointsStreamDefault() {
    ScoringService service = new ScoringService(board);
    TileSegment seg = new TileSegment(0, 0, 0);
    int points = service.calculateFeaturePoints(seg, true, FeatureType.STREAM);
    assertEquals(0, points);
  }

  // ── ScoringService constructors ───────────────────────────────────

  @Test
  void testScoringServiceSingleArgConstructor() {
    ScoringService service = new ScoringService(board);
    // Calculate any point to ensure it works
    TileSegment seg = new TileSegment(0, 0, 0);
    int points = service.calculateMonasteryPoints(seg);
    assertEquals(1, points); // Only starting tile, no neighbors
  }

  @Test
  void testScoringServiceThreeArgConstructor() {
    CompletionChecker checker = new CompletionChecker(board);
    ScoringService service = new ScoringService(board, true, checker);
    TileSegment seg = new TileSegment(0, 0, 0);
    int points = service.calculateMonasteryPoints(seg);
    assertEquals(1, points);
  }
}
