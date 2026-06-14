package fr.ubordeaux.pdp.carcassonne.controller.command;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import fr.ubordeaux.pdp.carcassonne.model.GameState;
import fr.ubordeaux.pdp.carcassonne.net.server.ServerStateManager;
import java.util.List;
import org.junit.jupiter.api.Test;

@SuppressWarnings({"checkstyle:MissingJavadocType", "checkstyle:MagicNumber"})
class ScoreboardCommandTest {

  private CapturingOutput out = new CapturingOutput();

  private CommandContext buildCtx() {
    CommandContext ctx = new CommandContext();
    ctx.setOutput(out);
    ctx.setParsedCommand(new ParsedCommand("scoreboard", List.of(), List.of()));
    return ctx;
  }

  @Test
  void testNullStateManagerThrows() {
    ScoreboardCommand cmd = new ScoreboardCommand(null);
    assertThrows(CommandException.class, () -> cmd.execute(buildCtx()));
  }

  @Test
  void testEmptyScoreboard() throws CommandException {
    ServerStateManager mgr = new ServerStateManager();
    ScoreboardCommand cmd = new ScoreboardCommand(mgr);
    cmd.execute(buildCtx());
    assertTrue(out.get().contains("No players recorded yet"));
  }

  @Test
  void testScoreboardWithPlayers() throws CommandException {
    ServerStateManager mgr = new ServerStateManager();
    mgr.registerPlayer("Alice");
    mgr.registerPlayer("Bob");
    ScoreboardCommand cmd = new ScoreboardCommand(mgr);
    cmd.execute(buildCtx());
    assertTrue(out.get().contains("Scoreboard"));
    assertTrue(out.get().contains("Alice"));
    assertTrue(out.get().contains("Bob"));
  }

  @Test
  void testGetName() {
    assertEquals("scoreboard", new ScoreboardCommand(null).getName());
  }

  @Test
  void testGetHelp() {
    assertTrue(new ScoreboardCommand(null).getHelp().contains("scoreboard"));
  }

  @Test
  void testIsValidInAllStates() {
    ScoreboardCommand cmd = new ScoreboardCommand(null);
    assertTrue(cmd.isValidInState(GameState.INIT));
    assertTrue(cmd.isValidInState(GameState.IN_GAME));
    assertTrue(cmd.isValidInState(GameState.GAME_OVER));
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
