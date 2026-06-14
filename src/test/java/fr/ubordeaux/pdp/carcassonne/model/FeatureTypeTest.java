package fr.ubordeaux.pdp.carcassonne.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import fr.ubordeaux.pdp.carcassonne.config.GameConfig;
import java.io.IOException;
import java.util.Arrays;
import org.junit.jupiter.api.Test;

@SuppressWarnings({"checkstyle:MissingJavadocType", "checkstyle:MagicNumber"})
class FeatureTypeTest {

  @Test
  void testAllValues() {
    assertEquals(5, FeatureType.values().length);
  }

  @Test
  void testEnumConstants() {
    assertNotNull(FeatureType.CITY);
    assertNotNull(FeatureType.ROAD);
    assertNotNull(FeatureType.MONASTERY);
    assertNotNull(FeatureType.FIELD);
    assertNotNull(FeatureType.STREAM);
  }

  @Test
  void testGetFeatureTypeCity() throws IOException {
    GameConfig config = new GameConfig.Builder().seed(42).build();
    GameEngine engine = new GameEngine(config);
    engine.newGame(Arrays.asList("A", "B"));
    // The starting tile has at least one CITY, ROAD, or FIELD side
    ITile startTile = engine.getTiles().getFirst();
    // Check all 4 sides
    for (int side = 0; side < 4; side++) {
      FeatureType ft = FeatureType.getFeatureType(startTile, side);
      assertNotNull(ft);
    }
  }

  @Test
  void testGetFeatureTypeMonasterySpecialSide() throws IOException {
    GameConfig config = new GameConfig.Builder().seed(42).build();
    GameEngine engine = new GameEngine(config);
    engine.newGame(Arrays.asList("A", "B"));
    // Find a tile with monastery
    for (ITile tile : engine.getTiles()) {
      if (tile.hasMonastery()) {
        assertEquals(FeatureType.MONASTERY, FeatureType.getFeatureType(tile, 4));
        return;
      }
    }
    // If no monastery tile found, that's OK
  }

  @Test
  void testValueOf() {
    assertEquals(FeatureType.CITY, FeatureType.valueOf("CITY"));
    assertEquals(FeatureType.ROAD, FeatureType.valueOf("ROAD"));
    assertEquals(FeatureType.MONASTERY, FeatureType.valueOf("MONASTERY"));
    assertEquals(FeatureType.FIELD, FeatureType.valueOf("FIELD"));
    assertEquals(FeatureType.STREAM, FeatureType.valueOf("STREAM"));
  }
}
