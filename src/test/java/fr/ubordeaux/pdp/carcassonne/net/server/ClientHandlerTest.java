package fr.ubordeaux.pdp.carcassonne.net.server;

import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.junit.jupiter.api.Test;

/** Test cases for ClientHandler. */
@SuppressWarnings("checkstyle:MissingJavadocType")
public class ClientHandlerTest {

  @Test
  void testClientHandlerInstantiation() {
    assertNotNull(new ClientHandler());
  }
}
