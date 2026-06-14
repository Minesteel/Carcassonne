package fr.ubordeaux.pdp.carcassonne.view.gui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

@SuppressWarnings({ "checkstyle:MissingJavadocType", "checkstyle:MagicNumber" })
class PlayerColorsCoverageTest {

  @Test
  void hexReturnsFirstColor() {
    assertEquals("#e06060", PlayerColors.hex(0));
  }

  @Test
  void hexReturnsSecondColor() {
    assertEquals("#6090e0", PlayerColors.hex(1));
  }

  @Test
  void hexWrapsAround() {
    // HEX has 8 entries, so index 8 should wrap to index 0
    assertEquals(PlayerColors.hex(0), PlayerColors.hex(8));
    assertEquals(PlayerColors.hex(1), PlayerColors.hex(9));
  }

  @Test
  void hexArrayHasEightEntries() {
    assertEquals(8, PlayerColors.HEX.length);
  }

  @Test
  void allHexAreValidFormat() {
    for (String hex : PlayerColors.HEX) {
      assertNotNull(hex);
      assertTrue(hex.startsWith("#"));
      assertEquals(7, hex.length());
    }
  }

  @Test
  void hexForAllEightPlayers() {
    for (int i = 0; i < 8; i++) {
      assertNotNull(PlayerColors.hex(i));
    }
  }

  @Test
  void hexLargeIndex() {
    // index 100 should wrap to 100 % 8 = 4
    assertEquals(PlayerColors.hex(4), PlayerColors.hex(100));
  }
}
