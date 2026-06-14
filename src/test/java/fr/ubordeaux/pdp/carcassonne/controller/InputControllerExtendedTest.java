package fr.ubordeaux.pdp.carcassonne.controller;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import fr.ubordeaux.pdp.carcassonne.config.GameConfig;
import fr.ubordeaux.pdp.carcassonne.controller.command.CommandContext;
import fr.ubordeaux.pdp.carcassonne.controller.command.CommandException;
import fr.ubordeaux.pdp.carcassonne.controller.command.CommandOutput;
import fr.ubordeaux.pdp.carcassonne.controller.command.ParsedCommand;
import fr.ubordeaux.pdp.carcassonne.model.GameState;
import fr.ubordeaux.pdp.carcassonne.model.TurnPhase;
import fr.ubordeaux.pdp.carcassonne.net.NetworkService;
import fr.ubordeaux.pdp.carcassonne.view.cli.NetworkCLI;
import java.io.IOException;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Extended tests for InputController covering the transparent network forwarding path and raw-input
 * reconstruction.
 */
@SuppressWarnings({
    "checkstyle:MissingJavadocType",
    "checkstyle:MagicNumber",
    "checkstyle:AbbreviationAsWordInName"
})
class InputControllerExtendedTest {

  private FakeNetworkService networkService;
  private FakeNetworkCli networkCli;
  private InputController controller;
  private CommandContext ctx;
  private CapturingOutput out;

  @BeforeEach
  void setUp() {
    networkService = new FakeNetworkService();
    networkCli = new FakeNetworkCli();
    controller = new InputController(networkCli, networkService);
    ctx = new CommandContext();
    ctx.setConfig(new GameConfig.Builder().seed(42).build());
    out = new CapturingOutput();
    ctx.setOutput(out);
    ctx.setCurrentState(GameState.IN_GAME);
    ctx.setTurnPhase(TurnPhase.AWAIT_DRAW);
  }

  // ── Network forwarding for gameplay commands ──────────────

  @Test
  void testDrawIsForwardedWhenConnected() throws CommandException {
    networkService.connected = true;
    networkService.moveResponse = "TILE 5";
    ParsedCommand pc = new ParsedCommand("draw", List.of(), List.of());
    controller.executeCommand(pc, ctx);
    assertTrue(networkCli.lastDisplayed.contains("TILE 5"));
  }

  @Test
  void testPlaceIsForwardedWhenConnected() throws CommandException {
    networkService.connected = true;
    networkService.moveResponse = "OK placed";
    ParsedCommand pc = new ParsedCommand("place", List.of(), List.of("0", "north"));
    controller.executeCommand(pc, ctx);
    assertTrue(networkCli.lastDisplayed.contains("OK placed"));
  }

  @Test
  void testHelpIsNotForwarded() throws CommandException {
    networkService.connected = true;
    ParsedCommand pc = new ParsedCommand("help", List.of(), List.of());
    controller.executeCommand(pc, ctx);
    // help runs locally, NetworkCLI should not receive the move
    assertTrue(networkCli.lastDisplayed == null || !networkCli.lastDisplayed.contains("MOVE"));
  }

  @Test
  void testJoinIsNotForwarded() {
    networkService.connected = true;
    ParsedCommand pc = new ParsedCommand("join", List.of(), List.of());
    // join will throw CommandException about missing args, but not about MOVE
    CommandException ex = assertThrows(CommandException.class,
        () -> controller.executeCommand(pc, ctx));
    assertTrue(!ex.getMessage().contains("MOVE"), "join should not be forwarded as a MOVE");
  }

  @Test
  void testNetworkForwardIOExceptionWrapped() {
    networkService.connected = true;
    networkService.moveException = new IOException("connection lost");
    ParsedCommand pc = new ParsedCommand("draw", List.of(), List.of());
    CommandException ex = assertThrows(CommandException.class,
        () -> controller.executeCommand(pc, ctx));
    assertTrue(ex.getMessage().contains("MOVE failed"));
  }

