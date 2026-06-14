package fr.ubordeaux.pdp.carcassonne.controller.command;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import fr.ubordeaux.pdp.carcassonne.net.NetworkService;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.Test;

@SuppressWarnings({"checkstyle:MissingJavadocType", "checkstyle:MagicNumber"})
class JoinCommandExtendedTest {

  private CommandContext makeContext(String... args) {
    ParsedCommand parsed = new ParsedCommand("join", List.of(), Arrays.asList(args));
    CommandContext ctx = new CommandContext();
    ctx.setParsedCommand(parsed);
    ctx.setOutput(new CapturingOutput());
    return ctx;
  }

  @Test
  void testGetName() {
    JoinCommand cmd = new JoinCommand(new NetworkService(), null);
    assertEquals("join", cmd.getName());
  }

  @Test
  void testGetHelp() {
    JoinCommand cmd = new JoinCommand(new NetworkService(), null);
    String help = cmd.getHelp();
    assertNotNull(help);
    assertTrue(help.contains("join"));
  }

  @Test
  void testIsValidInState() {
    JoinCommand cmd = new JoinCommand(new NetworkService(), null);
    assertTrue(cmd.isValidInState(fr.ubordeaux.pdp.carcassonne.model.GameState.INIT));
    assertTrue(cmd.isValidInState(fr.ubordeaux.pdp.carcassonne.model.GameState.IN_GAME));
  }

  @Test
  void testIsValidInPhase() {
    JoinCommand cmd = new JoinCommand(new NetworkService(), null);
    assertTrue(cmd.isValidInPhase(null));
    assertTrue(cmd.isValidInPhase(fr.ubordeaux.pdp.carcassonne.model.TurnPhase.AWAIT_DRAW));
  }

  @Test
  void testNullNetworkService() {
    JoinCommand cmd = new JoinCommand(null, null);
    CommandContext ctx = makeContext();
    assertThrows(CommandException.class, () -> cmd.execute(ctx));
  }

  @Test
  void testTooManyArgs() {
    JoinCommand cmd = new JoinCommand(new NetworkService(), null);
    CommandContext ctx = makeContext("host1", "host2");
    assertThrows(CommandException.class, () -> cmd.execute(ctx));
  }

  @Test
  void testConnectToNonExistentHost() {
    JoinCommand cmd = new JoinCommand(new NetworkService(), null);
    CommandContext ctx = makeContext("192.0.2.1:19999");
    assertThrows(CommandException.class, () -> cmd.execute(ctx));
  }

  @Test
  void testInvalidPort() {
    JoinCommand cmd = new JoinCommand(new NetworkService(), null);
    CommandContext ctx = makeContext("localhost:99999");
    assertThrows(CommandException.class, () -> cmd.execute(ctx));
  }

  @Test
  void testBlankPort() {
    JoinCommand cmd = new JoinCommand(new NetworkService(), null);
    CommandContext ctx = makeContext("localhost:");
    // Should use default port — will fail to connect but not throw port error
    assertThrows(CommandException.class, () -> cmd.execute(ctx));
  }

  @Test
  void testColonOnlyTarget() {
    JoinCommand cmd = new JoinCommand(new NetworkService(), null);
    CommandContext ctx = makeContext(":1234");
    // Should use default host with port 1234 — connection will fail
    assertThrows(CommandException.class, () -> cmd.execute(ctx));
  }

  @Test
  void testNonNumericPort() {
    JoinCommand cmd = new JoinCommand(new NetworkService(), null);
    CommandContext ctx = makeContext("localhost:abc");
    assertThrows(CommandException.class, () -> cmd.execute(ctx));
  }

  static class CapturingOutput implements CommandOutput {
    final StringBuilder sb = new StringBuilder();

    @Override
    public void println(String s) {
      sb.append(s).append('\n');
    }

    @Override
    public void print(String s) {
      sb.append(s);
    }

    @Override
    public void printf(String format, Object... args) {
      sb.append(String.format(format, args));
    }
  }
}
