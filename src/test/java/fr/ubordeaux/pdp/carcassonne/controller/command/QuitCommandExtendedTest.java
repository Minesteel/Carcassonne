package fr.ubordeaux.pdp.carcassonne.controller.command;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.Test;

@SuppressWarnings({"checkstyle:MissingJavadocType", "checkstyle:MagicNumber"})
class QuitCommandExtendedTest {

  private CommandContext makeContext(String... args) {
    ParsedCommand parsed = new ParsedCommand("quit", List.of(), Arrays.asList(args));
    CommandContext ctx = new CommandContext();
    ctx.setParsedCommand(parsed);
    ctx.setOutput(new CapturingOutput());
    return ctx;
  }

  @Test
  void testGetName() {
    QuitCommand cmd = new QuitCommand();
    assertEquals("quit", cmd.getName());
  }

  @Test
  void testGetHelp() {
    QuitCommand cmd = new QuitCommand();
    String help = cmd.getHelp();
    assertNotNull(help);
    assertTrue(help.contains("quit"));
  }

  @Test
  void testIsValidInState() {
    QuitCommand cmd = new QuitCommand();
    assertTrue(cmd.isValidInState(fr.ubordeaux.pdp.carcassonne.model.GameState.INIT));
    assertTrue(cmd.isValidInState(fr.ubordeaux.pdp.carcassonne.model.GameState.IN_GAME));
    assertTrue(cmd.isValidInState(fr.ubordeaux.pdp.carcassonne.model.GameState.GAME_OVER));
  }

  @Test
  void testDefaultConstructorExit() throws CommandException {
    QuitCommand cmd = new QuitCommand();
    CommandContext ctx = makeContext();
    cmd.execute(ctx);
    assertTrue(cmd.isExitRequested());
  }

  @Test
  void testNullNetworkServiceExit() throws CommandException {
    QuitCommand cmd = new QuitCommand(null, null);
    CommandContext ctx = makeContext();
    cmd.execute(ctx);
    assertTrue(cmd.isExitRequested());
  }

  @Test
  void testWithNetworkServiceNotConnected() throws CommandException {
    fr.ubordeaux.pdp.carcassonne.net.NetworkService ns =
        new fr.ubordeaux.pdp.carcassonne.net.NetworkService();
    QuitCommand cmd = new QuitCommand(ns, null);
    CommandContext ctx = makeContext();
    cmd.execute(ctx);
    assertTrue(cmd.isExitRequested());
  }

  @Test
  void testInitialExitRequestedFalse() {
    QuitCommand cmd = new QuitCommand();
    assertFalse(cmd.isExitRequested());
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
