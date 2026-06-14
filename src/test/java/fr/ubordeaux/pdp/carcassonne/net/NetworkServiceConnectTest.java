package fr.ubordeaux.pdp.carcassonne.net;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

@SuppressWarnings({"checkstyle:MissingJavadocType", "checkstyle:MagicNumber"})
@Timeout(value = 5, unit = TimeUnit.SECONDS)
class NetworkServiceConnectTest {

  private NetworkService service;
  private ServerSocket serverSocket;

  @BeforeEach
  void setUp() throws IOException {
    service = new NetworkService();
    serverSocket = new ServerSocket(0); // Random available port
  }

  @AfterEach
  void tearDown() throws IOException {
    try {
      service.disconnect();
    } catch (IOException e) {
      // ignore
    }
    if (serverSocket != null && !serverSocket.isClosed()) {
      serverSocket.close();
    }
  }

  @Test
  void testConnectToLoopback() throws IOException {
    int port = serverSocket.getLocalPort();
    // Accept connection in a background thread
    Thread acceptThread =
        new Thread(
            () -> {
              try {
                serverSocket.accept().close();
              } catch (IOException e) {
                // ignore
              }
            });
    acceptThread.setDaemon(true);
    acceptThread.start();

    service.connect("localhost", port, false);
    assertTrue(service.isConnected());
  }

  @Test
  void testConnectWithNullHost() throws IOException {
    int port = serverSocket.getLocalPort();
    Thread acceptThread =
        new Thread(
            () -> {
              try {
                serverSocket.accept().close();
              } catch (IOException e) {
                // ignore
              }
            });
    acceptThread.setDaemon(true);
    acceptThread.start();

    // null host should default to localhost
    service.connect(null, port, false);
    assertTrue(service.isConnected());
  }

  @Test
  void testConnectWithBlankHost() throws IOException {
    int port = serverSocket.getLocalPort();
    Thread acceptThread =
        new Thread(
            () -> {
              try {
                serverSocket.accept().close();
              } catch (IOException e) {
                // ignore
              }
            });
    acceptThread.setDaemon(true);
    acceptThread.start();

    service.connect("  ", port, false);
    assertTrue(service.isConnected());
  }

  @Test
  void testDisconnectWhenConnectedBye() throws IOException {
    int port = serverSocket.getLocalPort();
    Thread acceptThread =
        new Thread(
            () -> {
              try {
                Socket client = serverSocket.accept();
                var reader =
                    new java.io.BufferedReader(
                        new java.io.InputStreamReader(
                            client.getInputStream(), StandardCharsets.US_ASCII));
                var writer =
                    new PrintWriter(client.getOutputStream(), true, StandardCharsets.US_ASCII);
                reader.readLine(); // QUIT
                writer.println("BYE");
                client.close();
              } catch (IOException e) {
                // ignore
              }
            });
    acceptThread.setDaemon(true);
    acceptThread.start();

    service.connect("localhost", port, false);
    assertTrue(service.isConnected());
    service.disconnect();
    assertFalse(service.isConnected());
  }

  @Test
  void testDisconnectUnexpectedResponse() throws IOException {
    int port = serverSocket.getLocalPort();
    Thread acceptThread =
        new Thread(
            () -> {
              try {
                Socket client = serverSocket.accept();
                var reader =
                    new java.io.BufferedReader(
                        new java.io.InputStreamReader(
                            client.getInputStream(), StandardCharsets.US_ASCII));
                var writer =
                    new PrintWriter(client.getOutputStream(), true, StandardCharsets.US_ASCII);
                reader.readLine(); // QUIT
                writer.println("NOPE");
                client.close();
              } catch (IOException e) {
                // ignore
              }
            });
    acceptThread.setDaemon(true);
    acceptThread.start();

    service.connect("localhost", port, false);
    assertThrows(IOException.class, () -> service.disconnect());
  }

