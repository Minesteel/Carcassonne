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
class ShowScoreCommandTest {

  private final ShowScoreCommand cmd = new ShowScoreCommand();
  private CommandContext ctx;
  private CapturingOutput out;

  @BeforeEach
  void setUp() {
    ctx = new CommandContext();
    ctx.setConfig(new GameConfig.Builder().seed(42).numberOfPlayers(2).build());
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
    assertTrue(cmd.getHelp().contains("score"));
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
  void testWrongSubcommandThrows() {
    assertThrows(CommandException.class, () -> execute("hand"));
  }

  @Test
  void testNoEngine() throws CommandException {
    execute("score");
    assertTrue(out.get().contains("No game in progress"));
  }

  @Test
  void testWithEngine() throws IOException, CommandException {
    GameEngine engine = new GameEngine(ctx.getConfig());
    engine.newGame(Arrays.asList("Alice", "Bob"));
    ctx.setEngine(engine);
    execute("score");
    assertTrue(out.get().contains("Player Scores"));
    assertTrue(out.get().contains("Alice"));
    assertTrue(out.get().contains("Bob"));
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
