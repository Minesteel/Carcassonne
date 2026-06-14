package fr.ubordeaux.pdp.carcassonne.net.server;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import fr.ubordeaux.pdp.carcassonne.config.GameConfig;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

@SuppressWarnings({"checkstyle:MissingJavadocType", "checkstyle:MagicNumber"})
class ServerStateManagerCoverageTest {

  private ServerStateManager mgr;
  private final List<String> notifications = new CopyOnWriteArrayList<>();

  @BeforeEach
  void setUp() {
    mgr = new ServerStateManager();
    mgr.setPlayerNotifier((id, msg) -> notifications.add(id + ":" + msg));
  }

  // ── setGameConfig ────────────────────────────────────────

  @Test
  void testSetGameConfigNull() {
    mgr.setGameConfig(null); // Should not throw
    // default config still works
    assertNotNull(mgr.state(true, 8080));
  }

  @Test
  void testSetGameConfigValid() {
    GameConfig cfg = new GameConfig.Builder().seed(99).build();
    mgr.setGameConfig(cfg);
    assertNotNull(mgr.state(true, 8080));
  }

  // ── Empty lists ──────────────────────────────────────────

  @Test
  void testEmptyListPlayers() {
    assertTrue(mgr.listPlayers().isEmpty());
  }

  @Test
  void testEmptyListGames() {
    assertTrue(mgr.listGames().isEmpty());
  }

  @Test
  void testEmptyListScoreboard() {
    assertTrue(mgr.listScoreboard().isEmpty());
  }

  // ── gamesView / scoreboardView ───────────────────────────

  @Test
  void testGamesViewUnmodifiable() {
    Map<String, GameSession> view = mgr.gamesView();
    assertThrows(UnsupportedOperationException.class, () -> view.put("x", null));
  }

  @Test
  void testScoreboardViewUnmodifiable() {
    Map<String, PlayerStats> view = mgr.scoreboardView();
    assertThrows(UnsupportedOperationException.class, () -> view.put("x", null));
  }

  @Test
  void testScoreboardViewContainsRegisteredPlayer() {
    mgr.registerPlayer("Alice");
    assertFalse(mgr.scoreboardView().isEmpty());
  }

  // ── Invitation edge cases ────────────────────────────────

  @Test
  void testSendInvitationFromUnknown() {
    mgr.registerPlayer("Bob");
    assertThrows(IllegalArgumentException.class, () -> mgr.sendInvitation("unknown", "1"));
  }

  @Test
  void testSendInvitationToUnknown() {
    mgr.registerPlayer("Alice");
    assertThrows(IllegalArgumentException.class, () -> mgr.sendInvitation("1", "unknown"));
  }

  @Test
  void testSendInvitationSelf() {
    mgr.registerPlayer("Alice");
    assertThrows(IllegalArgumentException.class, () -> mgr.sendInvitation("1", "1"));
  }

  @Test
  void testSendInvitationFromNonIdle() {
    PlayerSession a = mgr.registerPlayer("Alice");
    mgr.registerPlayer("Bob");
    a.setStatus(PlayerStatus.IN_GAME);
    assertThrows(IllegalArgumentException.class, () -> mgr.sendInvitation("1", "2"));
  }

  @Test
  void testSendInvitationToAwayPlayer() {
    mgr.registerPlayer("Alice");
    PlayerSession b = mgr.registerPlayer("Bob");
    b.setStatus(PlayerStatus.AWAY);
    assertThrows(IllegalArgumentException.class, () -> mgr.sendInvitation("1", "2"));
  }

  @Test
  void testSendInvitationToInGamePlayer() {
    mgr.registerPlayer("Alice");
    PlayerSession b = mgr.registerPlayer("Bob");
    b.setStatus(PlayerStatus.IN_GAME);
    assertThrows(IllegalArgumentException.class, () -> mgr.sendInvitation("1", "2"));
  }

  @Test
  void testSendInvitationToWaitGamePlayer() {
    mgr.registerPlayer("Alice");
    PlayerSession b = mgr.registerPlayer("Bob");
    b.setStatus(PlayerStatus.WAIT_GAME);
    assertThrows(IllegalArgumentException.class, () -> mgr.sendInvitation("1", "2"));
  }

