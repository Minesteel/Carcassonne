package fr.ubordeaux.pdp.carcassonne.net;

import java.util.List;

/**
 * Callback interface for network game events received asynchronously from the server.
 * Implementations should be thread-safe as callbacks are invoked from the network receiver thread.
 */
public interface NetworkGameListener {

  /**
   * Called when a game starts. Clients should create their local GameEngine with matching params.
   *
   * @param gameId server-assigned game identifier
   * @param seed the random seed used for deck shuffling
   * @param deckPath classpath-relative path to the deck JSON
   * @param shuffleAlgo shuffle algorithm name (e.g. "fisher-yates")
   * @param playerNames ordered list of player display names
   * @param myPlayerIndex this client's zero-based index in the player list
   * @param riverMode whether the river expansion is active
   */
  void onGameStart(
      String gameId,
      int seed,
      String deckPath,
      String shuffleAlgo,
      List<String> playerNames,
      int myPlayerIndex,
      boolean riverMode,
      boolean blitzMode,
      int blitzTimeMinutes,
      boolean contestMode);

  /**
   * Called when an opponent makes a move. The command should be applied to the local engine.
   *
   * @param command the raw game command
   */
  void onOpponentMove(String command);

  /** Called when the game ends from the server side. */
  void onGameOver();

  // Invitation events

  /** Called when an invitation is received from another player. */
  default void onInvitationReceived(String fromName, String fromId, long expiresSec) {}

  /** Called when an invitation you sent was accepted. */
  default void onInvitationAccepted() {}

  /** Called when an invitation you sent was declined. */
  default void onInvitationDeclined(String byName) {}

  /** Called when an invitation was cancelled by the inviter. */
  default void onInvitationCancelled(String byName) {}

  /** Called when an invitation expired (5 min timeout). */
  default void onInvitationExpired() {}

  /** Called when an opponent has left the game. */
  default void onPlayerLeft(String playerName) {}
}
