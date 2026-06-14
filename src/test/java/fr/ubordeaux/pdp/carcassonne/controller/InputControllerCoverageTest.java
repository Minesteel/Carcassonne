package fr.ubordeaux.pdp.carcassonne.controller;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import fr.ubordeaux.pdp.carcassonne.config.GameConfig;
import fr.ubordeaux.pdp.carcassonne.config.I18n;
import fr.ubordeaux.pdp.carcassonne.controller.command.CommandContext;
import fr.ubordeaux.pdp.carcassonne.controller.command.CommandException;
import fr.ubordeaux.pdp.carcassonne.controller.command.CommandOutput;
import fr.ubordeaux.pdp.carcassonne.controller.command.ParsedCommand;
import fr.ubordeaux.pdp.carcassonne.model.GameState;
import fr.ubordeaux.pdp.carcassonne.net.NetworkService;
import java.io.IOException;
import java.util.List;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

@SuppressWarnings({
  "checkstyle:MissingJavadocType",
  "checkstyle:MagicNumber",
  "checkstyle:AbbreviationAsWordInName"
})
class InputControllerCoverageTest {

  @BeforeAll
  static void initI18n() {
    I18n.init();
  }

  @Test
  void networkForwardWithNullCLIUsesLogger() throws CommandException {
    FakeNetworkService service = new FakeNetworkService();
    service.connected = true;
    service.sendMoveResponse = "OK move applied";

    // Construct with null NetworkCLI but valid NetworkService
    final InputController controller = new InputController(null, service);

    CommandContext ctx = new CommandContext();
    ctx.setOutput(new CapturingOutput());
    ctx.setCurrentState(GameState.IN_GAME);
    ctx.setRawInput("draw");

    ParsedCommand parsed = new ParsedCommand("draw", List.of(), List.of());
    // Should use logger instead of cli since cli is null
    controller.executeCommand(parsed, ctx);
    assertTrue(service.sendMoveCalled);
  }

  @Test
  void networkForwardWithBlankRawInput() throws CommandException {
    FakeNetworkService service = new FakeNetworkService();
    service.connected = true;
    service.sendMoveResponse = "OK";

    final InputController controller = new InputController(null, service);

    CommandContext ctx = new CommandContext();
    ctx.setOutput(new CapturingOutput());
    ctx.setCurrentState(GameState.IN_GAME);
    ctx.setRawInput(null); // null raw input — should reconstruct

    ParsedCommand parsed = new ParsedCommand("draw", List.of(), List.of());
    controller.executeCommand(parsed, ctx);
    assertTrue(service.sendMoveCalled);
    // Verify raw input was reconstructed
    assertNotNull(ctx.getRawInput());
  }

  @Test
  void parseInputAndExecuteEndToEnd() throws CommandException {
    InputController controller = new InputController();
    CommandContext ctx = new CommandContext();
    ctx.setOutput(new CapturingOutput());
    ctx.setCurrentState(GameState.INIT);
    ctx.setConfig(new GameConfig.Builder().build());

    ParsedCommand parsed = controller.parseInput("set verbose=true");
    controller.executeCommand(parsed, ctx);
    // Should succeed without throwing
  }

  @Test
  void executeCommandNullPhaseSkipsPhaseValidation() throws CommandException {
    InputController controller = new InputController();
    CommandContext ctx = new CommandContext();
    ctx.setOutput(new CapturingOutput());
    ctx.setCurrentState(GameState.IN_GAME);
    // TurnPhase is null by default — should skip phase validation

    ParsedCommand parsed = new ParsedCommand("show", List.of(), List.of("score"));
    // show is always valid
    controller.executeCommand(parsed, ctx);
  }

  // ── Stubs ─────────────────────────────────────────────────

  private static class FakeNetworkService extends NetworkService {
    boolean connected;
    boolean sendMoveCalled;
    String sendMoveResponse = "OK";
    IOException sendMoveException;

    @Override
    public synchronized boolean isConnected() {
      return connected;
    }

    @Override
    public synchronized String sendMove(String move) throws IOException {
      sendMoveCalled = true;
      if (sendMoveException != null) {
        throw sendMoveException;
      }
      return sendMoveResponse;
    }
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
