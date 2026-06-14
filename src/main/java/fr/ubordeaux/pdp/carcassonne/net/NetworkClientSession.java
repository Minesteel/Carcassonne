package fr.ubordeaux.pdp.carcassonne.net;

import fr.ubordeaux.pdp.carcassonne.net.protocol.MessageType;
import fr.ubordeaux.pdp.carcassonne.util.GameLogger;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.net.SocketTimeoutException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

/** Maintains the lifecycle and protocol handling of a TCP client connection. */
final class NetworkClientSession {
  private static final String CONNECTION_CLOSED_MARKER = "__NETWORK_CONNECTION_CLOSED__";

  private Socket clientSocket;
  private BufferedReader clientReader;
  private PrintWriter clientWriter;
  private Thread clientReceiverThread;
  private volatile boolean receiverRunning;
  private final BlockingQueue<String> serverResponses = new LinkedBlockingQueue<>();

  private volatile NetworkGameListener gameListener;
  private volatile String myPlayerId;
  private volatile String customPlayerName;
  private volatile boolean setOutput;

  /** Registers the callback target for pushed game events. */
  void setGameListener(NetworkGameListener listener) {
    this.gameListener = listener;
  }

  /** Enables or disables stdout output for informational server messages. */
  void setOutput(boolean output) {
    this.setOutput = output;
  }

  /** Returns the player id received during the HELLO/WELCOME handshake. */
  String getMyPlayerId() {
    return myPlayerId;
  }

  /** Sets the player name to use for the next HELLO handshake. */
  void setPlayerName(String name) {
    this.customPlayerName = (name == null || name.isBlank()) ? null : name.trim();
  }

  /** Opens a client socket, optionally performs the handshake, then starts async reception. */
  void connect(String host, int port, boolean performHandshake) throws IOException {
    String targetHost = (host == null || host.isBlank()) ? NetworkConfig.DEFAULT_JOIN_HOST : host;
    int targetPort = (port <= 0) ? NetworkConfig.DEFAULT_JOIN_PORT : port;

    closeClientResources();
    Socket socket = createClientSocket(targetHost, targetPort);
    initializeClientResources(socket);

    if (performHandshake) {
      performHelloHandshake();
    }
    startClientReceiver();
  }

  /** Sends QUIT when connected and always releases the client resources afterwards. */
  void disconnect() throws IOException {
    if (!isConnected()) {
      closeClientResources();
      return;
    }

    IOException pendingException = null;
    try {
      if (clientWriter != null) {
        clientWriter.println(MessageType.QUIT.command());
      }

      String response = takeServerResponse(NetworkConfig.CONNECTION_TIMEOUT_MS);
      if (response != null && !MessageType.BYE.command().equalsIgnoreCase(response.trim())) {
        throw new IOException("Unexpected disconnect response: " + response);
      }
    } catch (IOException e) {
      pendingException = e;
    } finally {
      closeClientResources();
    }

    if (pendingException != null) {
      throw pendingException;
    }
  }

  /** Sends a ping and validates that the response is a PONG line. */
  String ping() throws IOException {
    ensureConnected();
    long startedAt = System.nanoTime();
    clientWriter.println(MessageType.PING.command());
    String response = expectResponse();
    if (!response.toUpperCase(Locale.ROOT).startsWith(MessageType.PONG.command())) {
      throw new IOException("Unexpected ping response: " + response);
    }
    long elapsedMs = (System.nanoTime() - startedAt) / 1_000_000;
    return MessageType.PONG.command() + " TIME=" + elapsedMs + "ms";
  }

  /** Sends a MOVE command line to the server. */
  String sendMove(String commandLine) throws IOException {
    ensureConnected();
    if (commandLine == null || commandLine.isBlank()) {
      throw new IOException(MessageType.MOVE.command() + " requires a non-empty command");
    }
    clientWriter.println(MessageType.MOVE.command() + " " + commandLine.trim());
    return expectResponse().trim();
  }

  /** Sends START_GAME with the provided player id list. */
  String sendStartGame(String playerIds) throws IOException {
    return sendSimpleCommand(MessageType.START_GAME.command() + " " + playerIds);
  }

