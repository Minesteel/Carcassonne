package fr.ubordeaux.pdp.carcassonne.model.util;

import fr.ubordeaux.pdp.carcassonne.model.ITile;
import java.io.IOException;
import java.util.ArrayList;

/** Defines the contract for loading a tile deck from a JSON resource file. */
@SuppressWarnings("checkstyle:AbbreviationAsWordInName")
public interface ITilesConstructor {

  /**
   * Builds and returns an ArrayList of ITile loaded from the given JSON resource path.
   *
   * @param jsonPathName the classpath-relative path to the JSON deck file
   * @return list of tiles described by the JSON file
   * @throws IOException if the JSON file cannot be read or parsed
   */
  ArrayList<ITile> loadTilesFromJson(String jsonPathName) throws IOException;

  /**
   * Returns the number of tiles expected in the JSON file.
   *
   * @return the total tile count declared in the JSON deck
   */
  int getNbTiles();
}
