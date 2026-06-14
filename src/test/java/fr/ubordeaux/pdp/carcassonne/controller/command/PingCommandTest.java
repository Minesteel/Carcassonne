package fr.ubordeaux.pdp.carcassonne.controller.command;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import fr.ubordeaux.pdp.carcassonne.net.NetworkService;
import fr.ubordeaux.pdp.carcassonne.view.cli.NetworkCLI;
import java.io.IOException;
import org.junit.jupiter.api.Test;

/** Test cases for PingCommand. */
@SuppressWarnings({"checkstyle:MissingJavadocType", "checkstyle:AbbreviationAsWordInName"})
public class PingCommandTest {

  @Test
  void executeShouldThrowWhenServiceMissing() {
    PingCommand command = new PingCommand(null, new FakeNetworkCLI());

    CommandException ex =
        assertThrows(CommandException.class, () -> command.execute(new CommandContext()));

    assertEquals("Network service is not available.", ex.getMessage());
  }

  @Test
  void executeShouldThrowWhenNotConnected() {
    FakeNetworkService service = new FakeNetworkService();
    service.connected = false;
    PingCommand command = new PingCommand(service, new FakeNetworkCLI());

    CommandException ex =
        assertThrows(CommandException.class, () -> command.execute(new CommandContext()));

    assertEquals("Not connected to a server. Use 'join' first.", ex.getMessage());
  }

  @Test
  void executeShouldDisplayPingResponse() throws Exception {
    FakeNetworkService service = new FakeNetworkService();
    service.connected = true;
    service.pingResponse = "PONG TIME=12ms";
    FakeNetworkCLI cli = new FakeNetworkCLI();
    PingCommand command = new PingCommand(service, cli);

    command.execute(new CommandContext());

    assertEquals("PONG TIME=12ms", cli.lastPingResponse);
  }

  @Test
  void executeShouldWrapPingIOException() {
    FakeNetworkService service = new FakeNetworkService();
    service.connected = true;
    service.pingException = new IOException("timeout");
    PingCommand command = new PingCommand(service, new FakeNetworkCLI());

    CommandException ex =
        assertThrows(CommandException.class, () -> command.execute(new CommandContext()));

    assertEquals("Ping failed: timeout", ex.getMessage());
  }

  private static class FakeNetworkService extends NetworkService {
    private boolean connected;
    private String pingResponse = "PONG TIME=1ms";
    private IOException pingException;

    @Override
    public synchronized boolean isConnected() {
      return connected;
    }

    @Override
    public synchronized String ping() throws IOException {
      if (pingException != null) {
        throw pingException;
      }
      return pingResponse;
    }
  }

  private static class FakeNetworkCLI extends NetworkCLI {
    private String lastPingResponse;

    @Override
    public void displayPingResponse(String response) {
      this.lastPingResponse = response;
    }
  }
}
