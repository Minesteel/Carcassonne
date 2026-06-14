package fr.ubordeaux.pdp.carcassonne.ai.heuristic;

import fr.ubordeaux.pdp.carcassonne.model.IBoard;
import fr.ubordeaux.pdp.carcassonne.model.IPlayer;
import fr.ubordeaux.pdp.carcassonne.model.ITile;
import fr.ubordeaux.pdp.carcassonne.model.Position;
import fr.ubordeaux.pdp.carcassonne.model.SideType;
import fr.ubordeaux.pdp.carcassonne.model.TileSegment;
import fr.ubordeaux.pdp.carcassonne.model.graph.IAdjacencyList;
import fr.ubordeaux.pdp.carcassonne.model.scoring.CompletionChecker;
import fr.ubordeaux.pdp.carcassonne.model.scoring.OwnerChecker;
import fr.ubordeaux.pdp.carcassonne.model.scoring.ScoringService;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Shared structure scoring logic used by heuristic profiles. */
final class HeuristicStructureEvaluator {

  private HeuristicStructureEvaluator() {
    // Utility class.
  }

  static double evaluateStructures(
      IBoard board,
      IPlayer player,
      IPlayer opponent,
      double cityWeight,
      double roadWeight,
      double monasteryWeight,
      double opponentOwnershipFactor,
      double sharedOwnershipFactor) {
    IAdjacencyList<TileSegment> graph = board.getGraph();
    Map<TileSegment, IPlayer> meeples = board.getMeeples();
    Map<Integer, Position> positionsById = board.getTilePositionsById();
    Map<Position, ITile> tilesByPosition = board.getTilesByPosition();

    CompletionChecker completion = new CompletionChecker(board);
    ScoringService scoring = new ScoringService(board, false, completion);
    OwnerChecker ownerChecker = new OwnerChecker(meeples);

    double bonus = 0.0;
    Set<TileSegment> visited = new HashSet<>();

    for (TileSegment segment : graph.getAllNodes()) {
      if (visited.contains(segment)) {
        continue;
      }
      Set<TileSegment> component = graph.getConnectedComponents(segment);
      visited.addAll(component);

      if (!hasAnyMeeple(component, meeples)) {
        continue;
      }

      SideType type = getStructureType(segment, positionsById, tilesByPosition);
      if (type == null) {
        continue;
      }

      double potentialPoints = 0.0;
      double weight = 0.0;
      boolean isComplete = false;

      switch (type) {
        case CITY -> {
          isComplete = completion.isCityComplete(component);
          if (!isComplete) {
            potentialPoints = scoring.calculateIncompleteCityPoints(segment);
            weight = cityWeight;
          }
        }

        case ROAD -> {
          isComplete = completion.isRoadComplete(component);
          if (!isComplete) {
            potentialPoints = scoring.calculateRoadPoints(segment);
            weight = roadWeight;
          }
        }

        case FIELD -> {
          // Fields are scored at end game only.
        }

        default -> {
          // No-op for other side types.
        }
      }

      if (potentialPoints > 0 && !isComplete) {
        double ownershipFactor =
            getOwnershipFactor(
                component,
                ownerChecker,
                player,
                opponent,
                opponentOwnershipFactor,
                sharedOwnershipFactor);
        bonus += weight * potentialPoints * ownershipFactor;
      }
    }

    bonus +=
        evaluateMonasteries(
            player,
            opponent,
            meeples,
            positionsById,
            tilesByPosition,
            scoring,
            completion,
            monasteryWeight);

    return bonus;
  }

  private static double evaluateMonasteries(
      IPlayer player,
      IPlayer opponent,
      Map<TileSegment, IPlayer> meeples,
      Map<Integer, Position> positionsById,
      Map<Position, ITile> tilesByPosition,
      ScoringService scoring,
      CompletionChecker completion,
      double monasteryWeight) {
    double bonus = 0.0;

    for (Map.Entry<TileSegment, IPlayer> entry : meeples.entrySet()) {
      TileSegment seg = entry.getKey();
      Position pos = positionsById.get(seg.tileId());
      if (pos == null) {
        continue;
      }
      ITile tile = tilesByPosition.get(pos);
      if (tile == null || !tile.hasMonastery()) {
        continue;
      }

      if (completion.isMonasteryComplete(seg)) {
        continue;
      }

      int points = scoring.calculateMonasteryPoints(seg);
      IPlayer owner = entry.getValue();
      double factor = (owner == player) ? 1.0 : (owner == opponent) ? -1.0 : 0.0;
      bonus += monasteryWeight * points * factor;
    }

    return bonus;
  }

  private static double getOwnershipFactor(
      Set<TileSegment> component,
      OwnerChecker ownerChecker,
      IPlayer player,
      IPlayer opponent,
      double opponentOwnershipFactor,
      double sharedOwnershipFactor) {
    Set<TileSegment> meepleSegments = ownerChecker.getMeeplesSegments(component);
    List<IPlayer> owners = ownerChecker.getMajorityOwners(meepleSegments);
    if (owners.isEmpty()) {
      return 0.0;
    }

    boolean playerOwns = owners.contains(player);
    boolean opponentOwns = owners.contains(opponent);

    if (playerOwns && !opponentOwns) {
      return 1.0;
    }
    if (!playerOwns && opponentOwns) {
      return opponentOwnershipFactor;
    }
    if (playerOwns && opponentOwns) {
      return sharedOwnershipFactor;
    }
    return 0.0;
  }

  private static boolean hasAnyMeeple(
      Set<TileSegment> component, Map<TileSegment, IPlayer> meeples) {
    for (TileSegment seg : component) {
      if (meeples.containsKey(seg)) {
        return true;
      }
    }
    return false;
  }

  private static SideType getStructureType(
      TileSegment segment,
      Map<Integer, Position> positionsById,
      Map<Position, ITile> tilesByPosition) {
    Position pos = positionsById.get(segment.tileId());
    if (pos == null) {
      return null;
    }
    ITile tile = tilesByPosition.get(pos);
    if (tile == null) {
      return null;
    }
    return tile.getSide(segment.side());
  }
}
