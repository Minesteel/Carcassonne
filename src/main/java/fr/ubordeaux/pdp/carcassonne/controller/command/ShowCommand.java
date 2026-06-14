package fr.ubordeaux.pdp.carcassonne.controller.command;

import fr.ubordeaux.pdp.carcassonne.config.GameConfig;
import fr.ubordeaux.pdp.carcassonne.model.GameState;
import fr.ubordeaux.pdp.carcassonne.model.IGameEngine;
import fr.ubordeaux.pdp.carcassonne.model.IPlayer;
import fr.ubordeaux.pdp.carcassonne.model.ITile;
import java.util.List;

/** Unified Show command - handles all show subcommands. */
public class ShowCommand implements Command {

  @Override
  public void execute(CommandContext context) throws CommandException {
    ParsedCommand parsed = context.getParsedCommand();

    if (parsed.getArgumentCount() == 0) {
      throw new CommandException(
          "Usage: show <subcommand>\\nAvailable: hand, score, history, configuration");
    }

    String subcommand = parsed.getArguments().get(0).toLowerCase();

    switch (subcommand) {
      case "hand" -> showHand(context);
      case "score" -> showScore(context);
      case "history" -> showHistory(context);
      case "configuration", "config" -> showConfiguration(context);
      default ->
          throw new CommandException(
              "Unknown show subcommand: "
                  + subcommand
                  + "\\nAvailable: hand, score, history, configuration");
    }
  }

  /**
   * Show the current player's hand (tile and meeples).
   *
   * @param context The command context
   * @throws CommandException if not in an active game
   */
  private void showHand(CommandContext context) throws CommandException {
    CommandOutput out = context.getOutput();
    if (context.getCurrentState() != GameState.IN_GAME) {
      throw new CommandException("'show hand' is only available during an active game");
    }

    ITile currentTile = context.getCurrentTile();

    if (currentTile == null) {
      out.println("No tile in hand (draw a tile first)");
      return;
    }

    IPlayer currentPlayer = context.getCurrentPlayer();

    out.println("Current Hand:");
    out.println("  Tile: " + currentTile.toString());

    if (currentPlayer != null) {
      out.println("  Meeples available: " + currentPlayer.getMeeples() + "/7");
    } else {
      out.println("  (Player information not available)");
    }
  }

  /**
   * Show player scores.
   *
   * @param context The command context
   */
  private void showScore(CommandContext context) {
    CommandOutput out = context.getOutput();
    IGameEngine engine = context.getEngine();

    if (engine == null) {
      out.println("No game in progress");
      return;
    }

    int numPlayers = context.getConfig().getNumberOfPlayers();
    out.println("Player Scores:");
    for (int i = 0; i < numPlayers; i++) {
      out.println(
          "  "
              + engine.getPlayer(i).getUserName()
              + ": "
              + engine.getPlayer(i).getScore()
              + " points");
    }
  }

  /**
   * Show move history.
   *
   * @param context The command context
   */
  private void showHistory(CommandContext context) {
    CommandOutput out = context.getOutput();
    List<String> history = context.getMoveHistory();

    if (history.isEmpty()) {
      out.println("No moves yet");
      return;
    }

    out.println("Move History:");
    for (int i = 0; i < history.size(); i++) {
      out.println("  " + (i + 1) + ". " + history.get(i));
    }
  }

  /**
   * Show current configuration.
   *
   * @param context The command context
   */
  private void showConfiguration(CommandContext context) {
    CommandOutput out = context.getOutput();
    GameConfig config = context.getConfig();

    out.println("Current Configuration:");
    out.println("  Verbose:          " + config.isVerbose());
    out.println("  Debug:            " + config.isDebug());
    out.println("  Seed:             " + config.getSeed());
    out.println("  Shuffle Algorithm: " + config.getShuffleAlgorithm());
    out.println("  Number of Players: " + config.getNumberOfPlayers());
    out.println("  River Mode:       " + config.isRiverMode());
    out.println("  Blitz Mode:       " + config.isBlitzMode());

    if (config.isBlitzMode()) {
      out.println("  Blitz Time:       " + config.getBlitzTimeMinutes() + " minutes");
    }

    if (config.getSaveFilePath() != null) {
      out.println("  Save File:        " + config.getSaveFilePath());
    }
  }

  @Override
  public String getHelp() {
    return new StringBuilder()
        .append("show <subcommand>\n\n")
        .append("Display various game information.\n\n")
        .append("Available subcommands:\n")
        .append("  hand          - Display current tile and meeples (during game)\n")
        .append("  score         - Display player scores\n")
        .append("  history       - Display move history\n")
        .append("  configuration - Display current configuration\n\n")
        .append("Examples:\n")
        .append("  >> show hand\n")
        .append("  >> show score\n")
        .append("  >> show configuration")
        .toString();
  }

  @Override
  public String getName() {
    return "show";
  }

  @Override
  public boolean isValidInState(GameState state) {
    // Show is always available (but some subcommands are state-dependent)
    return true;
  }
}
