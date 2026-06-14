package fr.ubordeaux.pdp.carcassonne.net.server;

/** Persistent-like scoreboard entry for one player. */
public class PlayerStats {

  private final String playerId;
  private String playerName;
  private int wins;
  private int losses;
  private int gamesPlayed;

  public PlayerStats(String playerId, String playerName) {
    this.playerId = playerId;
    this.playerName = playerName;
  }

  public String getPlayerId() {
    return playerId;
  }

  public String getPlayerName() {
    return playerName;
  }

  public void setPlayerName(String playerName) {
    this.playerName = playerName;
  }

  public int getWins() {
    return wins;
  }

  public int getLosses() {
    return losses;
  }

  public int getGamesPlayed() {
    return gamesPlayed;
  }

  public void incrementWins() {
    this.wins++;
    this.gamesPlayed++;
  }

  public void incrementLosses() {
    this.losses++;
    this.gamesPlayed++;
  }
}
