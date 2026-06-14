package fr.ubordeaux.pdp.carcassonne.model;

/** Represents a meeple move, associating a tile segment with a player and point value. */
public class MeepleMove {
  private final TileSegment segment;
  private final IPlayer player;
  private final int points;

  /**
   * Creates a new MeepleMove for the given segment, player, and points.
   *
   * @param segment the tile segment on which the meeple is placed
   * @param player the player who placed the meeple
   * @param points the number of points associated with this meeple move
   */
  public MeepleMove(TileSegment segment, IPlayer player, int points) {
    this.segment = segment;
    this.player = player;
    this.points = points;
  }

  public TileSegment getSegment() {
    return segment;
  }

  public IPlayer getPlayer() {
    return player;
  }

  public int getPoints() {
    return points;
  }
}
