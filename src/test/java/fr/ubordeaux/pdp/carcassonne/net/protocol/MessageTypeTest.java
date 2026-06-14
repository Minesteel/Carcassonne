package fr.ubordeaux.pdp.carcassonne.net.protocol;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.Test;

/** Test cases for MessageType enum. */
@SuppressWarnings({"checkstyle:MissingJavadocType", "checkstyle:MagicNumber"})
public class MessageTypeTest {

  /** Expected enum value → wire command mapping. */
  private static final Map<String, String> EXPECTED_COMMANDS =
      Map.ofEntries(
          Map.entry("SERVER_ANNOUNCE", "SERVER_ANNOUNCE"),
          Map.entry("GREETING", "HELLO"),
          Map.entry("WELCOME", "WELCOME"),
          Map.entry("PING", "PING"),
          Map.entry("PONG", "PONG"),
          Map.entry("QUIT", "QUIT"),
          Map.entry("BYE", "BYE"),
          Map.entry("PLAYERS", "PLAYERS"),
          Map.entry("SCOREBOARD", "SCOREBOARD"),
          Map.entry("AWAY", "AWAY"),
          Map.entry("BACK", "BACK"),
          Map.entry("INVITATION", "NEW"),
          Map.entry("ACCEPT", "ACCEPT"),
          Map.entry("DECLINE", "DECLINE"),
          Map.entry("CANCEL", "CANCEL"),
          Map.entry("INVITATION_RECEIVED", "INVITATION_RECEIVED"),
          Map.entry("INVITATION_SENT", "INVITATION_SENT"),
          Map.entry("INVITATION_ACCEPTED", "INVITATION_ACCEPTED"),
          Map.entry("INVITATION_DECLINED", "INVITATION_DECLINED"),
          Map.entry("INVITATION_CANCELLED", "INVITATION_CANCELLED"),
          Map.entry("INVITATION_EXPIRED", "INVITATION_EXPIRED"),
          Map.entry("START_GAME", "START_GAME"),
          Map.entry("GAME_START", "GAME_START"),
          Map.entry("GAME_STARTING", "GAME_STARTING"),
          Map.entry("MOVE", "MOVE"),
          Map.entry("OPPONENT_MOVE", "OPPONENT_MOVE"),
          Map.entry("GAME_OVER", "GAME_OVER"),
          Map.entry("LEAVE_GAME", "LEAVE_GAME"),
          Map.entry("PLAYER_LEFT", "PLAYER_LEFT"),
          Map.entry("OK", "OK"),
          Map.entry("ERROR", "ERR"),
          Map.entry("OUT", "OUT"),
          Map.entry("END", "END"));

  @Test
  void testMessageTypeCount() {
    assertEquals(33, MessageType.values().length);
  }

  @Test
  void testAllExpectedTypesExist() {
    for (String name : EXPECTED_COMMANDS.keySet()) {
      assertNotNull(MessageType.valueOf(name), "Missing enum value: " + name);
    }
  }

  @Test
  void testCommandMappings() {
    for (Map.Entry<String, String> entry : EXPECTED_COMMANDS.entrySet()) {
      MessageType type = MessageType.valueOf(entry.getKey());
      assertEquals(entry.getValue(), type.command(), "Wrong command for " + entry.getKey());
    }
  }

  @Test
  void testValueOfRoundTrip() {
    for (MessageType type : MessageType.values()) {
      assertEquals(type, MessageType.valueOf(type.name()));
    }
  }

  @Test
  void testCommandNotNull() {
    for (MessageType type : MessageType.values()) {
      assertNotNull(type.command());
    }
  }

  @Test
  void testValueOfInvalidThrows() {
    assertThrows(IllegalArgumentException.class, () -> MessageType.valueOf("INVALID_TYPE"));
  }

  @Test
  void testOrdinalUniqueness() {
    MessageType[] types = MessageType.values();
    Set<Integer> ordinals = new HashSet<>();
    for (MessageType type : types) {
      ordinals.add(type.ordinal());
    }
    assertEquals(types.length, ordinals.size());
  }
}