  @Test
  void testPingSuccess() throws IOException {
    int port = serverSocket.getLocalPort();
    Thread acceptThread =
        new Thread(
            () -> {
              try {
                Socket client = serverSocket.accept();
                var reader =
                    new java.io.BufferedReader(
                        new java.io.InputStreamReader(
                            client.getInputStream(), StandardCharsets.US_ASCII));
                var writer =
                    new PrintWriter(client.getOutputStream(), true, StandardCharsets.US_ASCII);
                reader.readLine(); // PING
                writer.println("PONG TIME=1ms");
                client.close();
              } catch (IOException e) {
                // ignore
              }
            });
    acceptThread.setDaemon(true);
    acceptThread.start();

    service.connect("localhost", port, false);
    String response = service.ping();
    assertNotNull(response);
    assertTrue(response.toUpperCase().startsWith("PONG"));
  }

  @Test
  void testPingServerClosesConnection() throws IOException {
    int port = serverSocket.getLocalPort();
    Thread acceptThread =
        new Thread(
            () -> {
              try {
                Socket client = serverSocket.accept();
                client.close(); // Close immediately
              } catch (IOException e) {
                // ignore
              }
            });
    acceptThread.setDaemon(true);
    acceptThread.start();

    service.connect("localhost", port, false);
    assertThrows(IOException.class, () -> service.ping());
  }

  @Test
  void testPingUnexpectedResponse() throws IOException {
    int port = serverSocket.getLocalPort();
    Thread acceptThread =
        new Thread(
            () -> {
              try {
                Socket client = serverSocket.accept();
                var reader =
                    new java.io.BufferedReader(
                        new java.io.InputStreamReader(
                            client.getInputStream(), StandardCharsets.US_ASCII));
                var writer =
                    new PrintWriter(client.getOutputStream(), true, StandardCharsets.US_ASCII);
                reader.readLine(); // PING
                writer.println("ERROR something");
                client.close();
              } catch (IOException e) {
                // ignore
              }
            });
    acceptThread.setDaemon(true);
    acceptThread.start();

    service.connect("localhost", port, false);
    assertThrows(IOException.class, () -> service.ping());
  }

  @Test
  void testConnectWithHandshakeSetsPlayerIdAndEndpoint() throws IOException {
    final int port = serverSocket.getLocalPort();
    service.setPlayerName("Alice");

    Thread acceptThread =
        new Thread(
            () -> {
              try {
                Socket client = serverSocket.accept();
                BufferedReader reader =
                    new BufferedReader(
                        new java.io.InputStreamReader(
                            client.getInputStream(), StandardCharsets.US_ASCII));
                PrintWriter writer =
                    new PrintWriter(client.getOutputStream(), true, StandardCharsets.US_ASCII);
                String hello = reader.readLine();
                assertEquals("HELLO Alice", hello);
                writer.println("WELCOME ID=42");
                assertEquals("QUIT", reader.readLine());
                writer.println("BYE");
                client.close();
              } catch (IOException e) {
                // ignore
              }
            });
    acceptThread.setDaemon(true);
    acceptThread.start();

    service.connect("localhost", port, true);

    assertTrue(service.isConnected());
    assertEquals("42", service.getMyPlayerId());
    assertTrue(service.getEndpoint().endsWith(":" + port));
  }

  @Test
  void testConnectHandshakeRejectsUnexpectedWelcome() {
    int port = serverSocket.getLocalPort();

    Thread acceptThread =
        new Thread(
            () -> {
              try {
                Socket client = serverSocket.accept();
                BufferedReader reader =
                    new BufferedReader(
                        new java.io.InputStreamReader(
                            client.getInputStream(), StandardCharsets.US_ASCII));
                PrintWriter writer =
                    new PrintWriter(client.getOutputStream(), true, StandardCharsets.US_ASCII);
                reader.readLine();
                writer.println("ERR REJECTED");
                client.close();
              } catch (IOException e) {
                // ignore
              }
            });
    acceptThread.setDaemon(true);
    acceptThread.start();

    assertThrows(IOException.class, () -> service.connect("localhost", port, true));
    assertFalse(service.isConnected());
    assertNull(service.getEndpoint());
  }

