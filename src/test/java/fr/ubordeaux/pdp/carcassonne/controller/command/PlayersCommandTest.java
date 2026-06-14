package fr.ubordeaux.pdp.carcassonne.controller.command;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import fr.ubordeaux.pdp.carcassonne.model.GameState;
import fr.ubordeaux.pdp.carcassonne.net.server.ServerStateManager;
import java.util.List;
import org.junit.jupiter.api.Test;

@SuppressWarnings({"checkstyle:MissingJavadocType", "checkstyle:MagicNumber"})
class PlayersCommandTest {

  private CapturingOutput out = new CapturingOutput();

  private CommandContext buildCtx(String... args) {
    CommandContext ctx = new CommandContext();
    ctx.setOutput(out);
    ctx.setParsedCommand(new ParsedCommand("players", List.of(), List.of(args)));
    return ctx;
  }

  @Test
  void testNullStateManagerThrows() {
    PlayersCommand cmd = new PlayersCommand(null);
    assertThrows(CommandException.class, () -> cmd.execute(buildCtx()));
  }

  @Test
  void testEmptyPlayerList() throws CommandException {
    ServerStateManager mgr = new ServerStateManager();
    PlayersCommand cmd = new PlayersCommand(mgr);
    cmd.execute(buildCtx());
    assertTrue(out.get().contains("No players connected"));
  }

  @Test
  void testListPlayers() throws CommandException {
    ServerStateManager mgr = new ServerStateManager();
    mgr.registerPlayer("Alice");
    mgr.registerPlayer("Bob");
    PlayersCommand cmd = new PlayersCommand(mgr);
    cmd.execute(buildCtx());
    assertTrue(out.get().contains("Alice"));
    assertTrue(out.get().contains("Bob"));
    assertTrue(out.get().contains("Connected Players"));
  }

  @Test
  void testPlayerDetailById() throws CommandException {
    ServerStateManager mgr = new ServerStateManager();
    mgr.registerPlayer("Alice");
    PlayersCommand cmd = new PlayersCommand(mgr);
    cmd.execute(buildCtx("1"));
    assertTrue(out.get().contains("Player Info"));
    assertTrue(out.get().contains("Alice"));
  }

  @Test
  void testPlayerDetailNotFound() {
    ServerStateManager mgr = new ServerStateManager();
    PlayersCommand cmd = new PlayersCommand(mgr);
    assertThrows(CommandException.class, () -> cmd.execute(buildCtx("999")));
  }

  @Test
  void testGetName() {
    assertEquals("players", new PlayersCommand(null).getName());
  }

  @Test
  void testGetHelp() {
    assertTrue(new PlayersCommand(null).getHelp().contains("players"));
  }

  @Test
  void testIsValidInAllStates() {
    PlayersCommand cmd = new PlayersCommand(null);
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
