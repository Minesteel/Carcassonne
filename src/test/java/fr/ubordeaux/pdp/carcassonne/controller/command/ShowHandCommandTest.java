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
class ShowHandCommandTest {

  private final ShowHandCommand cmd = new ShowHandCommand();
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
    assertTrue(cmd.getHelp().contains("hand"));
  }

  @Test
  void testIsValidInStateInGame() {
    assertTrue(cmd.isValidInState(GameState.IN_GAME));
  }

  @Test
  void testIsNotValidInStateInit() {
    assertFalse(cmd.isValidInState(GameState.INIT));
  }

  @Test
  void testIsNotValidInStateGameOver() {
    assertFalse(cmd.isValidInState(GameState.GAME_OVER));
  }

  @Test
  void testWrongSubcommandThrows() {
    assertThrows(CommandException.class, () -> execute("score"));
  }

  @Test
  void testEmptySubcommandThrows() {
    assertThrows(CommandException.class, () -> execute());
  }

  @Test
  void testNoTile() throws CommandException {
    ctx.setCurrentTile(null);
    execute("hand");
    assertTrue(out.get().contains("No tile in hand"));
  }

  @Test
  void testWithTileAndPlayer() throws IOException, CommandException {
    GameEngine engine = new GameEngine(ctx.getConfig());
    engine.newGame(Arrays.asList("Alice", "Bob"));
    ctx.setEngine(engine);
    engine.drawTile();
    ctx.setCurrentTile(engine.getCurrentTile());
    ctx.setCurrentPlayer(engine.whoseTurn());
    execute("hand");
    assertTrue(out.get().contains("Current Hand"));
    assertTrue(out.get().contains("Meeples available"));
  }

  @Test
  void testWithTileNullPlayer() throws IOException, CommandException {
    GameEngine engine = new GameEngine(ctx.getConfig());
    engine.newGame(Arrays.asList("Alice", "Bob"));
    ctx.setEngine(engine);
    engine.drawTile();
    ctx.setCurrentTile(engine.getCurrentTile());
    ctx.setCurrentPlayer(null);
    execute("hand");
    assertTrue(out.get().contains("Player information not available"));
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
