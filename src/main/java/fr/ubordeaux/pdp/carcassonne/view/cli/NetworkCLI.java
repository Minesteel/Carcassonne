package fr.ubordeaux.pdp.carcassonne.view.cli;

import fr.ubordeaux.pdp.carcassonne.net.ServerInfo;
import fr.ubordeaux.pdp.carcassonne.net.server.ServerStatusState;
import java.util.List;

/**
 * View layer for displaying network-related information to the user. This class is responsible for
 * presenting server discovery results and server status messages to the CLI. It does NOT handle
 * network logic - that's handled by NetworkService (Controller layer).
 */
@SuppressWarnings("checkstyle:AbbreviationAsWordInName")
public class NetworkCLI {

  /**
   * Displays a list of discovered servers to the user.
   *
   * @param servers List of server info to display
   */
  public void displayServers(List<ServerInfo> servers) {
    if (servers.isEmpty()) {
      System.out.println("No servers found.");
    } else {
      for (int i = 0; i < servers.size(); i++) {
        ServerInfo server = servers.get(i);
        System.out.printf(
            "%d. %s (%s:%d)%n", i + 1, server.getName(), server.getIpAddress(), server.getPort());
      }
    }
    System.out.flush();
  }

  /** Displays server start status message. */
  public void displayServerStarted(int udpPort, int tcpPort) {
    System.out.printf("Server started (UDP: %d, TCP: %d).%n", udpPort, tcpPort);
    System.out.flush();
  }

  /** Displays server stop status message. */
  public void displayServerStopped() {
    System.out.println("Server stopped.");
    System.out.flush();
  }

  /** Displays server is already running message. */
  public void displayServerAlreadyRunning() {
    System.out.println("Server is already running.");
    System.out.flush();
  }

  /** Displays no server running message. */
  public void displayNoServerRunning() {
    System.out.println("No server is running");
    System.out.flush();
  }

  /** Displays server start error message. */
  public void displayServerStartError(String error) {
    System.err.println("Failed to start server: " + error);
  }

  /** Displays server search started message. */
  public void displaySearchStarted() {
    System.out.println("Searching for servers (timeout: 10 seconds) ...");
    System.out.flush();
  }

  /** Displays successful client connection message. */
  public void displayJoinSuccess(String host, int port) {
    System.out.println("Successfully connected to " + host + ":" + port);
    System.out.flush();
  }

  /** Displays ping response returned by the server. */
  public void displayPingResponse(String response) {
    System.out.println(response);
    System.out.flush();
  }

  /** Displays message when the client disconnects and returns to local mode. */
  public void displayDisconnectedToLocal() {
    System.out.println("Disconnected from server. Back to local mode.");
    System.out.flush();
  }

  /** Displays a goodbye message before exiting the CLI. */
  public void displayGoodbye() {
    System.out.println("Goodbye!");
    System.out.flush();
  }

  /** Displays server status (port, connected clients, active games). */
  public void displayServerStatus(ServerStatusState status) {
    System.out.println();
    System.out.println("=== Server Status ===");
    System.out.println("Running:           " + (status.serverRunning() ? "Yes" : "No"));
    System.out.println("Listening Port:    " + status.listeningPort());
    System.out.println("Connected Clients: " + status.connectedClients());
    System.out.println("Active Games:      " + status.activeGames());
    System.out.println();
    System.out.flush();
  }
}
