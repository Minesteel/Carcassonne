package fr.ubordeaux.pdp.carcassonne.net.server;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.junit.jupiter.api.Test;

@SuppressWarnings({ "checkstyle:MissingJavadocType", "checkstyle:MagicNumber" })
class PlayerStatusCoverageTest {

  @Test
  void allValuesExist() {
    assertEquals(4, PlayerStatus.values().length);
  }

  @Test
  void valueOfIdle() {
    assertEquals(PlayerStatus.IDLE, PlayerStatus.valueOf("IDLE"));
  }

  @Test
  void valueOfAway() {
    assertEquals(PlayerStatus.AWAY, PlayerStatus.valueOf("AWAY"));
  }

  @Test
  void valueOfWaitGame() {
    assertEquals(PlayerStatus.WAIT_GAME, PlayerStatus.valueOf("WAIT_GAME"));
  }

  @Test
  void valueOfInGame() {
    assertEquals(PlayerStatus.IN_GAME, PlayerStatus.valueOf("IN_GAME"));
  }

  @Test
  void toStringNotNull() {
    for (PlayerStatus s : PlayerStatus.values()) {
      assertNotNull(s.toString());
    }
  }
}
