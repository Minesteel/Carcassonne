package fr.ubordeaux.pdp.carcassonne.controller.command;

import fr.ubordeaux.pdp.carcassonne.config.I18n;
import fr.ubordeaux.pdp.carcassonne.model.GameState;
import fr.ubordeaux.pdp.carcassonne.model.IGameEngine;

/** Show Score command - displays current player scores. */
public class ShowScoreCommand implements Command {

  @Override
  public void execute(CommandContext context) throws CommandException {
    CommandOutput out = context.getOutput();
    ParsedCommand parsed = context.getParsedCommand();
    String subcmd = parsed.getArgumentCount() > 0 ? parsed.getArguments().get(0) : "";

    if (!"score".equals(subcmd)) {
      throw new CommandException(I18n.t("cmd.show.subcommand.unknown"));
    }

    IGameEngine engine = context.getEngine();

    if (engine == null) {
      out.println(I18n.t("cmd.show.score.no_game"));
      return;
    }

    int numPlayers = engine.getPlayerCount();
    out.println(I18n.t("cmd.show.score.header"));
    for (int i = 0; i < numPlayers; i++) {
      out.println(
          I18n.t(
              "cmd.show.score.player",
              engine.getPlayer(i).getUserName(),
              engine.getPlayer(i).getScore()));
    }
  }

  @Override
  @SuppressWarnings("checkstyle:Indentation")
  public String getHelp() {
    return """

        Display the current scores for all players.

        Shows each player's name and their current score.

        Usage:
          >> show score\
        """;
  }

  @Override
  public String getName() {
    return "show";
  }

  @Override
  public boolean isValidInState(GameState state) {
    // Show score valid during game and after game ends
    return state == GameState.IN_GAME || state == GameState.GAME_OVER;
  }
}
