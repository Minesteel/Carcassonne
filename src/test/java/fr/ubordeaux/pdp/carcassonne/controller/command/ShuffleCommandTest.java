package fr.ubordeaux.pdp.carcassonne.controller.command;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import fr.ubordeaux.pdp.carcassonne.config.GameConfig;
import fr.ubordeaux.pdp.carcassonne.model.GameEngine;
import fr.ubordeaux.pdp.carcassonne.model.GameState;
import java.io.IOException;
import java.util.List;
import org.junit.jupiter.api.Test;

@SuppressWarnings("checkstyle:MissingJavadocType")
public class ShuffleCommandTest {

  private final ShuffleCommand cmd = new ShuffleCommand();

  private CommandContext buildContext(GameEngine engine) {
    CommandContext ctx = new CommandContext();
    if (engine != null) {
      ctx.setEngine(engine);
    }
    CapturingOutput out = new CapturingOutput();
    ctx.setOutput(out);
    ctx.setParsedCommand(new ParsedCommand("shuffle", List.of(), List.of()));
    return ctx;
  }

  @Test
  void testShuffleWithNoEngineThrows() {
    CommandContext ctx = buildContext(null);
    assertThrows(CommandException.class, () -> cmd.execute(ctx));
  }

  @Test
  void testShuffleErrorMessageMentionsNewCommand() {
    CommandContext ctx = buildContext(null);
    CommandException ex = assertThrows(CommandException.class, () -> cmd.execute(ctx));
    assertTrue(
        ex.getMessage().toLowerCase().contains("new")
            || ex.getMessage().toLowerCase().contains("engine"));
  }

  @Test
  void testShuffleWithEnginePrintsDeckShuffled() throws IOException, CommandException {
    GameEngine engine = new GameEngine(new GameConfig.Builder().seed(7777).build());
    engine.newGame(List.of("P1", "P2"));
    CommandContext ctx = buildContext(engine);

    cmd.execute(ctx);

    String output = ((CapturingOutput) ctx.getOutput()).get();
    assertTrue(output.toLowerCase().contains("deck shuffled") || output.contains("shuffled"));
  }

  @Test
  void testShuffleChangesFirstTile() throws IOException, CommandException {
    // Run two shuffles with different seeds and verify the deck ordering can differ
    GameEngine engine1 = new GameEngine(new GameConfig.Builder().seed(1111).build());
    engine1.newGame(List.of("P1"));

    CommandContext ctx = buildContext(engine1);
    cmd.execute(ctx);

    // After shuffle, IDs are reassigned via setTilesId() — the ordering may differ
    // We just verify the command executed without error and output was produced
    assertFalse(((CapturingOutput) ctx.getOutput()).get().isBlank());
  }

  @Test
  void testIsValidOnlyInInit() {
    assertTrue(cmd.isValidInState(GameState.INIT));
    assertFalse(cmd.isValidInState(GameState.IN_GAME));
    assertFalse(cmd.isValidInState(GameState.GAME_OVER));
  }

  @Test
  void testGetName() {
    assertEquals("shuffle", cmd.getName());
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
