package fr.ubordeaux.pdp.carcassonne.net;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.junit.jupiter.api.Test;

@SuppressWarnings({"checkstyle:MissingJavadocType", "checkstyle:MagicNumber"})
class NetworkConfigExtendedTest {

  @Test
  void testDefaultJoinHost() {
    assertEquals("localhost", NetworkConfig.DEFAULT_JOIN_HOST);
  }

  @Test
  void testDefaultJoinPort() {
    assertEquals(12345, NetworkConfig.DEFAULT_JOIN_PORT);
  }

  @Test
  void testServerStaleAfterMs() {
    assertEquals(30000, NetworkConfig.SERVER_STALE_AFTER_MS);
  }

  @Test
  void testClientIdleTimeoutMs() {
    assertEquals(60000, NetworkConfig.CLIENT_IDLE_TIMEOUT_MS);
  }

  @Test
  void testAllConstantsPositive() {
    assert NetworkConfig.UDP_BROADCAST_PORT > 0;
    assert NetworkConfig.TCP_SERVER_PORT > 0;
    assert NetworkConfig.BROADCAST_INTERVAL_MS > 0;
    assert NetworkConfig.SERVER_STALE_AFTER_MS > 0;
    assert NetworkConfig.CONNECTION_TIMEOUT_MS > 0;
    assert NetworkConfig.CLIENT_IDLE_TIMEOUT_MS > 0;
    assert NetworkConfig.DEFAULT_JOIN_PORT > 0;
  }

  @Test
  void testDefaultJoinHostNotEmpty() {
    assertNotNull(NetworkConfig.DEFAULT_JOIN_HOST);
    assertFalse(NetworkConfig.DEFAULT_JOIN_HOST.isEmpty());
  }
}
