package fr.ubordeaux.pdp.carcassonne.view.cli;

import fr.ubordeaux.pdp.carcassonne.controller.command.Command;
import fr.ubordeaux.pdp.carcassonne.controller.command.CommandRegistry;
import java.util.Arrays;
import java.util.List;
import org.jline.reader.Candidate;
import org.jline.reader.Completer;
import org.jline.reader.LineReader;
import org.jline.reader.ParsedLine;

/**
 * Tab completion support for the CLI. Provides command name completion and subcommand suggestions.
 */
public class CommandCompleter implements Completer {

  private final CommandRegistry registry;
  private static final List<String> SHOW_SUBCOMMANDS = Arrays.asList("hand", "score", "history",
      "configuration");

  /**
   * Creates a new command completer backed by the given registry.
   *
   * @param registry The command registry containing available commands
   */
  public CommandCompleter(CommandRegistry registry) {
    this.registry = registry;
  }

  /**
   * Performs tab completion for the given line.
   *
   * @param reader The line reader
   * @param line The parsed line to complete
   * @param candidates List to populate with completion candidates
   */
  @Override
  public void complete(LineReader reader, ParsedLine line, List<Candidate> candidates) {
    List<String> words = line.words();

    if (words.isEmpty() || words.size() == 1) {
      // Complete command names
      for (Command cmd : registry.getAllCommands()) {
        String cmdName = cmd.getName();
        if (cmdName.startsWith(line.word().toLowerCase())) {
          candidates.add(new Candidate(cmdName, cmdName, null, null, null, null, true));
        }
      }
    } else {
      // Complete subcommands or arguments
      String commandName = words.get(0).toLowerCase();

      if (null != commandName) {
        switch (commandName) {
          case "show" -> {
            // Complete 'show' subcommands
            for (String subcmd : SHOW_SUBCOMMANDS) {
              if (subcmd.startsWith(line.word().toLowerCase())) {
                candidates.add(new Candidate(subcmd, subcmd, null, null, null, null, true));
              }
            }
          }
          case "help" -> {
            // Complete command names for 'help <command>'
            for (Command cmd : registry.getAllCommands()) {
              String cmdName = cmd.getName();
              if (cmdName.startsWith(line.word().toLowerCase())) {
                candidates.add(new Candidate(cmdName, cmdName, null, null, null, null, true));
              }
            }
          }
          case "set" -> {
            // Complete parameter names for 'set'
            List<String> params = Arrays.asList("verbose", "debug", "seed", "shuffle", "players",
                "river");
            for (String param : params) {
              String completion = param + "=";
              if (completion.startsWith(line.word().toLowerCase())
                  || param.startsWith(line.word().toLowerCase())) {
                candidates.add(new Candidate(completion, param, null, null, null, null, false));
              }
            }
          }
          default -> {
          }
        }
      }
    }
  }
}
