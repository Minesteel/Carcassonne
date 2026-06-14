package fr.ubordeaux.pdp.carcassonne.view.cli;

import static org.junit.jupiter.api.Assertions.assertTrue;

import fr.ubordeaux.pdp.carcassonne.net.ServerInfo;
import fr.ubordeaux.pdp.carcassonne.net.protocol.Message;
import fr.ubordeaux.pdp.carcassonne.net.protocol.MessageType;
import fr.ubordeaux.pdp.carcassonne.net.server.ServerStatusState;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

@SuppressWarnings({
  "checkstyle:MissingJavadocType",
  "checkstyle:MagicNumber",
  "checkstyle:AbbreviationAsWordInName"
})
class NetworkCLICoverageTest {

  private NetworkCLI cli;
  private ByteArrayOutputStream outContent;
  private PrintStream originalOut;

  @BeforeEach
  void setUp() {
    cli = new NetworkCLI();
    outContent = new ByteArrayOutputStream();
    originalOut = System.out;
    System.setOut(new PrintStream(outContent));
  }

  @AfterEach
  void tearDown() {
    System.setOut(originalOut);
  }

  @Test
  void displayServerStatusShowsAllFields() {
    ServerStatusState status = new ServerStatusState(true, 8080, 3, 1);
    cli.displayServerStatus(status);
    String output = outContent.toString();
    assertTrue(output.contains("Yes"));
    assertTrue(output.contains("8080"));
    assertTrue(output.contains("3"));
    assertTrue(output.contains("1"));
  }

  @Test
  void displayServerStatusWhenNotRunning() {
    ServerStatusState status = new ServerStatusState(false, 0, 0, 0);
    cli.displayServerStatus(status);
    String output = outContent.toString();
    assertTrue(output.contains("No"));
  }

  @Test
  void displayServersWithEmptyList() {
    cli.displayServers(new ArrayList<>());
    assertTrue(outContent.toString().contains("No servers found"));
  }

  @Test
  void displayServersWithServers() {
    List<ServerInfo> servers = new ArrayList<>();
    Message msg = new Message(MessageType.SERVER_ANNOUNCE, "TestServer", 8080);
    servers.add(new ServerInfo(msg, "192.168.1.1"));
    cli.displayServers(servers);
    String output = outContent.toString();
    assertTrue(output.contains("TestServer"));
    assertTrue(output.contains("192.168.1.1"));
  }

  @Test
  void displayServerStarted() {
    cli.displayServerStarted(5000, 6000);
    assertTrue(outContent.toString().contains("5000"));
    assertTrue(outContent.toString().contains("6000"));
  }

  @Test
  void displayServerStopped() {
    cli.displayServerStopped();
    assertTrue(outContent.toString().contains("stopped"));
  }

  @Test
  void displayServerAlreadyRunning() {
    cli.displayServerAlreadyRunning();
    assertTrue(outContent.toString().contains("already running"));
  }

  @Test
  void displayNoServerRunning() {
    cli.displayNoServerRunning();
    assertTrue(outContent.toString().contains("No server"));
  }

  @Test
  void displaySearchStarted() {
    cli.displaySearchStarted();
    assertTrue(outContent.toString().contains("Searching"));
  }

  @Test
  void displayJoinSuccess() {
    cli.displayJoinSuccess("localhost", 8080);
    assertTrue(outContent.toString().contains("localhost"));
    assertTrue(outContent.toString().contains("8080"));
  }

  @Test
  void displayPingResponse() {
    cli.displayPingResponse("pong: 42ms");
    assertTrue(outContent.toString().contains("pong: 42ms"));
  }

  @Test
  void displayDisconnectedToLocal() {
    cli.displayDisconnectedToLocal();
    assertTrue(outContent.toString().contains("Disconnected"));
  }

  @Test
  void displayGoodbye() {
    cli.displayGoodbye();
    assertTrue(outContent.toString().contains("Goodbye"));
  }

  @Test
  void displayServerStartError() {
    ByteArrayOutputStream errContent = new ByteArrayOutputStream();
    PrintStream originalErr = System.err;
    System.setErr(new PrintStream(errContent));
    cli.displayServerStartError("bind failed");
    System.setErr(originalErr);
    assertTrue(errContent.toString().contains("bind failed"));
  }
}
