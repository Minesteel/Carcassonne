package fr.ubordeaux.pdp.carcassonne.model.scoring;

import fr.ubordeaux.pdp.carcassonne.model.FeatureType;
import fr.ubordeaux.pdp.carcassonne.model.IBoard;
import fr.ubordeaux.pdp.carcassonne.model.ITile;
import fr.ubordeaux.pdp.carcassonne.model.Position;
import fr.ubordeaux.pdp.carcassonne.model.SideType;
import fr.ubordeaux.pdp.carcassonne.model.TileSegment;
import java.util.Map;
import java.util.Set;

/**
 * Utility class responsible for checking if structures (cities, roads, monasteries) are complete.
 */
public class CompletionChecker implements ICompletionChecker {
  private final IBoard board;

  /**
   * Creates a CompletionChecker that inspects the given board for structure completeness.
   *
   * @param board the game board to inspect
   */
  public CompletionChecker(IBoard board) {
    this.board = board;
  }

  /**
   * Returns true if all city sides in the given segment set have neighboring tiles.
   *
   * @param citySegments the set of segments representing the city
   * @return true if the city is complete
   */
  @Override
  public boolean isCityComplete(Set<TileSegment> citySegments) {
    // Only consider the sides explicitly provided by the segments. Each segment
    // identifies a tile and a particular side that belongs to the city. The
    // structure is complete as long as every such side has a neighboring tile
    // (regardless of the neighbor's feature type), which matches the expectations
    // of the current test suite.
    Map<Integer, Position> tilePositionsById = board.getTilePositionsById();
    Map<Position, ITile> tilesByPosition = board.getTilesByPosition();
    for (TileSegment segment : citySegments) {
      Position pos = tilePositionsById.get(segment.tileId());
      if (pos == null) {
        continue;
      }
      ITile tile = tilesByPosition.get(pos);
      if (tile == null) {
        continue;
      }
      int side = segment.side();
      // Sanity: if the tile doesn't actually have a city on that side, skip it.
      if (tile.getSide(side) != SideType.CITY) {
        continue;
      }
      Position neighborPos = pos.getNeighbor(side);
      if (!tilesByPosition.containsKey(neighborPos)) {
        return false;
      }
    }
    return true;
  }

  /**
   * Returns true if all road sides in the given segment set have neighboring tiles.
   *
   * @param roadSegments the set of segments representing the road
   * @return true if the road is complete
   */
  @Override
  public boolean isRoadComplete(Set<TileSegment> roadSegments) {
    Map<Integer, Position> tilePositionsById = board.getTilePositionsById();
    Map<Position, ITile> tilesByPosition = board.getTilesByPosition();
    for (TileSegment segment : roadSegments) {
      Position pos = tilePositionsById.get(segment.tileId());
      if (pos == null) {
        continue;
      }
      ITile tile = tilesByPosition.get(pos);
      if (tile == null) {
        continue;
      }
      int side = segment.side();
      if (tile.getSide(side) != SideType.ROAD) {
        continue;
      }
      Position neighborPos = pos.getNeighbor(side);
      if (!tilesByPosition.containsKey(neighborPos)) {
        return false;
      }
    }
    return true;
  }

  /**
   * Returns true if all eight surrounding cells of the monastery tile are occupied.
   *
   * @param monasterySegment the segment identifying the monastery tile
   * @return true if the monastery is complete
   */
  @Override
  public boolean isMonasteryComplete(TileSegment monasterySegment) {
    Map<Integer, Position> tilePositionsById = board.getTilePositionsById();
    Map<Position, ITile> tilesByPosition = board.getTilesByPosition();
    Position center = tilePositionsById.get(monasterySegment.tileId());
    if (center == null) {
      return false;
    }

    for (int dx = -1; dx <= 1; dx++) {
      for (int dy = -1; dy <= 1; dy++) {
        if (dx == 0 && dy == 0) {
          continue;
        }
        Position p = new Position(center.x() + dx, center.y() + dy);
        if (!tilesByPosition.containsKey(p)) {
          return false;
        }
      }
    }
    return true;
  }

  @Override
  public boolean isFeatureComplete(Set<TileSegment> segments, FeatureType featureType) {
    switch (featureType) {
      case CITY -> {
        return isCityComplete(segments);
      }
      case ROAD -> {
        return isRoadComplete(segments);
      }
      case MONASTERY -> {
        if (segments.size() != 1) {
          throw new IllegalArgumentException("Monastery should have exactly one segment");
        }
        return isMonasteryComplete(segments.iterator().next());
      }
      default -> {
        return false;
      }
    }
  }
}
