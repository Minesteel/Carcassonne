package fr.ubordeaux.pdp.carcassonne.view.cli;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import fr.ubordeaux.pdp.carcassonne.controller.command.Command;
import fr.ubordeaux.pdp.carcassonne.controller.command.CommandContext;
import fr.ubordeaux.pdp.carcassonne.controller.command.CommandException;
import fr.ubordeaux.pdp.carcassonne.controller.command.CommandRegistry;
import fr.ubordeaux.pdp.carcassonne.model.GameState;
import java.util.ArrayList;
import java.util.List;
import org.jline.reader.Candidate;
import org.jline.reader.ParsedLine;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

@SuppressWarnings("checkstyle:MissingJavadocType")
public class CommandCompleterTest {

  private CommandRegistry registry;
  private CommandCompleter completer;

  /** Minimal Command stub. */
  private static Command namedCmd(String name) {
    return new Command() {
      @Override
      public String getName() {
        return name;
      }

      @Override
      public void execute(CommandContext ctx) throws CommandException {
        // no-op
      }

      @Override
      public String getHelp() {
        return name + " help";
      }

      @Override
      public boolean isValidInState(GameState state) {
        return true;
      }
    };
  }

  /** Builds a ParsedLine where word() returns words.get(wordIndex) (or "" if beyond). */
  private static ParsedLine pl(List<String> words, int wordIndex) {
    return new ParsedLine() {
      @Override
      public String word() {
        return wordIndex < words.size() ? words.get(wordIndex) : "";
      }

      @Override
      public int wordCursor() {
        return word().length();
      }

      @Override
      public int wordIndex() {
        return wordIndex;
      }

      @Override
      public List<String> words() {
        return words;
      }

      @Override
      public String line() {
        return String.join(" ", words);
      }

      @Override
      public int cursor() {
        return line().length();
      }
    };
  }

  private static List<String> names(List<Candidate> candidates) {
    List<String> names = new ArrayList<>();
    for (Candidate c : candidates) {
      names.add(c.value());
    }
    return names;
  }

  @BeforeEach
  void setUp() {
    registry = new CommandRegistry();
    registry.register(namedCmd("help"));
    registry.register(namedCmd("new"));
    registry.register(namedCmd("set"));
    registry.register(namedCmd("show"));
    registry.register(namedCmd("quit"));
    completer = new CommandCompleter(registry);
  }

  // ── top-level command completion ──────────────────────────

  @Test
  void testEmptyInputCompletesAllCommands() {
    List<Candidate> candidates = new ArrayList<>();
    completer.complete(null, pl(List.of(), 0), candidates);
    List<String> ns = names(candidates);
    assertTrue(ns.contains("help"));
    assertTrue(ns.contains("new"));
    assertTrue(ns.contains("quit"));
  }

  @Test
  void testSingleWordPrefixFiltersCommands() {
    List<Candidate> candidates = new ArrayList<>();
    completer.complete(null, pl(List.of("n"), 0), candidates);
    List<String> ns = names(candidates);
    assertTrue(ns.contains("new"));
    assertFalse(ns.contains("help"));
    assertFalse(ns.contains("quit"));
  }

  @Test
  void testSingleWordEmptyPrefixReturnsAll() {
    List<Candidate> candidates = new ArrayList<>();
    completer.complete(null, pl(List.of(""), 0), candidates);
    assertTrue(candidates.size() >= 5);
  }

  @Test
  void testSingleWordNoMatchReturnsEmpty() {
    List<Candidate> candidates = new ArrayList<>();
    completer.complete(null, pl(List.of("z"), 0), candidates);
    assertTrue(candidates.isEmpty());
  }

  // ── show subcommand completion ─────────────────────────────

  @Test
  void testShowSubcommandsEmpty() {
    List<Candidate> candidates = new ArrayList<>();
    completer.complete(null, pl(List.of("show", ""), 1), candidates);
    List<String> ns = names(candidates);
    assertTrue(ns.contains("hand"));
    assertTrue(ns.contains("score"));
    assertTrue(ns.contains("history"));
    assertTrue(ns.contains("configuration"));
  }

  @Test
  void testShowSubcommandFiltered() {
    List<Candidate> candidates = new ArrayList<>();
    completer.complete(null, pl(List.of("show", "h"), 1), candidates);
    List<String> ns = names(candidates);
    assertTrue(ns.contains("hand"));
    assertTrue(ns.contains("history"));
    assertFalse(ns.contains("score"));
  }

  @Test
  void testShowSubcommandNoMatch() {
    List<Candidate> candidates = new ArrayList<>();
    completer.complete(null, pl(List.of("show", "xyz"), 1), candidates);
    assertTrue(candidates.isEmpty());
  }

  // ── help subcommand completion ─────────────────────────────

  @Test
  void testHelpSubcommandsEmpty() {
    List<Candidate> candidates = new ArrayList<>();
    completer.complete(null, pl(List.of("help", ""), 1), candidates);
    List<String> ns = names(candidates);
    assertTrue(ns.contains("help"));
    assertTrue(ns.contains("new"));
  }

  @Test
  void testHelpSubcommandFiltered() {
    List<Candidate> candidates = new ArrayList<>();
    completer.complete(null, pl(List.of("help", "s"), 1), candidates);
    List<String> ns = names(candidates);
    assertTrue(ns.contains("set"));
    assertTrue(ns.contains("show"));
    assertFalse(ns.contains("help"));
  }

  // ── set parameter completion ───────────────────────────────

  @Test
  void testSetParamsEmpty() {
    List<Candidate> candidates = new ArrayList<>();
    completer.complete(null, pl(List.of("set", ""), 1), candidates);
    List<String> ns = names(candidates);
    assertTrue(ns.contains("verbose="));
    assertTrue(ns.contains("debug="));
    assertTrue(ns.contains("seed="));
    assertTrue(ns.contains("shuffle="));
    assertTrue(ns.contains("players="));
    assertTrue(ns.contains("river="));
  }

  @Test
  void testSetParamFiltered() {
    List<Candidate> candidates = new ArrayList<>();
    completer.complete(null, pl(List.of("set", "v"), 1), candidates);
    List<String> ns = names(candidates);
    assertTrue(ns.contains("verbose="));
    assertFalse(ns.contains("debug="));
  }

  @Test
  void testSetParamNoMatch() {
    List<Candidate> candidates = new ArrayList<>();
    completer.complete(null, pl(List.of("set", "xyz"), 1), candidates);
    assertTrue(candidates.isEmpty());
  }

  // ── unknown command: no subcommand completion ──────────────

  @Test
  void testUnknownCommandProducesNoCompletions() {
    List<Candidate> candidates = new ArrayList<>();
    completer.complete(null, pl(List.of("unknown", ""), 1), candidates);
    assertTrue(candidates.isEmpty());
  }
}
