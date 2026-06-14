package fr.ubordeaux.pdp.carcassonne.controller.command;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import fr.ubordeaux.pdp.carcassonne.net.NetworkService;
import fr.ubordeaux.pdp.carcassonne.net.ServerInfo;
import fr.ubordeaux.pdp.carcassonne.net.protocol.Message;
import fr.ubordeaux.pdp.carcassonne.net.protocol.MessageType;
import fr.ubordeaux.pdp.carcassonne.view.cli.NetworkCLI;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

/** Test cases for ServerCommand. */
@SuppressWarnings({"checkstyle:MissingJavadocType", "checkstyle:AbbreviationAsWordInName"})
public class ServerCommandTest {

  @Test
  void executeShouldThrowWhenNoSubcommand() {
    ServerCommand command = new ServerCommand(new FakeNetworkCLI(), new FakeNetworkService());

    CommandException ex =
        assertThrows(CommandException.class, () -> command.execute(contextWithArgs()));

    assertEquals("Usage: server [list|start|stop|status]", ex.getMessage());
  }

  @Test
  void executeListShouldDisplayResults() throws Exception {
    FakeNetworkService service = new FakeNetworkService();
    service.servers.add(serverInfo("Demo", 12345, "127.0.0.1"));
    FakeNetworkCLI cli = new FakeNetworkCLI();
    ServerCommand command = new ServerCommand(cli, service);

    command.execute(contextWithArgs("list"));

    assertTrue(cli.searchShown);
    assertEquals(1, cli.lastServers.size());
  }

  @Test
  void executeStartShouldStartServerAndDisplayPorts() throws Exception {
    FakeNetworkService service = new FakeNetworkService();
    FakeNetworkCLI cli = new FakeNetworkCLI();
    ServerCommand command = new ServerCommand(cli, service);

    command.execute(contextWithArgs("start", "2222"));

    assertEquals(2222, service.startedPort);
    assertTrue(cli.startedShown);
    assertEquals(2222, cli.lastTcpPort);
  }

  @Test
  void executeStartShouldRejectInvalidPort() {
    ServerCommand command = new ServerCommand(new FakeNetworkCLI(), new FakeNetworkService());

    CommandException ex =
        assertThrows(
            CommandException.class, () -> command.execute(contextWithArgs("start", "abc")));

    assertEquals("Invalid TCP port: abc", ex.getMessage());
  }

  @Test
  void executeStartShouldHandleAlreadyRunning() throws Exception {
    FakeNetworkService service = new FakeNetworkService();
    FakeNetworkCLI cli = new FakeNetworkCLI();
    ServerCommand command = new ServerCommand(cli, service);

    command.execute(contextWithArgs("start"));
    command.execute(contextWithArgs("start"));

    assertTrue(cli.alreadyRunningShown);
  }

  @Test
  void executeStopShouldDisplayNoServerWhenNotRunning() throws Exception {
    FakeNetworkCLI cli = new FakeNetworkCLI();
    ServerCommand command = new ServerCommand(cli, new FakeNetworkService());

    command.execute(contextWithArgs("stop"));

    assertTrue(cli.noServerShown);
  }

  @Test
  void executeStopShouldStopRunningServer() throws Exception {
    FakeNetworkService service = new FakeNetworkService();
    FakeNetworkCLI cli = new FakeNetworkCLI();
    ServerCommand command = new ServerCommand(cli, service);

    command.execute(contextWithArgs("start"));
    command.execute(contextWithArgs("stop"));

    assertTrue(service.stopCalled);
    assertTrue(cli.stoppedShown);
  }

  @Test
  void executeUnknownSubcommandShouldThrow() {
    ServerCommand command = new ServerCommand(new FakeNetworkCLI(), new FakeNetworkService());

    CommandException ex =
        assertThrows(CommandException.class, () -> command.execute(contextWithArgs("boom")));

    assertEquals("Unknown server command: boom", ex.getMessage());
  }

  private static CommandContext contextWithArgs(String... args) {
    CommandContext context = new CommandContext();
    context.setParsedCommand(new ParsedCommand("server", List.of(), List.of(args)));
    return context;
  }

  private static ServerInfo serverInfo(String name, int port, String ip) {
    Message message = new Message(MessageType.SERVER_ANNOUNCE, name, port);
    return new ServerInfo(message, ip);
  }

  private static class FakeNetworkService extends NetworkService {
    private final List<ServerInfo> servers = new ArrayList<>();
    private int startedPort = -1;
    private boolean stopCalled;

    @Override
    public List<ServerInfo> listServers() {
      return new ArrayList<>(servers);
    }

    @Override
    public void startServer(int tcpPort) throws IOException {
      startedPort = tcpPort;
    }

    @Override
    public void stopServer() {
      stopCalled = true;
    }
  }

  private static class FakeNetworkCLI extends NetworkCLI {
    private boolean searchShown;
    private boolean startedShown;
    private boolean stoppedShown;
    private boolean alreadyRunningShown;
    private boolean noServerShown;
    private int lastTcpPort;
    private List<ServerInfo> lastServers = new ArrayList<>();

    @Override
    public void displaySearchStarted() {
      searchShown = true;
    }

    @Override
    public void displayServers(List<ServerInfo> servers) {
      lastServers = new ArrayList<>(servers);
    }

    @Override
    public void displayServerStarted(int udpPort, int tcpPort) {
      startedShown = true;
      lastTcpPort = tcpPort;
    }

    @Override
    public void displayServerStopped() {
      stoppedShown = true;
    }

    @Override
    public void displayServerAlreadyRunning() {
      alreadyRunningShown = true;
    }

    @Override
    public void displayNoServerRunning() {
      noServerShown = true;
    }
  }
}