  @Test
  void testRequestPlayersParsesServerResponse() throws IOException {
    int port = serverSocket.getLocalPort();

    Thread acceptThread =
        new Thread(
            () -> {
              try {
                Socket client = serverSocket.accept();
                BufferedReader reader =
                    new BufferedReader(
                        new java.io.InputStreamReader(
                            client.getInputStream(), StandardCharsets.US_ASCII));
                PrintWriter writer =
                    new PrintWriter(client.getOutputStream(), true, StandardCharsets.US_ASCII);
                assertEquals("PLAYERS", reader.readLine());
                writer.println("PLAYERS COUNT=2");
                writer.println("PLAYER ID=1 NAME=Alice STATUS=IDLE");
                writer.println("PLAYER ID=2 NAME=Bob STATUS=AWAY");
                writer.println("END");
                assertEquals("QUIT", reader.readLine());
                writer.println("BYE");
                client.close();
              } catch (IOException e) {
                // ignore
              }
            });
    acceptThread.setDaemon(true);
    acceptThread.start();

    service.connect("localhost", port, false);
    List<String[]> players = service.requestPlayers();

    assertEquals(2, players.size());
    assertArrayEquals(new String[] {"1", "Alice", "IDLE"}, players.get(0));
    assertArrayEquals(new String[] {"2", "Bob", "AWAY"}, players.get(1));
  }

  @Test
  void testCommandHelpersSendExpectedProtocolLines() throws IOException {
    int port = serverSocket.getLocalPort();

    Thread acceptThread =
        new Thread(
            () -> {
              try {
                Socket client = serverSocket.accept();
                BufferedReader reader =
                    new BufferedReader(
                        new java.io.InputStreamReader(
                            client.getInputStream(), StandardCharsets.US_ASCII));
                PrintWriter writer =
                    new PrintWriter(client.getOutputStream(), true, StandardCharsets.US_ASCII);

                assertEquals("START_GAME 1 2", reader.readLine());
                writer.println("OK GAME_ID=9");

                assertEquals("NEW 2", reader.readLine());
                writer.println("OK INVITATION_SENT");

                assertEquals("ACCEPT", reader.readLine());
                writer.println("OK ACCEPTED");

                assertEquals("DECLINE", reader.readLine());
                writer.println("OK DECLINED");

                assertEquals("CANCEL", reader.readLine());
                writer.println("OK CANCELLED");

                assertEquals("AWAY", reader.readLine());
                writer.println("OK STATUS=AWAY");

                assertEquals("BACK", reader.readLine());
                writer.println("OK STATUS=IDLE");

                assertEquals("QUIT", reader.readLine());
                writer.println("BYE");
                client.close();
              } catch (IOException e) {
                // ignore
              }
            });
    acceptThread.setDaemon(true);
    acceptThread.start();

    service.connect("localhost", port, false);

    assertEquals("OK GAME_ID=9", service.sendStartGame("1 2"));
    assertEquals("OK INVITATION_SENT", service.sendInvitation("2"));
    assertEquals("OK ACCEPTED", service.sendAccept());
    assertEquals("OK DECLINED", service.sendDecline());
    assertEquals("OK CANCELLED", service.sendCancel());
    assertEquals("OK STATUS=AWAY", service.sendAway());
    assertEquals("OK STATUS=IDLE", service.sendBack());
  }

