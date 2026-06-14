package fr.ubordeaux.pdp.carcassonne.controller.command;

import fr.ubordeaux.pdp.carcassonne.config.I18n;
import fr.ubordeaux.pdp.carcassonne.model.GameEngine;
import fr.ubordeaux.pdp.carcassonne.model.GameState;
import fr.ubordeaux.pdp.carcassonne.model.TurnPhase;
import fr.ubordeaux.pdp.carcassonne.view.cli.CLIGameObserver;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/** New game command - starts a new game with optional arguments. */
@SuppressWarnings("checkstyle:AbbreviationAsWordInName")
public class NewCommand implements Command {

  @Override
  public void execute(CommandContext context) throws CommandException {
    CommandOutput out = context.getOutput();
    ParsedCommand parsed = context.getParsedCommand();
    List<String> args = parsed.getArguments();

    // Parse optional arguments
    int numPlayers = context.getConfig().getNumberOfPlayers(); // from -p flag or default 2
    boolean hasAI = false;
    String playerColor = null;

    // Simple argument parsing
    for (String arg : args) {
      try {
        int num = Integer.parseInt(arg);
        if (num >= 2 && num <= 8) {
          numPlayers = num;
        } else {
          throw new CommandException(I18n.t("cmd.new.error.players"));
        }
      } catch (NumberFormatException e) {
        // Not a number, might be AI or color
        if ("AI".equalsIgnoreCase(arg) || "ai".equals(arg)) {
          hasAI = true;
        } else {
          playerColor = arg; // Assume it's a color
        }
      }
    }

    // Create player names list
    List<String> playerNames = new ArrayList<>();
    for (int i = 0; i < numPlayers; i++) {
      playerNames.add("Player " + (i + 1));
    }

    // Create or reset the game engine
    try {
      GameEngine engine = new GameEngine(context.getConfig());
      context.setEngine(engine);
      engine.attach(new CLIGameObserver(System.out));
    } catch (IOException e) {
      throw new CommandException(I18n.t("cmd.new.error.engine", e.getMessage()), e);
    }

    context.getEngine().newGame(playerNames);
    context.setCurrentPlayer(context.getEngine().whoseTurn());
    context.setCurrentState(GameState.IN_GAME);
    context.setTurnPhase(TurnPhase.AWAIT_DRAW);

    out.println(I18n.t("cmd.new.started"));
    out.println(I18n.t("cmd.new.players", numPlayers));
    if (hasAI) {
      out.println(I18n.t("cmd.new.ai_enabled"));
    }
    if (playerColor != null) {
      out.println(I18n.t("cmd.new.player_color", playerColor));
    }
    out.println(I18n.t("cmd.new.first_turn", context.getEngine().whoseTurn().getUserName()));
  }

  @Override
  public String getHelp() {
    return new StringBuilder()
        .append("new [ARGS]\n\n")
        .append("Start a new game with optional configuration.\n\n")
        .append("Arguments:\n")
        .append("  <number>  - Number of players (2-8, default: 2)\n")
        .append("  AI        - Include an AI player\n")
        .append("  <color>   - Choose player color\n\n")
        .append("Examples:\n")
        .append("  >> new              (2 players, no AI)\n")
        .append("  >> new 4            (4 players)\n")
        .append("  >> new 2 AI         (2 players with AI)\n")
        .append("  >> new 3 Red        (3 players, player color Red)")
        .toString();
  }

  @Override
  public String getName() {
    return "new";
  }

  @Override
  public boolean isValidInState(GameState state) {
    // Can start new game from INIT or GAME_OVER state
    return state == GameState.INIT || state == GameState.GAME_OVER;
  }
}
