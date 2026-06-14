package fr.ubordeaux.pdp.carcassonne.net.server;

/** Represents one connected player on the server. */
public class PlayerSession {

  private final String playerId;
  private String playerName;
  private PlayerStatus status;
  private String currentGameId;
  private String pendingInvitationId;
  private long lastSeenMs;

  /**
   * Creates a new idle player session with the given ID and name.
   *
   * @param playerId the unique player identifier assigned by the server
   * @param playerName the display name chosen by the player
   */
  public PlayerSession(String playerId, String playerName) {
    this.playerId = playerId;
    this.playerName = playerName;
    this.status = PlayerStatus.IDLE;
    this.lastSeenMs = System.currentTimeMillis();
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

  public PlayerStatus getStatus() {
    return status;
  }

  public void setStatus(PlayerStatus status) {
    this.status = status;
  }

  public String getCurrentGameId() {
    return currentGameId;
  }

  public void setCurrentGameId(String currentGameId) {
    this.currentGameId = currentGameId;
  }

  public String getPendingInvitationId() {
    return pendingInvitationId;
  }

  public void setPendingInvitationId(String pendingInvitationId) {
    this.pendingInvitationId = pendingInvitationId;
  }

  public long getLastSeenMs() {
    return lastSeenMs;
  }

  public void touch() {
    lastSeenMs = System.currentTimeMillis();
  }
}