  @Test
  void testAsyncReceiverDispatchesListenerEvents() throws Exception {
    final int port = serverSocket.getLocalPort();
    CountDownLatch latch = new CountDownLatch(7);
    AtomicReference<String> opponentMove = new AtomicReference<>();
    AtomicReference<String> invitationFromName = new AtomicReference<>();
    AtomicReference<String> invitationFromId = new AtomicReference<>();
    AtomicReference<Long> invitationExpires = new AtomicReference<>();
    AtomicReference<String> declinedBy = new AtomicReference<>();
    AtomicReference<String> cancelledBy = new AtomicReference<>();
    AtomicReference<String> gameId = new AtomicReference<>();
    AtomicReference<List<String>> playerNames = new AtomicReference<>();
    AtomicInteger myIndex = new AtomicInteger(-1);
    AtomicInteger blitzTime = new AtomicInteger(-1);
    AtomicReference<Boolean> gameOverCalled = new AtomicReference<>(false);

    service.setGameListener(
        new NetworkGameListener() {
          @Override
          public void onGameStart(
              String receivedGameId,
              int seed,
              String deckPath,
              String shuffleAlgo,
              List<String> receivedPlayerNames,
              int receivedMyPlayerIndex,
              boolean riverMode,
              boolean blitzMode,
              int blitzTimeMinutes,
              boolean contestMode) {
            gameId.set(receivedGameId);
            playerNames.set(receivedPlayerNames);
            myIndex.set(receivedMyPlayerIndex);
            blitzTime.set(blitzTimeMinutes);
            latch.countDown();
          }

          @Override
          public void onOpponentMove(String command) {
            opponentMove.set(command);
            latch.countDown();
          }

          @Override
          public void onGameOver() {
            gameOverCalled.set(true);
            latch.countDown();
          }

          @Override
          public void onInvitationReceived(String fromName, String fromId, long expiresSec) {
            invitationFromName.set(fromName);
            invitationFromId.set(fromId);
            invitationExpires.set(expiresSec);
            latch.countDown();
          }

          @Override
          public void onInvitationAccepted() {
            latch.countDown();
          }

          @Override
          public void onInvitationDeclined(String byName) {
            declinedBy.set(byName);
            latch.countDown();
          }

          @Override
          public void onInvitationCancelled(String byName) {
            cancelledBy.set(byName);
            latch.countDown();
          }
        });

    Thread acceptThread =
        new Thread(
            () -> {
              try {
                Socket client = serverSocket.accept();
                PrintWriter writer =
                    new PrintWriter(client.getOutputStream(), true, StandardCharsets.US_ASCII);
                writer.println("OPPONENT_MOVE PLACE 1 2");
                writer.println("INVITATION_RECEIVED FROM=Bob FROM_ID=2 EXPIRES=120s");
                writer.println("INVITATION_ACCEPTED");
                writer.println("INVITATION_DECLINED BY=Carol");
                writer.println("INVITATION_CANCELLED BY=Dave");
                writer.println(
                    "GAME_START GAME_ID=7 SEED=99 DECK=deck.json SHUFFLE=fisher PLAYERS=Alice,Bob"
                        + " YOUR_INDEX=1 RIVER=true BLITZ=true BLITZ_TIME=5 CONTEST=false");
                writer.println("GAME_OVER");
                client.close();
              } catch (IOException e) {
                // ignore
              }
            });
    acceptThread.setDaemon(true);
    acceptThread.start();

    service.connect("localhost", port, false);

    assertTrue(latch.await(3, TimeUnit.SECONDS));
    assertEquals("PLACE 1 2", opponentMove.get());
    assertEquals("Bob", invitationFromName.get());
    assertEquals("2", invitationFromId.get());
    assertEquals(Long.valueOf(120), invitationExpires.get());
    assertEquals("Carol", declinedBy.get());
    assertEquals("Dave", cancelledBy.get());
    assertEquals("7", gameId.get());
    assertEquals(List.of("Alice", "Bob"), playerNames.get());
    assertEquals(1, myIndex.get());
    assertEquals(5, blitzTime.get());
    assertTrue(gameOverCalled.get());
  }

  @Test
  void testStartAndStopServer() throws IOException {
    service.startServer(0);
    service.stopServer();
    // Should not throw
  }
}
