package fr.ubordeaux.pdp.carcassonne.model.scoring;

import fr.ubordeaux.pdp.carcassonne.model.IPlayer;
import fr.ubordeaux.pdp.carcassonne.model.TileSegment;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Utility class responsible for determining the majority owners of structures. */
public class OwnerChecker implements IOwnerChecker {
  private final Map<TileSegment, IPlayer> meeples;

  /**
   * Creates an OwnerChecker backed by the given meeple placement map.
   *
   * @param meeples a map from tile segments to the players who placed meeples on them
   */
  public OwnerChecker(Map<TileSegment, IPlayer> meeples) {
    this.meeples = meeples;
  }

  /**
   * Returns the segments from the given structure that have meeples placed on them.
   *
   * @param structureSegments the full set of segments in the structure
   * @return the subset of segments that have meeples
   */
  @Override
  public Set<TileSegment> getMeeplesSegments(Set<TileSegment> structureSegments) {
    Set<TileSegment> meepleSegments = new HashSet<>();
    for (TileSegment segment : meeples.keySet()) {
      if (structureSegments.contains(segment)) {
        meepleSegments.add(segment);
      }
    }
    return meepleSegments;
  }

  /**
   * Returns the players with the highest meeple count on the given meeple segments.
   *
   * @param meepleSegments the segments that have meeples placed on them
   * @return list of players who are majority owners
   */
  @Override
  public List<IPlayer> getMajorityOwners(Set<TileSegment> meepleSegments) {
    // Implementation for finding majority owners based on meeple segments

    List<IPlayer> majorityOwners = new ArrayList<>();
    Map<IPlayer, Integer> playerMeepleCount = new HashMap<>();
    // Count the number of meeples each player has on the structure
    for (TileSegment segment : meepleSegments) {
      IPlayer owner = meeples.get(segment);
      if (owner != null) {
        playerMeepleCount.put(owner, playerMeepleCount.getOrDefault(owner, 0) + 1);
      }
    }
    // If no player has placed any meeple on the structure, return an empty list
    if (playerMeepleCount.isEmpty()) {
      return new ArrayList<>();
    }

    // Find the maximum number of meeples placed by any player
    int maxMeeples = Collections.max(playerMeepleCount.values());

    // Return the list of players who have placed the maximum number of meeples
    playerMeepleCount.forEach(
        (player, meepleCount) -> {
          if (meepleCount == maxMeeples) {
            majorityOwners.add(player);
          }
        });

    return majorityOwners;
  }
}

// public List<IPlayer> getMajorityOwners(Set<TileSegment> structureSegments) {
// Map<IPlayer, Integer> playerMeeplesCount = new HashMap<>();
// // Count the number of meeples each player has on the structure
// for (TileSegment segment : structureSegments) {
// IPlayer owner = meeples.get(segment);
// if (owner != null) {
// Integer currentCount = playerMeeplesCount.get(owner);
// if (currentCount == null) {
// currentCount = 0;
// }
// playerMeeplesCount.put(owner, currentCount + 1);
// }
// }
// // If no player has placed any meeple on the structure, return an empty list
// if (playerMeeplesCount.isEmpty()) {
// return new ArrayList<>();
// }

// // Find the maximum number of meeples placed by any player
// int maxMeeples = Collections.max(playerMeeplesCount.values());

// // If no player has placed any meeple, return an empty list
// if (maxMeeples == 0) {
// return new ArrayList<>();
// }

// // Return the list of players who have placed the maximum number of meeples
// List<IPlayer> majorityOwners = new ArrayList<>();
// playerMeeplesCount.forEach((player, meeples) -> {
// if (meeples == maxMeeples) {
// majorityOwners.add(player);
// }
// });
// return majorityOwners;
// }
