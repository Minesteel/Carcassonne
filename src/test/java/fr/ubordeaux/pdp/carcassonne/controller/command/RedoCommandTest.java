package fr.ubordeaux.pdp.carcassonne.controller.command;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import fr.ubordeaux.pdp.carcassonne.config.GameConfig;
import fr.ubordeaux.pdp.carcassonne.controller.GameActionService;
import fr.ubordeaux.pdp.carcassonne.model.GameEngine;
import fr.ubordeaux.pdp.carcassonne.model.GameState;
import fr.ubordeaux.pdp.carcassonne.model.TurnPhase;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

@SuppressWarnings({"checkstyle:MissingJavadocType", "checkstyle:MagicNumber"})
class RedoCommandTest {

  private final RedoCommand cmd = new RedoCommand(new GameActionService());
  private CommandContext ctx;
  private CapturingOutput out;

  @BeforeEach
  void setUp() throws IOException {
    ctx = new CommandContext();
    GameConfig config = new GameConfig.Builder().seed(42).build();
    ctx.setConfig(config);
    out = new CapturingOutput();
    ctx.setOutput(out);
    GameEngine engine = new GameEngine(config);
    engine.newGame(Arrays.asList("Alice", "Bob"));
    ctx.setEngine(engine);
  }

  private void execute(String... args) throws CommandException {
    ctx.setParsedCommand(new ParsedCommand("redo", List.of(), List.of(args)));
    cmd.execute(ctx);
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
  void testIsValidInPhaseAwaitDraw() {
    assertTrue(cmd.isValidInPhase(TurnPhase.AWAIT_DRAW));
  }

  @Test
  void testIsNotValidInPhaseAwaitPlace() {
    assertFalse(cmd.isValidInPhase(TurnPhase.AWAIT_PLACE));
  }

  @Test
  void testGetName() {
    assertEquals("redo", cmd.getName());
  }

  @Test
  void testGetHelp() {
    assertNotNull(cmd.getHelp());
    assertTrue(cmd.getHelp().contains("redo"));
  }

  @Test
  void testRedoDefaultCount() throws CommandException {
    execute();
    assertTrue(out.get().contains("Redid 1 move(s)"));
  }

  @Test
  void testRedoExplicitCount() throws CommandException {
    execute("2");
    assertTrue(out.get().contains("Redid 2 move(s)"));
  }

  @Test
  void testRedoWithEngine() throws IOException, CommandException {
    GameEngine engine = new GameEngine(new GameConfig.Builder().seed(42).build());
    engine.newGame(Arrays.asList("Alice", "Bob"));
    ctx.setEngine(engine);
    execute();
    assertTrue(out.get().contains("Redid 1 move(s)"));
  }

  @Test
  void testRedoZeroThrows() {
    assertThrows(CommandException.class, () -> execute("0"));
  }

  @Test
  void testRedoNegativeThrows() {
    assertThrows(CommandException.class, () -> execute("-1"));
  }

  @Test
  void testRedoNonNumericThrows() {
    CommandException ex = assertThrows(CommandException.class, () -> execute("abc"));
    assertTrue(ex.getMessage().contains("Invalid number"));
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
