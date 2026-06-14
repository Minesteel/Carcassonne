package fr.ubordeaux.pdp.carcassonne.net.server;

import com.fasterxml.jackson.databind.ObjectMapper;
import fr.ubordeaux.pdp.carcassonne.net.NetworkConfig;
import fr.ubordeaux.pdp.carcassonne.net.protocol.Message;
import fr.ubordeaux.pdp.carcassonne.net.protocol.MessageType;
import fr.ubordeaux.pdp.carcassonne.util.GameLogger;
import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.net.InterfaceAddress;
import java.net.NetworkInterface;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketException;
import java.nio.charset.StandardCharsets;
import java.util.Enumeration;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * Class representing a network server for the Carcassonne game.
 *
 * <p>This server is responsible for handling incoming connections from clients, processing messages
 * according to the defined network protocol, and managing the game state. The server listens for
 * UDP broadcasts to announce its presence and accepts TCP connections for game interactions. It
 * uses the Message and MessageType classes to facilitate communication between clients and the
 * server.
 */
public class NetworkServer {

  private DatagramSocket udpSocket; // Socket for UDP broadcasting
  private ServerSocket tcpServerSocket; // Socket for TCP client sessions
  private Thread tcpAcceptThread;
  private final ObjectMapper objectMapper = new ObjectMapper(); // For JSON serialization
  private volatile boolean running = false; // Control flag for server state
  private final String serverName;
  private volatile int tcpPort;

  private final ServerStateManager stateManager = new ServerStateManager();
  private final Set<ClientHandler> clientHandlers = ConcurrentHashMap.newKeySet();

  private final Map<String, ClientHandler> handlersByPlayerId = new ConcurrentHashMap<>();

  private ScheduledExecutorService invitationTimer;

  /** Creates a network server with default settings. */
  public NetworkServer() {
    this.serverName = "CarcassonneServer";
    this.tcpPort = NetworkConfig.TCP_SERVER_PORT;
  }

  /**
   * Starts the network server and begins broadcasting its presence via UDP.
   *
   * @throws IOException if the UDP socket cannot be created or bound.
   */
  public void start() throws IOException {
    start(NetworkConfig.TCP_SERVER_PORT);
  }

  /**
   * Starts the network server with an explicit TCP port.
   *
   * @param tcpPort port used by client TCP connections
   * @throws IOException if sockets cannot be created/bound
   */
  public synchronized void start(int tcpPort) throws IOException {
    if (running) {
      return;
    }

    this.tcpPort = tcpPort;
    try {
      udpSocket = new DatagramSocket();
      udpSocket.setBroadcast(true);
      startTcpAcceptLoop();
    } catch (IOException e) {
      if (udpSocket != null && !udpSocket.isClosed()) {
        udpSocket.close();
      }
      throw e;
    }

    // Wire player notifier so ServerStateManager can push to individual clients
    stateManager.setPlayerNotifier(
        (playerId, message) -> {
          ClientHandler handler = handlersByPlayerId.get(playerId);
          if (handler != null) {
            handler.sendLine(message);
          }
        });

    // Start periodic invitation expiry checker (every 10 seconds)
    invitationTimer =
        Executors.newSingleThreadScheduledExecutor(
            r -> {
              Thread t = new Thread(r, "invitation-timer");
              t.setDaemon(true);
              return t;
            });
    invitationTimer.scheduleAtFixedRate(
        () -> stateManager.expireTimedOutInvitations(), 10, 10, TimeUnit.SECONDS);

    running = true;
    Thread broadcaster = new Thread(this::broadcastPresence, "network-udp-broadcast");
    broadcaster.setDaemon(true);
    broadcaster.start();
    GameLogger.verbose(
        "NetworkServer", "UDP server started on port " + NetworkConfig.UDP_BROADCAST_PORT);
  }

  /**
   * Broadcasts server presence on the local network at a fixed interval.
   *
   * <p>Each packet contains a JSON payload with server name and TCP port.
   */
  private void broadcastPresence() {
    try {
      while (running) {
        String message =
            objectMapper.writeValueAsString(
                new Message(MessageType.SERVER_ANNOUNCE, serverName, tcpPort));
        byte[] payload = message.getBytes(StandardCharsets.UTF_8);
        for (InetAddress broadcastAddress : collectBroadcastAddresses()) {
          DatagramPacket packet =
              new DatagramPacket(
                  payload, payload.length, broadcastAddress, NetworkConfig.UDP_BROADCAST_PORT);
          udpSocket.send(packet);
        }
        GameLogger.debug("NetworkServer", "UDP message sent: " + message);
        Thread.sleep(NetworkConfig.BROADCAST_INTERVAL_MS);
      }
    } catch (IOException e) {
      GameLogger.error("NetworkServer", "UDP broadcast error: " + e.getMessage(), e);
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
    }
  }

  /** Stops the network server and closes the UDP socket. */
  public synchronized void stop() {
    running = false; // Signal the broadcast thread to stop

    if (invitationTimer != null) {
      invitationTimer.shutdownNow();
      invitationTimer = null;
    }

    for (ClientHandler handler : clientHandlers) {
      try {
        handler.shutdownByServer();
      } catch (Exception e) {
        // Ignore shutdown failures.
      }
    }
    clientHandlers.clear();

    if (tcpServerSocket != null && !tcpServerSocket.isClosed()) {
      try {
        tcpServerSocket.close();
      } catch (IOException e) {
        // Ignore close error during shutdown.
      }
    }

    if (tcpAcceptThread != null && tcpAcceptThread.isAlive()) {
      tcpAcceptThread.interrupt();
    }

    if (udpSocket != null && !udpSocket.isClosed()) {
      udpSocket.close(); // Close the UDP socket to release resources
      GameLogger.verbose("NetworkServer", "UDP server stopped.");
    }
  }