  /** Sends a NEW invitation command targeting the given player id. */
  String sendInvitation(String targetPlayerId) throws IOException {
    return sendSimpleCommand(MessageType.INVITATION.command() + " " + targetPlayerId);
  }

  /** Sends ACCEPT for the current pending invitation. */
  String sendAccept() throws IOException {
    return sendSimpleCommand(MessageType.ACCEPT.command());
  }

  /** Sends DECLINE for the current pending invitation. */
  String sendDecline() throws IOException {
    return sendSimpleCommand(MessageType.DECLINE.command());
  }

  /** Sends CANCEL for the last invitation issued by this client. */
  String sendCancel() throws IOException {
    return sendSimpleCommand(MessageType.CANCEL.command());
  }

  /** Sends LEAVE_GAME to inform the server this player is leaving the current game. */
  String leaveGame() throws IOException {
    return sendSimpleCommand(MessageType.LEAVE_GAME.command());
  }

  /** Sends AWAY to mark the player as temporarily unavailable. */
  String sendAway() throws IOException {
    return sendSimpleCommand(MessageType.AWAY.command());
  }

  /** Sends BACK to clear the away status. */
  String sendBack() throws IOException {
    return sendSimpleCommand(MessageType.BACK.command());
  }

  /** Requests and parses the remote player list. */
  List<String[]> requestPlayers() throws IOException {
    ensureConnected();
    clientWriter.println(MessageType.PLAYERS.command());
    String countLine = expectResponse();

    int count = 0;
    String upper = countLine.trim().toUpperCase(Locale.ROOT);
    String playersPrefix = MessageType.PLAYERS.command() + " COUNT=";
    if (upper.startsWith(playersPrefix)) {
      count = Integer.parseInt(upper.substring(playersPrefix.length()).trim());
    }

    List<String[]> result = new ArrayList<>();
    for (int i = 0; i < count; i++) {
      String line = takeServerResponse(NetworkConfig.CLIENT_IDLE_TIMEOUT_MS);
      if (line == null) {
        break;
      }
      result.add(
          new String[] {
            extractParam(line, "ID"), extractParam(line, "NAME"), extractParam(line, "STATUS")
          });
    }
    return result;
  }

  /** Returns whether the underlying client socket is currently usable. */
  boolean isConnected() {
    Socket socket = clientSocket;
    return socket != null && socket.isConnected() && !socket.isClosed();
  }

  /** Returns the remote host and port of the current TCP connection. */
  String getEndpoint() {
    Socket socket = clientSocket;
    if (socket == null || socket.isClosed()) {
      return null;
    }
    return socket.getInetAddress().getHostAddress() + ":" + socket.getPort();
  }

  /** Stops the receiver thread, closes the streams and resets the session state. */
  void closeClientResources() {
    receiverRunning = false;
    if (clientReceiverThread != null && clientReceiverThread.isAlive()) {
      clientReceiverThread.interrupt();
    }
    serverResponses.clear();

    try {
      if (clientReader != null) {
        clientReader.close();
      }
    } catch (IOException e) {
      // Ignore close error.
    }

    if (clientWriter != null) {
      clientWriter.close();
    }

    try {
      if (clientSocket != null) {
        clientSocket.close();
      }
    } catch (IOException e) {
      // Ignore close error.
    }

    clientReader = null;
    clientWriter = null;
    clientSocket = null;
  }

  private void performHelloHandshake() throws IOException {
    String playerName = customPlayerName != null ? customPlayerName : defaultPlayerName();
    clientWriter.println(MessageType.GREETING.command() + " " + playerName);
    String response = clientReader.readLine();
    if (response == null) {
      closeClientResources();
      throw new IOException("Server closed the connection during HELLO handshake");
    }

    String trimmed = response.trim();
    if (!trimmed.toUpperCase(Locale.ROOT).startsWith(MessageType.WELCOME.command())) {
      closeClientResources();
      throw new IOException("Server rejected HELLO handshake: " + trimmed);
    }

    int idIdx = trimmed.indexOf("ID=");
    if (idIdx >= 0) {
      myPlayerId = trimmed.substring(idIdx + 3).trim();
    }
  }

