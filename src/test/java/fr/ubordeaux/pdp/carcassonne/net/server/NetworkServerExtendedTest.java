package fr.ubordeaux.pdp.carcassonne.net.server;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.lang.reflect.Method;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

@SuppressWarnings({"checkstyle:MissingJavadocType", "checkstyle:MagicNumber"})
@Timeout(value = 5, unit = TimeUnit.SECONDS)
class NetworkServerExtendedTest {

  private NetworkServer server;
  private Socket clientOne;
  private Socket clientTwo;
  private BufferedReader readerOne;
  private BufferedReader readerTwo;
  private PrintWriter writerOne;
  private PrintWriter writerTwo;

  @Test
  void testDefaultConstructor() {
    NetworkServer server = new NetworkServer();
    assertNotNull(server);
  }

  @Test
  void testStopBeforeStart() {
    NetworkServer server = new NetworkServer();
    // Should not throw
    server.stop();
  }

  @Test
  void testDoubleStop() {
    NetworkServer server = new NetworkServer();
    server.stop();
    server.stop();
  }

  @Test
  void testCollectBroadcastAddressesIncludesGlobalBroadcast() throws Exception {
    Set<InetAddress> addresses = NetworkServer.collectBroadcastAddresses();

    assertNotNull(addresses);
    assertFalse(addresses.isEmpty());
    assertTrue(addresses.contains(InetAddress.getByName("255.255.255.255")));
  }

  @Test
  void testConnectedClientsAndHandlerLookupAfterHello() throws Exception {
    startServer();
    connectTwoClients();

    writerOne.println("HELLO Alice");
    assertEquals("WELCOME ID=1", readerOne.readLine());
    writerTwo.println("HELLO Bob");
    assertEquals("WELCOME ID=2", readerTwo.readLine());

    waitUntil(() -> server.connectedClients() == 2);
    waitUntil(() -> server.handlerForPlayer("1") != null);
    waitUntil(() -> server.handlerForPlayer("2") != null);

    assertEquals(2, server.connectedClients());
    assertNotNull(server.handlerForPlayer("1"));
    assertNotNull(server.handlerForPlayer("2"));
    assertNull(server.handlerForPlayer("999"));
  }

  @Test
  void testQuitRemovesRegisteredHandler() throws Exception {
    startServer();
    connectTwoClients();

    writerOne.println("HELLO Alice");
    assertEquals("WELCOME ID=1", readerOne.readLine());
    writerTwo.println("HELLO Bob");
    assertEquals("WELCOME ID=2", readerTwo.readLine());
    waitUntil(() -> server.connectedClients() == 2);

    writerTwo.println("QUIT");
    assertEquals("BYE", readerTwo.readLine());

    waitUntil(() -> server.connectedClients() == 1);
    waitUntil(() -> server.handlerForPlayer("2") == null);

    assertEquals(1, server.connectedClients());
    assertNull(server.handlerForPlayer("2"));
    assertNotNull(server.handlerForPlayer("1"));
  }

  @Test
  void testDirectBroadcastRoutesToTargetPlayerOnly() throws Exception {
    startServer();
    connectTwoClients();

    registerTwoPlayers();
    waitUntil(() -> server.handlerForPlayer("2") != null);

    Method broadcastToOpponents =
        NetworkServer.class.getDeclaredMethod(
            "broadcastToOpponents", ClientHandler.class, String.class);
    broadcastToOpponents.setAccessible(true);
    broadcastToOpponents.invoke(server, null, "DIRECT:2:PRIVATE_MESSAGE");

    assertEquals("PRIVATE_MESSAGE", readerTwo.readLine());
    assertFalse(readerOne.ready());
  }

