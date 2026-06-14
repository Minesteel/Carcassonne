package fr.ubordeaux.pdp.carcassonne.net;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

/** Test cases for NetworkConfig constants. */
@SuppressWarnings("checkstyle:MissingJavadocType")
public class NetworkConfigTest {

  @Test
  void testUdpBroadcastPort() {
    assertEquals(12346, NetworkConfig.UDP_BROADCAST_PORT);
  }

  @Test
  void testTcpServerPort() {
    assertEquals(12345, NetworkConfig.TCP_SERVER_PORT);
  }

  @Test
  void testBroadcastIntervalMs() {
    assertEquals(10000, NetworkConfig.BROADCAST_INTERVAL_MS);
  }

  @Test
  void testConnectionTimeoutMs() {
    assertEquals(30000, NetworkConfig.CONNECTION_TIMEOUT_MS);
  }
}
