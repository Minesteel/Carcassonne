package fr.ubordeaux.pdp.carcassonne.net;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import fr.ubordeaux.pdp.carcassonne.net.protocol.Message;
import fr.ubordeaux.pdp.carcassonne.net.protocol.MessageType;
import java.lang.reflect.Method;
import java.net.DatagramPacket;
import java.net.InetAddress;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;

@SuppressWarnings({"checkstyle:MissingJavadocType", "checkstyle:MagicNumber"})
class NetworkDiscoveryCoverageTest {

  @Test
  void testInitialState() {
    NetworkDiscovery discovery = new NetworkDiscovery();
    assertFalse(discovery.isListeningForServers());
    assertTrue(discovery.collectKnownServers().isEmpty());
    assertNotNull(discovery.knownServers());
  }

  @Test
  void testStopListening() {
    NetworkDiscovery discovery = new NetworkDiscovery();
    discovery.stopListening();
    assertFalse(discovery.isListeningForServers());
  }

  @Test
  void testCollectKnownServersEmpty() {
    NetworkDiscovery discovery = new NetworkDiscovery();
    List<ServerInfo> servers = discovery.collectKnownServers();
    assertTrue(servers.isEmpty());
  }

  @Test
  void testCollectKnownServersWithFreshEntry() {
    final NetworkDiscovery discovery = new NetworkDiscovery();
    // Create a ServerInfo via Message
    Message msg = new Message();
    msg.setType(MessageType.SERVER_ANNOUNCE);
    msg.setName("TestServer");
    msg.setPort(8080);
    ServerInfo info = new ServerInfo(msg, "192.168.1.1");

    // Add a fresh entry
    discovery
        .knownServers()
        .put(
            "TestServer:8080@192.168.1.1",
            new NetworkDiscovery.DiscoveryEntry(info, System.currentTimeMillis()));

    List<ServerInfo> servers = discovery.collectKnownServers();
    assertEquals(1, servers.size());
    assertEquals("TestServer", servers.get(0).getName());
    assertEquals("192.168.1.1", servers.get(0).getIpAddress());
    assertEquals(8080, servers.get(0).getPort());
  }

  @Test
  void testCollectKnownServersEvictsStale() {
    final NetworkDiscovery discovery = new NetworkDiscovery();
    Message msg = new Message();
    msg.setType(MessageType.SERVER_ANNOUNCE);
    msg.setName("StaleServer");
    msg.setPort(9090);
    ServerInfo info = new ServerInfo(msg, "10.0.0.1");

    // Add an entry that was last seen long ago (stale)
    long staleTime = System.currentTimeMillis() - NetworkConfig.SERVER_STALE_AFTER_MS - 5000;
    discovery
        .knownServers()
        .put("StaleServer:9090@10.0.0.1", new NetworkDiscovery.DiscoveryEntry(info, staleTime));

    List<ServerInfo> servers = discovery.collectKnownServers();
    assertTrue(servers.isEmpty());
    assertTrue(discovery.knownServers().isEmpty());
  }

  @Test
  void testCollectMixedFreshAndStale() {
    final NetworkDiscovery discovery = new NetworkDiscovery();

    // Fresh entry
    Message freshMsg = new Message();
    freshMsg.setType(MessageType.SERVER_ANNOUNCE);
    freshMsg.setName("FreshServer");
    freshMsg.setPort(8080);
    discovery
        .knownServers()
        .put(
            "FreshServer:8080@10.0.0.1",
            new NetworkDiscovery.DiscoveryEntry(
                new ServerInfo(freshMsg, "10.0.0.1"), System.currentTimeMillis()));

    // Stale entry
    Message staleMsg = new Message();
    staleMsg.setType(MessageType.SERVER_ANNOUNCE);
    staleMsg.setName("OldServer");
    staleMsg.setPort(9090);
    discovery
        .knownServers()
        .put(
            "OldServer:9090@10.0.0.2",
            new NetworkDiscovery.DiscoveryEntry(
                new ServerInfo(staleMsg, "10.0.0.2"),
                System.currentTimeMillis() - NetworkConfig.SERVER_STALE_AFTER_MS - 1));

    List<ServerInfo> servers = discovery.collectKnownServers();
    assertEquals(1, servers.size());
    assertEquals("FreshServer", servers.get(0).getName());
  }

  @Test
  void testRecordAnnouncementValidJson() throws Exception {
    NetworkDiscovery discovery = new NetworkDiscovery();
    Method recordMethod =
        NetworkDiscovery.class.getDeclaredMethod(
            "recordAnnouncement", DatagramPacket.class, Set.class);
    recordMethod.setAccessible(true);

    String json = "{\"type\":\"SERVER_ANNOUNCE\",\"name\":\"MyServer\",\"port\":7777}";
    byte[] data = json.getBytes();
    DatagramPacket packet =
        new DatagramPacket(data, data.length, InetAddress.getByName("127.0.0.1"), 12345);

    Set<String> seen = new HashSet<>();
    recordMethod.invoke(discovery, packet, seen);

    assertEquals(1, discovery.knownServers().size());
    assertTrue(seen.contains("MyServer:7777@127.0.0.1"));
  }

  @Test
  void testRecordAnnouncementDuplicate() throws Exception {
    NetworkDiscovery discovery = new NetworkDiscovery();
    Method recordMethod =
        NetworkDiscovery.class.getDeclaredMethod(
            "recordAnnouncement", DatagramPacket.class, Set.class);
    recordMethod.setAccessible(true);

    String json = "{\"type\":\"SERVER_ANNOUNCE\",\"name\":\"Dup\",\"port\":1111}";
    byte[] data = json.getBytes();
    DatagramPacket packet =
        new DatagramPacket(data, data.length, InetAddress.getByName("127.0.0.1"), 12345);

    Set<String> seen = new HashSet<>();
    recordMethod.invoke(discovery, packet, seen);
    recordMethod.invoke(discovery, packet, seen);

    // Should not add twice
    assertEquals(1, discovery.knownServers().size());
  }

  @Test
  void testRecordAnnouncementInvalidJson() throws Exception {
    NetworkDiscovery discovery = new NetworkDiscovery();
    Method recordMethod =
        NetworkDiscovery.class.getDeclaredMethod(
            "recordAnnouncement", DatagramPacket.class, Set.class);
    recordMethod.setAccessible(true);

    String json = "not json at all";
    byte[] data = json.getBytes();
    DatagramPacket packet =
        new DatagramPacket(data, data.length, InetAddress.getByName("127.0.0.1"), 12345);

    Set<String> seen = new HashSet<>();
    recordMethod.invoke(discovery, packet, seen);

    assertTrue(discovery.knownServers().isEmpty());
  }

  @Test
  void testRecordAnnouncementWrongType() throws Exception {
    NetworkDiscovery discovery = new NetworkDiscovery();
    Method recordMethod =
        NetworkDiscovery.class.getDeclaredMethod(
            "recordAnnouncement", DatagramPacket.class, Set.class);
    recordMethod.setAccessible(true);

    String json = "{\"type\":\"PING\",\"name\":\"Wrong\",\"port\":2222}";
    byte[] data = json.getBytes();
    DatagramPacket packet =
        new DatagramPacket(data, data.length, InetAddress.getByName("127.0.0.1"), 12345);

    Set<String> seen = new HashSet<>();
    recordMethod.invoke(discovery, packet, seen);

    assertTrue(discovery.knownServers().isEmpty());
  }
}