  private String defaultPlayerName() {
    String host = "Player";
    try {
      host = InetAddress.getLocalHost().getHostName();
    } catch (Exception e) {
      // Ignore hostname resolution failures.
    }

    if (host == null || host.isBlank()) {
      return "Player";
    }
    return host.replaceAll("[^A-Za-z0-9._-]", "_");
  }

  private void startClientReceiver() {
    if (clientReceiverThread != null && clientReceiverThread.isAlive()) {
      return;
    }

    receiverRunning = true;
    clientReceiverThread = new Thread(this::runReceiverLoop, "network-client-receiver");
    clientReceiverThread.setDaemon(true);
    clientReceiverThread.start();
  }

  private void runReceiverLoop() {
    try {
      while (receiverRunning && clientReader != null) {
        String line;
        try {
          line = clientReader.readLine();
        } catch (SocketTimeoutException e) {
          continue;
        }

        if (line == null) {
          serverResponses.offer(CONNECTION_CLOSED_MARKER);
          break;
        }

        String trimmed = line.trim();
        if (!handlePushMessage(trimmed)) {
          serverResponses.offer(trimmed);
        }
      }
    } catch (IOException e) {
      serverResponses.offer(CONNECTION_CLOSED_MARKER);
    }
  }

  private boolean handlePushMessage(String trimmed) {
    String opponentPrefix = MessageType.OPPONENT_MOVE.command() + " ";
    if (trimmed.startsWith(opponentPrefix)) {
      NetworkGameListener listener = gameListener;
      if (listener != null) {
        listener.onOpponentMove(trimmed.substring(opponentPrefix.length()));
      } else if (!setOutput) {
        GameLogger.verbose("NetworkClient", trimmed);
        System.out.flush();
      }
      return true;
    }

    String gameStartPrefix = MessageType.GAME_START.command() + " ";
    if (trimmed.startsWith(gameStartPrefix)) {
      NetworkGameListener listener = gameListener;
      if (listener != null) {
        try {
          parseAndFireGameStart(trimmed, listener);
        } catch (Exception e) {
          GameLogger.error(
              "NetworkClient",
              "Failed to parse " + MessageType.GAME_START.command() + ": " + e.getMessage());
        }
      }
      return true;
    }

    if (trimmed.equals(MessageType.GAME_OVER.command())) {
      NetworkGameListener listener = gameListener;
      if (listener != null) {
        listener.onGameOver();
      }
      return true;
    }

    String playerLeftPrefix = MessageType.PLAYER_LEFT.command() + " ";
    if (trimmed.startsWith(playerLeftPrefix)) {
      NetworkGameListener listener = gameListener;
      if (listener != null) {
        listener.onPlayerLeft(trimmed.substring(playerLeftPrefix.length()));
      }
      return true;
    }

    String invRecvPrefix = MessageType.INVITATION_RECEIVED.command() + " ";
    if (trimmed.startsWith(invRecvPrefix)) {
      NetworkGameListener listener = gameListener;
      if (listener != null) {
        long expiresSec = 300;
        try {
          expiresSec = Long.parseLong(extractParam(trimmed, "EXPIRES").replace("s", ""));
        } catch (NumberFormatException e) {
          // Keep default value.
        }
        listener.onInvitationReceived(
            extractParam(trimmed, "FROM"), extractParam(trimmed, "FROM_ID"), expiresSec);
      }
      return true;
    }

    if (trimmed.startsWith(MessageType.INVITATION_SENT.command() + " ")) {
      return true;
    }

    if (trimmed.startsWith(MessageType.INVITATION_ACCEPTED.command())) {
      NetworkGameListener listener = gameListener;
      if (listener != null) {
        listener.onInvitationAccepted();
      }
      return true;
    }

    if (trimmed.startsWith(MessageType.INVITATION_DECLINED.command())) {
      NetworkGameListener listener = gameListener;
      if (listener != null) {
        listener.onInvitationDeclined(extractParam(trimmed, "BY"));
      }
      return true;
    }

    if (trimmed.startsWith(MessageType.INVITATION_CANCELLED.command())) {
      NetworkGameListener listener = gameListener;
      if (listener != null) {
        listener.onInvitationCancelled(extractParam(trimmed, "BY"));
      }
      return true;
    }

    if (trimmed.equals(MessageType.INVITATION_EXPIRED.command())) {
      NetworkGameListener listener = gameListener;
      if (listener != null) {
        listener.onInvitationExpired();
      }
      return true;
    }

    if (trimmed.equals(MessageType.GAME_STARTING.command())) {
      return true;
    }

    String outPrefix = MessageType.OUT.command() + " ";
    if (trimmed.startsWith(outPrefix)) {
      if (!setOutput) {
        GameLogger.verbose("NetworkClient", trimmed.substring(outPrefix.length()));
        System.out.flush();
      }
      return true;
    }

    return trimmed.equals(MessageType.END.command());
  }

