package fr.ubordeaux.pdp.carcassonne.model;

/**
 * Utility for canonical meeple segment resolution.
 *
 * <p>Each physical corner of a tile has two graph nodes — one per adjacent side. When the primary
 * side is CITY but the adjacent side is FIELD, the ZONES array (MeepleZoneHelper) picks the
 * CITY-component node, causing meeples to score as city instead of field. This helper redirects
 * such corners to the FIELD node.
 *
 * <p>Sibling mappings (both nodes represent the same physical corner):
 *
 * <ul>
 *   <li>NW: (0,0) ↔ (3,2)
 *   <li>NE: (0,2) ↔ (1,0)
 *   <li>SE: (1,2) ↔ (2,0)
 *   <li>SW: (2,2) ↔ (3,0)
 * </ul>
 */
public final class TileSegmentHelper {

  private TileSegmentHelper() {}

  /**
   * Returns the canonical {@link TileSegment} for meeple placement.
   *
   * <p>For a corner (param 0 or 2): if the primary side is CITY and the adjacent side is not CITY,
   * redirects to the sibling node which belongs to the FIELD graph component. No redirect when both
   * adjacent sides are CITY (the corner then genuinely belongs to the city feature).
   *
   * <p>Centre segments (param 1) and monastery (side 4) are returned unchanged.
   *
   * @param tile the tile on which the segment lies
   * @param tileId the tile's identifier
   * @param side side index (0=N, 1=E, 2=S, 3=W, 4=monastery)
   * @param param sub-position (0=left corner, 1=centre, 2=right corner)
   * @return canonical segment to use for placement and validity checks
   */
  public static TileSegment canonicalCorner(ITile tile, int tileId, int side, int param) {
    if (side == 4 || param == 1) {
      return new TileSegment(tileId, side, param);
    }
    // For param=0, adjacent side is to the left (side-1 mod 4 = (side+3)%4).
    // For param=2, adjacent side is to the right (side+1 mod 4).
    int adjacentSide = (param == 0) ? (side + 3) % 4 : (side + 1) % 4;
    if (tile.getSide(side) == SideType.CITY && tile.getSide(adjacentSide) != SideType.CITY) {
      // Redirect to the sibling node which is in the FIELD component.
      int siblingParam = (param == 0) ? 2 : 0;
      return new TileSegment(tileId, adjacentSide, siblingParam);
    }
    return new TileSegment(tileId, side, param);
  }
}
