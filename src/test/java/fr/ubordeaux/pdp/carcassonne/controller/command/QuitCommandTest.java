package fr.ubordeaux.pdp.carcassonne.controller.command;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import fr.ubordeaux.pdp.carcassonne.net.NetworkService;
import fr.ubordeaux.pdp.carcassonne.view.cli.NetworkCLI;
import java.io.IOException;
import org.junit.jupiter.api.Test;

/** Test cases for QuitCommand. */
@SuppressWarnings({"checkstyle:MissingJavadocType", "checkstyle:AbbreviationAsWordInName"})
public class QuitCommandTest {

  @Test
  void executeShouldDisconnectAndStayInCliWhenConnected() throws Exception {
    FakeNetworkService service = new FakeNetworkService();
    service.connected = true;
    FakeNetworkCLI cli = new FakeNetworkCLI();
    QuitCommand command = new QuitCommand(service, cli);

    command.execute(new CommandContext());

    assertTrue(service.disconnectCalled);
    assertTrue(cli.disconnectedShown);
    assertFalse(command.isExitRequested());
  }

  @Test
  void executeShouldThrowWhenDisconnectFails() {
    FakeNetworkService service = new FakeNetworkService();
    service.connected = true;
    service.disconnectException = new IOException("broken pipe");
    QuitCommand command = new QuitCommand(service, new FakeNetworkCLI());

    CommandException ex =
        assertThrows(CommandException.class, () -> command.execute(new CommandContext()));

    assertEquals("Failed to disconnect from server: broken pipe", ex.getMessage());
  }

  @Test
  void executeShouldStopServerAndExitWhenNotConnected() throws Exception {
    FakeNetworkService service = new FakeNetworkService();
    service.connected = false;
    FakeNetworkCLI cli = new FakeNetworkCLI();
    QuitCommand command = new QuitCommand(service, cli);

    command.execute(new CommandContext());

    assertTrue(service.stopServerCalled);
    assertTrue(cli.goodbyeShown);
    assertTrue(command.isExitRequested());
  }

  private static class FakeNetworkService extends NetworkService {
    private boolean connected;
    private boolean disconnectCalled;
    private boolean stopServerCalled;
    private IOException disconnectException;

    @Override
    public synchronized boolean isConnected() {
      return connected;
    }

    @Override
    public synchronized void disconnect() throws IOException {
      disconnectCalled = true;
      if (disconnectException != null) {
        throw disconnectException;
      }
      connected = false;
    }

    @Override
    public void stopServer() {
      stopServerCalled = true;
    }
  }

  private static class FakeNetworkCLI extends NetworkCLI {
    private boolean disconnectedShown;
    private boolean goodbyeShown;

    @Override
    public void displayDisconnectedToLocal() {
      disconnectedShown = true;
    }

    @Override
    public void displayGoodbye() {
      goodbyeShown = true;
    }
  }
}
