package fr.ubordeaux.pdp.carcassonne.net;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import fr.ubordeaux.pdp.carcassonne.net.protocol.Message;
import fr.ubordeaux.pdp.carcassonne.net.protocol.MessageType;
import org.junit.jupiter.api.Test;

/** Test cases for ServerInfo. */
@SuppressWarnings("checkstyle:MissingJavadocType")
public class ServerInfoTest {

  @Test
  void testServerInfoConstruction() {
    Message message = new Message(MessageType.SERVER_ANNOUNCE, "TestServer", 12345);
    ServerInfo serverInfo = new ServerInfo(message, "192.168.1.100");

    assertNotNull(serverInfo);
    assertEquals("TestServer", serverInfo.getName());
    assertEquals("192.168.1.100", serverInfo.getIpAddress());
    assertEquals(12345, serverInfo.getPort());
  }

  @Test
  void testGetName() {
    Message message = new Message(MessageType.SERVER_ANNOUNCE, "GameServer", 50001);
    ServerInfo serverInfo = new ServerInfo(message, "127.0.0.1");

    assertEquals("GameServer", serverInfo.getName());
  }

  @Test
  void testGetIpAddress() {
    Message message = new Message(MessageType.SERVER_ANNOUNCE, "Server1", 50001);
    ServerInfo serverInfo = new ServerInfo(message, "10.0.0.5");

    assertEquals("10.0.0.5", serverInfo.getIpAddress());
  }

  @Test
  void testGetPort() {
    Message message = new Message(MessageType.SERVER_ANNOUNCE, "Server1", 54321);
    ServerInfo serverInfo = new ServerInfo(message, "192.168.1.1");

    assertEquals(54321, serverInfo.getPort());
  }
}
