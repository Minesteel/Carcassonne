package fr.ubordeaux.pdp.carcassonne.net.server;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

@SuppressWarnings({ "checkstyle:MissingJavadocType", "checkstyle:MagicNumber" })
class ServerStatusStateCoverageTest {

  @Test
  void recordFieldsAccessible() {
    ServerStatusState state = new ServerStatusState(true, 8080, 3, 1);
    assertTrue(state.serverRunning());
    assertEquals(8080, state.listeningPort());
    assertEquals(3, state.connectedClients());
    assertEquals(1, state.activeGames());
  }

  @Test
  void recordNotRunning() {
    ServerStatusState state = new ServerStatusState(false, 0, 0, 0);
    assertFalse(state.serverRunning());
    assertEquals(0, state.listeningPort());
  }

  @Test
  void recordEquality() {
    ServerStatusState a = new ServerStatusState(true, 8080, 2, 1);
    ServerStatusState b = new ServerStatusState(true, 8080, 2, 1);
    assertEquals(a, b);
    assertEquals(a.hashCode(), b.hashCode());
  }

  @Test
  void recordToString() {
    ServerStatusState state = new ServerStatusState(true, 8080, 2, 1);
    String str = state.toString();
    assertTrue(str.contains("8080"));
  }
}
