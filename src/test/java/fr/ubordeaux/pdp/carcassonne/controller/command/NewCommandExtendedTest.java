package fr.ubordeaux.pdp.carcassonne.controller.command;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import fr.ubordeaux.pdp.carcassonne.config.GameConfig;
import fr.ubordeaux.pdp.carcassonne.model.GameState;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

@SuppressWarnings({
  "checkstyle:MissingJavadocType",
  "checkstyle:MagicNumber",
  "checkstyle:AbbreviationAsWordInName"
})
class NewCommandExtendedTest {

  private CommandContext context;
  private CapturingOutput output;

  @BeforeEach
  void setUp() {
    GameConfig config = new GameConfig.Builder().seed(42).build();
    output = new CapturingOutput();
    context = new CommandContext();
    context.setConfig(config);
    context.setOutput(output);
    context.setCurrentState(GameState.INIT);
  }

  @Test
  void testGetHelp() {
    NewCommand cmd = new NewCommand();
    String help = cmd.getHelp();
    assertNotNull(help);
    assertTrue(help.contains("new"));
    assertTrue(help.contains("AI"));
    assertTrue(help.contains("color"));
  }

  @Test
  void testNewWithAILowercase() throws CommandException {
    NewCommand cmd = new NewCommand();
    context.setParsedCommand(new ParsedCommand("new", List.of(), Arrays.asList("ai")));
    cmd.execute(context);
    assertTrue(output.sb.toString().contains("AI player enabled"));
  }

  @Test
  void testNewWithColorArg() throws CommandException {
    NewCommand cmd = new NewCommand();
    context.setParsedCommand(new ParsedCommand("new", List.of(), Arrays.asList("Blue")));
    cmd.execute(context);
    assertTrue(output.sb.toString().contains("Player color: Blue"));
  }

  @Test
  void testNewWithAllArgs() throws CommandException {
    NewCommand cmd = new NewCommand();
    context.setParsedCommand(new ParsedCommand("new", List.of(), Arrays.asList("3", "AI", "Red")));
    cmd.execute(context);
    String out = output.sb.toString();
    assertTrue(out.contains("Players: 3"));
    assertTrue(out.contains("AI player enabled"));
    assertTrue(out.contains("Player color: Red"));
  }

  @Test
  void testNewWithInvalidDeckPath() {
    GameConfig config =
        new GameConfig.Builder().seed(42).pathOfDeck("nonexistent_deck.json").build();
    context.setConfig(config);
    NewCommand cmd = new NewCommand();
    context.setParsedCommand(new ParsedCommand("new", List.of(), List.of()));
    assertThrows(Exception.class, () -> cmd.execute(context));
  }

  static class CapturingOutput implements CommandOutput {
    final StringBuilder sb = new StringBuilder();

    @Override
    public void println(String s) {
      sb.append(s).append('\n');
    }

    @Override
    public void print(String s) {
      sb.append(s);
    }

    @Override
    public void printf(String format, Object... args) {
      sb.append(String.format(format, args));
    }
  }
}
