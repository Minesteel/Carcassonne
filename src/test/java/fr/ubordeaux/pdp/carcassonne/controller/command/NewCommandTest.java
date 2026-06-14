package fr.ubordeaux.pdp.carcassonne.controller.command;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import fr.ubordeaux.pdp.carcassonne.config.GameConfig;
import fr.ubordeaux.pdp.carcassonne.model.GameState;
import fr.ubordeaux.pdp.carcassonne.model.TurnPhase;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

@SuppressWarnings("checkstyle:MissingJavadocType")
public class NewCommandTest {

  private final NewCommand cmd = new NewCommand();
  private CommandContext ctx;
  private CapturingOutput out;

  @BeforeEach
  void setUp() {
    ctx = new CommandContext();
    ctx.setConfig(new GameConfig.Builder().build());
    out = new CapturingOutput();
    ctx.setOutput(out);
  }

  private void execute(String... args) throws CommandException {
    ctx.setParsedCommand(new ParsedCommand("new", List.of(), List.of(args)));
    cmd.execute(ctx);
  }

  // ── successful starts ─────────────────────────────────────

  @Test
  void testDefaultTwoPlayers() throws CommandException {
    execute();
    assertTrue(out.get().contains("Players: 2"));
  }

  @Test
  void testCustomPlayerCountFour() throws CommandException {
    execute("4");
    assertTrue(out.get().contains("Players: 4"));
  }

  @Test
  void testMaxPlayerCount() throws CommandException {
    execute("8");
    assertTrue(out.get().contains("Players: 8"));
  }

  @Test
  void testEngineIsCreatedAndSetInContext() throws CommandException {
    execute();
    assertNotNull(ctx.getEngine());
  }

  @Test
  void testStateIsSetToInGame() throws CommandException {
    execute();
    assertEquals(GameState.IN_GAME, ctx.getCurrentState());
  }

  @Test
  void testTurnPhaseIsSetToAwaitDraw() throws CommandException {
    execute();
    assertEquals(TurnPhase.AWAIT_DRAW, ctx.getTurnPhase());
  }

  @Test
  void testCurrentPlayerIsSet() throws CommandException {
    execute();
    assertNotNull(ctx.getCurrentPlayer());
  }

  @Test
  void testOutputMentionsFirstPlayer() throws CommandException {
    execute();
    assertTrue(out.get().contains("Player 1"));
  }

  @Test
  void testWithAiFlag() throws CommandException {
    execute("AI");
    assertTrue(out.get().contains("AI player enabled"));
  }

  @Test
  void testWithColorArg() throws CommandException {
    execute("red");
    assertTrue(out.get().contains("Player color: red"));
  }

  // ── error cases ───────────────────────────────────────────

  @Test
  void testPlayerCountBelowMinThrows() {
    assertThrows(CommandException.class, () -> execute("1"));
  }

  @Test
  void testPlayerCountAboveMaxThrows() {
    assertThrows(CommandException.class, () -> execute("9"));
  }

  @Test
  void testPlayerCountNegativeThrows() {
    assertThrows(CommandException.class, () -> execute("-1"));
  }

  // ── state and name ────────────────────────────────────────

  @Test
  void testIsValidInStateInit() {
    assertTrue(cmd.isValidInState(GameState.INIT));
  }

  @Test
  void testIsValidInStateGameOver() {
    assertTrue(cmd.isValidInState(GameState.GAME_OVER));
  }

  @Test
  void testIsNotValidInStateInGame() {
    assertFalse(cmd.isValidInState(GameState.IN_GAME));
  }

  @Test
  void testGetName() {
    assertEquals("new", cmd.getName());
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
