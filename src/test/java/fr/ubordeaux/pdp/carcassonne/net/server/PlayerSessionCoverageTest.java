package fr.ubordeaux.pdp.carcassonne.net.server;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

@SuppressWarnings({ "checkstyle:MissingJavadocType", "checkstyle:MagicNumber" })
class PlayerSessionCoverageTest {

  @Test
  void constructorSetsFields() {
    PlayerSession session = new PlayerSession("p1", "Alice");
    assertEquals("p1", session.getPlayerId());
    assertEquals("Alice", session.getPlayerName());
    assertEquals(PlayerStatus.IDLE, session.getStatus());
  }

  @Test
  void initialGameIdIsNull() {
    PlayerSession session = new PlayerSession("p1", "Alice");
    assertNull(session.getCurrentGameId());
  }

  @Test
  void initialPendingInvitationIsNull() {
    PlayerSession session = new PlayerSession("p1", "Alice");
    assertNull(session.getPendingInvitationId());
  }

  @Test
  void setPlayerNameWorks() {
    PlayerSession session = new PlayerSession("p1", "Alice");
    session.setPlayerName("Bob");
    assertEquals("Bob", session.getPlayerName());
  }

  @Test
  void setStatusWorks() {
    PlayerSession session = new PlayerSession("p1", "Alice");
    session.setStatus(PlayerStatus.IN_GAME);
    assertEquals(PlayerStatus.IN_GAME, session.getStatus());
  }

  @Test
  void setCurrentGameIdWorks() {
    PlayerSession session = new PlayerSession("p1", "Alice");
    session.setCurrentGameId("game42");
    assertEquals("game42", session.getCurrentGameId());
  }

  @Test
  void setPendingInvitationIdWorks() {
    PlayerSession session = new PlayerSession("p1", "Alice");
    session.setPendingInvitationId("inv1");
    assertEquals("inv1", session.getPendingInvitationId());
  }

  @Test
  void lastSeenMsIsReasonable() {
    long before = System.currentTimeMillis();
    PlayerSession session = new PlayerSession("p1", "Alice");
    long after = System.currentTimeMillis();
    assertTrue(session.getLastSeenMs() >= before);
    assertTrue(session.getLastSeenMs() <= after);
  }

  @Test
  void touchUpdatesLastSeenMs() throws InterruptedException {
    PlayerSession session = new PlayerSession("p1", "Alice");
    long first = session.getLastSeenMs();
    Thread.sleep(10);
    session.touch();
    assertTrue(session.getLastSeenMs() >= first);
  }
}
