package fr.ubordeaux.pdp.carcassonne.model.scoring;

import fr.ubordeaux.pdp.carcassonne.model.FeatureType;
import fr.ubordeaux.pdp.carcassonne.model.TileSegment;
import java.util.Set;

/** Defines the contract for checking whether game structures are complete. */
@SuppressWarnings("checkstyle:AbbreviationAsWordInName")
public interface ICompletionChecker {

  /**
   * Checks if a city is complete.
   *
   * @param citySegments the set of segments representing the city
   * @return true if the city is complete, false otherwise
   */
  boolean isCityComplete(Set<TileSegment> citySegments);

  /**
   * Checks if a road is complete.
   *
   * @param roadSegments the set of segments representing the road
   * @return true if the road is complete, false otherwise
   */
  boolean isRoadComplete(Set<TileSegment> roadSegments);

  /**
   * Checks if a monastery is complete.
   *
   * @param monasterySegment the segment of the monastery to check
   * @return true if the monastery is complete, false otherwise
   */
  boolean isMonasteryComplete(TileSegment monasterySegment);

  /**
   * Checks if a feature is complete based on its type.
   *
   * @param segments the set of segments representing the feature
   * @param featureType the type of feature to check for completion
   * @return true if the feature is complete, false otherwise
   */
  boolean isFeatureComplete(Set<TileSegment> segments, FeatureType featureType);
}
