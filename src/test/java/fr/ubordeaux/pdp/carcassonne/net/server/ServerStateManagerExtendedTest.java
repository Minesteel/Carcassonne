package fr.ubordeaux.pdp.carcassonne.net.server;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import fr.ubordeaux.pdp.carcassonne.controller.command.CommandException;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

@SuppressWarnings({ "checkstyle:MissingJavadocType", "checkstyle:MagicNumber" })
class ServerStateManagerExtendedTest {

  @Test
  void testRegisterResolveAndUnregisterPlayerPreservesScoreboard() {
    ServerStateManager stateManager = new ServerStateManager();

    PlayerSession alice = stateManager.registerPlayer("Alice");
    PlayerSession bob = stateManager.registerPlayer("Bob");

    assertEquals("1", alice.getPlayerId());
    assertEquals("2", bob.getPlayerId());
    assertEquals(2, stateManager.listPlayers().size());
    assertTrue(stateManager.findPlayer("1").isPresent());
    assertTrue(stateManager.resolvePlayer("Alice").isPresent());
    assertTrue(stateManager.resolvePlayer("bob").isPresent());
    assertEquals(2, stateManager.listScoreboard().size());

    stateManager.unregisterPlayer("1");

    assertEquals(1, stateManager.listPlayers().size());
    assertTrue(stateManager.findPlayer("1").isEmpty());
    assertEquals(2, stateManager.listScoreboard().size());
  }

  @Test
  void testCreateGameUpdatesPlayersAndNotifiesParticipants() {
    ServerStateManager stateManager = new ServerStateManager();
    List<String> notifications = new ArrayList<>();
    stateManager.setPlayerNotifier(
        (playerId, message) -> notifications.add(playerId + ":" + message));

    PlayerSession alice = stateManager.registerPlayer("Alice");
    PlayerSession bob = stateManager.registerPlayer("Bob");

    GameSession game = stateManager.createGame(List.of(alice.getPlayerId(), bob.getPlayerId()));

    assertNotNull(game);
    assertEquals("1", game.getGameId());
    assertEquals(1, stateManager.listGames().size());
    assertEquals(PlayerStatus.IN_GAME, stateManager.findPlayer("1").orElseThrow().getStatus());
    assertEquals(PlayerStatus.IN_GAME, stateManager.findPlayer("2").orElseThrow().getStatus());
    assertEquals("1", stateManager.findPlayer("1").orElseThrow().getCurrentGameId());
    assertEquals(2, notifications.size());
    assertTrue(notifications.get(0).contains("GAME_START GAME_ID=1"));
    assertTrue(notifications.get(1).contains("GAME_START GAME_ID=1"));
  }

  @Test
  void testCreateGameRejectsUnknownAndUnavailablePlayers() {
    ServerStateManager stateManager = new ServerStateManager();
    PlayerSession alice = stateManager.registerPlayer("Alice");
    PlayerSession bob = stateManager.registerPlayer("Bob");
    bob.setStatus(PlayerStatus.AWAY);

    IllegalArgumentException missing = assertThrows(
        IllegalArgumentException.class,
        () -> stateManager.createGame(List.of(alice.getPlayerId(), "999")));
    assertTrue(missing.getMessage().contains("Player not found"));

    IllegalArgumentException unavailable = assertThrows(
        IllegalArgumentException.class,
        () -> stateManager.createGame(List.of(alice.getPlayerId(), bob.getPlayerId())));
    assertTrue(unavailable.getMessage().contains("Player not available"));
  }

  @Test
  void testInvitationAcceptFlowResetsPlayersAndNotifiesBothSides() {
    ServerStateManager stateManager = new ServerStateManager();
    List<String> notifications = new ArrayList<>();
    stateManager.setPlayerNotifier(
        (playerId, message) -> notifications.add(playerId + ":" + message));

    PlayerSession alice = stateManager.registerPlayer("Alice Smith");
    PlayerSession bob = stateManager.registerPlayer("Bob");

    Invitation invitation = stateManager.sendInvitation(alice.getPlayerId(), bob.getPlayerId());

    assertEquals(Invitation.Status.PENDING, invitation.getStatus());
    assertEquals(PlayerStatus.WAIT_GAME, stateManager.findPlayer("1").orElseThrow().getStatus());
    assertEquals(PlayerStatus.WAIT_GAME, stateManager.findPlayer("2").orElseThrow().getStatus());
    assertTrue(notifications.get(0).contains("2:INVITATION_RECEIVED FROM=Alice_Smith FROM_ID=1"));

    Invitation accepted = stateManager.acceptInvitation(bob.getPlayerId());

    assertEquals(invitation.getInvitationId(), accepted.getInvitationId());
    assertEquals(Invitation.Status.ACCEPTED, accepted.getStatus());
    assertEquals(PlayerStatus.IDLE, stateManager.findPlayer("1").orElseThrow().getStatus());
    assertEquals(PlayerStatus.IDLE, stateManager.findPlayer("2").orElseThrow().getStatus());
    assertTrue(
        notifications.stream().anyMatch(msg -> msg.equals("1:INVITATION_ACCEPTED STARTING_GAME")));
    assertTrue(notifications.stream().anyMatch(msg -> msg.equals("2:GAME_STARTING")));
  }

