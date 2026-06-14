package fr.ubordeaux.pdp.carcassonne.controller.command;

import fr.ubordeaux.pdp.carcassonne.model.GameState;
import fr.ubordeaux.pdp.carcassonne.model.TurnPhase;
import fr.ubordeaux.pdp.carcassonne.net.NetworkService;
import fr.ubordeaux.pdp.carcassonne.view.cli.NetworkCLI;
import java.io.IOException;

/**
 * Command to handle network server operations (list, start, stop). Implements the Command interface
 * and acts as the Controller layer for network operations. It uses NetworkService (business logic)
 * and NetworkCLI (view/display) to execute commands following the MVC pattern.
 */
@SuppressWarnings("checkstyle:AbbreviationAsWordInName")
public class PingCommand implements Command {
  private final NetworkService networkService;
  private final NetworkCLI networkCLI;

  public PingCommand(NetworkService networkService, NetworkCLI networkCLI) {
    this.networkService = networkService;
    this.networkCLI = networkCLI;
  }

  @Override
  public String getName() {
    return "ping";
  }

  @Override
  public String getHelp() {
    return new StringBuilder()
        .append("ping\n\n")
        .append("Send a ping to the connected server and display the response time.\n")
        .append("Usage:\n")
        .append("  ping\n")
        .toString();
  }

  @Override
  public void execute(CommandContext context) throws CommandException {
    if (networkService == null) {
      throw new CommandException("Network service is not available.");
    }

    if (!networkService.isConnected()) {
      throw new CommandException("Not connected to a server. Use 'join' first.");
    }

    try {
      String response = networkService.ping();
      if (networkCLI != null) {
        networkCLI.displayPingResponse(response);
      }
    } catch (IOException e) {
      throw new CommandException("Ping failed: " + e.getMessage());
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
