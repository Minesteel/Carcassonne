package fr.ubordeaux.pdp.carcassonne.controller.command;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import fr.ubordeaux.pdp.carcassonne.net.NetworkConfig;
import fr.ubordeaux.pdp.carcassonne.net.NetworkService;
import fr.ubordeaux.pdp.carcassonne.view.cli.NetworkCLI;
import java.io.IOException;
import java.util.List;
import org.junit.jupiter.api.Test;

/** Test cases for JoinCommand. */
@SuppressWarnings({"checkstyle:MissingJavadocType", "checkstyle:AbbreviationAsWordInName"})
public class JoinCommandTest {

  @Test
  void executeShouldUseDefaultsWhenNoArgs() throws Exception {
    FakeNetworkService service = new FakeNetworkService();
    FakeNetworkCLI cli = new FakeNetworkCLI();
    JoinCommand command = new JoinCommand(service, cli);

    command.execute(contextWithArgs());

    assertEquals(NetworkConfig.DEFAULT_JOIN_HOST, service.lastHost);
    assertEquals(NetworkConfig.DEFAULT_JOIN_PORT, service.lastPort);
    assertEquals(NetworkConfig.DEFAULT_JOIN_HOST, cli.lastJoinHost);
    assertEquals(NetworkConfig.DEFAULT_JOIN_PORT, cli.lastJoinPort);
  }

  @Test
  void executeShouldParseHostAndPort() throws Exception {
    FakeNetworkService service = new FakeNetworkService();
    JoinCommand command = new JoinCommand(service, new FakeNetworkCLI());

    command.execute(contextWithArgs("192.168.1.12:2222"));

    assertEquals("192.168.1.12", service.lastHost);
    assertEquals(2222, service.lastPort);
  }

  @Test
  void executeShouldRejectTooManyArguments() {
    JoinCommand command = new JoinCommand(new FakeNetworkService(), new FakeNetworkCLI());

    CommandException ex =
        assertThrows(CommandException.class, () -> command.execute(contextWithArgs("a", "b")));

    assertEquals("Usage: join [IP[:PORT]]", ex.getMessage());
  }

  @Test
  void executeShouldRejectInvalidPort() {
    JoinCommand command = new JoinCommand(new FakeNetworkService(), new FakeNetworkCLI());

    CommandException ex =
        assertThrows(
            CommandException.class, () -> command.execute(contextWithArgs("localhost:abc")));

    assertEquals("Invalid port: abc", ex.getMessage());
  }

  @Test
  void executeShouldWrapIOException() {
    FakeNetworkService service = new FakeNetworkService();
    service.connectException = new IOException("connection refused");
    JoinCommand command = new JoinCommand(service, new FakeNetworkCLI());

    CommandException ex =
        assertThrows(
            CommandException.class, () -> command.execute(contextWithArgs("127.0.0.1:12345")));

    assertEquals("Failed to connect to 127.0.0.1:12345: connection refused", ex.getMessage());
  }

  private static CommandContext contextWithArgs(String... args) {
    CommandContext context = new CommandContext();
    context.setParsedCommand(new ParsedCommand("join", List.of(), List.of(args)));
    return context;
  }

  private static class FakeNetworkService extends NetworkService {
    private String lastHost;
    private int lastPort;
    private final boolean connected = true;
    private IOException connectException;

    @Override
    public synchronized void connect(String host, int port) throws IOException {
      if (connectException != null) {
        throw connectException;
      }
      this.lastHost = host;
      this.lastPort = port;
    }

    @Override
    public synchronized boolean isConnected() {
      return connected;
    }
  }

  private static class FakeNetworkCLI extends NetworkCLI {
    private String lastJoinHost;
    private int lastJoinPort;

    @Override
    public void displayJoinSuccess(String host, int port) {
      this.lastJoinHost = host;
      this.lastJoinPort = port;
    }
  }
}
