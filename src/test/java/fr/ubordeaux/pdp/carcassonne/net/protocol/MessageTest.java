package fr.ubordeaux.pdp.carcassonne.net.protocol;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.junit.jupiter.api.Test;

/** Test cases for Message class. */
@SuppressWarnings("checkstyle:MissingJavadocType")
public class MessageTest {

  @Test
  void testMessageConstructorWithParameters() {
    Message message = new Message(MessageType.SERVER_ANNOUNCE, "TestServer", 50001);

    assertNotNull(message);
    assertEquals(MessageType.SERVER_ANNOUNCE, message.getType());
    assertEquals("TestServer", message.getName());
    assertEquals(50001, message.getPort());
  }

  @Test
  void testMessageDefaultConstructor() {
    Message message = new Message();
    assertNotNull(message);
  }

  @Test
  void testGetName() {
    Message message = new Message(MessageType.SERVER_ANNOUNCE, "PlayerOne", 50001);
    assertEquals("PlayerOne", message.getName());
  }

  @Test
  void testGetPort() {
    Message message = new Message(MessageType.SERVER_ANNOUNCE, "Server1", 12345);
    assertEquals(12345, message.getPort());
  }

  @Test
  void testGetType() {
    Message message = new Message(MessageType.SERVER_ANNOUNCE, "Player", 50001);
    assertEquals(MessageType.SERVER_ANNOUNCE, message.getType());
  }

  @Test
  void testSetName() {
    Message message = new Message();
    message.setName("NewName");
    assertEquals("NewName", message.getName());
  }

  @Test
  void testSetPort() {
    Message message = new Message();
    message.setPort(9999);
    assertEquals(9999, message.getPort());
  }

  @Test
  void testSetType() {
    Message message = new Message();
    message.setType(MessageType.SERVER_ANNOUNCE);
    assertEquals(MessageType.SERVER_ANNOUNCE, message.getType());
  }

  @Test
  void testMessageMutation() {
    Message message = new Message(MessageType.SERVER_ANNOUNCE, "OriginalServer", 50001);

    message.setName("UpdatedServer");
    message.setPort(50002);
    message.setType(MessageType.SERVER_ANNOUNCE);

    assertEquals("UpdatedServer", message.getName());
    assertEquals(50002, message.getPort());
    assertEquals(MessageType.SERVER_ANNOUNCE, message.getType());
  }
}
