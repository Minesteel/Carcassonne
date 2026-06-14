package fr.ubordeaux.pdp.carcassonne.model;

import java.util.HashMap;
import java.util.Map;

/** Stores the state needed to undo or redo a single game turn. */
public class UndoRedo {
  private Move move;
  private ITile tile;
  private ITile previousCurrentTile;
  private TileSegment segment;
  private boolean simulated;
  private final Map<IPlayer, Integer> playerScores = new HashMap<>();
  private final Map<TileSegment, IPlayer> meeples = new HashMap<>();

  public UndoRedo() {}

  public Move getMove() {
    return move;
  }

  public ITile getTile() {
    return tile;
  }

  public ITile getPreviousCurrentTile() {
    return previousCurrentTile;
  }

  public TileSegment getSegment() {
    return segment;
  }

  public boolean isSimulated() {
    return simulated;
  }

  public Map<IPlayer, Integer> getPlayerScores() {
    return playerScores;
  }

  public Map<TileSegment, IPlayer> getMeeples() {
    return meeples;
  }

  public void setMove(Move move) {
    this.move = move;
  }

  public void setTile(ITile tile) {
    this.tile = tile;
  }

  public void setPreviousCurrentTile(ITile previousCurrentTile) {
    this.previousCurrentTile = previousCurrentTile;
  }

  public void setSegment(TileSegment segment) {
    this.segment = segment;
  }

  public void setSimulated(boolean simulated) {
    this.simulated = simulated;
  }

  /**
   * Accumulates the score earned by the given player during this turn.
   *
   * @param player the player whose score is being recorded
   * @param score the number of points to add for this player
   */
  public void addPlayerScore(IPlayer player, int score) {
    if (playerScores.containsKey(player)) {
      int currentScore = playerScores.get(player);
      playerScores.put(player, currentScore + score);
    } else {
      playerScores.put(player, score);
    }
  }

  public void addMeeple(TileSegment segment, IPlayer player) {
    meeples.put(segment, player);
  }
}
