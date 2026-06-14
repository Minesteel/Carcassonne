package fr.ubordeaux.pdp.carcassonne.controller.command;

import fr.ubordeaux.pdp.carcassonne.model.GameState;
import fr.ubordeaux.pdp.carcassonne.model.TurnPhase;
import fr.ubordeaux.pdp.carcassonne.net.NetworkConfig;
import fr.ubordeaux.pdp.carcassonne.net.NetworkService;
import fr.ubordeaux.pdp.carcassonne.net.ServerInfo;
import fr.ubordeaux.pdp.carcassonne.net.server.ServerStateManager;
import fr.ubordeaux.pdp.carcassonne.net.server.ServerStatusState;
import fr.ubordeaux.pdp.carcassonne.view.cli.NetworkCLI;
import java.io.IOException;
import java.util.List;

/**
 * Command to handle network server operations (list, start, stop). Implements the Command interface
 * and acts as the Controller layer for network operations. It uses NetworkService (business logic)
 * and NetworkCLI (view/display) to execute commands following the MVC pattern.
 */
@SuppressWarnings("checkstyle:AbbreviationAsWordInName")
public class ServerCommand implements Command {
  private final NetworkService networkService;
  private final NetworkCLI networkCLI;
  private boolean serverRunning = false;

  public ServerCommand(NetworkCLI networkCLI) {
    this(networkCLI, new NetworkService(), new ServerStateManager());
  }

  public ServerCommand(NetworkCLI networkCLI, NetworkService networkService) {
    this(networkCLI, networkService, new ServerStateManager());
  }

  public ServerCommand(
      NetworkCLI networkCLI, NetworkService networkService, ServerStateManager stateManager) {
    this.networkCLI = networkCLI;
    this.networkService = networkService;
  }

  @Override
  public String getName() {
    return "server";
  }

  @Override
  public String getHelp() {
    return new StringBuilder()
        .append("server [list|start|stop|status]\n\n")
        .append("Manage network servers:\n")
        .append("  server list    - List available Carcassonne servers\n")
        .append("  server start [PORT] - Start a network server\n")
        .append("  server stop    - Stop the network server\n")
        .append("  server status  - Show server status (clients, games)\n")
        .append("\nExamples:\n")
        .append("  >> server list\n")
        .append("  >> server start\n")
        .append("  >> server start 12345\n")
        .append("  >> server stop\n")
        .append("  >> server status\n")
        .toString();
  }

  @Override
  public void execute(CommandContext context) throws CommandException {
    List<String> args = context.getParsedCommand().getArguments();
    if (args.isEmpty()) {
      throw new CommandException("Usage: server [list|start|stop|status]");
    }

    String subCommand = args.get(0).toLowerCase();
    switch (subCommand) {
      case "list" -> handleListServers();
      case "start" -> handleStartServer(args);
      case "stop" -> handleStopServer();
      case "status" -> handleStatus(networkService.serverStatus());
      default -> throw new CommandException("Unknown server command: " + subCommand);
    }
  }

  /**
   * Handles the "server list" command. Queries NetworkService for available servers and displays
   * results via NetworkCLI.
   */
  private void handleListServers() {
    networkCLI.displaySearchStarted();
    List<ServerInfo> servers = networkService.listServers();
    networkCLI.displayServers(servers);
  }

  /**
   * Handles the "server start" command. Starts the server via NetworkService and displays status
   * via NetworkCLI.
   */
  private void handleStartServer(List<String> args) throws CommandException {
    if (serverRunning) {
      networkCLI.displayServerAlreadyRunning();
      return;
    }

    int tcpPort = NetworkConfig.TCP_SERVER_PORT;
    if (args.size() > 1) {
      try {
        tcpPort = Integer.parseInt(args.get(1));
        if (tcpPort < 1 || tcpPort > 65535) {
          throw new CommandException("Invalid TCP port: " + args.get(1));
        }
      } catch (NumberFormatException e) {
        throw new CommandException("Invalid TCP port: " + args.get(1));
      }
    }

    try {
      networkService.startServer(tcpPort);
      serverRunning = true;
      networkCLI.displayServerStarted(NetworkConfig.UDP_BROADCAST_PORT, tcpPort);
    } catch (IOException e) {
      String details = e.getMessage();
      Throwable cause = e.getCause();
      if (cause != null && cause.getMessage() != null && !cause.getMessage().isBlank()) {
        details = details + " (" + cause.getMessage() + ")";
      }
      networkCLI.displayServerStartError(details);
    }
  }

  /**
   * Handles the "server stop" command. Stops the server via NetworkService and displays status via
   * NetworkCLI.
   */
  private void handleStopServer() {
    if (!serverRunning) {
      networkCLI.displayNoServerRunning();
      return;
    }
    networkService.stopServer();
    serverRunning = false;
    networkCLI.displayServerStopped();
  }

  /**
   * Handles the \"server status\" command. Displays server status including listening port,
   * connected clients, and active games.
   */
  private void handleStatus(ServerStatusState status) {
    networkCLI.displayServerStatus(status);
  }

  @Override
  public boolean isValidInState(GameState state) {
    return true; // Available in all game states
  }

  @Override
  public boolean isValidInPhase(TurnPhase phase) {
    return true; // Available in all turn phases
  }
}
