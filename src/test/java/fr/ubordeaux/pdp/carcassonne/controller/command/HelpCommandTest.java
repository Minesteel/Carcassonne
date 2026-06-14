package fr.ubordeaux.pdp.carcassonne.controller.command;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import fr.ubordeaux.pdp.carcassonne.model.GameState;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

@SuppressWarnings("checkstyle:MissingJavadocType")
public class HelpCommandTest {

  private CommandRegistry registry;
  private HelpCommand cmd;
  private CommandContext ctx;
  private CapturingOutput out;

  @BeforeEach
  void setUp() {
    registry = new CommandRegistry();
    cmd = new HelpCommand(registry);
    registry.register(cmd);
    registry.register(new SetCommand());
    registry.register(new ShuffleCommand());
    ctx = new CommandContext();
    out = new CapturingOutput();
    ctx.setOutput(out);
  }

  private void execute(String... args) throws CommandException {
    ctx.setParsedCommand(new ParsedCommand("help", List.of(), List.of(args)));
    cmd.execute(ctx);
  }

  @Test
  void testGeneralHelpProducesOutput() throws CommandException {
    execute();
    assertFalse(out.get().isBlank());
  }

  @Test
  void testGeneralHelpMentionsRegisteredCommands() throws CommandException {
    execute();
    String output = out.get().toLowerCase();
    // At least one of the registered commands should appear
    assertTrue(output.contains("set") || output.contains("shuffle") || output.contains("help"));
  }

  @Test
  void testGeneralHelpMentionsCurrentState() throws CommandException {
    execute();
    // Default state is INIT; help should reflect current state
    String output = out.get().toUpperCase();
    assertTrue(output.contains("INIT") || output.contains("STATE"));
  }

  @Test
  void testSpecificCommandHelp() throws CommandException {
    execute("set");
    assertFalse(out.get().isBlank());
  }

  @Test
  void testSpecificCommandHelpUnknownThrows() {
    CommandException ex = assertThrows(CommandException.class, () -> execute("nonexistent"));
    assertTrue(ex.getMessage().contains("nonexistent"));
  }

  @Test
  void testHelpIsValidInAllStates() {
    assertTrue(cmd.isValidInState(GameState.INIT));
    assertTrue(cmd.isValidInState(GameState.IN_GAME));
    assertTrue(cmd.isValidInState(GameState.GAME_OVER));
  }

  @Test
  void testGetName() {
    assertEquals("help", cmd.getName());
  }

  @Test
  void testHelpForHelpItself() throws CommandException {
    execute("help");
    assertFalse(out.get().isBlank());
  }

  // ── helper ────────────────────────────────────────────────

  private static class CapturingOutput implements CommandOutput {
    private final StringBuilder buf = new StringBuilder();

    @Override
    public void println(String msg) {
      buf.append(msg).append('\n');
    }

    @Override
    public void print(String msg) {
      buf.append(msg);
    }

    @Override
    public void printf(String fmt, Object... args) {
      buf.append(String.format(fmt, args));
    }

    public String get() {
      return buf.toString();
    }
  }
}
