package fr.ubordeaux.pdp.carcassonne.net.server;

/** Represents a pending game invitation between two players. */
public class Invitation {

  /** Invitation lifecycle states. */
  public enum Status {
    PENDING,
    ACCEPTED,
    DECLINED,
    CANCELLED,
    EXPIRED
  }

  private static final long TIMEOUT_MS = 5 * 60 * 1000L; // 5 minutes

  private final String invitationId;
  private final String fromPlayerId;
  private final String toPlayerId;
  private final long createdAtMs;
  private Status status;

  /**
   * Creates a new pending invitation from one player to another.
   *
   * @param invitationId unique identifier for this invitation
   * @param fromPlayerId the ID of the player sending the invitation
   * @param toPlayerId the ID of the player receiving the invitation
   */
  public Invitation(String invitationId, String fromPlayerId, String toPlayerId) {
    this.invitationId = invitationId;
    this.fromPlayerId = fromPlayerId;
    this.toPlayerId = toPlayerId;
    this.createdAtMs = System.currentTimeMillis();
    this.status = Status.PENDING;
  }

  public String getInvitationId() {
    return invitationId;
  }

  public String getFromPlayerId() {
    return fromPlayerId;
  }

  public String getToPlayerId() {
    return toPlayerId;
  }

  public long getCreatedAtMs() {
    return createdAtMs;
  }

  public Status getStatus() {
    return status;
  }

  public void setStatus(Status status) {
    this.status = status;
  }

  public boolean isExpired() {
    return status == Status.PENDING && (System.currentTimeMillis() - createdAtMs) > TIMEOUT_MS;
  }

  public long getRemainingMs() {
    long elapsed = System.currentTimeMillis() - createdAtMs;
    return Math.max(0, TIMEOUT_MS - elapsed);
  }

  public static long getTimeoutMs() {
    return TIMEOUT_MS;
  }
}
