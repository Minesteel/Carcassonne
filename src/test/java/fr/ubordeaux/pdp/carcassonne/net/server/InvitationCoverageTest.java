package fr.ubordeaux.pdp.carcassonne.net.server;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

@SuppressWarnings({ "checkstyle:MissingJavadocType", "checkstyle:MagicNumber" })
class InvitationCoverageTest {

  @Test
  void constructorSetsFields() {
    Invitation inv = new Invitation("inv1", "from1", "to1");
    assertEquals("inv1", inv.getInvitationId());
    assertEquals("from1", inv.getFromPlayerId());
    assertEquals("to1", inv.getToPlayerId());
    assertEquals(Invitation.Status.PENDING, inv.getStatus());
  }

  @Test
  void createdAtIsReasonable() {
    long before = System.currentTimeMillis();
    Invitation inv = new Invitation("inv1", "from1", "to1");
    long after = System.currentTimeMillis();
    assertTrue(inv.getCreatedAtMs() >= before);
    assertTrue(inv.getCreatedAtMs() <= after);
  }

  @Test
  void isExpiredReturnsFalseForNewInvitation() {
    Invitation inv = new Invitation("inv1", "from1", "to1");
    assertFalse(inv.isExpired());
  }

  @Test
  void isExpiredReturnsFalseWhenNotPending() {
    Invitation inv = new Invitation("inv1", "from1", "to1");
    inv.setStatus(Invitation.Status.ACCEPTED);
    assertFalse(inv.isExpired());
  }

  @Test
  void getRemainingMsIsPositiveForNewInvitation() {
    Invitation inv = new Invitation("inv1", "from1", "to1");
    assertTrue(inv.getRemainingMs() > 0);
  }

  @Test
  void getTimeoutMsIsPositive() {
    assertTrue(Invitation.getTimeoutMs() > 0);
    assertEquals(5 * 60 * 1000L, Invitation.getTimeoutMs());
  }

  @Test
  void setStatusWorks() {
    Invitation inv = new Invitation("inv1", "from1", "to1");
    inv.setStatus(Invitation.Status.DECLINED);
    assertEquals(Invitation.Status.DECLINED, inv.getStatus());
    inv.setStatus(Invitation.Status.CANCELLED);
    assertEquals(Invitation.Status.CANCELLED, inv.getStatus());
    inv.setStatus(Invitation.Status.EXPIRED);
    assertEquals(Invitation.Status.EXPIRED, inv.getStatus());
  }

  @Test
  void allStatusValuesExist() {
    assertEquals(5, Invitation.Status.values().length);
  }
}
