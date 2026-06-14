package fr.ubordeaux.pdp.carcassonne.net;

import fr.ubordeaux.pdp.carcassonne.net.server.NetworkServer;
import fr.ubordeaux.pdp.carcassonne.net.server.ServerStateManager;
import fr.ubordeaux.pdp.carcassonne.net.server.ServerStatusState;
import java.io.IOException;
import java.util.List;

/**
 * Central service for managing network operations. Provides methods to discover servers, start/stop
 * the server and interact with the network layer. This class handles all network business logic
 * (Controller layer).
 */
public class NetworkService {
  private static final String LOCALHOST = "localhost";

  private final NetworkServer server;
  private final NetworkDiscovery discovery;
  private final NetworkClientSession clientSession;

  /** Creates a network service instance with an embedded {@link NetworkServer}. */
  public NetworkService() {
    this(null);
  }

  /** Creates a network service instance backed by the provided server when available. */
  public NetworkService(NetworkServer server) {
    this.server = server != null ? server : new NetworkServer();
    this.discovery = new NetworkDiscovery();
    this.clientSession = new NetworkClientSession();
  }

  /** Register a listener for game events (GAME_START, OPPONENT_MOVE, etc.). */
  public void setGameListener(NetworkGameListener listener) {
    clientSession.setGameListener(listener);
  }

  /** When true, suppress game output to stdout (used in GUI mode without verbose). */
  public void setOutput(boolean suppress) {
    clientSession.setOutput(suppress);
  }

  /** Returns the player ID assigned by the server during HELLO handshake. */
  public String getMyPlayerId() {
    return clientSession.getMyPlayerId();
  }

  /** Sets a custom player name to use during the HELLO handshake. */
  public void setPlayerName(String name) {
    clientSession.setPlayerName(name);
  }

  /** Starts the network server that broadcasts its presence via UDP. */
  public void startServer() throws IOException {
    server.start();
  }

  /**
   * Starts the network server on a provided TCP port.
   *
   * @param tcpPort tcp port for game connections
   * @throws IOException if server cannot start
   */
  public void startServer(int tcpPort) throws IOException {
    server.start(tcpPort);
  }

  /** Stops the network server. */
  public void stopServer() {
    server.stop();
  }

  /** Exposes the embedded server state (connected players, games, scoreboard). */
  public ServerStateManager serverState() {
    return server != null ? server.getStateManager() : null;
  }

  /** Returns current server status snapshot (works even if server not running). */
  public ServerStatusState serverStatus() {
    if (server == null) {
      return new ServerStatusState(false, NetworkConfig.TCP_SERVER_PORT, 0, 0);
    }
    boolean running = server.isRunning();
    int port = server.getTcpPort();
    int clients = server.connectedClients();
    int games = server.getStateManager().listGames().size();
    return new ServerStatusState(running, port, clients, games);
  }

  /**
   * Lists available Carcassonne servers by listening for UDP broadcasts. Runs for 10 seconds and
   * returns a list of discovered servers. This method blocks until the listening period is
   * complete, allowing the caller to display results after all servers have been found.
   *
   * @return List of discovered server information
   */
  public List<ServerInfo> listServers() {
    return discovery.listServers();
  }

  public boolean isListeningForServers() {
    return discovery.isListeningForServers();
  }

  /** Returns the local addresses available for two-terminal play on the same machine. */
  public List<String> listLocalIpv4Addresses() {
    return List.of(LOCALHOST);
  }

  /** Returns the local address to use for two-terminal play on the same machine. */
  public String preferredLocalIpv4Address() {
    return LOCALHOST;
  }

  /**
   * Connect to a remote game server as client.
   *
   * @param host target host
   * @param port target port
   * @throws IOException when connection fails
   */
  public synchronized void connect(String host, int port) throws IOException {
    connect(host, port, true);
  }

  /**
   * Connect to a remote game server as client.
   *
   * @param host target host
   * @param port target port
   * @param performHandshake when true, performs HELLO/WELCOME handshake before enabling async
   *     receiver (required for authoritative server features); when false, connects without sending
   *     HELLO (useful for tests and low-level connectivity).
   * @throws IOException when connection fails
   */
  public synchronized void connect(String host, int port, boolean performHandshake)
      throws IOException {
    clientSession.connect(host, port, performHandshake);
  }

  /**
   * Disconnect current client session from server.
   *
   * @throws IOException when disconnect fails
   */
  public synchronized void disconnect() throws IOException {
    clientSession.disconnect();
  }

  /**
   * Send ping over current client connection and return server response.
   *
   * @return ASCII response line (e.g. PONG TIME=42ms)
   * @throws IOException when ping exchange fails
   */
  public synchronized String ping() throws IOException {
    return clientSession.ping();
  }

  /** Send a MOVE command line to the server and return its response. */
  public synchronized String sendMove(String commandLine) throws IOException {
    return clientSession.sendMove(commandLine);
  }

  /**
   * Checks whether a client connection is currently active.
   *
   * @return true if a client connection is active.
   */
  public boolean isConnected() {
    return clientSession.isConnected();
  }

  /** Returns the remote endpoint as "host:port", or null if not connected. */
  public String getEndpoint() {
    return clientSession.getEndpoint();
  }

  /**
   * Sends a START_GAME command to the server, requesting a new game with specified player IDs.
   *
   * @param playerIds space-separated player IDs
   * @return server response line
   * @throws IOException on network failure
   */
  public synchronized String sendStartGame(String playerIds) throws IOException {
    return clientSession.sendStartGame(playerIds);
  }

  /** Send a NEW (invitation) command to the server for a specific player ID. */
  public synchronized String sendInvitation(String targetPlayerId) throws IOException {
    return clientSession.sendInvitation(targetPlayerId);
  }

  /** Send ACCEPT to accept a pending invitation. */
  public synchronized String sendAccept() throws IOException {
    return clientSession.sendAccept();
  }

  /** Send DECLINE to decline a pending invitation. */
  public synchronized String sendDecline() throws IOException {
    return clientSession.sendDecline();
  }

  /** Send CANCEL to cancel a sent invitation. */
  public synchronized String sendCancel() throws IOException {
    return clientSession.sendCancel();
  }

  /** Send LEAVE_GAME to leave the current network game. */
  public synchronized String leaveGame() throws IOException {
    return clientSession.leaveGame();
  }

  /** Send AWAY to set status to away. */
  public synchronized String sendAway() throws IOException {
    return clientSession.sendAway();
  }

  /** Send BACK to set status back to idle. */
  public synchronized String sendBack() throws IOException {
    return clientSession.sendBack();
  }

  /**
   * Queries the server for the list of connected players. Returns a list of string arrays where
   * each entry is [id, name, status].
   */
  public synchronized List<String[]> requestPlayers() throws IOException {
    return clientSession.requestPlayers();
  }

  NetworkDiscovery discovery() {
    return discovery;
  }

  NetworkClientSession clientSession() {
    return clientSession;
  }
}
