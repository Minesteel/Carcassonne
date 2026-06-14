package fr.ubordeaux.pdp.carcassonne.model.scoring;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import fr.ubordeaux.pdp.carcassonne.config.GameConfig;
import fr.ubordeaux.pdp.carcassonne.model.FeatureType;
import fr.ubordeaux.pdp.carcassonne.model.GameEngine;
import fr.ubordeaux.pdp.carcassonne.model.IBoard;
import fr.ubordeaux.pdp.carcassonne.model.TileSegment;
import java.io.IOException;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

@SuppressWarnings({"checkstyle:MissingJavadocType", "checkstyle:MagicNumber"})
class CompletionCheckerExtendedTest {

  private IBoard board;
  private CompletionChecker checker;

  @BeforeEach
  void setUp() throws IOException {
    GameConfig config = new GameConfig.Builder().seed(42).build();
    GameEngine engine = new GameEngine(config);
    engine.newGame(Arrays.asList("Alice", "Bob"));
    board = engine.getBoard();
    checker = new CompletionChecker(board);
  }

  @Test
  void testIsFeatureCompleteCityDispatch() {
    // The start tile (id=0) is at (0,0). Use segments referencing it.
    Set<TileSegment> segments = new HashSet<>();
    segments.add(new TileSegment(0, 0, 1)); // Start tile, north side
    // isFeatureComplete should call isCityComplete
    // Result depends on whether north side has a neighbor
    checker.isFeatureComplete(segments, FeatureType.CITY);
    // Just verify dispatch doesn't throw
  }

  @Test
  void testIsFeatureCompleteRoadDispatch() {
    Set<TileSegment> segments = new HashSet<>();
    segments.add(new TileSegment(0, 1, 1)); // Start tile, east side
    checker.isFeatureComplete(segments, FeatureType.ROAD);
  }

  @Test
  void testIsFeatureCompleteMonasteryDispatch() {
    Set<TileSegment> segments = new HashSet<>();
    segments.add(new TileSegment(0, 4, 0)); // Start tile, monastery
    boolean result = checker.isFeatureComplete(segments, FeatureType.MONASTERY);
    // Monastery is incomplete because start tile has no neighbors around it
    assertFalse(result);
  }

  @Test
  void testIsFeatureCompleteMonasteryMultipleSegmentsThrows() {
    Set<TileSegment> segments = new HashSet<>();
    segments.add(new TileSegment(0, 4, 0));
    segments.add(new TileSegment(1, 4, 0));
    assertThrows(
        IllegalArgumentException.class,
        () -> checker.isFeatureComplete(segments, FeatureType.MONASTERY));
  }

  @Test
  void testIsFeatureCompleteFieldReturnsAlwaysFalse() {
    Set<TileSegment> segments = new HashSet<>();
    segments.add(new TileSegment(0, 0, 0));
    assertFalse(checker.isFeatureComplete(segments, FeatureType.FIELD));
  }

  @Test
  void testIsMonasteryCompleteNonExistentTile() {
    TileSegment seg = new TileSegment(9999, 4, 0);
    assertFalse(checker.isMonasteryComplete(seg));
  }

  @Test
  void testIsCityCompleteNonExistentTileId() {
    Set<TileSegment> segments = new HashSet<>();
    segments.add(new TileSegment(9999, 0, 1)); // Non-existent tile
    // Should return true (all segments skipped because pos == null)
    assertTrue(checker.isCityComplete(segments));
  }

  @Test
  void testIsRoadCompleteNonExistentTileId() {
    Set<TileSegment> segments = new HashSet<>();
    segments.add(new TileSegment(9999, 1, 1)); // Non-existent tile
    assertTrue(checker.isRoadComplete(segments));
  }

  @Test
  void testIsCityCompleteEmptySegments() {
    Set<TileSegment> segments = new HashSet<>();
    assertTrue(checker.isCityComplete(segments));
  }

  @Test
  void testIsRoadCompleteEmptySegments() {
    Set<TileSegment> segments = new HashSet<>();
    assertTrue(checker.isRoadComplete(segments));
  }
}
