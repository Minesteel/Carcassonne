package fr.ubordeaux.pdp.carcassonne.model.util;

import static org.junit.jupiter.api.Assertions.assertEquals;

import fr.ubordeaux.pdp.carcassonne.model.ITile;
import java.io.IOException;
import java.util.ArrayList;
import org.junit.jupiter.api.Test;

@SuppressWarnings("checkstyle:MissingJavadocType")
public class TilesConstructorTest {

  @Test
  public void loadTilesFromJsonTest() throws IOException {
    ITilesConstructor c = new TilesConstructor();
    ArrayList<ITile> tiles = new ArrayList<>();

    /* Check if we build the totality of element from the json */
    tiles = c.loadTilesFromJson("json/river_deck.json");
    assertEquals(c.getNbTiles(), tiles.size());

    /* Check if the fun init the tiles and didn't save the previous */
    tiles = c.loadTilesFromJson("json/basic_deck.json");
    assertEquals(c.getNbTiles(), tiles.size());
  }
}
