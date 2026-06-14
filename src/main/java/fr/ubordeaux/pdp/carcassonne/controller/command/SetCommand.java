package fr.ubordeaux.pdp.carcassonne.controller.command;

import fr.ubordeaux.pdp.carcassonne.config.GameConfig;
import fr.ubordeaux.pdp.carcassonne.config.I18n;
import fr.ubordeaux.pdp.carcassonne.model.GameState;
import fr.ubordeaux.pdp.carcassonne.util.GameLogger;
import java.util.Locale;

/** Set command - changes configuration parameters. */
public class SetCommand implements Command {

  @Override
  @SuppressWarnings("checkstyle:Indentation")
  public void execute(CommandContext context) throws CommandException {
    ParsedCommand parsed = context.getParsedCommand();

    if (parsed.getArgumentCount() == 0) {
      throw new CommandException("Usage: set PARAM=VALUE");
    }

    String arg = parsed.getArguments().get(0);
    String[] parts = arg.split("=", 2); // Split on first = only

    if (parts.length != 2) {
      throw new CommandException("Usage: set PARAM=VALUE (e.g., set debug=true)");
    }

    String param = parts[0].trim().toLowerCase();
    String value = parts[1].trim();

    // Language switching is always allowed (any state)
    if ("language".equals(param) || "lang".equals(param)) {
      Locale locale =
          switch (value.toLowerCase()) {
            case "fr", "french" -> Locale.FRENCH;
            case "en", "english" -> Locale.ENGLISH;
            default ->
                throw new CommandException(
                    "Unsupported language: '" + value + "'. Use 'en' or 'fr'.");
          };
      I18n.setLocale(locale);
      CommandOutput out = context.getOutput();
      out.println(I18n.t("cmd.set.language.changed", locale.getDisplayLanguage(locale)));
      return;
    }

    // Get current config and create a new one with updated value
    GameConfig current = context.getConfig();
    GameConfig.Builder builder =
        new GameConfig.Builder()
            .saveFilePath(current.getSaveFilePath())
            .seed(current.getSeed())
            .verbose(current.isVerbose())
            .debug(current.isDebug())
            .guiMode(current.isGuiMode())
            .blitzMode(current.isBlitzMode())
            .blitzTimeMinutes(current.getBlitzTimeMinutes())
            .contestMode(current.isContestMode())
            .shuffleAlgorithm(current.getShuffleAlgorithm())
            .numberOfPlayers(current.getNumberOfPlayers())
            .riverMode(current.isRiverMode())
            .aiTimeSeconds(current.getAiTimeSeconds());

    // Update the specified parameter
    switch (param) {
      case "verbose" -> builder.verbose(parseBoolean(value, param));
      case "debug" -> builder.debug(parseBoolean(value, param));
      case "seed" -> {
        try {
          builder.seed(Integer.parseInt(value));
        } catch (NumberFormatException e) {
          throw new CommandException("Invalid seed value: " + value);
        }
      }
      case "shuffle", "shuffle_algorithm" -> {
        if ("fisher-yates".equals(value) || "naive".equals(value)) {
          builder.shuffleAlgorithm(value);
        } else {
          throw new CommandException("Invalid shuffle algorithm. Use 'fisher-yates' or 'naive'");
        }
      }
      case "players", "number_of_players" -> {
        try {
          int num = Integer.parseInt(value);
          if (num < 2 || num > 8) {
            throw new CommandException("Number of players must be between 2 and 8");
          }
          builder.numberOfPlayers(num);
        } catch (NumberFormatException e) {
          throw new CommandException("Invalid number of players: " + value);
        }
      }
      case "river" -> builder.riverMode(parseBoolean(value, param));
      case "ai-time", "ai_time" -> {
        try {
          int seconds = Integer.parseInt(value);
          if (seconds <= 0) {
            throw new CommandException("AI time must be positive: " + value);
          }
          builder.aiTimeSeconds(seconds);
        } catch (NumberFormatException e) {
          throw new CommandException("Invalid AI time value: " + value);
        }
      }
      default -> throw new CommandException("Unknown parameter: " + param);
    }

    // Update context with new config
    context.setConfig(builder.build());
    // Keep the static logger in sync with the runtime verbose/debug flags.
    GameLogger.setVerboseEnabled(context.getConfig().isVerbose());
    GameLogger.setDebugEnabled(context.getConfig().isDebug());
    GameLogger.debug("SetCommand", "config updated: " + param + " = " + value);
    CommandOutput out = context.getOutput();
    out.println(param + " = " + value);
  }

  /**
   * Parse a boolean value from string.
   *
   * @param value The string value to parse
   * @param param The parameter name (for error messages)
   * @return The parsed boolean value
   * @throws CommandException if the value is not a valid boolean
   */
  private boolean parseBoolean(String value, String param) throws CommandException {
    if ("true".equalsIgnoreCase(value) || "1".equals(value) || "yes".equalsIgnoreCase(value)) {
      return true;
    } else if ("false".equalsIgnoreCase(value)
        || "0".equals(value)
        || "no".equalsIgnoreCase(value)) {
      return false;
    } else {
      throw new CommandException("Invalid boolean value for " + param + ": " + value);
    }
  }

  @Override
  public String getHelp() {
    return new StringBuilder()
        .append("set PARAM=VALUE\n\n")
        .append("Change a configuration parameter.\n\n")
        .append("Can only be used before the game starts (INIT state)\n\n")
        .append("Available parameters:\n")
        .append("  verbose          - Enable verbose output (true/false)\n")
        .append("  debug            - Enable debug mode (true/false)\n")
        .append("  seed             - Set random seed (integer)\n")
        .append("  shuffle          - Set shuffle algorithm (fisher-yates/naive)\n")
        .append("  players          - Set number of players (2-8)\n")
        .append("  river            - Enable river mode (true/false)\n")
        .append("  ai-time          - Set AI thinking time in seconds (default: 5)\n\n")
        .append("Examples:\n")
        .append("  >> set debug=true\n")
        .append("  >> set players=4\n")
        .append("  >> set shuffle=fisher-yates")
        .toString();
  }

  @Override
  public String getName() {
    return "set";
  }

  @Override
  public boolean isValidInState(GameState state) {
    return state == GameState.INIT;
  }
}
