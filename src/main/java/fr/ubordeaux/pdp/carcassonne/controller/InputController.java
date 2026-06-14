package fr.ubordeaux.pdp.carcassonne.controller;

import fr.ubordeaux.pdp.carcassonne.controller.command.BoardCommand;
import fr.ubordeaux.pdp.carcassonne.controller.command.Command;
import fr.ubordeaux.pdp.carcassonne.controller.command.CommandContext;
import fr.ubordeaux.pdp.carcassonne.controller.command.CommandException;
import fr.ubordeaux.pdp.carcassonne.controller.command.CommandRegistry;
import fr.ubordeaux.pdp.carcassonne.controller.command.DrawCommand;
import fr.ubordeaux.pdp.carcassonne.controller.command.HelpCommand;
import fr.ubordeaux.pdp.carcassonne.controller.command.HintCommand;
import fr.ubordeaux.pdp.carcassonne.controller.command.JoinCommand;
import fr.ubordeaux.pdp.carcassonne.controller.command.LoadCommand;
import fr.ubordeaux.pdp.carcassonne.controller.command.MeepleCommand;
import fr.ubordeaux.pdp.carcassonne.controller.command.NewCommand;
import fr.ubordeaux.pdp.carcassonne.controller.command.ParsedCommand;
import fr.ubordeaux.pdp.carcassonne.controller.command.PingCommand;
import fr.ubordeaux.pdp.carcassonne.controller.command.PlaceCommand;
import fr.ubordeaux.pdp.carcassonne.controller.command.PlayersCommand;
import fr.ubordeaux.pdp.carcassonne.controller.command.QuitCommand;
import fr.ubordeaux.pdp.carcassonne.controller.command.RedoCommand;
import fr.ubordeaux.pdp.carcassonne.controller.command.RedrawCommand;
import fr.ubordeaux.pdp.carcassonne.controller.command.RemoteNewGameCommand;
import fr.ubordeaux.pdp.carcassonne.controller.command.RotateCommand;
import fr.ubordeaux.pdp.carcassonne.controller.command.SaveCommand;
import fr.ubordeaux.pdp.carcassonne.controller.command.ScoreboardCommand;
import fr.ubordeaux.pdp.carcassonne.controller.command.ServerCommand;
import fr.ubordeaux.pdp.carcassonne.controller.command.SetCommand;
import fr.ubordeaux.pdp.carcassonne.controller.command.ShowCommand;
import fr.ubordeaux.pdp.carcassonne.controller.command.ShuffleCommand;
import fr.ubordeaux.pdp.carcassonne.controller.command.UndoCommand;
import fr.ubordeaux.pdp.carcassonne.model.GameState;
import fr.ubordeaux.pdp.carcassonne.net.NetworkService;
import fr.ubordeaux.pdp.carcassonne.net.server.ServerStateManager;
import fr.ubordeaux.pdp.carcassonne.util.GameLogger;
import fr.ubordeaux.pdp.carcassonne.view.cli.NetworkCLI;
import java.util.ArrayList;
import java.util.List;

/**
 * Controller responsible for parsing user input and executing commands. Manages the command and
 * network registry and validates commands against game state.
 */
@SuppressWarnings("checkstyle:AbbreviationAsWordInName")
public class InputController {

  private final CommandRegistry registry;
  private final GameActionService actionService;
  private NetworkCLI networkCLI;
  private final NetworkService networkService;
  private final ServerStateManager stateManager;

  public InputController() {
    this(null);
  }

  /**
   * Creates an InputController with a network CLI.
   *
   * @param networkCLI the network CLI for network commands
   */
  public InputController(NetworkCLI networkCLI) {
    this(networkCLI, null);
  }

  /**
   * Creates an InputController with a network CLI and an optional shared network service.
   *
   * @param networkCLI the network CLI for network commands
   * @param networkService shared network service to use, or null for a fresh one
   */
  public InputController(NetworkCLI networkCLI, NetworkService networkService) {
    registry = new CommandRegistry();
    this.actionService = new GameActionService();
    this.networkCLI = networkCLI;
    this.networkService = networkService != null ? networkService : new NetworkService();
    // Use the embedded server state manager from NetworkService so that the CLI server commands
    // observe the same data populated by TCP ClientHandlers.
    ServerStateManager embedded = this.networkService.serverState();
    this.stateManager = embedded != null ? embedded : new ServerStateManager();

    registerAllCommands();
  }

