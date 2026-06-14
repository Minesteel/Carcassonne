package fr.ubordeaux.pdp.carcassonne.view.cli;

import fr.ubordeaux.pdp.carcassonne.config.GameConfig;
import fr.ubordeaux.pdp.carcassonne.config.I18n;
import fr.ubordeaux.pdp.carcassonne.controller.InputController;
import fr.ubordeaux.pdp.carcassonne.controller.command.Command;
import fr.ubordeaux.pdp.carcassonne.controller.command.CommandContext;
import fr.ubordeaux.pdp.carcassonne.controller.command.CommandException;
import fr.ubordeaux.pdp.carcassonne.controller.command.CommandOutput;
import fr.ubordeaux.pdp.carcassonne.controller.command.ParsedCommand;
import fr.ubordeaux.pdp.carcassonne.controller.command.QuitCommand;
import fr.ubordeaux.pdp.carcassonne.model.GameState;
import fr.ubordeaux.pdp.carcassonne.model.TurnPhase;
import fr.ubordeaux.pdp.carcassonne.net.NetworkService;
import fr.ubordeaux.pdp.carcassonne.util.GameLogger;
import java.io.File;
import java.io.IOException;
import java.util.Collections;
import java.util.List;
import org.jline.reader.EndOfFileException;
import org.jline.reader.LineReader;
import org.jline.reader.LineReaderBuilder;
import org.jline.reader.UserInterruptException;
import org.jline.terminal.Terminal;
import org.jline.terminal.TerminalBuilder;

/**
 * Terminal-based CLI view for Carcassonne. Provides an interactive shell for game commands. >>>>>>>
 * network
 */
@SuppressWarnings("checkstyle:AbbreviationAsWordInName")
public class TerminalView {

  private GameConfig config;
  private InputController controller;
  private CommandContext context;
  private LineReader lineReader;
  private NetworkCLI networkCLI;

  /**
   * Start the CLI with the given configuration.
   *
   * @param config Game configuration
   */
  public void start(GameConfig config) {
    this.config = config;
    this.networkCLI = new NetworkCLI();
    NetworkService sharedNetworkService = new NetworkService(config.getNetworkServer());
    this.controller = new InputController(this.networkCLI, sharedNetworkService);

    this.context = new CommandContext();
    this.context.setConfig(config);
    this.context.setOutput(new ConsoleOutput());
    this.context.setCurrentState(GameState.INIT);

    System.out.println(I18n.t("cli.started"));

    if (config.isContestMode()) {
      handleContestMode();
      return;
    }

    if (config.getSaveFilePath() != null && !config.getSaveFilePath().isEmpty()) {
      loadGameAndStartShell(config.getSaveFilePath());
    } else {
      startInteractiveShell();
    }
  }

  /** Start the interactive shell. */
  private void startInteractiveShell() {
    try {
      initializeJLine();
      displayWelcome();

      while (true) {
        try {
          String input = lineReader.readLine(">> ");

          if (input == null || input.trim().isEmpty()) {
            continue;
          }

          ParsedCommand parsed = controller.parseInput(input);
          context.setRawInput(input);
          GameLogger.debug(
              "TerminalView",
              "cmd="
                  + parsed.getCommandName()
                  + " args="
                  + parsed.getArguments()
                  + " state="
                  + context.getCurrentState());
          controller.executeCommand(parsed, context);

          if ("quit".equals(parsed.getCommandName())) {
            Command quitCommand = controller.getRegistry().getCommand("quit");
            if (quitCommand instanceof QuitCommand cmd && cmd.isExitRequested()) {
              return;
            }
          }
        } catch (CommandException e) {
          System.err.println(I18n.t("cli.error.command", e.getMessage()));
          GameLogger.debug("TerminalView", "CommandException: " + e.getMessage());
        } catch (UserInterruptException e) {
          // Ctrl+C pressed
          System.out.println();
          System.out.println(I18n.t("cli.interrupt_hint"));
        } catch (EndOfFileException e) {
          // Ctrl+D pressed
          System.out.println();
          System.out.println(I18n.t("cli.goodbye"));
          break;
        } catch (Exception e) {
          System.err.println(I18n.t("cli.error.unexpected", e.getMessage()));
          GameLogger.error("TerminalView", "Unexpected error in shell loop", e);
        }
      }

    } catch (IOException e) {
      GameLogger.error("TerminalView", "Fatal error initializing terminal", e);
      throw new RuntimeException(I18n.t("cli.error.terminal_fatal", e.getMessage()), e);
    }
  }

  /** Initialize JLine terminal and line reader for interactive input. */
  private void initializeJLine() throws IOException {
    Terminal terminal = TerminalBuilder.builder().system(true).build();

    lineReader =
        LineReaderBuilder.builder()
            .terminal(terminal)
            .completer(new CommandCompleter(controller.getRegistry()))
            .build();

    // Enable history
    lineReader.setVariable(
        LineReader.HISTORY_FILE, System.getProperty("user.home") + "/.carcassonne_history");
  }

