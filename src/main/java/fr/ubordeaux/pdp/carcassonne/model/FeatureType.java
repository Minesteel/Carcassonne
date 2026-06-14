package fr.ubordeaux.pdp.carcassonne.model;

/** Enumerates the types of geographic features that can appear on a Carcassonne tile. */
public enum FeatureType {
  CITY,
  ROAD,
  MONASTERY,
  FIELD,
  STREAM;

  /**
   * Returns the FeatureType corresponding to the given tile side.
   *
   * @param tile the tile to inspect
   * @param side the side index to check
   * @return the FeatureType for the given side
   */
  public static FeatureType getFeatureType(ITile tile, int side) {
    if (tile.hasMonastery() && side == 4) {
      return MONASTERY;
    }
    switch (tile.getSide(side)) {
      case CITY -> {
        return CITY;
      }
      case ROAD -> {
        return ROAD;
      }
      case FIELD -> {
        return FIELD;
      }
      case STREAM -> {
        return STREAM;
      }
      default -> throw new IllegalArgumentException("Unknown side type: " + tile.getSide(side));
    }
  }
}
