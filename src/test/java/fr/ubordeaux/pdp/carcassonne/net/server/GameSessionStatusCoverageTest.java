package fr.ubordeaux.pdp.carcassonne.net.server;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.junit.jupiter.api.Test;

@SuppressWarnings({ "checkstyle:MissingJavadocType", "checkstyle:MagicNumber" })
class GameSessionStatusCoverageTest {

  @Test
  void allValuesExist() {
    assertEquals(4, GameSessionStatus.values().length);
  }

  @Test
  void valueOfWaiting() {
    assertEquals(GameSessionStatus.WAITING, GameSessionStatus.valueOf("WAITING"));
  }

  @Test
  void valueOfInProgress() {
    assertEquals(GameSessionStatus.IN_PROGRESS, GameSessionStatus.valueOf("IN_PROGRESS"));
  }

  @Test
  void valueOfFinished() {
    assertEquals(GameSessionStatus.FINISHED, GameSessionStatus.valueOf("FINISHED"));
  }

  @Test
  void valueOfCancelled() {
    assertEquals(GameSessionStatus.CANCELLED, GameSessionStatus.valueOf("CANCELLED"));
  }

  @Test
  void toStringNotNull() {
    for (GameSessionStatus s : GameSessionStatus.values()) {
      assertNotNull(s.toString());
    }
  }
}
