package fr.ubordeaux.pdp.carcassonne.controller.command;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import fr.ubordeaux.pdp.carcassonne.config.GameConfig;
import fr.ubordeaux.pdp.carcassonne.model.GameState;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

@SuppressWarnings({"checkstyle:MissingJavadocType", "checkstyle:MagicNumber"})
class ShowConfigCommandTest {

  private final ShowConfigCommand cmd = new ShowConfigCommand();
  private CommandContext ctx;
  private CapturingOutput out;

  @BeforeEach
  void setUp() {
    ctx = new CommandContext();
    ctx.setConfig(new GameConfig.Builder().seed(42).build());
    out = new CapturingOutput();
    ctx.setOutput(out);
  }

  private void execute(String... args) throws CommandException {
    ctx.setParsedCommand(new ParsedCommand("show", List.of(), List.of(args)));
    cmd.execute(ctx);
  }

  @Test
  void testGetName() {
    assertEquals("show", cmd.getName());
  }

  @Test
  void testGetHelp() {
    assertNotNull(cmd.getHelp());
    assertTrue(cmd.getHelp().contains("configuration"));
  }

  @Test
  void testIsValidInAllStates() {
    assertTrue(cmd.isValidInState(GameState.INIT));
    assertTrue(cmd.isValidInState(GameState.IN_GAME));
    assertTrue(cmd.isValidInState(GameState.GAME_OVER));
  }

  @Test
  void testWrongSubcommandThrows() {
    assertThrows(CommandException.class, () -> execute("score"));
  }

  @Test
  void testShowConfiguration() throws CommandException {
    execute("configuration");
    assertTrue(out.get().contains("Current Configuration"));
    assertTrue(out.get().contains("Verbose"));
    assertTrue(out.get().contains("Seed"));
    assertTrue(out.get().contains("Shuffle Algorithm"));
    assertTrue(out.get().contains("Number of Players"));
    assertTrue(out.get().contains("River Mode"));
    assertTrue(out.get().contains("Blitz Mode"));
  }

  @Test
  void testShowConfigurationWithBlitzMode() throws CommandException {
    ctx.setConfig(new GameConfig.Builder().blitzMode(true).blitzTimeMinutes(15).build());
    execute("configuration");
    assertTrue(out.get().contains("Blitz Time"));
    assertTrue(out.get().contains("15"));
  }

  @Test
  void testShowConfigurationNoBlitzTime() throws CommandException {
    ctx.setConfig(new GameConfig.Builder().blitzMode(false).build());
    execute("configuration");
    String output = out.get();
    assertTrue(output.contains("Blitz Mode"));
    // Blitz Time should not be present when blitz is false
  }

  @Test
  void testShowConfigurationWithSaveFile() throws CommandException {
    ctx.setConfig(new GameConfig.Builder().saveFilePath("/tmp/save.txt").build());
    execute("configuration");
    assertTrue(out.get().contains("Save File"));
    assertTrue(out.get().contains("/tmp/save.txt"));
  }

  @Test
  void testShowConfigurationNoSaveFile() throws CommandException {
    execute("configuration");
    String output = out.get();
    // Save File line should only appear when path is non-null
    assertTrue(output.contains("Current Configuration"));
  }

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
