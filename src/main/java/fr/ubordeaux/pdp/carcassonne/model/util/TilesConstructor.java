package fr.ubordeaux.pdp.carcassonne.model.util;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import fr.ubordeaux.pdp.carcassonne.model.ITile;
import fr.ubordeaux.pdp.carcassonne.model.Tile;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;

/** Loads a tile deck from a JSON resource file and constructs the corresponding ITile objects. */
public class TilesConstructor implements ITilesConstructor {

  private ArrayList<ITile> tiles;

  private int nbTiles;

  /**
   * Builds and returns an ArrayList of ITile loaded from the given JSON resource path.
   *
   * @param jsonPathName the classpath-relative path to the JSON deck file
   * @return list of tiles described by the JSON file
   * @throws IOException if the JSON file cannot be read or parsed
   */
  @Override
  public ArrayList<ITile> loadTilesFromJson(String jsonPathName) throws IOException {

    tiles = new ArrayList<>();

    ObjectMapper mapper = new ObjectMapper();

    InputStream path = getClass().getClassLoader().getResourceAsStream(jsonPathName);

    JsonNode root = mapper.readTree(path);

    this.nbTiles = root.get("total_tiles").asInt();

    JsonNode deck = root.get("deck");
    for (JsonNode card : deck) {
      String code = card.get("code").asText();
      int quantity = card.get("quantity").asInt();

      tileCreator(quantity, code);
    }

    return tiles;
  }

  /**
   * Creates n copies of the tile with the given encoding and adds them to the tile list.
   *
   * @param n the number of copies to create
   * @param encoding the tile encoding string
   */
  private void tileCreator(int n, String encoding) {
    for (int i = 0; i < n; i++) {
      tiles.add(new Tile(encoding));
    }
  }

  /** Returns the total number of tiles declared in the last loaded JSON deck. */
  @Override
  public int getNbTiles() {
    return nbTiles;
  }
}
