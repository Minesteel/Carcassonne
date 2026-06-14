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
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

@SuppressWarnings({"checkstyle:MissingJavadocType", "checkstyle:MagicNumber"})
@Timeout(value = 5, unit = TimeUnit.SECONDS)
class ClientHandlerExtendedTest {

  private final List<Peer> peers = new ArrayList<>();
  private ServerSocket serverSocket;
  private Socket clientSocket;
  private ClientHandler handler;
  private Thread handlerThread;
  private BufferedReader clientReader;
  private PrintWriter clientWriter;

  @AfterEach
  void tearDown() throws Exception {
    for (Peer peer : peers) {
      peer.handler.close();
    }
    for (Peer peer : peers) {
      peer.thread.join(500);
      peer.reader.close();
      peer.writer.close();
      if (!peer.clientSocket.isClosed()) {
        peer.clientSocket.close();
      }
      if (!peer.serverSocket.isClosed()) {
        peer.serverSocket.close();
      }
    }
  }

  @Test
  void testNoArgConstructor() {
    ClientHandler handler = new ClientHandler();
    assertNotNull(handler);
  }

  @Test
  void testIsRunningFalseOnNoArg() {
    ClientHandler handler = new ClientHandler();
    assertFalse(handler.isRunning());
  }

  @Test
  void testCloseOnNoArgHandler() {
    ClientHandler handler = new ClientHandler();
    // Should not throw
    handler.close();
    assertFalse(handler.isRunning());
  }

  @Test
  void testShutdownByServerOnNoArgHandler() {
    ClientHandler handler = new ClientHandler();
    // Writer is null, should not throw
    handler.shutdownByServer();
    assertFalse(handler.isRunning());
  }

  @Test
  void testRunOnNoArgHandler() {
    ClientHandler handler = new ClientHandler();
    // clientSocket is null, run should just close
    handler.run();
    assertFalse(handler.isRunning());
  }

  @Test
  void testDoubleClose() {
    ClientHandler handler = new ClientHandler();
    handler.close();
    handler.close();
    assertFalse(handler.isRunning());
  }

  @Test
  void testPingAndQuitProtocol() throws Exception {
    startHandler(null, null, null);

    clientWriter.println("PING");
    assertEquals("PONG", clientReader.readLine());

    clientWriter.println("QUIT");
    assertEquals("BYE", clientReader.readLine());

    handlerThread.join(2000);
    assertFalse(handler.isRunning());
  }

  @Test
  void testHelloRegistersPlayerAndPlayersListsRegisteredPlayer() throws Exception {
    ServerStateManager stateManager = new ServerStateManager();
    AtomicInteger registrations = new AtomicInteger();
    startHandler(stateManager, (playerId, ignored) -> registrations.incrementAndGet(), null);

    clientWriter.println("HELLO Alice");
    String welcome = clientReader.readLine();
    assertTrue(welcome.startsWith("WELCOME ID="));
    assertEquals(1, registrations.get());
    assertEquals("1", handler.getPlayerId());

    clientWriter.println("PLAYERS");
    assertEquals("PLAYERS COUNT=1", clientReader.readLine());
    assertEquals("PLAYER ID=1 NAME=Alice STATUS=IDLE", clientReader.readLine());
    assertEquals("END", clientReader.readLine());
  }

  @Test
  void testHelloWithoutNameFallsBackToDefaultPlayerName() throws Exception {
    startHandler(new ServerStateManager(), null, null);

    clientWriter.println("HELLO");
    assertTrue(clientReader.readLine().startsWith("WELCOME ID="));

    clientWriter.println("PLAYERS 1");
    assertEquals(
        "PLAYER_INFO ID=1 NAME=Player STATUS=IDLE WINS=0 LOSSES=0 GAMES=0",
        clientReader.readLine());
  }

