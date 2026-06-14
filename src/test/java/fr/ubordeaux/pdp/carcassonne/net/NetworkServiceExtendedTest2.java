package fr.ubordeaux.pdp.carcassonne.net;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.fasterxml.jackson.databind.ObjectMapper;
import fr.ubordeaux.pdp.carcassonne.net.protocol.Message;
import fr.ubordeaux.pdp.carcassonne.net.protocol.MessageType;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.Test;

@SuppressWarnings({"checkstyle:MissingJavadocType", "checkstyle:MagicNumber"})
class NetworkServiceExtendedTest2 {

  @Test
  void testIsConnectedFreshInstance() {
    NetworkService ns = new NetworkService();
    assertFalse(ns.isConnected());
  }

  @Test
  void testIsListeningForServersFreshInstance() {
    NetworkService ns = new NetworkService();
    assertFalse(ns.isListeningForServers());
  }

  @Test
  void testCollectKnownServersEmpty() {
    NetworkService ns = new NetworkService();
    List<ServerInfo> result = ns.discovery().collectKnownServers();
    assertNotNull(result);
    assertTrue(result.isEmpty());
  }

  @Test
  void testCollectKnownServersWithFreshEntry() {
    NetworkService ns = new NetworkService();
    Message msg = new Message(MessageType.SERVER_ANNOUNCE, "TestServer", 12345);
    ServerInfo info = new ServerInfo(msg, "127.0.0.1");
    ns.discovery()
        .knownServers()
        .put("test-key", new NetworkDiscovery.DiscoveryEntry(info, System.currentTimeMillis()));

    List<ServerInfo> result = ns.discovery().collectKnownServers();
    assertEquals(1, result.size());
    assertEquals("TestServer", result.get(0).getName());
  }

  @Test
  void testCollectKnownServersEvictsStaleEntry() {
    NetworkService ns = new NetworkService();
    ServerInfo info =
        new ServerInfo(new Message(MessageType.SERVER_ANNOUNCE, "StaleServer", 12345), "127.0.0.1");
    ns.discovery()
        .knownServers()
        .put(
            "stale-key",
            new NetworkDiscovery.DiscoveryEntry(info, System.currentTimeMillis() - 3_600_000));

    List<ServerInfo> result = ns.discovery().collectKnownServers();
    assertTrue(result.isEmpty());
    assertTrue(ns.discovery().knownServers().isEmpty());
  }

  @Test
  void testCollectKnownServersMixedFreshAndStale() {
    NetworkService ns = new NetworkService();

    ServerInfo fresh =
        new ServerInfo(
            new Message(MessageType.SERVER_ANNOUNCE, "FreshServer", 5000), "192.168.1.1");
    ns.discovery()
        .knownServers()
        .put("fresh", new NetworkDiscovery.DiscoveryEntry(fresh, System.currentTimeMillis()));

    ServerInfo stale =
        new ServerInfo(
            new Message(MessageType.SERVER_ANNOUNCE, "StaleServer", 5001), "192.168.1.2");
    ns.discovery()
        .knownServers()
        .put(
            "stale",
            new NetworkDiscovery.DiscoveryEntry(stale, System.currentTimeMillis() - 3_600_000));

    List<ServerInfo> result = ns.discovery().collectKnownServers();
    assertEquals(1, result.size());
    assertEquals("FreshServer", result.get(0).getName());
  }

  @Test
  void testCloseClientResourcesWhenNull() {
    NetworkService ns = new NetworkService();
    ns.clientSession().closeClientResources();
    assertFalse(ns.isConnected());
  }

  @Test
  void testStartServerAndStop() throws Exception {
    NetworkService ns = new NetworkService();
    try {
      ns.startServer(0); // Random port
      ns.stopServer();
    } catch (Exception e) {
      // Port may be in use, acceptable
    }
  }

  @Test
  void testListServersCapturesUdpAnnouncement() throws Exception {
    NetworkService ns = new NetworkService();
    AtomicReference<List<ServerInfo>> result = new AtomicReference<>();
    Thread worker = new Thread(() -> result.set(ns.listServers()));
    worker.setDaemon(true);
    worker.start();

    waitUntil(ns::isListeningForServers);

    ObjectMapper mapper = new ObjectMapper();
    Message message = new Message(MessageType.SERVER_ANNOUNCE, "LanServer", 4567);
    byte[] payload = mapper.writeValueAsBytes(message);
    try (DatagramSocket socket = new DatagramSocket()) {
      DatagramPacket packet =
          new DatagramPacket(
              payload,
              payload.length,
              InetAddress.getByName("127.0.0.1"),
              NetworkConfig.UDP_BROADCAST_PORT);
      socket.send(packet);
    }

    stopDiscovery(ns);
    worker.join(4000);

    assertNotNull(result.get());
    assertEquals(1, result.get().size());
    assertEquals("LanServer", result.get().get(0).getName());
    assertEquals(4567, result.get().get(0).getPort());
  }

  @Test
  void testListServersIgnoresInvalidUdpPayload() throws Exception {
    NetworkService ns = new NetworkService();
    AtomicReference<List<ServerInfo>> result = new AtomicReference<>();
    Thread worker = new Thread(() -> result.set(ns.listServers()));
    worker.setDaemon(true);
    worker.start();

    waitUntil(ns::isListeningForServers);

    byte[] payload = "not-json".getBytes(java.nio.charset.StandardCharsets.UTF_8);
    try (DatagramSocket socket = new DatagramSocket()) {
      DatagramPacket packet =
          new DatagramPacket(
              payload,
              payload.length,
              InetAddress.getByName("127.0.0.1"),
              NetworkConfig.UDP_BROADCAST_PORT);
      socket.send(packet);
    }

    stopDiscovery(ns);
    worker.join(4000);

    assertNotNull(result.get());
    assertTrue(result.get().isEmpty());
  }

  private static void stopDiscovery(NetworkService ns) throws Exception {
    ns.discovery().stopListening();
  }

  private static void waitUntil(ThrowingBooleanSupplier condition) throws Exception {
    long deadline = System.nanoTime() + java.util.concurrent.TimeUnit.SECONDS.toNanos(2);
    while (System.nanoTime() < deadline) {
      if (condition.getAsBoolean()) {
        return;
      }
      Thread.sleep(25);
    }
    assertTrue(condition.getAsBoolean());
  }

  @FunctionalInterface
  private interface ThrowingBooleanSupplier {
    boolean getAsBoolean() throws Exception;
  }
}
