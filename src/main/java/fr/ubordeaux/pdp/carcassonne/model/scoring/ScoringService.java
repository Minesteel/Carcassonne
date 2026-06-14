package fr.ubordeaux.pdp.carcassonne.model.scoring;

import fr.ubordeaux.pdp.carcassonne.model.FeatureType;
import fr.ubordeaux.pdp.carcassonne.model.IBoard;
import fr.ubordeaux.pdp.carcassonne.model.ITile;
import fr.ubordeaux.pdp.carcassonne.model.Position;
import fr.ubordeaux.pdp.carcassonne.model.SideType;
import fr.ubordeaux.pdp.carcassonne.model.TileSegment;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/** Utility class for calculating scores for different game elements. */
public class ScoringService implements IScoringService {
  private final IBoard board;
  private final boolean isEndGame;
  private final ICompletionChecker completionChecker;

  /**
   * Creates a ScoringService for mid-game scoring with the default CompletionChecker.
   *
   * @param board the game board used to retrieve tile and meeple data
   */
  public ScoringService(IBoard board) {
    this.board = board;
    this.isEndGame = false;
    this.completionChecker = new CompletionChecker(board);
  }

  /**
   * Creates a ScoringService with explicit end-game flag and completion checker.
   *
   * @param board the game board used to retrieve tile and meeple data
   * @param isEndGame true if final scoring should be applied
   * @param completionChecker the checker used to determine structure completion
   */
  public ScoringService(IBoard board, boolean isEndGame, ICompletionChecker completionChecker) {
    this.board = board;
    this.isEndGame = isEndGame;
    this.completionChecker = completionChecker;
  }

  @Override
  public int calculateCityPoints(TileSegment citySegment) {
    Set<TileSegment> connected = board.getGraph().getConnectedComponents(citySegment);
    Set<Integer> tileIds = new HashSet<>();
    for (TileSegment segment : connected) {
      tileIds.add(segment.tileId());
    }
    int tileCount = tileIds.size();
    int shieldCount = countShields(tileIds);
    return tileCount * 2 + shieldCount * 2;
  }

  @Override
  public int calculateIncompleteCityPoints(TileSegment citySegment) {
    Set<TileSegment> connected = board.getGraph().getConnectedComponents(citySegment);
    Set<Integer> tileIds = new HashSet<>();
    for (TileSegment segment : connected) {
      tileIds.add(segment.tileId());
    }
    int tileCount = tileIds.size();
    int shieldCount = countShields(tileIds);
    return tileCount * 1 + shieldCount * 1;
  }

  /**
   * Counts the number of shields (banners) among the tiles identified by the given IDs.
   *
   * @param tileIds the set of tile IDs to check
   * @return the total number of shields found
   */
  private int countShields(Set<Integer> tileIds) {
    int shieldCount = 0;
    Map<Integer, Position> tilePositionsById = board.getTilePositionsById();
    Map<Position, ITile> tilesByPosition = board.getTilesByPosition();
    if (tilePositionsById != null && tilesByPosition != null) {
      for (Integer id : tileIds) {
        Position pos = tilePositionsById.get(id);
        if (pos != null) {
          ITile t = tilesByPosition.get(pos);
          if (t != null && t.hasBanner()) {
            shieldCount++;
          }
        }
      }
    }
    return shieldCount;
  }

  @Override
  public int calculateRoadPoints(TileSegment roadSegment) {
    Set<TileSegment> connected = board.getGraph().getConnectedComponents(roadSegment);
    Set<Integer> tileIds = new HashSet<>();
    for (TileSegment segment : connected) {
      tileIds.add(segment.tileId());
    }
    return tileIds.size();
  }

  @Override
  public int calculateMonasteryPoints(TileSegment monasterySegment) {
    int score = 1;
    Map<Integer, Position> tilePositionsById = board.getTilePositionsById();
    Map<Position, ITile> tilesByPosition = board.getTilesByPosition();
    Position center = tilePositionsById.get(monasterySegment.tileId());
    if (center != null) {
      for (int dx = -1; dx <= 1; dx++) {
        for (int dy = -1; dy <= 1; dy++) {
          if (dx == 0 && dy == 0) {
            continue;
          }
          Position p = new Position(center.x() + dx, center.y() + dy);
          if (tilesByPosition.containsKey(p)) {
            score++;
          }
        }
      }
    }
    return score;
  }

  @Override
  public int calculateFieldPoints(TileSegment fieldSegment) {
    if (!isEndGame) {
      return 0;
    }
    Set<TileSegment> fieldSegments = board.getGraph().getConnectedComponents(fieldSegment);
    // Track unique IDs of completed adjacent cities to avoid double-counting
    Set<Set<TileSegment>> completedCities = new HashSet<>();
    Map<Integer, Position> tilePositionsById = board.getTilePositionsById();
    Map<Position, ITile> tilesByPosition = board.getTilesByPosition();
    for (TileSegment segment : fieldSegments) {
      Position pos = tilePositionsById.get(segment.tileId());
      if (pos == null) {
        continue; // Skip if tile position is unknown
      }
      ITile tile = tilesByPosition.get(pos);
      if (tile == null) {
        continue; // Skip if tile doesn't exist
      }

      // Only consider segments that are actually fields (not
      // roads/cities/monasteries)
      if (tile.getSide(segment.side()) != SideType.FIELD) {
        continue;
      }

      // Check all 4 sides of the tile for adjacent cities
      for (int side = 0; side < 4; side++) {
        // Get the neighboring tile position (NORTH, EAST, SOUTH, WEST)
        Position neighbourPos = pos.getNeighbor(side);
        ITile neighbourTile = tilesByPosition.get(neighbourPos);
        if (neighbourTile == null) {
          continue; // No tile in this direction
        }
        // Check if the neighboring side is a CITY (opposite side due to (side + 2) % 4)
        if (neighbourTile.getSide((side + 2) % 4) == SideType.CITY) {
          // Create a segment representing the neighboring city's side
          // (side + 2) % 4 gets the opposite side (e.g., NORTH -> SOUTH)
          TileSegment neighbourCitySegment =
              new TileSegment(neighbourTile.getId(), (side + 2) % 4, 0);

          // Get ALL connected segments of the adjacent city
          Set<TileSegment> citySegments =
              board.getGraph().getConnectedComponents(neighbourCitySegment);

          // If the city is complete, count it for scoring
          if (completionChecker.isCityComplete(citySegments)) {
            // Add the entire city segment set to ensure uniqueness
            completedCities.add(citySegments);
          }
        }
      }
    }

    // 3 points per completed adjacent city
    return completedCities.size() * 3;
  }

  @Override
  public int calculateFeaturePoints(
      TileSegment segment, boolean isComplete, FeatureType featureType) {
    switch (featureType) {
      case CITY -> {
        if (!isComplete) {
          return calculateIncompleteCityPoints(segment);
        }
        return calculateCityPoints(segment);
      }
      case ROAD -> {
        return calculateRoadPoints(segment);
      }
      case MONASTERY -> {
        return calculateMonasteryPoints(segment);
      }
      case FIELD -> {
        return calculateFieldPoints(segment);
      }
      default -> {
        return 0;
      }
    }
  }
}