  @Test
  void testSendSecondInvitationCancelsFirst() {
    mgr.registerPlayer("Alice");
    mgr.registerPlayer("Bob");
    mgr.registerPlayer("Charlie");
    final Invitation inv1 = mgr.sendInvitation("1", "2");

    // Reset Bob to IDLE so Alice can send a new invite (need to unblock both)
    mgr.findPlayer("1").get().setStatus(PlayerStatus.IDLE);
    mgr.findPlayer("2").get().setStatus(PlayerStatus.IDLE);
    mgr.findPlayer("2").get().setPendingInvitationId(null);

    Invitation inv2 = mgr.sendInvitation("1", "3");
    assertNotNull(inv2);
    assertEquals(Invitation.Status.CANCELLED, inv1.getStatus());
  }

  // ── acceptInvitation edge cases ──────────────────────────

  @Test
  void testAcceptInvitationUnknownPlayer() {
    assertThrows(IllegalArgumentException.class, () -> mgr.acceptInvitation("unknown"));
  }

  @Test
  void testAcceptInvitationNoPending() {
    mgr.registerPlayer("Alice");
    assertThrows(IllegalArgumentException.class, () -> mgr.acceptInvitation("1"));
  }

  @Test
  void testAcceptInvitationAsInviter() {
    mgr.registerPlayer("Alice");
    mgr.registerPlayer("Bob");
    mgr.sendInvitation("1", "2");
    // Alice (inviter) tries to accept
    assertThrows(IllegalArgumentException.class, () -> mgr.acceptInvitation("1"));
  }

  @Test
  void testAcceptInvitationSuccess() {
    mgr.registerPlayer("Alice");
    mgr.registerPlayer("Bob");
    mgr.sendInvitation("1", "2");
    Invitation inv = mgr.acceptInvitation("2");
    assertEquals(Invitation.Status.ACCEPTED, inv.getStatus());
    // Both players should be IDLE after acceptance (before createGame)
    assertEquals(PlayerStatus.IDLE, mgr.findPlayer("1").get().getStatus());
    assertEquals(PlayerStatus.IDLE, mgr.findPlayer("2").get().getStatus());
  }

  // ── declineInvitation edge cases ─────────────────────────

  @Test
  void testDeclineInvitationUnknownPlayer() {
    assertThrows(IllegalArgumentException.class, () -> mgr.declineInvitation("unknown"));
  }

  @Test
  void testDeclineInvitationNoPending() {
    mgr.registerPlayer("Alice");
    assertThrows(IllegalArgumentException.class, () -> mgr.declineInvitation("1"));
  }

  @Test
  void testDeclineInvitationAsInviter() {
    mgr.registerPlayer("Alice");
    mgr.registerPlayer("Bob");
    mgr.sendInvitation("1", "2");
    // Inviter tries to decline
    assertThrows(IllegalArgumentException.class, () -> mgr.declineInvitation("1"));
  }

  @Test
  void testDeclineInvitationSuccess() {
    mgr.registerPlayer("Alice");
    mgr.registerPlayer("Bob");
    mgr.sendInvitation("1", "2");
    mgr.declineInvitation("2");
    assertEquals(PlayerStatus.IDLE, mgr.findPlayer("1").get().getStatus());
    assertEquals(PlayerStatus.IDLE, mgr.findPlayer("2").get().getStatus());
  }

  // ── cancelInvitation edge cases ──────────────────────────

  @Test
  void testCancelInvitationUnknownPlayer() {
    assertThrows(IllegalArgumentException.class, () -> mgr.cancelInvitation("unknown"));
  }

  @Test
  void testCancelInvitationNoPending() {
    mgr.registerPlayer("Alice");
    assertThrows(IllegalArgumentException.class, () -> mgr.cancelInvitation("1"));
  }

  @Test
  void testCancelInvitationAsInvitee() {
    mgr.registerPlayer("Alice");
    mgr.registerPlayer("Bob");
    mgr.sendInvitation("1", "2");
    // Invitee tries to cancel
    assertThrows(IllegalArgumentException.class, () -> mgr.cancelInvitation("2"));
  }

