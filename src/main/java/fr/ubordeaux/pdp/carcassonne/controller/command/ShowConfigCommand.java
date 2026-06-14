package fr.ubordeaux.pdp.carcassonne.controller.command;

import fr.ubordeaux.pdp.carcassonne.config.GameConfig;
import fr.ubordeaux.pdp.carcassonne.config.I18n;
import fr.ubordeaux.pdp.carcassonne.model.GameState;

/** Show Configuration command - displays current game configuration. */
public class ShowConfigCommand implements Command {

  @Override
  public void execute(CommandContext context) throws CommandException {
    CommandOutput out = context.getOutput();
    ParsedCommand parsed = context.getParsedCommand();
    String subcmd = parsed.getArgumentCount() > 0 ? parsed.getArguments().get(0) : "";

    if (!"configuration".equals(subcmd)) {
      // This command is invoked as "show configuration"
      // If we're here without "configuration" as first arg, it's wrong
      throw new CommandException(I18n.t("cmd.show.subcommand.unknown"));
    }

    GameConfig config = context.getConfig();

    out.println(I18n.t("cmd.show.config.header"));
    out.println(I18n.t("cmd.show.config.verbose", config.isVerbose()));
    out.println(I18n.t("cmd.show.config.debug", config.isDebug()));
    out.println(I18n.t("cmd.show.config.seed", config.getSeed()));
    out.println(I18n.t("cmd.show.config.shuffle", config.getShuffleAlgorithm()));
    out.println(I18n.t("cmd.show.config.players", config.getNumberOfPlayers()));
    out.println(I18n.t("cmd.show.config.river", config.isRiverMode()));
    out.println(I18n.t("cmd.show.config.blitz", config.isBlitzMode()));

    if (config.isBlitzMode()) {
      out.println(I18n.t("cmd.show.config.blitz_time", config.getBlitzTimeMinutes()));
    }

    if (config.getSaveFilePath() != null) {
      out.println(I18n.t("cmd.show.config.save_file", config.getSaveFilePath()));
    }
  }

  @Override
  @SuppressWarnings("checkstyle:Indentation")
  public String getHelp() {
    return """

        Display the current game configuration.

        Shows settings such as:
          - Verbose and debug modes
          - Random seed
          - Shuffle algorithm
          - Number of players
          - Game modes (River, Blitz)

        Usage:
          >> show configuration\
        """;
  }

  @Override
  public String getName() {
    return "show";
  }

  @Override
  public boolean isValidInState(GameState state) {
    // Show configuration is always available
    return true;
  }
}
