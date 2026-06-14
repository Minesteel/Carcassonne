package fr.ubordeaux.pdp.carcassonne.ai;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import fr.ubordeaux.pdp.carcassonne.ai.heuristic.AggressiveHeuristic;
import fr.ubordeaux.pdp.carcassonne.ai.heuristic.DefensiveHeuristic;
import fr.ubordeaux.pdp.carcassonne.model.IBoard;
import fr.ubordeaux.pdp.carcassonne.model.IPlayer;
import fr.ubordeaux.pdp.carcassonne.model.ITile;
import fr.ubordeaux.pdp.carcassonne.model.Position;
import fr.ubordeaux.pdp.carcassonne.model.SideType;
import fr.ubordeaux.pdp.carcassonne.model.TileSegment;
import fr.ubordeaux.pdp.carcassonne.model.graph.IAdjacencyList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.Test;

@SuppressWarnings({
  "checkstyle:MissingJavadocType",
  "checkstyle:MagicNumber",
  "checkstyle:AbbreviationAsWordInName",
  "unchecked"
})
class HeuristicProfilesCoverageTest {

  @Test
  void aggressiveHeuristicEvaluatesComplexBoard() {
    IPlayer player = playerWith(14, 7);
    IPlayer opponent = playerWith(3, 5);
    IPlayer outsider = playerWith(0, 7);

    IBoard board = buildComplexBoard(player, opponent, outsider);

    AggressiveHeuristic heuristic = new AggressiveHeuristic();
    double score = heuristic.evaluate(board, player, opponent);

    assertTrue(Double.isFinite(score));
    assertTrue(score > 0.0);
  }

  @Test
  void defensiveHeuristicEvaluatesComplexBoard() {
    IPlayer player = playerWith(12, 7);
    IPlayer opponent = playerWith(2, 6);
    IPlayer outsider = playerWith(0, 7);

    IBoard board = buildComplexBoard(player, opponent, outsider);

    DefensiveHeuristic heuristic = new DefensiveHeuristic();
    double score = heuristic.evaluate(board, player, opponent);

    assertTrue(Double.isFinite(score));
    assertTrue(score > 0.0);
  }

  @Test
  void bothProfilesReactDifferentlyToSameState() {
    IPlayer player = playerWith(6, 6);
    IPlayer opponent = playerWith(6, 6);
    IPlayer outsider = playerWith(0, 7);

    IBoard board = buildComplexBoard(player, opponent, outsider);

    double aggressive = new AggressiveHeuristic().evaluate(board, player, opponent);
    double defensive = new DefensiveHeuristic().evaluate(board, player, opponent);

    assertTrue(Double.isFinite(aggressive));
    assertTrue(Double.isFinite(defensive));
    assertNotEquals(aggressive, defensive);
    assertFalse(Double.isNaN(aggressive - defensive));
  }

  private static IPlayer playerWith(int score, int meeples) {
    IPlayer player = mock(IPlayer.class);
    when(player.getScore()).thenReturn(score);
    when(player.getMeeples()).thenReturn(meeples);
    return player;
  }