  @Test
  void testStartGameCommandBroadcastsGameStartToBothPlayers() throws Exception {
    startServer();
    connectTwoClients();
    registerTwoPlayers();

    writerOne.println("START_GAME 1 2");
    String firstLineForAlice = readerOne.readLine();
    String secondLineForAlice = readerOne.readLine();
    final String gameStartForBob = readerTwo.readLine();

    assertTrue(
        firstLineForAlice.equals("OK GAME_ID=1") || secondLineForAlice.equals("OK GAME_ID=1"));
    String gameStartForAlice =
        firstLineForAlice.startsWith("GAME_START ") ? firstLineForAlice : secondLineForAlice;
    assertTrue(gameStartForAlice.startsWith("GAME_START GAME_ID=1 "));
    assertTrue(gameStartForAlice.contains("PLAYERS=Alice,Bob"));
    assertTrue(gameStartForAlice.contains("YOUR_INDEX=0"));
    assertTrue(gameStartForBob.startsWith("GAME_START GAME_ID=1 "));
    assertTrue(gameStartForBob.contains("PLAYERS=Alice,Bob"));
    assertTrue(gameStartForBob.contains("YOUR_INDEX=1"));
    assertEquals(1, server.getStateManager().listGames().size());
    assertEquals(1, server.getStateManager().state(true, server.getTcpPort()).activeGames());
  }

  @Test
  void testOpponentBroadcastTargetsOnlyOtherPlayersInSameGame() throws Exception {
    startServer();
    connectTwoClients();
    registerTwoPlayers();
    server.getStateManager().createGame(java.util.List.of("1", "2"));

    String gameStartForAlice = readerOne.readLine();
    String gameStartForBob = readerTwo.readLine();
    assertTrue(gameStartForAlice.startsWith("GAME_START GAME_ID=1 "));
    assertTrue(gameStartForBob.startsWith("GAME_START GAME_ID=1 "));

    Method broadcastToOpponents =
        NetworkServer.class.getDeclaredMethod(
            "broadcastToOpponents", ClientHandler.class, String.class);
    broadcastToOpponents.setAccessible(true);
    broadcastToOpponents.invoke(server, server.handlerForPlayer("1"), "OPPONENT_MOVE PLACE 3 4");

    assertEquals("OPPONENT_MOVE PLACE 3 4", readerTwo.readLine());
    assertFalse(readerOne.ready());
  }

  @AfterEach
  void tearDown() throws IOException {
    if (writerOne != null) {
      writerOne.close();
    }
    if (writerTwo != null) {
      writerTwo.close();
    }
    if (readerOne != null) {
      readerOne.close();
    }
    if (readerTwo != null) {
      readerTwo.close();
    }
    if (clientOne != null && !clientOne.isClosed()) {
      clientOne.close();
    }
    if (clientTwo != null && !clientTwo.isClosed()) {
      clientTwo.close();
    }
    if (server != null) {
      server.stop();
    }
  }

  private void startServer() throws IOException {
    server = new NetworkServer();
    server.start(findFreePort());
  }

  private void connectTwoClients() throws IOException {
    clientOne = new Socket("127.0.0.1", server.getTcpPort());
    clientTwo = new Socket("127.0.0.1", server.getTcpPort());
    clientOne.setSoTimeout(2000);
    clientTwo.setSoTimeout(2000);
    readerOne =
        new BufferedReader(
            new InputStreamReader(clientOne.getInputStream(), StandardCharsets.US_ASCII));
    readerTwo =
        new BufferedReader(
            new InputStreamReader(clientTwo.getInputStream(), StandardCharsets.US_ASCII));
    writerOne = new PrintWriter(clientOne.getOutputStream(), true, StandardCharsets.US_ASCII);
    writerTwo = new PrintWriter(clientTwo.getOutputStream(), true, StandardCharsets.US_ASCII);
  }

  private void registerTwoPlayers() throws IOException {
    writerOne.println("HELLO Alice");
    assertEquals("WELCOME ID=1", readerOne.readLine());
    writerTwo.println("HELLO Bob");
    assertEquals("WELCOME ID=2", readerTwo.readLine());
  }

  private int findFreePort() throws IOException {
    try (ServerSocket socket = new ServerSocket(0)) {
      return socket.getLocalPort();
    }
  }

  private void waitUntil(ThrowingBooleanSupplier condition) throws Exception {
    long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(2);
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
