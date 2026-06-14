package fr.ubordeaux.pdp.carcassonne.controller.command;

import fr.ubordeaux.pdp.carcassonne.model.GameState;
import fr.ubordeaux.pdp.carcassonne.model.TurnPhase;
import fr.ubordeaux.pdp.carcassonne.net.NetworkConfig;
import fr.ubordeaux.pdp.carcassonne.net.NetworkService;
import fr.ubordeaux.pdp.carcassonne.view.cli.NetworkCLI;
import java.io.IOException;
import java.util.List;

/**
 * Command to handle network server operations (list, start, stop). Implements the Command interface
 * and acts as the Controller layer for network operations. It uses NetworkService (business logic)
 * and NetworkCLI (view/display) to execute commands following the MVC pattern.
 */
@SuppressWarnings("checkstyle:AbbreviationAsWordInName")
public class JoinCommand implements Command {
  private final NetworkService networkService;
  private final NetworkCLI networkCLI;

  public JoinCommand(NetworkService networkService, NetworkCLI networkCLI) {
    this.networkService = networkService;
    this.networkCLI = networkCLI;
  }

  @Override
  public String getName() {
    return "join";
  }

  @Override
  public String getHelp() {
    return new StringBuilder()
        .append("join [IP[:PORT]]\n\n")
        .append("Connect to a server and switch to client mode.\n")
        .append("Defaults: ")
        .append(NetworkConfig.DEFAULT_JOIN_HOST)
        .append(":")
        .append(NetworkConfig.DEFAULT_JOIN_PORT)
        .append("\n")
        .append("Examples:\n")
        .append("  join\n")
        .append("  join 127.0.0.1\n")
        .append("  join 127.0.0.1:")
        .append(NetworkConfig.DEFAULT_JOIN_PORT)
        .append("\n")
        .toString();
  }

  @Override
  public void execute(CommandContext context) throws CommandException {
    List<String> args = context.getParsedCommand().getArguments();
    if (args.size() > 1) {
      throw new CommandException("Usage: join [IP[:PORT]]");
    }

    String target = args.isEmpty() ? "" : args.get(0);
    String host = extractHost(target);
    int port = extractPort(target);

    if (networkService == null) {
      throw new CommandException("Network service is not available.");
    }

    try {
      networkService.connect(host, port);
      if (networkService.isConnected()) {
        if (networkCLI != null) {
          networkCLI.displayJoinSuccess(host, port);
        }
      }
    } catch (IOException e) {
      throw new CommandException(
          "Failed to connect to " + host + ":" + port + ": " + e.getMessage());
    }
  }

  private String extractHost(String target) {
    if (target == null || target.isBlank()) {
      return NetworkConfig.DEFAULT_JOIN_HOST;
    }

    String[] hostPort = target.split(":", 2);
    if (hostPort[0].isBlank()) {
      return NetworkConfig.DEFAULT_JOIN_HOST;
    }
    return hostPort[0];
  }

  private int extractPort(String target) throws CommandException {
    if (target == null || target.isBlank() || !target.contains(":")) {
      return NetworkConfig.DEFAULT_JOIN_PORT;
    }

    String[] hostPort = target.split(":", 2);
    if (hostPort.length < 2 || hostPort[1].isBlank()) {
      return NetworkConfig.DEFAULT_JOIN_PORT;
    }

    try {
      int port = Integer.parseInt(hostPort[1]);
      if (port < 1 || port > 65535) {
        throw new CommandException("Invalid port: " + hostPort[1]);
      }
      return port;
    } catch (NumberFormatException e) {
      throw new CommandException("Invalid port: " + hostPort[1]);
    }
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
