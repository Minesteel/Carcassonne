package fr.ubordeaux.pdp.carcassonne.net.protocol;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.junit.jupiter.api.Test;

@SuppressWarnings({"checkstyle:MissingJavadocType", "checkstyle:MagicNumber"})
class MessageTypeExtendedTest {

  @Test
  void testServerAnnounceType() {
    assertNotNull(MessageType.SERVER_ANNOUNCE);
    assertEquals("SERVER_ANNOUNCE", MessageType.SERVER_ANNOUNCE.name());
    assertEquals("SERVER_ANNOUNCE", MessageType.SERVER_ANNOUNCE.command());
  }

  @Test
  void testTotalEnumCount() {
    assertEquals(33, MessageType.values().length);
  }

  @Test
  void testValueOfAllTypes() {
    for (MessageType type : MessageType.values()) {
      assertEquals(type, MessageType.valueOf(type.name()));
    }
  }
}