  /**
   * Starts the TCP accept loop thread and binds the server socket on the configured TCP port.
   *
   * @throws IOException if TCP socket binding fails
   */
  private void startTcpAcceptLoop() throws IOException {
    tcpServerSocket = new ServerSocket(tcpPort);

    tcpAcceptThread =
        new Thread(
            () -> {
              while (!tcpServerSocket.isClosed()) {
                try {
                  Socket clientSocket = tcpServerSocket.accept();
                  registerClient(clientSocket);
                } catch (IOException e) {
                  if (tcpServerSocket.isClosed()) {
                    break;
                  }
                  GameLogger.warn("NetworkServer", "TCP accept error: " + e.getMessage());
                }
              }
            },
            "network-tcp-accept");
    tcpAcceptThread.setDaemon(true);
    tcpAcceptThread.start();
  }

  /**
   * Registers a newly accepted TCP client.
   *
   * <p>Only one active client is supported. If a client is already connected, the new client
   * receives an ASCII "ERR BUSY" response and is closed immediately.
   *
   * @param clientSocket accepted client socket
   */
  private synchronized void registerClient(Socket clientSocket) {
    ClientHandler clientHandler =
        new ClientHandler(
            clientSocket,
            stateManager,
            this::onClientClosed,
            this::onPlayerRegistered,
            (sender, line) -> broadcastToOpponents(sender, line));
    clientHandlers.add(clientHandler);
    Thread clientThread =
        new Thread(clientHandler, "network-client-" + clientSocket.getRemoteSocketAddress());
    clientThread.setDaemon(true);
    clientThread.start();
  }

  /**
   * Callback invoked when a client handler terminates.
   *
   * @param clientHandler handler that has been closed
   */
  private synchronized void onClientClosed(ClientHandler clientHandler) {
    clientHandlers.remove(clientHandler);
    String playerId = clientHandler.getPlayerId();
    if (playerId != null) {
      handlersByPlayerId.remove(playerId, clientHandler);
      return;
    }
    handlersByPlayerId.entrySet().removeIf(entry -> entry.getValue() == clientHandler);
  }

  private void onPlayerRegistered(String playerId, ClientHandler handler) {
    if (playerId == null || handler == null) {
      return;
    }
    handlersByPlayerId.put(playerId, handler);
  }

  public ClientHandler handlerForPlayer(String playerId) {
    return handlersByPlayerId.get(playerId);
  }

  static Set<InetAddress> collectBroadcastAddresses() {
    Set<InetAddress> addresses = new LinkedHashSet<>();
    try {
      addresses.add(InetAddress.getByName("255.255.255.255"));
    } catch (IOException e) {
      // Keep going with interface-specific addresses.
    }

    try {
      Enumeration<NetworkInterface> interfaces = NetworkInterface.getNetworkInterfaces();
      if (interfaces == null) {
        return addresses;
      }
      while (interfaces.hasMoreElements()) {
        NetworkInterface networkInterface = interfaces.nextElement();
        if (!networkInterface.isUp() || networkInterface.isLoopback()) {
          continue;
        }
        for (InterfaceAddress interfaceAddress : networkInterface.getInterfaceAddresses()) {
          InetAddress broadcast = interfaceAddress.getBroadcast();
          if (broadcast != null) {
            addresses.add(broadcast);
          }
        }
      }
    } catch (SocketException e) {
      // Global broadcast fallback is already present when available.
    }

    return addresses;
  }

  public boolean isRunning() {
    return running;
  }

  public int getTcpPort() {
    return tcpPort;
  }

  public ServerStateManager getStateManager() {
    return stateManager;
  }

  public int connectedClients() {
    return clientHandlers.size();
  }

  private void broadcastToOpponents(ClientHandler sender, String line) {
    if (line == null) {
      return;
    }

    // Handle direct messages: DIRECT:playerId:actualMessage
    if (line.startsWith("DIRECT:")) {
      String remainder = line.substring("DIRECT:".length());
      int colonIdx = remainder.indexOf(':');
      if (colonIdx > 0) {
        String targetPid = remainder.substring(0, colonIdx);
        String actualMsg = remainder.substring(colonIdx + 1);
        ClientHandler target = handlersByPlayerId.get(targetPid);
        if (target != null) {
          target.sendLine(actualMsg);
        }
      }
      return;
    }

    if (sender == null) {
      return;
    }
    String senderPlayerId = sender.getPlayerId();
    if (senderPlayerId == null) {
      return;
    }

    PlayerSession player = stateManager.findPlayer(senderPlayerId).orElse(null);
    if (player == null) {
      return;
    }
    String gameId = player.getCurrentGameId();
    if (gameId == null) {
      return;
    }

    GameSession session = stateManager.gamesView().get(gameId);
    if (session == null) {
      return;
    }

    for (String pid : session.getPlayerIds()) {
      if (pid.equals(senderPlayerId)) {
        continue;
      }
      ClientHandler target = handlersByPlayerId.get(pid);
      if (target != null) {
        target.sendLine(line);
      }
    }
  }
}
