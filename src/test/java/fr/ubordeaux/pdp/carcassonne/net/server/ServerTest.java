package fr.ubordeaux.pdp.carcassonne.net.server;

import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.junit.jupiter.api.Test;

/** Test cases for NetworkServer. */
@SuppressWarnings("checkstyle:MissingJavadocType")
public class ServerTest {

  @Test
  void testNetworkServerInstantiation() {
    NetworkServer server = new NetworkServer();
    assertNotNull(server);
  }

  @Test
  void testNetworkServerWithConfig() {
    NetworkServer server = new NetworkServer();
    assertNotNull(server);
  }
}