  private void initializeClientResources(Socket socket) throws IOException {
    clientSocket = socket;
    clientReader =
        new BufferedReader(
            new InputStreamReader(socket.getInputStream(), StandardCharsets.US_ASCII));
    clientWriter = new PrintWriter(socket.getOutputStream(), true, StandardCharsets.US_ASCII);
  }

  private Socket createClientSocket(String host, int port) throws IOException {
    Socket socket = new Socket();
    socket.connect(new InetSocketAddress(host, port), NetworkConfig.CONNECTION_TIMEOUT_MS);
    socket.setSoTimeout(NetworkConfig.CLIENT_IDLE_TIMEOUT_MS);
    return socket;
  }

  private void ensureConnected() throws IOException {
    if (!isConnected() || clientReader == null || clientWriter == null) {
      throw new IOException("No active client connection");
    }
  }

  private String sendSimpleCommand(String command) throws IOException {
    if (!isConnected() || clientWriter == null) {
      throw new IOException("Not connected to a server");
    }
    clientWriter.println(command);
    return expectResponse().trim();
  }

  private String expectResponse() throws IOException {
    String response = takeServerResponse(NetworkConfig.CLIENT_IDLE_TIMEOUT_MS);
    if (response == null) {
      throw new IOException("Server closed the connection");
    }
    return response;
  }

  private String takeServerResponse(long timeoutMs) throws IOException {
    try {
      String response = serverResponses.poll(timeoutMs, TimeUnit.MILLISECONDS);
      if (CONNECTION_CLOSED_MARKER.equals(response)) {
        return null;
      }
      return response;
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
      throw new IOException("Interrupted while waiting for server response");
    }
  }

  private static void parseAndFireGameStart(String line, NetworkGameListener listener) {
    String payload = line.substring("GAME_START ".length());
    String gameId = extractParam(payload, "GAME_ID");
    int seed = Integer.parseInt(extractParam(payload, "SEED"));
    String deckPath = extractParam(payload, "DECK");
    String shuffleAlgo = extractParam(payload, "SHUFFLE");
    List<String> playerNames = List.of(extractParam(payload, "PLAYERS").split(","));
    int myIndex = Integer.parseInt(extractParam(payload, "YOUR_INDEX"));
    boolean riverMode = "true".equalsIgnoreCase(extractParam(payload, "RIVER"));
    boolean blitzMode = "true".equalsIgnoreCase(extractParam(payload, "BLITZ"));
    boolean contestMode = "true".equalsIgnoreCase(extractParam(payload, "CONTEST"));

    int blitzTimeMinutes = 30;
    try {
      blitzTimeMinutes = Integer.parseInt(extractParam(payload, "BLITZ_TIME"));
    } catch (NumberFormatException e) {
      // Keep default value.
    }

    listener.onGameStart(
        gameId,
        seed,
        deckPath,
        shuffleAlgo,
        playerNames,
        myIndex,
        riverMode,
        blitzMode,
        blitzTimeMinutes,
        contestMode);
  }

  private static String extractParam(String payload, String key) {
    String prefix = key + "=";
    int start = payload.indexOf(prefix);
    if (start < 0) {
      return "";
    }
    int valueStart = start + prefix.length();
    int end = payload.indexOf(' ', valueStart);
    return end < 0 ? payload.substring(valueStart) : payload.substring(valueStart, end);
  }
}