  @Test
  void testNewCommandRequiresRegistrationAndTarget() throws Exception {
    startHandler(new ServerStateManager(), null, null);

    clientWriter.println("NEW 2");
    assertEquals("ERR NOT_REGISTERED Use HELLO <name>", clientReader.readLine());

    clientWriter.println("HELLO Alice");
    assertTrue(clientReader.readLine().startsWith("WELCOME ID="));

    clientWriter.println("NEW");
    assertEquals("ERR USAGE NEW PLAYER_ID", clientReader.readLine());

    clientWriter.println("NEW Bob");
    assertEquals("ERR PLAYER_NOT_FOUND Bob", clientReader.readLine());
  }

  @Test
  void testAwayAndBackCommandsUpdatePlayerStatus() throws Exception {
    startHandler(new ServerStateManager(), null, null);

    clientWriter.println("HELLO Alice");
    assertTrue(clientReader.readLine().startsWith("WELCOME ID="));

    clientWriter.println("AWAY");
    assertEquals("OK STATUS=AWAY", clientReader.readLine());

    clientWriter.println("PLAYERS 1");
    assertEquals(
        "PLAYER_INFO ID=1 NAME=Alice STATUS=AWAY WINS=0 LOSSES=0 GAMES=0", clientReader.readLine());

    clientWriter.println("BACK");
    assertEquals("OK STATUS=IDLE", clientReader.readLine());

    clientWriter.println("PLAYERS 1");
    assertEquals(
        "PLAYER_INFO ID=1 NAME=Alice STATUS=IDLE WINS=0 LOSSES=0 GAMES=0", clientReader.readLine());
  }

  @Test
  void testUnknownCommandReturnsError() throws Exception {
    startHandler(new ServerStateManager(), null, null);

    clientWriter.println("NOPE");
    assertEquals("ERR UNKNOWN_COMMAND", clientReader.readLine());
  }

  @Test
  void testPlayersTargetNotFoundReturnsError() throws Exception {
    startHandler(new ServerStateManager(), null, null);

    clientWriter.println("HELLO Alice");
    assertTrue(clientReader.readLine().startsWith("WELCOME ID="));

    clientWriter.println("PLAYERS Bob");
    assertEquals("ERR PLAYER_NOT_FOUND Bob", clientReader.readLine());
  }

  @Test
  void testCommandsReturnNoServerStateWhenManagerMissing() throws Exception {
    startHandler(null, null, null);

    clientWriter.println("HELLO Alice");
    assertEquals("ERR NO_SERVER_STATE", clientReader.readLine());

    clientWriter.println("PLAYERS");
    assertEquals("ERR NO_SERVER_STATE", clientReader.readLine());

    clientWriter.println("SCOREBOARD");
    assertEquals("ERR NO_SERVER_STATE", clientReader.readLine());

    clientWriter.println("START_GAME 1 2");
    assertEquals("ERR NO_SERVER_STATE", clientReader.readLine());
  }

  @Test
  void testScoreboardListsAllPlayers() throws Exception {
    ServerStateManager stateManager = new ServerStateManager();
    stateManager.registerPlayer("Bob");
    startHandler(stateManager, null, null);

    clientWriter.println("HELLO Alice");
    assertTrue(clientReader.readLine().startsWith("WELCOME ID="));

    clientWriter.println("SCOREBOARD");
    assertEquals("SCOREBOARD COUNT=2", clientReader.readLine());
    String firstRow = clientReader.readLine();
    String secondRow = clientReader.readLine();
    assertEquals("END", clientReader.readLine());
    assertTrue(firstRow.startsWith("SCORE ID="));
    assertTrue(secondRow.startsWith("SCORE ID="));
    assertTrue((firstRow + secondRow).contains("NAME=Alice"));
    assertTrue((firstRow + secondRow).contains("NAME=Bob"));
  }

  @Test
  void testAcceptDeclineAndCancelRequireRegistration() throws Exception {
    startHandler(new ServerStateManager(), null, null);

    clientWriter.println("ACCEPT");
    assertEquals("ERR NOT_REGISTERED", clientReader.readLine());

    clientWriter.println("DECLINE");
    assertEquals("ERR NOT_REGISTERED", clientReader.readLine());

    clientWriter.println("CANCEL");
    assertEquals("ERR NOT_REGISTERED", clientReader.readLine());
  }

