package fr.ubordeaux.pdp.carcassonne.model.scoring;

import fr.ubordeaux.pdp.carcassonne.model.FeatureType;
import fr.ubordeaux.pdp.carcassonne.model.TileSegment;

/** Defines the contract for scoring services in the Carcassonne game. */
@SuppressWarnings("checkstyle:AbbreviationAsWordInName")
public interface IScoringService {

  /**
   * Calculates the points for a completed city.
   *
   * @param citySegment the segment of the city to calculate points for
   * @return the total points for the city
   */
  int calculateCityPoints(TileSegment citySegment);

  /**
   * Calculates the points for an incomplete city at the end of the game.
   *
   * @param citySegment the segment of the city to calculate points for
   * @return the total points for the incomplete city
   */
  int calculateIncompleteCityPoints(TileSegment citySegment);

  /**
   * Calculates the points for a completed road.
   *
   * @param roadSegment the segment of the road to calculate points for
   * @return the total points for the road
   */
  int calculateRoadPoints(TileSegment roadSegment);

  /**
   * Calculates the points for a monastery based on surrounding tiles.
   *
   * @param monasterySegment the segment of the monastery to calculate points for
   * @return the total points for the monastery
   */
  int calculateMonasteryPoints(TileSegment monasterySegment);

  /**
   * Calculates the points for a field at the end of the game.
   *
   * @param fieldSegment the segment of the field to calculate points for
   * @return the total points for the field
   */
  int calculateFieldPoints(TileSegment fieldSegment);

  /**
   * Calculates the points for a feature based on its type and completion status.
   *
   * @param segment the segment identifying the feature
   * @param isComplete true if the feature is complete
   * @param featureType the type of the feature
   * @return the total points for the feature
   */
  int calculateFeaturePoints(TileSegment segment, boolean isComplete, FeatureType featureType);
}