  // ── rawInput reconstruction ───────────────────────────────

  @Test
  void testRawInputReconstructedFromParsed() throws CommandException {
    ctx.setCurrentState(GameState.INIT);
    ParsedCommand pc = new ParsedCommand("set", List.of("-v"), List.of("verbose=true"));
    controller.executeCommand(pc, ctx);
    // rawInput should have been set on context
    assertTrue(ctx.getRawInput() != null && ctx.getRawInput().contains("set"));
  }

  @Test
  void testRawInputNotOverwrittenIfPresent() throws CommandException {
    ctx.setCurrentState(GameState.INIT);
    ctx.setRawInput("set verbose=true");
    ParsedCommand pc = new ParsedCommand("set", List.of(), List.of("verbose=true"));
    controller.executeCommand(pc, ctx);
    assertTrue(ctx.getRawInput().equals("set verbose=true"));
  }

  // ── Network-registered commands ────────────────────────────

  @Test
  void testNetworkCommandsRegisteredWithCLI() {
    // When created with NetworkCLI, extra commands should be registered
    assertTrue(controller.getRegistry().getCommand("ping") != null);
    assertTrue(controller.getRegistry().getCommand("server") != null);
    assertTrue(controller.getRegistry().getCommand("join") != null);
    assertTrue(controller.getRegistry().getCommand("scoreboard") != null);
    assertTrue(controller.getRegistry().getCommand("players") != null);
    assertTrue(controller.getRegistry().getCommand("rnew") != null);
  }

  @Test
  void testNetworkCommandsNotRegisteredWithoutCLI() {
    InputController local = new InputController(null);
    assertTrue(local.getRegistry().getCommand("ping") == null);
    assertTrue(local.getRegistry().getCommand("server") == null);
    assertTrue(local.getRegistry().getCommand("scoreboard") == null);
  }

  // ── forwardable commands not in admin set ──────────────────

  @Test
  void testRotateIsForwardedWhenConnected() throws CommandException {
    networkService.connected = true;
    networkService.moveResponse = "Rotated";
    ParsedCommand pc = new ParsedCommand("rotate", List.of(), List.of());
    controller.executeCommand(pc, ctx);
    assertTrue(networkCli.lastDisplayed.contains("Rotated"));
  }

  @Test
  void testMeepleIsForwardedWhenConnected() throws CommandException {
    networkService.connected = true;
    networkService.moveResponse = "Meeple placed";
    ParsedCommand pc = new ParsedCommand("meeple", List.of(), List.of("north", "city"));
    controller.executeCommand(pc, ctx);
    assertTrue(networkCli.lastDisplayed.contains("Meeple placed"));
  }

  // ── not connected falls through to local ────────────────

  @Test
  void testNotConnectedExecutesLocally() {
    networkService.connected = false;
    ctx.setCurrentState(GameState.IN_GAME);
    ctx.setTurnPhase(TurnPhase.AWAIT_DRAW);
    ParsedCommand pc = new ParsedCommand("draw", List.of(), List.of());
    // draw without engine throws since there's no game
    assertThrows(CommandException.class, () -> controller.executeCommand(pc, ctx));
  }

  // ── helpers ───────────────────────────────────────────────

  private static class FakeNetworkService extends NetworkService {
    boolean connected;
    String moveResponse = "OK";
    IOException moveException;

    @Override
    public boolean isConnected() {
      return connected;
    }

    @Override
    public synchronized String sendMove(String commandLine) throws IOException {
      if (moveException != null) {
        throw moveException;
      }
      return moveResponse;
    }

    @Override
    public synchronized String ping() throws IOException {
      return "PONG TIME=1ms";
    }
  }

  private static class FakeNetworkCli extends NetworkCLI {
    String lastDisplayed;

    @Override
    public void displayPingResponse(String response) {
      this.lastDisplayed = response;
    }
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
