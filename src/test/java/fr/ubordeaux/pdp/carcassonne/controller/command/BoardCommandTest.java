package fr.ubordeaux.pdp.carcassonne.controller.command;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import fr.ubordeaux.pdp.carcassonne.config.GameConfig;
import fr.ubordeaux.pdp.carcassonne.model.GameEngine;
import fr.ubordeaux.pdp.carcassonne.model.GameState;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

@SuppressWarnings({"checkstyle:MissingJavadocType", "checkstyle:MagicNumber"})
class BoardCommandTest {

  private final BoardCommand cmd = new BoardCommand();
  private CommandContext ctx;
  private CapturingOutput out;

  @BeforeEach
  void setUp() {
    ctx = new CommandContext();
    ctx.setConfig(new GameConfig.Builder().seed(42).build());
    out = new CapturingOutput();
    ctx.setOutput(out);
  }

  private void execute() throws CommandException {
    ctx.setParsedCommand(new ParsedCommand("board", List.of(), List.of()));
    cmd.execute(ctx);
  }

  private GameEngine buildEngine() throws IOException {
    GameEngine engine = new GameEngine(ctx.getConfig());
    engine.newGame(Arrays.asList("Alice", "Bob"));
    return engine;
  }

  @Test
  void testIsValidInStateInGame() {
    assertTrue(cmd.isValidInState(GameState.IN_GAME));
  }

  @Test
  void testIsValidInStateGameOver() {
    assertTrue(cmd.isValidInState(GameState.GAME_OVER));
  }

  @Test
  void testIsNotValidInStateInit() {
    assertFalse(cmd.isValidInState(GameState.INIT));
  }

  @Test
  void testGetName() {
    assertEquals("board", cmd.getName());
  }

  @Test
  void testGetHelp() {
    assertNotNull(cmd.getHelp());
    assertTrue(cmd.getHelp().contains("board"));
  }

  @Test
  void testNoEngineThrows() {
    assertThrows(CommandException.class, this::execute);
  }

  @Test
  void testBoardDisplaysStartingTile() throws IOException, CommandException {
    ctx.setEngine(buildEngine());
    execute();
    String output = out.get();
    assertTrue(output.contains("┌─────────┐"));
    assertTrue(output.contains("└─────────┘"));
    assertTrue(output.contains("Tiles:"));
  }

  @Test
  void testBoardShowsLegend() throws IOException, CommandException {
    ctx.setEngine(buildEngine());
    execute();
    assertTrue(out.get().contains("C=City"));
    assertTrue(out.get().contains("F=Field"));
    assertTrue(out.get().contains("R=Road"));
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