  /** Register all available commands in the registry. */
  private void registerAllCommands() {
    registry.register(new HelpCommand(registry));
    registry.register(new QuitCommand(networkService, networkCLI));
    registry.register(new NewCommand());
    registry.register(new LoadCommand());
    registry.register(new SaveCommand());
    registry.register(new ShuffleCommand());
    registry.register(new HintCommand());
    registry.register(new UndoCommand(actionService));
    registry.register(new RedoCommand(actionService));
    registry.register(new ShowCommand());
    registry.register(new SetCommand());
    registry.register(new DrawCommand(actionService));
    registry.register(new RedrawCommand(actionService));
    registry.register(new RotateCommand(actionService));
    registry.register(new BoardCommand());
    registry.register(new PlaceCommand(actionService));
    registry.register(new MeepleCommand(actionService));
    if (networkCLI != null) {
      registry.register(new ServerCommand(networkCLI, networkService, stateManager));
      registry.register(new JoinCommand(networkService, networkCLI));
      registry.register(new PingCommand(networkService, networkCLI));
      registry.register(new ScoreboardCommand(stateManager));
      registry.register(new PlayersCommand(stateManager));
      registry.register(new RemoteNewGameCommand(stateManager));
    }
  }

  /**
   * Parse user input into a ParsedCommand.
   *
   * @param input Raw user input string
   * @return Parsed command with name, options, and arguments
   * @throws CommandException if input is invalid
   */
  public ParsedCommand parseInput(String input) throws CommandException {
    if (input == null || input.trim().isEmpty()) {
      throw new CommandException("Empty command");
    }

    String trimmed = input.trim();
    String[] parts = trimmed.split("\\s+");

    if (parts.length == 0) {
      throw new CommandException("Empty command");
    }

    String commandName = parts[0].toLowerCase();
    List<String> options = new ArrayList<>();
    List<String> arguments = new ArrayList<>();

    // Parse remaining parts into options (starting with -) and arguments
    for (int i = 1; i < parts.length; i++) {
      if (parts[i].startsWith("-")) {
        options.add(parts[i]);
      } else {
        arguments.add(parts[i]);
      }
    }

    return new ParsedCommand(commandName, options, arguments);
  }

  /**
   * Execute a parsed command with the given context.
   *
   * @param parsed The parsed command
   * @param context The command execution context
   * @throws CommandException if command execution fails
   */
  @SuppressWarnings("checkstyle:Indentation")
  public void executeCommand(ParsedCommand parsed, CommandContext context) throws CommandException {
    // Store parsed command in context for commands to access
    context.setParsedCommand(parsed);
    if (context.getRawInput() == null) {
      // Best-effort: reconstruct from parsed tokens when caller didn't provide the raw line.
      StringBuilder rebuilt = new StringBuilder(parsed.getCommandName());
      for (String opt : parsed.getOptions()) {
        rebuilt.append(' ').append(opt);
      }
      for (String arg : parsed.getArguments()) {
        rebuilt.append(' ').append(arg);
      }
      context.setRawInput(rebuilt.toString());
    }

    // Transparent network mode: when connected, forward gameplay commands to the server.
    // Keep network/admin commands local (server/join/ping/quit/help/players/scoreboard/new).
    if (networkService != null && networkService.isConnected()) {
      String name = parsed.getCommandName();
      if (name != null) {
        String lower = name.toLowerCase();
        boolean isLocalNetworkAdmin =
            lower.equals("server")
                || lower.equals("join")
                || lower.equals("ping")
                || lower.equals("quit")
                || lower.equals("help")
                || lower.equals("players")
                || lower.equals("scoreboard")
                || lower.equals("new")
                || lower.equals("rnew")
                || lower.equals("move");

        if (!isLocalNetworkAdmin) {
          String rawLine = context.getRawInput();
          if (rawLine == null || rawLine.isBlank()) {
            rawLine = lower;
          }
          try {
            String response = networkService.sendMove(rawLine.trim());
            if (networkCLI != null) {
              networkCLI.displayPingResponse(response);
            } else {
              GameLogger.verbose("InputController", response);
            }
          } catch (java.io.IOException e) {
            throw new CommandException("MOVE failed: " + e.getMessage());
          }
          return;
        }
      }
    }

    Command cmd = registry.getCommand(parsed.getCommandName());

    if (cmd == null) {
      throw new CommandException(
          "Unknown command: '"
              + parsed.getCommandName()
              + "'. Type 'help' for available commands.");
    }

    if (!cmd.isValidInState(context.getCurrentState())) {
      throw new CommandException(
          "Command '"
              + cmd.getName()
              + "' is not available in current state ("
              + context.getCurrentState()
              + ")");
    }

    // Phase validation: only enforced during an active game when a phase is set
    if (context.getCurrentState() == GameState.IN_GAME
        && context.getTurnPhase() != null
        && !cmd.isValidInPhase(context.getTurnPhase())) {
      String hint =
          switch (context.getTurnPhase()) {
            case AWAIT_DRAW -> "Type 'draw' to draw your tile.";
            case AWAIT_PLACE -> "Type 'place <neighborId> <side>' (or 'rotate', 'hint' first).";
            case AWAIT_MEEPLE -> "Type 'meeple <side> <param>' or 'meeple pass' to skip.";
          };
      throw new CommandException(
          "Not allowed now (phase: " + context.getTurnPhase() + "). " + hint);
    }

    cmd.execute(context);
  }

  /**
   * Get the command registry (useful for help and tab completion).
   *
   * @return The command registry
   */
  public CommandRegistry getRegistry() {
    return registry;
  }
}
