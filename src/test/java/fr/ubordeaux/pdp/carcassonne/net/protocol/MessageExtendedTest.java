package fr.ubordeaux.pdp.carcassonne.net.protocol;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

@SuppressWarnings({"checkstyle:MissingJavadocType", "checkstyle:MagicNumber"})
class MessageExtendedTest {

  @Test
  void testToString() {
    Message msg = new Message(MessageType.SERVER_ANNOUNCE, "TestServer", 12345);
    String str = msg.toString();
    assertNotNull(str);
  }

  @Test
  void testJsonRoundtrip() throws Exception {
    ObjectMapper mapper = new ObjectMapper();
    Message original = new Message(MessageType.SERVER_ANNOUNCE, "MyServer", 12345);
    String json = mapper.writeValueAsString(original);
    Message deserialized = mapper.readValue(json, Message.class);
    assertEquals(original.getType(), deserialized.getType());
    assertEquals(original.getName(), deserialized.getName());
    assertEquals(original.getPort(), deserialized.getPort());
  }

  @Test
  void testDefaultConstructor() {
    Message msg = new Message();
    // Default values should not throw
    assertNotNull(msg);
  }

  @Test
  void testMutation() {
    Message msg = new Message();
    msg.setType(MessageType.SERVER_ANNOUNCE);
    msg.setName("Server1");
    msg.setPort(9999);
    assertEquals(MessageType.SERVER_ANNOUNCE, msg.getType());
    assertEquals("Server1", msg.getName());
    assertEquals(9999, msg.getPort());
  }

  @Test
  void testJsonSerializationAllTypes() throws Exception {
    ObjectMapper mapper = new ObjectMapper();
    for (MessageType type : MessageType.values()) {
      Message msg = new Message(type, "srv", 100);
      String json = mapper.writeValueAsString(msg);
      assertTrue(json.contains("srv"));
      Message back = mapper.readValue(json, Message.class);
      assertEquals(type, back.getType());
    }
  }
}