  /** Display welcome message. */
  private void displayWelcome() {
    System.out.println();
    System.out.println(I18n.t("cli.welcome.banner_top"));
    System.out.println(I18n.t("cli.welcome.banner_mid"));
    System.out.println(I18n.t("cli.welcome.banner_bot"));
    System.out.println();
    System.out.println(I18n.t("cli.welcome.help_hint"));
    System.out.println(I18n.t("cli.welcome.quit_hint"));
    System.out.println();

    if (config.isVerbose()) {
      System.out.println(I18n.t("cli.welcome.config_header"));
      System.out.println(I18n.t("cli.welcome.config_seed", config.getSeed()));
      System.out.println(I18n.t("cli.welcome.config_shuffle", config.getShuffleAlgorithm()));
      System.out.println(I18n.t("cli.welcome.config_players", config.getNumberOfPlayers()));
      System.out.println();
    }
  }

  /**
   * Load a game from a save file and then start the shell.
   *
   * @param filePath Path to the save file
   */
  private void loadGameAndStartShell(String filePath) {
    File saveFile = new File(filePath);

    if (!saveFile.exists()) {
      System.err.println(I18n.t("cli.save.not_found", filePath));
      System.err.println(I18n.t("cli.save.fall_new"));
      startInteractiveShell();
      return;
    }

    if (!saveFile.canRead()) {
      System.err.println(I18n.t("cli.save.unreadable", filePath));
      System.err.println(I18n.t("cli.save.fall_new"));
      startInteractiveShell();
      return;
    }

    if (config.isVerbose()) {
      System.out.println(I18n.t("cli.save.loading", filePath));
    }

    System.out.println(I18n.t("cli.save.loaded", filePath));
    System.out.println(I18n.t("cli.save.not_implemented"));

    // Set state to IN_GAME since we loaded a game
    context.setCurrentState(GameState.IN_GAME);

    startInteractiveShell();
  }

  /** Handles contest mode by loading the position with the load command and producing a hint. */
  private void handleContestMode() {
    if (config.getSaveFilePath() == null) {
      GameLogger.error("TerminalView", I18n.t("cli.contest.no_file"));
      throw new IllegalStateException(I18n.t("cli.contest.no_file"));
    }

    File positionFile = new File(config.getSaveFilePath());
    if (!positionFile.exists() || !positionFile.canRead()) {
      GameLogger.error("TerminalView", I18n.t("cli.contest.unreadable", config.getSaveFilePath()));
      throw new IllegalStateException(I18n.t("cli.contest.unreadable", config.getSaveFilePath()));
    }

    if (config.isVerbose()) {
      System.out.println(I18n.t("cli.contest.reading", config.getSaveFilePath()));
    }

    context.setCurrentState(GameState.INIT);
    context.setTurnPhase(null);
    context.setCurrentTile(null);
    context.setCurrentPlayer(null);

    try {
      CommandOutput loadOutput = new StringBuilderCommandOutput();
      context.setOutput(loadOutput);
      ParsedCommand loadCommand =
          new ParsedCommand("load", Collections.emptyList(), List.of(config.getSaveFilePath()));
      controller.executeCommand(loadCommand, context);

      if (context.getCurrentTile() == null && context.getEngine() != null) {
        context.setCurrentTile(context.getEngine().getCurrentTile());
      }
      context.setTurnPhase(TurnPhase.AWAIT_PLACE);

      CommandOutput hintOutput = new StringBuilderCommandOutput();
      context.setOutput(hintOutput);
      ParsedCommand hintCommand = new ParsedCommand("hint", Collections.emptyList(), List.of());
      controller.executeCommand(hintCommand, context);

      String hintText = hintOutput.toString().trim();
      if (hintText.isEmpty()) {
        System.out.println("MOVE_PLACEHOLDER");
      } else {
        System.out.println(hintText);
      }
    } catch (CommandException e) {
      if (config.isVerbose()) {
        System.err.println(I18n.t("cli.contest.error_reading", e.getMessage()));
      }
      GameLogger.error("TerminalView", "Contest mode failed", e);
      System.out.println("MOVE_PLACEHOLDER");
    }
  }

  private static class StringBuilderCommandOutput implements CommandOutput {

    private final StringBuilder builder = new StringBuilder();

    @Override
    public void println(String message) {
      builder.append(message).append(System.lineSeparator());
    }

    @Override
    public void print(String message) {
      builder.append(message);
    }

    @Override
    public void printf(String format, Object... args) {
      builder.append(String.format(format, args));
    }

    @Override
    public String toString() {
      return builder.toString();
    }
  }
}
