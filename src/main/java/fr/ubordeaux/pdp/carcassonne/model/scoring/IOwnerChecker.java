package fr.ubordeaux.pdp.carcassonne.model.scoring;

import fr.ubordeaux.pdp.carcassonne.model.IPlayer;
import fr.ubordeaux.pdp.carcassonne.model.TileSegment;
import java.util.List;
import java.util.Set;

/** Defines the contract for determining the majority owners of structures. */
@SuppressWarnings("checkstyle:AbbreviationAsWordInName")
public interface IOwnerChecker {

  /**
   * Determines the majority owner(s) of a structure based on meeple placement.
   *
   * @param meeplesSegments the set of segments that have meeples placed on them
   * @return a list of players who are majority owners
   */
  List<IPlayer> getMajorityOwners(Set<TileSegment> meeplesSegments);

  /**
   * Retrieves the segments of a structure that have meeples placed on them.
   *
   * @param structureSegments the set of segments representing the structure
   * @return a set of segments from the structure that have meeples placed on them
   */
  Set<TileSegment> getMeeplesSegments(Set<TileSegment> structureSegments);
}
