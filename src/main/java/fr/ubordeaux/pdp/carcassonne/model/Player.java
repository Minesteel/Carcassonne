package fr.ubordeaux.pdp.carcassonne.model;

/** Represents a human player with a username, score, and meeple count. */
public class Player implements IPlayer {
  private static final int MAX_MEEPLES = 7;
  private final String userName;
  private int score;
  private int meeples;

  /**
   * Creates a new Player with the given username and ID.
   *
   * @param userName the display name of the player
   * @param id the unique identifier of the player
   */
  public Player(String userName, int id) {
    this.userName = userName;
    this.score = 0;
    this.meeples = MAX_MEEPLES; // Standard number of meeples in Carcassonne
  }

  @Override
  public int getScore() {
    return score;
  }

  @Override
  public void addScore(int score) {
    this.score += score;
  }

  @Override
  public void removeScore(int score) {
    this.score -= score;
    if (this.score < 0) {
      this.score = 0; // Ensure score does not go negative
    }
  }

  @Override
  public boolean useMeeple() {
    if (meeples > 0) {
      meeples--;
      return true;
    }
    return false;
  }

  @Override
  public void retrieveMeeple() {
    if (meeples < MAX_MEEPLES) {
      meeples++;
    }
  }

  @Override
  public int getMeeples() {
    return meeples;
  }

  @Override
  public boolean hasMeeples() {
    return meeples > 0;
  }

  @Override
  public String getUserName() {
    return userName;
  }
}