  private static IBoard buildComplexBoard(IPlayer player, IPlayer opponent, IPlayer outsider) {
    final IBoard board = mock(IBoard.class);
    final IAdjacencyList<TileSegment> graph = mock(IAdjacencyList.class);

    // Segments covered in graph traversal.
    TileSegment cityPlayer = new TileSegment(1, 0, 0);
    TileSegment cityOpponent = new TileSegment(2, 0, 0);
    TileSegment citySharedA = new TileSegment(3, 0, 0);
    TileSegment citySharedB = new TileSegment(4, 0, 0);
    TileSegment roadPlayer = new TileSegment(5, 1, 1);
    TileSegment fieldPlayer = new TileSegment(6, 2, 1);
    TileSegment missingPosition = new TileSegment(7, 0, 0);
    TileSegment missingTile = new TileSegment(8, 0, 0);
    TileSegment cityNoMeeple = new TileSegment(9, 0, 0);
    TileSegment cityNullOwner = new TileSegment(10, 0, 0);
    TileSegment cityOutsider = new TileSegment(11, 0, 0);
    TileSegment cityComplete = new TileSegment(12, 0, 0);

    final Set<TileSegment> allNodes =
        new LinkedHashSet<>(
            List.of(
                cityPlayer,
                cityOpponent,
                citySharedA,
                citySharedB,
                roadPlayer,
                fieldPlayer,
                missingPosition,
                missingTile,
                cityNoMeeple,
                cityNullOwner,
                cityOutsider,
                cityComplete));

    Map<TileSegment, Set<TileSegment>> components = new HashMap<>();
    components.put(cityPlayer, Set.of(cityPlayer));
    components.put(cityOpponent, Set.of(cityOpponent));
    Set<TileSegment> shared = Set.of(citySharedA, citySharedB);
    components.put(citySharedA, shared);
    components.put(citySharedB, shared);
    components.put(roadPlayer, Set.of(roadPlayer));
    components.put(fieldPlayer, Set.of(fieldPlayer));
    components.put(missingPosition, Set.of(missingPosition));
    components.put(missingTile, Set.of(missingTile));
    components.put(cityNoMeeple, Set.of(cityNoMeeple));
    components.put(cityNullOwner, Set.of(cityNullOwner));
    components.put(cityOutsider, Set.of(cityOutsider));
    components.put(cityComplete, Set.of(cityComplete));

    when(graph.getAllNodes()).thenReturn(allNodes);
    when(graph.getConnectedComponents(any()))
        .thenAnswer(
            invocation -> {
              TileSegment key = invocation.getArgument(0);
              return components.getOrDefault(key, Set.of(key));
            });

    Map<TileSegment, IPlayer> meeples = new HashMap<>();
    meeples.put(cityPlayer, player);
    meeples.put(cityOpponent, opponent);
    meeples.put(citySharedA, player);
    meeples.put(citySharedB, opponent);
    meeples.put(roadPlayer, player);
    meeples.put(fieldPlayer, player);
    meeples.put(missingPosition, player);
    meeples.put(missingTile, player);
    meeples.put(cityNullOwner, null);
    meeples.put(cityOutsider, outsider);
    meeples.put(cityComplete, player);

    // Monastery entries are evaluated independently from graph traversal.
    TileSegment monasteryPlayer = new TileSegment(20, 4, 0);
    TileSegment monasteryOpponent = new TileSegment(21, 4, 0);
    TileSegment monasteryOutsider = new TileSegment(22, 4, 0);
    TileSegment monasteryMissingPos = new TileSegment(23, 4, 0);
    TileSegment monasteryMissingTile = new TileSegment(24, 4, 0);
    TileSegment monasteryComplete = new TileSegment(25, 4, 0);

    meeples.put(monasteryPlayer, player);
    meeples.put(monasteryOpponent, opponent);
    meeples.put(monasteryOutsider, outsider);
    meeples.put(monasteryMissingPos, player);
    meeples.put(monasteryMissingTile, player);
    meeples.put(monasteryComplete, player);

    Map<Integer, Position> positionsById = new HashMap<>();
    positionsById.put(1, new Position(0, 0));
    positionsById.put(2, new Position(10, 0));
    positionsById.put(3, new Position(20, 0));
    positionsById.put(4, new Position(21, 0));
    positionsById.put(5, new Position(30, 0));
    positionsById.put(6, new Position(40, 0));
    positionsById.put(8, new Position(50, 0));
    positionsById.put(9, new Position(60, 0));
    positionsById.put(10, new Position(70, 0));
    positionsById.put(11, new Position(80, 0));
    positionsById.put(12, new Position(90, 0));

    positionsById.put(20, new Position(0, 20));
    positionsById.put(21, new Position(10, 20));
    positionsById.put(22, new Position(20, 20));
    positionsById.put(24, new Position(30, 20));
    positionsById.put(25, new Position(40, 20));

    Map<Position, ITile> tilesByPosition = new HashMap<>();
    tilesByPosition.put(
        new Position(0, 0),
        tile(SideType.CITY, SideType.FIELD, SideType.FIELD, SideType.FIELD, false, false));
    tilesByPosition.put(
        new Position(10, 0),
        tile(SideType.CITY, SideType.FIELD, SideType.FIELD, SideType.FIELD, false, false));
    tilesByPosition.put(
        new Position(20, 0),
        tile(SideType.CITY, SideType.FIELD, SideType.FIELD, SideType.FIELD, false, false));
    tilesByPosition.put(
        new Position(21, 0),
        tile(SideType.CITY, SideType.FIELD, SideType.FIELD, SideType.FIELD, false, false));
    tilesByPosition.put(
        new Position(30, 0),
        tile(SideType.FIELD, SideType.ROAD, SideType.FIELD, SideType.FIELD, false, false));
    tilesByPosition.put(
        new Position(40, 0),
        tile(SideType.FIELD, SideType.FIELD, SideType.FIELD, SideType.FIELD, false, false));
    tilesByPosition.put(
        new Position(60, 0),
        tile(SideType.CITY, SideType.FIELD, SideType.FIELD, SideType.FIELD, false, false));
    tilesByPosition.put(
        new Position(70, 0),
        tile(SideType.CITY, SideType.FIELD, SideType.FIELD, SideType.FIELD, false, false));
    tilesByPosition.put(
        new Position(80, 0),
        tile(SideType.CITY, SideType.FIELD, SideType.FIELD, SideType.FIELD, false, false));

    Position completeCityPos = new Position(90, 0);
    tilesByPosition.put(
        completeCityPos,
        tile(SideType.CITY, SideType.FIELD, SideType.FIELD, SideType.FIELD, false, false));
    tilesByPosition.put(
        completeCityPos.getNeighbor(0),
        tile(SideType.FIELD, SideType.FIELD, SideType.FIELD, SideType.FIELD, false, false));

    tilesByPosition.put(
        new Position(0, 20),
        tile(SideType.FIELD, SideType.FIELD, SideType.FIELD, SideType.FIELD, false, true));
    tilesByPosition.put(
        new Position(10, 20),
        tile(SideType.FIELD, SideType.FIELD, SideType.FIELD, SideType.FIELD, false, true));
    tilesByPosition.put(
        new Position(20, 20),
        tile(SideType.FIELD, SideType.FIELD, SideType.FIELD, SideType.FIELD, false, true));

    Position monasteryCompletePos = new Position(40, 20);
    tilesByPosition.put(
        monasteryCompletePos,
        tile(SideType.FIELD, SideType.FIELD, SideType.FIELD, SideType.FIELD, false, true));
    for (int dx = -1; dx <= 1; dx++) {
      for (int dy = -1; dy <= 1; dy++) {
        if (dx == 0 && dy == 0) {
          continue;
        }
        tilesByPosition.put(
            new Position(monasteryCompletePos.x() + dx, monasteryCompletePos.y() + dy),
            tile(SideType.FIELD, SideType.FIELD, SideType.FIELD, SideType.FIELD, false, false));
      }
    }

    when(board.getGraph()).thenReturn(graph);
    when(board.getMeeples()).thenReturn(meeples);
    when(board.getTilePositionsById()).thenReturn(positionsById);
    when(board.getTilesByPosition()).thenReturn(tilesByPosition);

    return board;
  }

  private static ITile tile(
      SideType north,
      SideType east,
      SideType south,
      SideType west,
      boolean banner,
      boolean monastery) {
    ITile tile = mock(ITile.class);
    when(tile.getSide(anyInt()))
        .thenAnswer(
            invocation -> {
              int side = invocation.getArgument(0);
              return switch (side) {
                case 0 -> north;
                case 1 -> east;
                case 2 -> south;
                case 3 -> west;
                default -> SideType.FIELD;
              };
            });
    when(tile.hasBanner()).thenReturn(banner);
    when(tile.hasMonastery()).thenReturn(monastery);
    return tile;
  }
}
