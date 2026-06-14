package fr.ubordeaux.pdp.carcassonne.controller.command;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import fr.ubordeaux.pdp.carcassonne.model.GameState;
import fr.ubordeaux.pdp.carcassonne.model.TurnPhase;
import fr.ubordeaux.pdp.carcassonne.net.NetworkService;
import fr.ubordeaux.pdp.carcassonne.net.ServerInfo;
import fr.ubordeaux.pdp.carcassonne.view.cli.NetworkCLI;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

@SuppressWarnings({
  "checkstyle:MissingJavadocType",
  "checkstyle:MagicNumber",
  "checkstyle:AbbreviationAsWordInName"
})
class ServerCommandExtendedTest {

  @Test
  void testGetName() {
    ServerCommand cmd = new ServerCommand(new StubCLI(), new StubService());
    assertEquals("server", cmd.getName());
  }

  @Test
  void testGetHelp() {
    ServerCommand cmd = new ServerCommand(new StubCLI(), new StubService());
    String help = cmd.getHelp();
    assertNotNull(help);
    assertTrue(help.contains("server"));
    assertTrue(help.contains("list"));
    assertTrue(help.contains("start"));
    assertTrue(help.contains("stop"));
  }

  @Test
  void testIsValidInState() {
    ServerCommand cmd = new ServerCommand(new StubCLI(), new StubService());
    assertTrue(cmd.isValidInState(GameState.INIT));
    assertTrue(cmd.isValidInState(GameState.IN_GAME));
    assertTrue(cmd.isValidInState(GameState.GAME_OVER));
  }

  @Test
  void testIsValidInPhase() {
    ServerCommand cmd = new ServerCommand(new StubCLI(), new StubService());
    assertTrue(cmd.isValidInPhase(TurnPhase.AWAIT_DRAW));
    assertTrue(cmd.isValidInPhase(TurnPhase.AWAIT_PLACE));
    assertTrue(cmd.isValidInPhase(TurnPhase.AWAIT_MEEPLE));
  }

  @Test
  void testStartWithPortZero() {
    ServerCommand cmd = new ServerCommand(new StubCLI(), new StubService());
    assertThrows(CommandException.class, () -> cmd.execute(ctx("start", "0")));
  }

  @Test
  void testStartWithPortTooHigh() {
    ServerCommand cmd = new ServerCommand(new StubCLI(), new StubService());
    assertThrows(CommandException.class, () -> cmd.execute(ctx("start", "70000")));
  }

  @Test
  void testStartWithNegativePort() {
    ServerCommand cmd = new ServerCommand(new StubCLI(), new StubService());
    assertThrows(CommandException.class, () -> cmd.execute(ctx("start", "-1")));
  }

  @Test
  void testStartIOExceptionNoCause() throws CommandException {
    StubService svc = new StubService();
    svc.startException = new IOException("bind failed");
    StubCLI cli = new StubCLI();
    ServerCommand cmd = new ServerCommand(cli, svc);
    cmd.execute(ctx("start"));
    assertTrue(cli.errorMsg.contains("bind failed"));
  }

  @Test
  void testStartIOExceptionWithCause() throws CommandException {
    IOException cause = new IOException("Address already in use");
    StubService svc = new StubService();
    svc.startException = new IOException("bind failed", cause);
    StubCLI cli = new StubCLI();
    ServerCommand cmd = new ServerCommand(cli, svc);
    cmd.execute(ctx("start"));
    assertTrue(cli.errorMsg.contains("bind failed"));
    assertTrue(cli.errorMsg.contains("Address already in use"));
  }

  @Test
  void testStartIOExceptionWithCauseNullMessage() throws CommandException {
    Throwable cause = new Throwable((String) null);
    StubService svc = new StubService();
    svc.startException = new IOException("bind failed", cause);
    StubCLI cli = new StubCLI();
    ServerCommand cmd = new ServerCommand(cli, svc);
    cmd.execute(ctx("start"));
    assertTrue(cli.errorMsg.contains("bind failed"));
    // Should NOT contain extra cause info since cause message is null
  }

  @Test
  void testStartIOExceptionWithCauseBlankMessage() throws CommandException {
    Throwable cause = new Throwable("  ");
    StubService svc = new StubService();
    svc.startException = new IOException("bind failed", cause);
    StubCLI cli = new StubCLI();
    ServerCommand cmd = new ServerCommand(cli, svc);
    cmd.execute(ctx("start"));
    assertTrue(cli.errorMsg.contains("bind failed"));
  }

  private static CommandContext ctx(String... args) {
    CommandContext context = new CommandContext();
    context.setParsedCommand(new ParsedCommand("server", List.of(), List.of(args)));
    return context;
  }

  static class StubService extends NetworkService {
    IOException startException;

    @Override
    public List<ServerInfo> listServers() {
      return new ArrayList<>();
    }

    @Override
    public void startServer(int tcpPort) throws IOException {
      if (startException != null) {
        throw startException;
      }
    }

    @Override
    public void stopServer() {}
  }

  static class StubCLI extends NetworkCLI {
    String errorMsg;

    @Override
    public void displaySearchStarted() {}

    @Override
    public void displayServers(List<ServerInfo> servers) {}

    @Override
    public void displayServerStarted(int udpPort, int tcpPort) {}

    @Override
    public void displayServerStopped() {}

    @Override
    public void displayServerAlreadyRunning() {}

    @Override
    public void displayNoServerRunning() {}

    @Override
    public void displayServerStartError(String error) {
      errorMsg = error;
    }
  }
}
