package fr.ubordeaux.pdp.carcassonne.controller.command;

import fr.ubordeaux.pdp.carcassonne.config.I18n;
import fr.ubordeaux.pdp.carcassonne.model.GameState;
import fr.ubordeaux.pdp.carcassonne.net.NetworkService;
import fr.ubordeaux.pdp.carcassonne.view.cli.NetworkCLI;
import java.io.IOException;
import java.util.Scanner;

/** Quit command - exits the program. */
@SuppressWarnings("checkstyle:AbbreviationAsWordInName")
public class QuitCommand implements Command {

  private final NetworkService networkService;
  private final NetworkCLI networkCLI;
  private boolean exitRequested = false;

  public QuitCommand() {
    this(null, null);
  }

  public QuitCommand(NetworkService networkService) {
    this(networkService, null);
  }

  public QuitCommand(NetworkService networkService, NetworkCLI networkCLI) {
    this.networkService = networkService;
    this.networkCLI = networkCLI;
  }

  @Override
  public void execute(CommandContext context) throws CommandException {
    exitRequested = false;

    if (networkService != null) {
      if (networkService.isConnected()) {
        try {
          networkService.disconnect();
          if (networkCLI != null) {
            networkCLI.displayDisconnectedToLocal();
          } else {
            context.getOutput().println("Disconnected from server. Back to local mode.");
          }
          return;
        } catch (IOException e) {
          throw new CommandException("Failed to disconnect from server: " + e.getMessage());
        }
      }

      try {
        networkService.stopServer();
      } catch (Exception e) {
        // Ignore stop errors on local exit path.
      }
    }

    if (context.getCurrentState() == GameState.IN_GAME) {
      context.getOutput().print(I18n.t("cli.quit.save_prompt") + " ");
      Scanner scanner = new Scanner(System.in);
      String answer = scanner.nextLine().trim().toLowerCase();
      if ("y".equals(answer) || "o".equals(answer)) {
        context.getOutput().println("Usage: save <filename>");
        context.getOutput().println("Save the game first, then type 'quit' again.");
        return;
      } else if (!"n".equals(answer)) {
        context.getOutput().println(I18n.t("cli.quit.cancelled"));
        return;
      }
    }

    exitRequested = true;
    if (networkCLI != null) {
      networkCLI.displayGoodbye();
    } else {
      context.getOutput().println("Goodbye!");
    }
    // The exit is handled in TerminalView's main loop
  }

  public boolean isExitRequested() {
    return exitRequested;
  }

  @Override
  public String getHelp() {
    return new StringBuilder()
        .append("quit\n\n")
        .append("Disconnect from server if in client mode; otherwise exit the CLI.\n\n")
        .append("Usage:\n")
        .append("  quit\n\n")
        .append("This command exits the program immediately without saving.\n")
        .append("Use 'save' command before quitting if you want to preserve the game state.")
        .toString();
  }

  @Override
  public String getName() {
    return "quit";
  }

  @Override
  public boolean isValidInState(GameState state) {
    // Quit is always available
    return true;
  }
}