  @Test
  void testStartGameUsageAndMoveErrorPaths() throws Exception {
    startHandler(new ServerStateManager(), null, null);

    clientWriter.println("START_GAME");
    assertEquals("ERR USAGE START_GAME PLAYER_ID [PLAYER_ID...]", clientReader.readLine());

    clientWriter.println("MOVE place");
    assertEquals("ERR NOT_REGISTERED Use HELLO <name>", clientReader.readLine());

    clientWriter.println("HELLO Alice");
    assertTrue(clientReader.readLine().startsWith("WELCOME ID="));

    clientWriter.println("MOVE");
    assertEquals("ERR USAGE MOVE <command>", clientReader.readLine());

    clientWriter.println("MOVE place");
    assertEquals("ERR NOT_IN_GAME", clientReader.readLine());
  }

  @Test
  void testCloseUnregistersRegisteredPlayerAndInvokesCallback() throws Exception {
    ServerStateManager stateManager = new ServerStateManager();
    AtomicInteger closedCount = new AtomicInteger();
    startHandler(stateManager, null, null, ignored -> closedCount.incrementAndGet());

    clientWriter.println("HELLO Alice");
    assertTrue(clientReader.readLine().startsWith("WELCOME ID="));
    assertEquals(1, stateManager.listPlayers().size());

    handler.close();
    handlerThread.join(2000);

    assertEquals(0, stateManager.listPlayers().size());
    assertTrue(closedCount.get() >= 1);
    assertNull(handler.getPlayerId());
  }

  @Test
  void testInvitationDeclineNotifiesInviterAndResetsPlayers() throws Exception {
    ServerStateManager stateManager = new ServerStateManager();
    Map<String, ClientHandler> handlersById = new ConcurrentHashMap<>();

    Peer alice = startPeer(stateManager, handlersById::put, null, ignored -> {}, "Alice");
    Peer bob = startPeer(stateManager, handlersById::put, null, ignored -> {}, "Bob");
    wireNotifier(stateManager, handlersById);

    alice.writer.println("NEW Bob");
    assertEquals("INVITATION_RECEIVED FROM=Alice FROM_ID=1 EXPIRES=300s", bob.reader.readLine());
    assertEquals("OK INVITATION_SENT", alice.reader.readLine());

    bob.writer.println("DECLINE");
    assertEquals("OK DECLINED", bob.reader.readLine());
    assertEquals("INVITATION_DECLINED BY=Bob", alice.reader.readLine());

    alice.writer.println("PLAYERS 1");
    assertEquals(
        "PLAYER_INFO ID=1 NAME=Alice STATUS=IDLE WINS=0 LOSSES=0 GAMES=0", alice.reader.readLine());
    bob.writer.println("PLAYERS 2");
    assertEquals(
        "PLAYER_INFO ID=2 NAME=Bob STATUS=IDLE WINS=0 LOSSES=0 GAMES=0", bob.reader.readLine());
  }

  @Test
  void testInvitationCancelNotifiesInvitee() throws Exception {
    ServerStateManager stateManager = new ServerStateManager();
    Map<String, ClientHandler> handlersById = new ConcurrentHashMap<>();

    Peer alice = startPeer(stateManager, handlersById::put, null, ignored -> {}, "Alice");
    Peer bob = startPeer(stateManager, handlersById::put, null, ignored -> {}, "Bob");
    wireNotifier(stateManager, handlersById);

    alice.writer.println("NEW Bob");
    assertEquals("INVITATION_RECEIVED FROM=Alice FROM_ID=1 EXPIRES=300s", bob.reader.readLine());
    assertEquals("OK INVITATION_SENT", alice.reader.readLine());

    alice.writer.println("CANCEL");
    assertEquals("INVITATION_CANCELLED BY=Alice", bob.reader.readLine());
    assertEquals("OK CANCELLED", alice.reader.readLine());
  }

