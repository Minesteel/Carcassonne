package fr.ubordeaux.pdp.carcassonne.controller.command;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import fr.ubordeaux.pdp.carcassonne.net.server.ServerStateManager;
import java.util.List;
import org.junit.jupiter.api.Test;

@SuppressWarnings({"checkstyle:MissingJavadocType", "checkstyle:MagicNumber"})
class RemoteNewGameCommandTest {

  private CapturingOutput out = new CapturingOutput();

  private CommandContext buildCtx(String... args) {
    CommandContext ctx = new CommandContext();
    ctx.setOutput(out);
    ctx.setParsedCommand(new ParsedCommand("rnew", List.of(), List.of(args)));
    return ctx;
  }

  @Test
  void testNullStateManagerThrows() {
    RemoteNewGameCommand cmd = new RemoteNewGameCommand(null);
    assertThrows(CommandException.class, () -> cmd.execute(buildCtx("1")));
  }

  @Test
  void testNoArgsThrows() {
    ServerStateManager mgr = new ServerStateManager();
    RemoteNewGameCommand cmd = new RemoteNewGameCommand(mgr);
    assertThrows(CommandException.class, () -> cmd.execute(buildCtx()));
  }

  @Test
  void testPlayerNotFoundThrows() {
    ServerStateManager mgr = new ServerStateManager();
    RemoteNewGameCommand cmd = new RemoteNewGameCommand(mgr);
    assertThrows(CommandException.class, () -> cmd.execute(buildCtx("999")));
  }

  @Test
  void testPlayerNotIdleThrows() {
    ServerStateManager mgr = new ServerStateManager();
    mgr.registerPlayer("Alice");
    mgr.registerPlayer("Bob");
    // Put Alice in a game
    mgr.createGame(List.of("1", "2"));

    out = new CapturingOutput();
    ServerStateManager mgr2 = new ServerStateManager();
    mgr2.registerPlayer("Charlie");
    mgr2.registerPlayer("Dave");
    mgr2.createGame(List.of("1", "2"));
    RemoteNewGameCommand cmd = new RemoteNewGameCommand(mgr2);
    assertThrows(CommandException.class, () -> cmd.execute(buildCtx("1")));
  }

  @Test
  void testCreateGameSuccess() throws CommandException {
    ServerStateManager mgr = new ServerStateManager();
    mgr.registerPlayer("Alice");
    mgr.registerPlayer("Bob");
    RemoteNewGameCommand cmd = new RemoteNewGameCommand(mgr);
    cmd.execute(buildCtx("1", "2"));
    assertTrue(out.get().contains("Remote game created"));
  }

  @Test
  void testGetName() {
    assertEquals("rnew", new RemoteNewGameCommand(null).getName());
  }

  @Test
  void testGetHelp() {
    assertTrue(new RemoteNewGameCommand(null).getHelp().contains("rnew"));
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
