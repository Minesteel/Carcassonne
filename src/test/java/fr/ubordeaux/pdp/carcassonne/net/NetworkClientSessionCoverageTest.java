package fr.ubordeaux.pdp.carcassonne.net;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.IOException;
import org.junit.jupiter.api.Test;

@SuppressWarnings({"checkstyle:MissingJavadocType", "checkstyle:MagicNumber"})
class NetworkClientSessionCoverageTest {

  @Test
  void testFreshInstanceNotConnected() {
    NetworkClientSession session = new NetworkClientSession();
    assertFalse(session.isConnected());
  }

  @Test
  void testFreshInstanceEndpointNull() {
    NetworkClientSession session = new NetworkClientSession();
    assertNull(session.getEndpoint());
  }

  @Test
  void testFreshInstancePlayerIdNull() {
    NetworkClientSession session = new NetworkClientSession();
    assertNull(session.getMyPlayerId());
  }

  @Test
  void testSetPlayerNameNull() {
    NetworkClientSession session = new NetworkClientSession();
    session.setPlayerName(null);
    assertNull(session.getMyPlayerId()); // id unset
  }

  @Test
  void testSetPlayerNameBlank() {
    NetworkClientSession session = new NetworkClientSession();
    session.setPlayerName("   ");
    assertNull(session.getMyPlayerId());
  }

  @Test
  void testSetPlayerNameValid() {
    NetworkClientSession session = new NetworkClientSession();
    session.setPlayerName("Alice");
    // Player name is stored internally; no public getter, but shouldn't throw
    assertFalse(session.isConnected());
  }

  @Test
  void testCloseClientResourcesOnFresh() {
    NetworkClientSession session = new NetworkClientSession();
    // Should not throw on a fresh instance with no open resources
    session.closeClientResources();
    assertFalse(session.isConnected());
  }

  @Test
  void testCloseClientResourcesTwice() {
    NetworkClientSession session = new NetworkClientSession();
    session.closeClientResources();
    session.closeClientResources();
    assertFalse(session.isConnected());
  }

  @Test
  void testSetGameListener() {
    NetworkClientSession session = new NetworkClientSession();
    session.setGameListener(
        new NetworkGameListener() {
          @Override
          public void onOpponentMove(String move) {}

          @Override
          public void onGameStart(
              String gameId,
              int seed,
              String deckPath,
              String shuffleAlgo,
              java.util.List<String> playerNames,
              int myIndex,
              boolean riverMode,
              boolean blitzMode,
              int blitzTimeMinutes,
              boolean contestMode) {}

          @Override
          public void onGameOver() {}
        });
    assertFalse(session.isConnected());
  }

  @Test
  void testSetOutput() {
    NetworkClientSession session = new NetworkClientSession();
    session.setOutput(true);
    session.setOutput(false);
    assertFalse(session.isConnected());
  }

  // ── All send methods should throw when not connected ─────

  @Test
  void testPingNotConnected() {
    NetworkClientSession session = new NetworkClientSession();
    assertThrows(IOException.class, session::ping);
  }

  @Test
  void testSendMoveNotConnected() {
    NetworkClientSession session = new NetworkClientSession();
    assertThrows(IOException.class, () -> session.sendMove("draw"));
  }

  @Test
  void testSendStartGameNotConnected() {
    NetworkClientSession session = new NetworkClientSession();
    assertThrows(IOException.class, () -> session.sendStartGame("1,2"));
  }

  @Test
  void testSendInvitationNotConnected() {
    NetworkClientSession session = new NetworkClientSession();
    assertThrows(IOException.class, () -> session.sendInvitation("2"));
  }

  @Test
  void testSendAcceptNotConnected() {
    NetworkClientSession session = new NetworkClientSession();
    assertThrows(IOException.class, session::sendAccept);
  }

  @Test
  void testSendDeclineNotConnected() {
    NetworkClientSession session = new NetworkClientSession();
    assertThrows(IOException.class, session::sendDecline);
  }

  @Test
  void testSendCancelNotConnected() {
    NetworkClientSession session = new NetworkClientSession();
    assertThrows(IOException.class, session::sendCancel);
  }

  @Test
  void testSendAwayNotConnected() {
    NetworkClientSession session = new NetworkClientSession();
    assertThrows(IOException.class, session::sendAway);
  }

  @Test
  void testSendBackNotConnected() {
    NetworkClientSession session = new NetworkClientSession();
    assertThrows(IOException.class, session::sendBack);
  }

  @Test
  void testRequestPlayersNotConnected() {
    NetworkClientSession session = new NetworkClientSession();
    assertThrows(IOException.class, session::requestPlayers);
  }

  @Test
  void testDisconnectWhenNotConnected() throws IOException {
    NetworkClientSession session = new NetworkClientSession();
    // Should not throw — just closes resources
    session.disconnect();
    assertFalse(session.isConnected());
  }

  @Test
  void testConnectInvalidHost() {
    NetworkClientSession session = new NetworkClientSession();
    // Connecting to a non-existent host/port should throw IOException
    assertThrows(IOException.class, () -> session.connect("192.0.2.1", 1, false));
  }
}