  @Test
  void testCancelInvitationSuccess() {
    mgr.registerPlayer("Alice");
    mgr.registerPlayer("Bob");
    mgr.sendInvitation("1", "2");
    mgr.cancelInvitation("1");
    assertEquals(PlayerStatus.IDLE, mgr.findPlayer("1").get().getStatus());
    assertEquals(PlayerStatus.IDLE, mgr.findPlayer("2").get().getStatus());
  }

  // ── expireTimedOutInvitations ────────────────────────────

  @Test
  void testExpireTimedOutInvitationsNone() {
    // No invitations — should not throw
    mgr.expireTimedOutInvitations();
  }

  @Test
  void testExpireTimedOutInvitationsWithExpired() throws Exception {
    mgr.registerPlayer("Alice");
    mgr.registerPlayer("Bob");
    Invitation inv = mgr.sendInvitation("1", "2");

    // Use reflection to set the invitation creation time to the past
    java.lang.reflect.Field createdAtField = Invitation.class.getDeclaredField("createdAtMs");
    createdAtField.setAccessible(true);
    createdAtField.setLong(inv, System.currentTimeMillis() - 999_999_000L);

    mgr.expireTimedOutInvitations();
    assertEquals(Invitation.Status.EXPIRED, inv.getStatus());
    assertEquals(PlayerStatus.IDLE, mgr.findPlayer("1").get().getStatus());
    assertEquals(PlayerStatus.IDLE, mgr.findPlayer("2").get().getStatus());
  }

  // ── setPlayerAway with pending invitation ────────────────

  @Test
  void testSetPlayerAwayWithPendingInvitationAsInviter() {
    mgr.registerPlayer("Alice");
    mgr.registerPlayer("Bob");
    Invitation inv = mgr.sendInvitation("1", "2");
    // Alice (inviter) goes AWAY → pending invitation should be cancelled first
    mgr.setPlayerAway("1");
    assertEquals(PlayerStatus.AWAY, mgr.findPlayer("1").get().getStatus());
    assertEquals(Invitation.Status.CANCELLED, inv.getStatus());
  }

  @Test
  void testSetPlayerAwayWithPendingInvitationAsInvitee() {
    mgr.registerPlayer("Alice");
    mgr.registerPlayer("Bob");
    Invitation inv = mgr.sendInvitation("1", "2");
    // Bob (invitee) goes AWAY → pending invitation should be declined first
    mgr.setPlayerAway("2");
    assertEquals(PlayerStatus.AWAY, mgr.findPlayer("2").get().getStatus());
    assertEquals(Invitation.Status.DECLINED, inv.getStatus());
  }

  // ── executeMove edge: player not in this game ────────────

  @Test
  void testExecuteMovePlayerNotInGame() throws Exception {
    mgr.registerPlayer("Alice");
    mgr.registerPlayer("Bob");
    mgr.registerPlayer("Charlie");
    // Create game with Alice and Bob
    GameConfig cfg = new GameConfig.Builder().seed(42).build();
    mgr.setGameConfig(cfg);
    GameSession game = mgr.createGame(List.of("1", "2"));
    // Charlie tries to move in a game they're not in
    mgr.findPlayer("3").get().setCurrentGameId(null);
    assertThrows(
        fr.ubordeaux.pdp.carcassonne.controller.command.CommandException.class,
        () -> mgr.executeMove(game.getGameId(), "3", "draw"));
  }

  // ── state method ─────────────────────────────────────────

  @Test
  void testStateWithGames() throws Exception {
    mgr.registerPlayer("Alice");
    mgr.registerPlayer("Bob");
    GameConfig cfg = new GameConfig.Builder().seed(42).build();
    mgr.setGameConfig(cfg);
    mgr.createGame(List.of("1", "2"));
    ServerStatusState st = mgr.state(true, 9090);
    assertTrue(st.serverRunning());
    assertEquals(9090, st.listeningPort());
    assertEquals(2, st.connectedClients());
    assertTrue(st.activeGames() >= 1);
  }

  // ── resolvePlayer by name ────────────────────────────────

  @Test
  void testResolvePlayerByName() {
    mgr.registerPlayer("Alice");
    assertTrue(mgr.resolvePlayer("Alice").isPresent());
    assertTrue(mgr.resolvePlayer("alice").isPresent()); // case-insensitive
    assertFalse(mgr.resolvePlayer("unknown").isPresent());
  }
}
