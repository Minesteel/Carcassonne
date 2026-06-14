package fr.ubordeaux.pdp.carcassonne.net;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import fr.ubordeaux.pdp.carcassonne.net.server.NetworkServer;
import java.io.IOException;
import java.util.List;
import org.junit.jupiter.api.Test;

@SuppressWarnings({"checkstyle:MissingJavadocType", "checkstyle:MagicNumber"})
class NetworkServiceExtendedTest {

  @Test
  void testConstructor() {
    NetworkService service = new NetworkService();
    assertNotNull(service);
  }

  @Test
  void testConstructorWithProvidedServerUsesSameStateManager() {
    NetworkServer server = new NetworkServer();
    NetworkService service = new NetworkService(server);

    assertSame(server.getStateManager(), service.serverState());
  }

  @Test
  void testIsConnectedInitiallyFalse() {
    NetworkService service = new NetworkService();
    assertFalse(service.isConnected());
  }

  @Test
  void testIsListeningForServersInitiallyFalse() {
    NetworkService service = new NetworkService();
    assertFalse(service.isListeningForServers());
  }

  @Test
  void testStopServerBeforeStart() {
    NetworkService service = new NetworkService();
    // Should not throw
    service.stopServer();
  }

  @Test
  void testDisconnectWhenNotConnected() throws IOException {
    NetworkService service = new NetworkService();
    // Should not throw
    service.disconnect();
  }

  @Test
  void testPingWhenNotConnected() {
    NetworkService service = new NetworkService();
    assertThrows(IOException.class, () -> service.ping());
  }

  @Test
  void testConnectToNonexistentHost() {
    NetworkService service = new NetworkService();
    // Connection to a non-routable address should fail
    assertThrows(IOException.class, () -> service.connect("192.0.2.1", 1));
  }

  @Test
  void testListLocalIpv4AddressesNotNull() {
    NetworkService service = new NetworkService();
    List<String> addresses = service.listLocalIpv4Addresses();

    assertNotNull(addresses);
    org.junit.jupiter.api.Assertions.assertEquals(List.of("localhost"), addresses);
  }

  @Test
  void testPreferredLocalIpv4AddressIsLocalhost() {
    NetworkService service = new NetworkService();
    String preferredAddress = service.preferredLocalIpv4Address();

    assertNotNull(preferredAddress);
    org.junit.jupiter.api.Assertions.assertEquals("localhost", preferredAddress);
  }
}