  @Test
  void testAwayDeclinesPendingInvitationAndMarksPlayerAway() throws Exception {
    ServerStateManager stateManager = new ServerStateManager();
    Map<String, ClientHandler> handlersById = new ConcurrentHashMap<>();

    Peer alice = startPeer(stateManager, handlersById::put, null, ignored -> {}, "Alice");
    Peer bob = startPeer(stateManager, handlersById::put, null, ignored -> {}, "Bob");
    wireNotifier(stateManager, handlersById);

    alice.writer.println("NEW Bob");
    assertEquals("INVITATION_RECEIVED FROM=Alice FROM_ID=1 EXPIRES=300s", bob.reader.readLine());
    assertEquals("OK INVITATION_SENT", alice.reader.readLine());

    bob.writer.println("AWAY");
    assertEquals("INVITATION_DECLINED", alice.reader.readLine());
    assertEquals("OK STATUS=AWAY", bob.reader.readLine());

    bob.writer.println("PLAYERS 2");
    assertEquals(
        "PLAYER_INFO ID=2 NAME=Bob STATUS=AWAY WINS=0 LOSSES=0 GAMES=0", bob.reader.readLine());
  }

  private void wireNotifier(
      ServerStateManager stateManager, Map<String, ClientHandler> handlersById) {
    stateManager.setPlayerNotifier(
        (playerId, message) -> {
          ClientHandler target = handlersById.get(playerId);
          if (target != null) {
            target.sendLine(message);
          }
        });
  }

  private void startHandler(
      ServerStateManager stateManager,
      java.util.function.BiConsumer<String, ClientHandler> onPlayerRegistered,
      java.util.function.BiConsumer<ClientHandler, String> outboundBroadcaster)
      throws IOException {
    startHandler(stateManager, onPlayerRegistered, outboundBroadcaster, ignored -> {});
  }

  private void startHandler(
      ServerStateManager stateManager,
      java.util.function.BiConsumer<String, ClientHandler> onPlayerRegistered,
      java.util.function.BiConsumer<ClientHandler, String> outboundBroadcaster,
      java.util.function.Consumer<ClientHandler> onClosed)
      throws IOException {
    Peer peer = startPeer(stateManager, onPlayerRegistered, outboundBroadcaster, onClosed, null);
    serverSocket = peer.serverSocket;
    clientSocket = peer.clientSocket;
    clientReader = peer.reader;
    clientWriter = peer.writer;
    handler = peer.handler;
    handlerThread = peer.thread;
  }

  private Peer startPeer(
      ServerStateManager stateManager,
      java.util.function.BiConsumer<String, ClientHandler> onPlayerRegistered,
      java.util.function.BiConsumer<ClientHandler, String> outboundBroadcaster,
      java.util.function.Consumer<ClientHandler> onClosed,
      String playerName)
      throws IOException {
    ServerSocket peerServerSocket = new ServerSocket(0);
    Socket peerClientSocket = new Socket("127.0.0.1", peerServerSocket.getLocalPort());
    Socket serverSideSocket = peerServerSocket.accept();
    peerClientSocket.setSoTimeout(2000);
    BufferedReader peerReader =
        new BufferedReader(
            new InputStreamReader(peerClientSocket.getInputStream(), StandardCharsets.US_ASCII));
    PrintWriter peerWriter =
        new PrintWriter(peerClientSocket.getOutputStream(), true, StandardCharsets.US_ASCII);
    ClientHandler peerHandler =
        new ClientHandler(
            serverSideSocket, stateManager, onClosed, onPlayerRegistered, outboundBroadcaster);
    Thread peerThread = new Thread(peerHandler);
    peerThread.setDaemon(true);
    peerThread.start();
    Peer peer =
        new Peer(
            peerServerSocket, peerClientSocket, peerHandler, peerThread, peerReader, peerWriter);
    peers.add(peer);
    if (playerName != null) {
      peer.writer.println("HELLO " + playerName);
      assertTrue(peer.reader.readLine().startsWith("WELCOME ID="));
    }
    return peer;
  }

  private record Peer(
      ServerSocket serverSocket,
      Socket clientSocket,
      ClientHandler handler,
      Thread thread,
      BufferedReader reader,
      PrintWriter writer) {}
}
