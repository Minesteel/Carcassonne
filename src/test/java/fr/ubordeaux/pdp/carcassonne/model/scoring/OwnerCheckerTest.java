package fr.ubordeaux.pdp.carcassonne.model.scoring;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import fr.ubordeaux.pdp.carcassonne.model.IPlayer;
import fr.ubordeaux.pdp.carcassonne.model.Player;
import fr.ubordeaux.pdp.carcassonne.model.TileSegment;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class OwnerCheckerTest {

  private OwnerChecker checker;
  private Map<TileSegment, IPlayer> meeples;

  // Constantes pour les IDs de tuiles et indices de meeples
  private static final int TILE_ID_1 = 1;
  private static final int TILE_ID_2 = 2;
  private static final int TILE_ID_3 = 3;
  private static final int TILE_ID_4 = 4;
  private static final int TILE_ID_5 = 5;
  private static final int TILE_ID_6 = 6;
  private static final int TILE_ID_7 = 7;
  private static final int TILE_ID_8 = 8;
  private static final int TILE_ID_9 = 9;
  private static final int TILE_ID_10 = 10;
  private static final int MEEPLE_INDEX_0 = 0;
  private static final int MEEPLE_INDEX_1 = 1;
  private static final int MEEPLE_INDEX_2 = 2;

  @BeforeEach
  void setUp() {
    meeples = new HashMap<>();
    checker = new OwnerChecker(meeples);
  }

  /** Méthode utilitaire pour créer un segment de tuile. */
  private TileSegment createSegment(int tileId, int side, int meepleIndex) {
    return new TileSegment(tileId, side, meepleIndex);
  }

  /** Méthode utilitaire pour créer un ensemble de segments de tuile. */
  private Set<TileSegment> createSegments(int tileId, int side, int... meepleIndices) {
    Set<TileSegment> segments = new HashSet<>();
    for (int meepleIndex : meepleIndices) {
      segments.add(createSegment(tileId, side, meepleIndex));
    }
    return segments;
  }

  /** Méthode utilitaire pour ajouter des meeples. */
  private void addMeeples(IPlayer player, int tileId, int side, int... meepleIndices) {
    for (int meepleIndex : meepleIndices) {
      meeples.put(createSegment(tileId, side, meepleIndex), player);
    }
  }

  /** Single player with meeples should be sole majority owner. */
  @Test
  void getMajorityOwners_singlePlayer_returnsPlayer() {
    Player p1 = new Player("Alice", 0);
    addMeeples(p1, TILE_ID_1, MEEPLE_INDEX_0, MEEPLE_INDEX_0, MEEPLE_INDEX_1);

    Set<TileSegment> structureSegments =
        createSegments(TILE_ID_1, MEEPLE_INDEX_0, MEEPLE_INDEX_0, MEEPLE_INDEX_1);
    List<IPlayer> owners = checker.getMajorityOwners(checker.getMeeplesSegments(structureSegments));

    assertEquals(1, owners.size(), "Should have one majority owner");
    assertTrue(owners.contains(p1), "Alice should be the majority owner");
  }

  /** Multiple players compete; most meeples wins. */
  @Test
  void getMajorityOwners_multiplePlayersUnequal_returnsMajority() {
    Player p1 = new Player("Alice", 0);
    Player p2 = new Player("Bob", 1);
    addMeeples(p1, TILE_ID_1, MEEPLE_INDEX_0, MEEPLE_INDEX_0, MEEPLE_INDEX_1);
    addMeeples(p2, TILE_ID_1, MEEPLE_INDEX_0, MEEPLE_INDEX_2);

    Set<TileSegment> structureSegments =
        createSegments(TILE_ID_1, MEEPLE_INDEX_0, MEEPLE_INDEX_0, MEEPLE_INDEX_1, MEEPLE_INDEX_2);
    List<IPlayer> owners = checker.getMajorityOwners(checker.getMeeplesSegments(structureSegments));

    assertEquals(1, owners.size(), "Should have one majority owner");
    assertTrue(owners.contains(p1), "Alice should be the majority owner");
    assertFalse(owners.contains(p2), "Bob should not be the majority owner");
  }

  /** Tie in meeple count → all tied players are returned. */
  @Test
  void getMajorityOwners_tieBreak_returnsAllTied() {
    Player p1 = new Player("Alice", 0);
    Player p2 = new Player("Bob", 1);
    addMeeples(p1, TILE_ID_1, MEEPLE_INDEX_0, MEEPLE_INDEX_0);
    addMeeples(p2, TILE_ID_1, MEEPLE_INDEX_0, MEEPLE_INDEX_1);

    Set<TileSegment> structureSegments =
        createSegments(TILE_ID_1, MEEPLE_INDEX_0, MEEPLE_INDEX_0, MEEPLE_INDEX_1);
    List<IPlayer> owners = checker.getMajorityOwners(checker.getMeeplesSegments(structureSegments));

    assertEquals(2, owners.size(), "Should have two majority owners");
    assertTrue(owners.contains(p1), "Alice should be a majority owner");
    assertTrue(owners.contains(p2), "Bob should be a majority owner");
  }

  /** No meeples placed → empty list. */
  @Test
  void getMajorityOwners_noMeeples_returnsEmpty() {
    Set<TileSegment> structureSegments =
        createSegments(TILE_ID_1, MEEPLE_INDEX_0, MEEPLE_INDEX_0, MEEPLE_INDEX_1);
    List<IPlayer> owners = checker.getMajorityOwners(checker.getMeeplesSegments(structureSegments));

    assertEquals(0, owners.size(), "Should have no majority owners");
  }

  /** Partial coverage → only present segments count. */
  @Test
  void getMajorityOwners_partialOverlap_ignoresMissingMeeples() {
    Player p1 = new Player("Alice", 0);
    addMeeples(p1, TILE_ID_1, MEEPLE_INDEX_0, MEEPLE_INDEX_0);

    Set<TileSegment> structureSegments =
        createSegments(TILE_ID_1, MEEPLE_INDEX_0, MEEPLE_INDEX_0, MEEPLE_INDEX_1, MEEPLE_INDEX_2);
    List<IPlayer> owners = checker.getMajorityOwners(checker.getMeeplesSegments(structureSegments));

    assertEquals(1, owners.size(), "Should have one majority owner");
    assertTrue(owners.contains(p1), "Alice should be the majority owner");
  }

  /**
   * Large city with multiple players and partial tie 10 tiles: 2 red meeples, 2 blue meeples, 1
   * yellow meeple Expected: red and blue players are majority owners (tie).
   */
  @Test
  void getMajorityOwners_largeCityPartialTie_returnsTiedMajority() {
    Player red = new Player("Red", 0);
    Player blue = new Player("Blue", 1);
    final Player yellow = new Player("Yellow", 2);

    // Red player has 2 meeples
    addMeeples(red, TILE_ID_1, MEEPLE_INDEX_0, MEEPLE_INDEX_0);
    addMeeples(red, TILE_ID_2, MEEPLE_INDEX_0, MEEPLE_INDEX_0);

    // Blue player has 2 meeples
    addMeeples(blue, TILE_ID_3, MEEPLE_INDEX_0, MEEPLE_INDEX_0);
    addMeeples(blue, TILE_ID_4, MEEPLE_INDEX_0, MEEPLE_INDEX_0);

    // Yellow player has 1 meeple
    addMeeples(yellow, TILE_ID_5, MEEPLE_INDEX_0, MEEPLE_INDEX_0);

    // Create a set representing 10 city segments
    Set<TileSegment> citySegments =
        Set.of(
            createSegment(TILE_ID_1, MEEPLE_INDEX_0, MEEPLE_INDEX_0),
            // Red
            createSegment(TILE_ID_2, MEEPLE_INDEX_0, MEEPLE_INDEX_0), // Red
            createSegment(TILE_ID_3, MEEPLE_INDEX_0, MEEPLE_INDEX_0), // Blue
            createSegment(TILE_ID_4, MEEPLE_INDEX_0, MEEPLE_INDEX_0), // Blue
            createSegment(TILE_ID_5, MEEPLE_INDEX_0, MEEPLE_INDEX_0), // Yellow
            createSegment(TILE_ID_6, MEEPLE_INDEX_0, MEEPLE_INDEX_0), // No meeple
            createSegment(TILE_ID_7, MEEPLE_INDEX_0, MEEPLE_INDEX_0), // No meeple
            createSegment(TILE_ID_8, MEEPLE_INDEX_0, MEEPLE_INDEX_0), // No meeple
            createSegment(TILE_ID_9, MEEPLE_INDEX_0, MEEPLE_INDEX_0), // No meeple
            createSegment(TILE_ID_10, MEEPLE_INDEX_0, MEEPLE_INDEX_0) // No meeple
            );

    List<IPlayer> owners = checker.getMajorityOwners(checker.getMeeplesSegments(citySegments));

    // Red and Blue have equal highest count (2 meeples each)
    assertEquals(2, owners.size(), "Should have two majority owners");
    assertTrue(owners.contains(red), "Red should be a majority owner");
    assertTrue(owners.contains(blue), "Blue should be a majority owner");
    assertFalse(owners.contains(yellow), "Yellow should not be a majority owner");
  }

  /** Test with no segments provided. */
  @Test
  void getMajorityOwners_noSegments_returnsEmpty() {
    Player p1 = new Player("Alice", 0);
    addMeeples(p1, TILE_ID_1, MEEPLE_INDEX_0, MEEPLE_INDEX_0);

    Set<TileSegment> structureSegments = new HashSet<>();
    List<IPlayer> owners = checker.getMajorityOwners(checker.getMeeplesSegments(structureSegments));

    assertEquals(0, owners.size(), "Should have no majority owners");
  }

  /** Test with segments that have no meeples. */
  @Test
  void getMajorityOwners_segmentsNoMeeples_returnsEmpty() {
    Player p1 = new Player("Alice", 0);
    addMeeples(p1, TILE_ID_1, MEEPLE_INDEX_0, MEEPLE_INDEX_0);

    Set<TileSegment> structureSegments =
        Set.of(
            createSegment(TILE_ID_2, MEEPLE_INDEX_0, MEEPLE_INDEX_0),
            createSegment(TILE_ID_3, MEEPLE_INDEX_0, MEEPLE_INDEX_0));

    List<IPlayer> owners = checker.getMajorityOwners(checker.getMeeplesSegments(structureSegments));

    assertEquals(0, owners.size(), "Should have no majority owners");
  }

  /** Test with multiple segments and multiple players with equal meeples. */
  @Test
  void getMajorityOwners_multipleSegmentsEqualMeeples_returnsAllTied() {
    Player p1 = new Player("Alice", 0);
    Player p2 = new Player("Bob", 1);

    addMeeples(p1, TILE_ID_1, MEEPLE_INDEX_0, MEEPLE_INDEX_0);
    addMeeples(p2, TILE_ID_2, MEEPLE_INDEX_0, MEEPLE_INDEX_0);

    Set<TileSegment> structureSegments =
        Set.of(
            createSegment(TILE_ID_1, MEEPLE_INDEX_0, MEEPLE_INDEX_0),
            createSegment(TILE_ID_2, MEEPLE_INDEX_0, MEEPLE_INDEX_0));

    List<IPlayer> owners = checker.getMajorityOwners(checker.getMeeplesSegments(structureSegments));

    assertEquals(2, owners.size(), "Should have two majority owners");
    assertTrue(owners.contains(p1), "Alice should be a majority owner");
    assertTrue(owners.contains(p2), "Bob should be a majority owner");
  }
}