  @Test
  void testDeclineAndCancelInvitationFlows() {
    ServerStateManager stateManager = new ServerStateManager();
    List<String> notifications = new ArrayList<>();
    stateManager.setPlayerNotifier(
        (playerId, message) -> notifications.add(playerId + ":" + message));

    PlayerSession alice = stateManager.registerPlayer("Alice");
    PlayerSession bob = stateManager.registerPlayer("Bob");

    stateManager.sendInvitation(alice.getPlayerId(), bob.getPlayerId());
    stateManager.declineInvitation(bob.getPlayerId());
    assertEquals(PlayerStatus.IDLE, stateManager.findPlayer("1").orElseThrow().getStatus());
    assertEquals(PlayerStatus.IDLE, stateManager.findPlayer("2").orElseThrow().getStatus());
    assertTrue(notifications.stream().anyMatch(msg -> msg.equals("1:INVITATION_DECLINED BY=Bob")));

    stateManager.sendInvitation(alice.getPlayerId(), bob.getPlayerId());
    stateManager.cancelInvitation(alice.getPlayerId());
    assertTrue(
        notifications.stream().anyMatch(msg -> msg.equals("2:INVITATION_CANCELLED BY=Alice")));
  }

  @Test
  void testSetAwayAndBackManagePendingInvitations() {
    ServerStateManager stateManager = new ServerStateManager();
    List<String> notifications = new ArrayList<>();
    stateManager.setPlayerNotifier(
        (playerId, message) -> notifications.add(playerId + ":" + message));

    PlayerSession alice = stateManager.registerPlayer("Alice");
    PlayerSession bob = stateManager.registerPlayer("Bob");

    stateManager.sendInvitation(alice.getPlayerId(), bob.getPlayerId());
    stateManager.setPlayerAway(bob.getPlayerId());

    assertEquals(PlayerStatus.AWAY, stateManager.findPlayer("2").orElseThrow().getStatus());
    assertEquals(PlayerStatus.IDLE, stateManager.findPlayer("1").orElseThrow().getStatus());
    assertTrue(notifications.stream().anyMatch(msg -> msg.equals("1:INVITATION_DECLINED")));

    stateManager.setPlayerBack(bob.getPlayerId());
    assertEquals(PlayerStatus.IDLE, stateManager.findPlayer("2").orElseThrow().getStatus());
  }

  @Test
  void testSetAwayAndBackRejectInvalidStates() {
    ServerStateManager stateManager = new ServerStateManager();
    PlayerSession alice = stateManager.registerPlayer("Alice");

    IllegalArgumentException notAway = assertThrows(
        IllegalArgumentException.class, () -> stateManager.setPlayerBack(alice.getPlayerId()));
    assertTrue(notAway.getMessage().contains("not away"));

    alice.setStatus(PlayerStatus.IN_GAME);
    IllegalArgumentException inGame = assertThrows(
        IllegalArgumentException.class, () -> stateManager.setPlayerAway(alice.getPlayerId()));
    assertTrue(inGame.getMessage().contains("Cannot go away while in a game"));
  }

  @Test
  void testInvitationRejectsInvalidCases() {
    ServerStateManager stateManager = new ServerStateManager();
    PlayerSession alice = stateManager.registerPlayer("Alice");
    PlayerSession bob = stateManager.registerPlayer("Bob");

    IllegalArgumentException selfInvite = assertThrows(
        IllegalArgumentException.class,
        () -> stateManager.sendInvitation(alice.getPlayerId(), alice.getPlayerId()));
    assertTrue(selfInvite.getMessage().contains("Cannot invite yourself"));

    bob.setStatus(PlayerStatus.AWAY);
    IllegalArgumentException away = assertThrows(
        IllegalArgumentException.class,
        () -> stateManager.sendInvitation(alice.getPlayerId(), bob.getPlayerId()));
    assertTrue(away.getMessage().contains("Player is away"));
  }

  @Test
  void testExecuteMoveValidationErrors() {
    ServerStateManager stateManager = new ServerStateManager();
    PlayerSession alice = stateManager.registerPlayer("Alice");
    PlayerSession bob = stateManager.registerPlayer("Bob");

    CommandException invalidGame = assertThrows(
        CommandException.class,
        () -> stateManager.executeMove("999", alice.getPlayerId(), "draw"));
    assertTrue(invalidGame.getMessage().contains("Invalid game ID"));

    GameSession game = stateManager.createGame(List.of(alice.getPlayerId(), bob.getPlayerId()));

    CommandException unknownPlayer = assertThrows(
        CommandException.class,
        () -> stateManager.executeMove(game.getGameId(), "999", "draw"));
    assertTrue(unknownPlayer.getMessage().contains("Unknown player"));
  }

  @Test
  void testStateCountsOnlyWaitingAndInProgressGames() {
    ServerStateManager stateManager = new ServerStateManager();
    PlayerSession alice = stateManager.registerPlayer("Alice");
    PlayerSession bob = stateManager.registerPlayer("Bob");
    final PlayerSession carol = stateManager.registerPlayer("Carol");
    final PlayerSession dave = stateManager.registerPlayer("Dave");

    final GameSession first = stateManager
        .createGame(List.of(alice.getPlayerId(), bob.getPlayerId()));
    alice.setStatus(PlayerStatus.IDLE);
    bob.setStatus(PlayerStatus.IDLE);
    alice.setCurrentGameId(null);
    bob.setCurrentGameId(null);
    GameSession second = stateManager.createGame(List.of(carol.getPlayerId(), dave.getPlayerId()));
    second.setStatus(GameSessionStatus.FINISHED);

    ServerStatusState state = stateManager.state(true, 12345);

    assertEquals(4, state.connectedClients());
    assertEquals(1, state.activeGames());
    assertEquals(first.getGameId(), "1");
  }
}
