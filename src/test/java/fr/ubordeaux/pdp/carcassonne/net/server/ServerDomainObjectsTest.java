package fr.ubordeaux.pdp.carcassonne.net.server;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.Field;
import java.util.List;
import org.junit.jupiter.api.Test;

@SuppressWarnings({"checkstyle:MissingJavadocType", "checkstyle:MagicNumber"})
class ServerDomainObjectsTest {

  @Test
  void testBufferedCommandOutputPrintAndDrain() {
    BufferedCommandOutput output = new BufferedCommandOutput();

    output.print("Hello");
    output.printf(" %s", "World");
    output.println("!");

    List<String> drained = output.drainLines();

    assertEquals(List.of("Hello World", "!"), drained);
    assertTrue(output.drainLines().isEmpty());
  }

  @Test
  void testPlayerStatsIncrementWinsAndLosses() {
    PlayerStats stats = new PlayerStats("1", "Alice");

    assertEquals("1", stats.getPlayerId());
    assertEquals("Alice", stats.getPlayerName());
    stats.setPlayerName("Alice Updated");
    stats.incrementWins();
    stats.incrementLosses();

    assertEquals("Alice Updated", stats.getPlayerName());
    assertEquals(1, stats.getWins());
    assertEquals(1, stats.getLosses());
    assertEquals(2, stats.getGamesPlayed());
  }

  @Test
  void testInvitationLifecycleAndTimeoutHelpers() throws Exception {
    Invitation invitation = new Invitation("9", "1", "2");

    assertEquals("9", invitation.getInvitationId());
    assertEquals("1", invitation.getFromPlayerId());
    assertEquals("2", invitation.getToPlayerId());
    assertEquals(Invitation.Status.PENDING, invitation.getStatus());
    assertFalse(invitation.isExpired());
    assertTrue(invitation.getRemainingMs() > 0);

    invitation.setStatus(Invitation.Status.ACCEPTED);
    assertFalse(invitation.isExpired());

    Invitation expired = new Invitation("10", "3", "4");
    Field createdAtMs = Invitation.class.getDeclaredField("createdAtMs");
    createdAtMs.setAccessible(true);
    createdAtMs.setLong(expired, System.currentTimeMillis() - Invitation.getTimeoutMs() - 1);

    assertTrue(expired.isExpired());
    assertEquals(0, expired.getRemainingMs());
  }
}
