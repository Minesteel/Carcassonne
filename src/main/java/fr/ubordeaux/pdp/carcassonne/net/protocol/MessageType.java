package fr.ubordeaux.pdp.carcassonne.net.protocol;

/**
 * Enum representing the different types of messages in the Carcassonne game network protocol.
 *
 * <p>Each value carries a {@link #command()} string that matches the wire-format keyword used in
 * the TCP ASCII protocol and UDP JSON messages. Use {@code command()} when constructing or parsing
 * protocol lines instead of hard-coded string literals.
 */
public enum MessageType {

  // ── UDP Discovery ─────────────────────────────────────────
  /** Server announcement broadcast (UDP JSON). */
  SERVER_ANNOUNCE("SERVER_ANNOUNCE"),

  // ── TCP Handshake ─────────────────────────────────────────
  /** Client greeting (HELLO handshake). */
  GREETING("HELLO"),
  /** Server welcome response after HELLO. */
  WELCOME("WELCOME"),

  // ── TCP Session Management ────────────────────────────────
  /** Keep-alive ping. */
  PING("PING"),
  /** Keep-alive pong response. */
  PONG("PONG"),
  /** Client requests disconnection. */
  QUIT("QUIT"),
  /** Server confirms disconnection. */
  BYE("BYE"),

  // ── TCP Player Queries ────────────────────────────────────
  /** List connected players. */
  PLAYERS("PLAYERS"),
  /** List scoreboard. */
  SCOREBOARD("SCOREBOARD"),
  /** Mark player as temporarily unavailable. */
  AWAY("AWAY"),
  /** Clear away status. */
  BACK("BACK"),

  // ── TCP Invitation Protocol ───────────────────────────────
  /** Send an invitation (NEW command). */
  INVITATION("NEW"),
  /** Accept a pending invitation. */
  ACCEPT("ACCEPT"),
  /** Decline a pending invitation. */
  DECLINE("DECLINE"),
  /** Cancel a sent invitation. */
  CANCEL("CANCEL"),
  /** Push: invitation received from another player. */
  INVITATION_RECEIVED("INVITATION_RECEIVED"),
  /** Push: invitation was sent successfully. */
  INVITATION_SENT("INVITATION_SENT"),
  /** Push: invitation was accepted. */
  INVITATION_ACCEPTED("INVITATION_ACCEPTED"),
  /** Push: invitation was declined. */
  INVITATION_DECLINED("INVITATION_DECLINED"),
  /** Push: invitation was cancelled. */
  INVITATION_CANCELLED("INVITATION_CANCELLED"),
  /** Push: invitation has expired. */
  INVITATION_EXPIRED("INVITATION_EXPIRED"),

  // ── TCP Game Protocol ─────────────────────────────────────
  /** Client requests a new game (START_GAME command). */
  START_GAME("START_GAME"),
  /** Push: game has started (broadcast to players). */
  GAME_START("GAME_START"),
  /** Push: game is about to start. */
  GAME_STARTING("GAME_STARTING"),
  /** Player submits a move. */
  MOVE("MOVE"),
  /** Push: opponent's move broadcast. */
  OPPONENT_MOVE("OPPONENT_MOVE"),
  /** Push or response: the game is over. */
  GAME_OVER("GAME_OVER"),
  /** Client tells the server it is leaving the current game. */
  LEAVE_GAME("LEAVE_GAME"),
  /** Push: a player has left the game (sent to opponent). */
  PLAYER_LEFT("PLAYER_LEFT"),

  // ── TCP Responses ─────────────────────────────────────────
  /** Generic success response. */
  OK("OK"),
  /** Generic error response. */
  ERROR("ERR"),

  // ── TCP Output Framing ────────────────────────────────────
  /** Server output line. */
  OUT("OUT"),
  /** End of a multi-line block. */
  END("END");

  private final String command;

  MessageType(String command) {
    this.command = command;
  }

  /**
   * Returns the wire-format keyword for this message type, as used in the TCP ASCII protocol.
   *
   * @return the protocol command string
   */
  public String command() {
    return command;
  }
}
