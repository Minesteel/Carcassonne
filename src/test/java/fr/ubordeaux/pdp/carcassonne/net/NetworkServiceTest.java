package fr.ubordeaux.pdp.carcassonne.net;

import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.junit.jupiter.api.Test;

/** Test cases for NetworkService. */
@SuppressWarnings("checkstyle:MissingJavadocType")
public class NetworkServiceTest {

  @Test
  void testNetworkServiceInstantiation() {
    NetworkService service = new NetworkService();
    assertNotNull(service);
  }
}
