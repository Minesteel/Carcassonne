package fr.ubordeaux.pdp.carcassonne.view.cli;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import fr.ubordeaux.pdp.carcassonne.net.ServerInfo;
import fr.ubordeaux.pdp.carcassonne.net.protocol.Message;
import fr.ubordeaux.pdp.carcassonne.net.protocol.MessageType;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

@SuppressWarnings({"checkstyle:MissingJavadocType", "checkstyle:AbbreviationAsWordInName"})
public class NetworkCLITest {

  private ByteArrayOutputStream outBaos;
  private ByteArrayOutputStream errBaos;
  private PrintStream originalOut;
  private PrintStream originalErr;
  private NetworkCLI cli;

  @BeforeEach
  void setUp() {
    outBaos = new ByteArrayOutputStream();
    errBaos = new ByteArrayOutputStream();
    originalOut = System.out;
    originalErr = System.err;
    System.setOut(new PrintStream(outBaos));
    System.setErr(new PrintStream(errBaos));
    cli = new NetworkCLI();
  }

  @AfterEach
  void tearDown() {
    System.setOut(originalOut);
    System.setErr(originalErr);
  }

  private String out() {
    return outBaos.toString();
  }

  private String err() {
    return errBaos.toString();
  }

  private ServerInfo makeServer(String name, String ip, int port) {
    Message msg = new Message(MessageType.SERVER_ANNOUNCE, name, port);
    return new ServerInfo(msg, ip);
  }

  @Test
  void testDisplayServersEmptyList() {
    cli.displayServers(Collections.emptyList());
    assertTrue(out().contains("No servers found."));
  }

  @Test
  void testDisplayServersNonEmptyShowsName() {
    cli.displayServers(List.of(makeServer("MyServer", "192.168.1.1", 12345)));
    assertTrue(out().contains("MyServer"));
  }

  @Test
  void testDisplayServersNonEmptyShowsIpAndPort() {
    cli.displayServers(List.of(makeServer("S", "10.0.0.1", 8080)));
    assertTrue(out().contains("10.0.0.1"));
    assertTrue(out().contains("8080"));
  }

  @Test
  void testDisplayServersMultipleShowsAll() {
    cli.displayServers(
        List.of(makeServer("Alpha", "1.1.1.1", 100), makeServer("Beta", "2.2.2.2", 200)));
    assertTrue(out().contains("Alpha"));
    assertTrue(out().contains("Beta"));
  }

  @Test
  void testDisplayServersIndexedFromOne() {
    cli.displayServers(List.of(makeServer("A", "1.1.1.1", 1), makeServer("B", "2.2.2.2", 2)));
    assertTrue(out().contains("1."));
    assertTrue(out().contains("2."));
    assertFalse(out().contains("0."));
  }

  @Test
  void testDisplayServerStarted() {
    cli.displayServerStarted(9000, 8000);
    assertTrue(out().contains("9000"));
    assertTrue(out().contains("8000"));
  }

  @Test
  void testDisplayServerStopped() {
    cli.displayServerStopped();
    assertTrue(out().contains("stopped"));
  }

  @Test
  void testDisplayServerAlreadyRunning() {
    cli.displayServerAlreadyRunning();
    assertTrue(out().contains("already running"));
  }

  @Test
  void testDisplayNoServerRunning() {
    cli.displayNoServerRunning();
    assertFalse(out().isBlank());
  }

  @Test
  void testDisplayServerStartErrorGoesToStderr() {
    cli.displayServerStartError("connection refused");
    assertTrue(err().contains("connection refused"));
    assertTrue(out().isBlank());
  }

  @Test
  void testDisplaySearchStarted() {
    cli.displaySearchStarted();
    assertTrue(out().contains("Searching"));
  }

  @Test
  void testDisplayJoinSuccess() {
    cli.displayJoinSuccess("192.168.0.1", 9999);
    assertTrue(out().contains("192.168.0.1"));
    assertTrue(out().contains("9999"));
  }

  @Test
  void testDisplayPingResponse() {
    cli.displayPingResponse("PONG from server");
    assertTrue(out().contains("PONG from server"));
  }

  @Test
  void testDisplayDisconnectedToLocal() {
    cli.displayDisconnectedToLocal();
    assertTrue(out().contains("Disconnected"));
  }

  @Test
  void testDisplayGoodbye() {
    cli.displayGoodbye();
    assertTrue(out().contains("Goodbye"));
  }
}
