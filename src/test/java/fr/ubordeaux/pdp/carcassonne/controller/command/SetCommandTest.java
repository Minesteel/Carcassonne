package fr.ubordeaux.pdp.carcassonne.controller.command;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import fr.ubordeaux.pdp.carcassonne.config.GameConfig;
import fr.ubordeaux.pdp.carcassonne.model.GameState;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

@SuppressWarnings("checkstyle:MissingJavadocType")
public class SetCommandTest {

  private final SetCommand cmd = new SetCommand();
  private CommandContext ctx;
  private CapturingOutput out;

  @BeforeEach
  void setUp() {
    ctx = new CommandContext();
    ctx.setConfig(new GameConfig.Builder().build());
    out = new CapturingOutput();
    ctx.setOutput(out);
  }

  private void execute(String arg) throws CommandException {
    ctx.setParsedCommand(new ParsedCommand("set", List.of(), List.of(arg)));
    cmd.execute(ctx);
  }

  // ── verbose ──────────────────────────────────────────────

  @Test
  void testSetVerboseTrue() throws CommandException {
    execute("verbose=true");
    assertTrue(ctx.getConfig().isVerbose());
    assertTrue(out.get().contains("verbose = true"));
  }

  @Test
  void testSetVerboseFalse() throws CommandException {
    ctx.setConfig(new GameConfig.Builder().verbose(true).build());
    execute("verbose=false");
    assertFalse(ctx.getConfig().isVerbose());
  }

  @Test
  void testSetVerboseAlternativesOneAndZero() throws CommandException {
    execute("verbose=1");
    assertTrue(ctx.getConfig().isVerbose());
    execute("verbose=0");
    assertFalse(ctx.getConfig().isVerbose());
  }

  @Test
  void testSetVerboseAlternativesYesAndNo() throws CommandException {
    execute("verbose=yes");
    assertTrue(ctx.getConfig().isVerbose());
    execute("verbose=no");
    assertFalse(ctx.getConfig().isVerbose());
  }

  // ── debug ─────────────────────────────────────────────────

  @Test
  void testSetDebugTrue() throws CommandException {
    execute("debug=true");
    assertTrue(ctx.getConfig().isDebug());
  }

  @Test
  void testSetDebugFalse() throws CommandException {
    ctx.setConfig(new GameConfig.Builder().debug(true).build());
    execute("debug=false");
    assertFalse(ctx.getConfig().isDebug());
  }

  // ── seed ─────────────────────────────────────────────────

  @Test
  void testSetSeedValid() throws CommandException {
    execute("seed=42");
    assertEquals(42, ctx.getConfig().getSeed());
  }

  @Test
  void testSetSeedZero() throws CommandException {
    execute("seed=0");
    assertEquals(0, ctx.getConfig().getSeed());
  }

  @Test
  void testSetSeedInvalidThrows() {
    assertThrows(CommandException.class, () -> execute("seed=notanumber"));
  }

  // ── shuffle algorithm ─────────────────────────────────────

  @Test
  void testSetShuffleFisherYates() throws CommandException {
    execute("shuffle=fisher-yates");
    assertEquals("fisher-yates", ctx.getConfig().getShuffleAlgorithm());
  }

  @Test
  void testSetShuffleNaive() throws CommandException {
    execute("shuffle=naive");
    assertEquals("naive", ctx.getConfig().getShuffleAlgorithm());
  }

  @Test
  void testSetShuffleInvalidThrows() {
    assertThrows(CommandException.class, () -> execute("shuffle=bogus"));
  }

  // ── number of players ─────────────────────────────────────

  @Test
  void testSetNumberOfPlayersValid() throws CommandException {
    execute("players=5");
    assertEquals(5, ctx.getConfig().getNumberOfPlayers());
  }

  @Test
  void testSetNumberOfPlayersAlias() throws CommandException {
    execute("number_of_players=3");
    assertEquals(3, ctx.getConfig().getNumberOfPlayers());
  }

  @Test
  void testSetNumberOfPlayersTooHighThrows() {
    assertThrows(CommandException.class, () -> execute("players=9"));
  }

  @Test
  void testSetNumberOfPlayersTooLowThrows() {
    assertThrows(CommandException.class, () -> execute("players=1"));
  }

  @Test
  void testSetNumberOfPlayersNonNumericThrows() {
    assertThrows(CommandException.class, () -> execute("players=abc"));
  }

  // ── river mode ────────────────────────────────────────────

  @Test
  void testSetRiverTrue() throws CommandException {
    execute("river=true");
    assertTrue(ctx.getConfig().isRiverMode());
  }

  @Test
  void testSetRiverFalse() throws CommandException {
    ctx.setConfig(new GameConfig.Builder().riverMode(true).build());
    execute("river=false");
    assertFalse(ctx.getConfig().isRiverMode());
  }

  // ── error cases ───────────────────────────────────────────

  @Test
  void testUnknownParamThrows() {
    assertThrows(CommandException.class, () -> execute("unknownparam=true"));
  }

  @Test
  void testMissingArgThrows() {
    ctx.setParsedCommand(new ParsedCommand("set", List.of(), List.of()));
    assertThrows(CommandException.class, () -> cmd.execute(ctx));
  }

  @Test
  void testMissingEqualsSignThrows() {
    assertThrows(CommandException.class, () -> execute("verbose"));
  }

  // ── state validation ──────────────────────────────────────

  @Test
  void testIsValidOnlyInInit() {
    assertTrue(cmd.isValidInState(GameState.INIT));
    assertFalse(cmd.isValidInState(GameState.IN_GAME));
    assertFalse(cmd.isValidInState(GameState.GAME_OVER));
  }

  @Test
  void testGetName() {
    assertEquals("set", cmd.getName());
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
