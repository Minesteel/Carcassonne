package fr.ubordeaux.pdp.carcassonne.model.game;

import fr.ubordeaux.pdp.carcassonne.config.GameConfig;
import fr.ubordeaux.pdp.carcassonne.model.GameEngine;
import fr.ubordeaux.pdp.carcassonne.model.Move;
import fr.ubordeaux.pdp.carcassonne.model.TileSegment;
import fr.ubordeaux.pdp.carcassonne.util.GameLogger;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Loads a saved game from a Carcassonne save file. */
public class GameLoader {
  private List<String> lines;
  private int linesIndex = 0;
  private int columnIndex = 0;
  // [config]
  private GameConfig config;
  // [game]
  private int turnPlayed = 0;
  private List<String> playerNames = new ArrayList<String>();

  // private GameEngine gameEngine;

  /** Creates a loader that parses the save file and restores the game into the given engine. */
  public GameLoader(String saveFilePath, GameEngine engine) {
    try {
      this.lines = Files.readAllLines(Paths.get(saveFilePath));

      if (!parseSettings()) {
        GameLogger.error("GameLoader", "Can't load the file: " + saveFilePath + ", Settings error");
      }
      engine.newEngine(config);

      if (!parseGameState()) {
        GameLogger.error(
            "GameLoader", "Can't load the file: " + saveFilePath + ", Game state error");
      }

      engine.newGame(playerNames);

      GameLogger.debug(
          "GameLoader",
          "start history " + linesIndex + " " + columnIndex + " " + lines.get(linesIndex));
      if (!parseHistory(engine)) {
        GameLogger.error(
            "GameLoader", "Can't load the file: " + saveFilePath + ", Game History error");
      }

    } catch (IOException e) {
      GameLogger.error("GameLoader", "Failed to load save file: " + saveFilePath, e);
    }
  }

  private boolean parseSettings() {
    /*
     * && columnIndex < 50
     * && linesIndex < 50
     */
    skipComs();
    while (lines.get(linesIndex).charAt(columnIndex) != '[') {
      if (endOfFile()) {
        GameLogger.error("GameLoader", "No settings found in the save file");
        return false;
      }
      if (lines.get(linesIndex).length() <= columnIndex + 1) {
        if (!skipLine()) {
          return false;
        }
      } else {
        nextChar();
      }
    }
    // skip the [settings] line
    if (lines.get(linesIndex).charAt(columnIndex) == '[') {
      if (!skipLine()) {
        return false;
      }
    }
    String saveFilePath = "games_save/last_save.carcassonne";
    int seed = -1;
    boolean verbose = false;
    boolean debug = false;
    boolean guiMode = false;
    boolean blitzMode = false;
    int blitzTimeMinutes = 30;
    boolean contestMode = false;
    String shuffleAlgorithm = "fisher-yates";
    int numberOfPlayers = 2;
    boolean riverMode = false;
    String pathOfDeck = "json/basic_deck.json";
    Map<Integer, String> aiStrategies = new HashMap<>();

    skipComs();

    for (; linesIndex < lines.size() && !lines.get(linesIndex).startsWith("|"); linesIndex++) {
      String line = lines.get(linesIndex).trim();
      skipComs();

      // Check if the line contain : else skip it
      int colonIndex = line.indexOf(':');
      if (colonIndex == -1) {
        continue;
      }

      String key = line.substring(0, colonIndex).trim();
      String value = line.substring(colonIndex + 1).replace(";", "").trim();

      switch (key) {
        case "saveFilePath":
          saveFilePath = value;
          break;
        case "seed":
          seed = Integer.parseInt(value);
          break;
        case "verbose":
          verbose = Boolean.parseBoolean(value);
          break;
        case "debug":
          debug = Boolean.parseBoolean(value);
          break;
        case "guiMode":
          guiMode = Boolean.parseBoolean(value);
          break;
        case "blitzMode":
          blitzMode = Boolean.parseBoolean(value);
          break;
        case "blitzTimeMinutes":
          blitzTimeMinutes = Integer.parseInt(value);
          break;
        case "contestMode":
          contestMode = Boolean.parseBoolean(value);
          break;
        case "shuffleAlgorithm":
          shuffleAlgorithm = value;
          break;
        case "numberOfPlayers":
          numberOfPlayers = Integer.parseInt(value);
          break;
        case "riverMode":
          riverMode = Boolean.parseBoolean(value);
          break;
        case "pathOfDeck":
          pathOfDeck = value;
          break;
        case "aiStrategy":
          // String[] parts = value.split("=");
          // if (parts.length == 2) {
          // int playerId = Integer.parseInt(parts[0].trim());
          // String strategy = parts[1].trim();
          // aiStrategies.put(playerId, strategy);
          // }
          break;
        default:
          break;
      }
      if (endOfFile()) {
        GameLogger.error("GameLoader", "No settings found in the save file");
        return false;
      }
    }

    this.config = new GameConfig.Builder()
        .saveFilePath(saveFilePath)
        .seed(seed)
        .verbose(verbose)
        .debug(debug)
        .guiMode(guiMode)
        .blitzMode(blitzMode)
        .blitzTimeMinutes(blitzTimeMinutes)
        .contestMode(contestMode)
        .shuffleAlgorithm(shuffleAlgorithm)
        .numberOfPlayers(numberOfPlayers)
        .riverMode(riverMode)
        .pathOfDeck(pathOfDeck)
        .aiStrategies(aiStrategies)
        .build();
    return true;
  }

  private boolean parseGameState() {
    while (!endOfFile() && lines.get(linesIndex).charAt(columnIndex) != '[') {
      if (endOfFile()) {
        GameLogger.error("GameLoader", "No game state found in the save file");
        return false;
      }
      if (lines.get(linesIndex).length() <= columnIndex + 1) {
        if (!skipLine()) {
          return false;
        }
      } else {
        nextChar();
      }
    }
    skipComs();
    // skip the [game] line
    if (lines.get(linesIndex).charAt(columnIndex) == '[') {
      if (!skipLine()) {
        return false;
      }
    }

    skipComs();

    for (; linesIndex < lines.size() && !lines.get(linesIndex).startsWith("|"); linesIndex++) {
      String line = lines.get(linesIndex).trim();
      skipComs();

      // Check if the line contain : else skip it
      int colonIndex = line.indexOf(':');
      if (colonIndex == -1) {
        continue;
      }

      String key = line.substring(0, colonIndex).trim();
      String value = line.substring(colonIndex + 1);

      switch (key) {
        case "players":
          for (String playerName : value.split(";")) {
            this.playerNames.add(playerName);
          }
          break;
        case "turnPlayed":
          this.turnPlayed = Integer.parseInt(value);
          break;
        default:
          break;
      }
    }
    return true;
  }

  private boolean parseHistory(GameEngine engine) {
    skipComs();
    while (!endOfFile() && lines.get(linesIndex).charAt(columnIndex) != '[') {
      if (endOfFile()) {
        GameLogger.error("GameLoader", "No history found in the save file");
        return false;
      }
      if (lines.get(linesIndex).length() <= columnIndex + 1) {
        if (!skipLine()) {
          return false;
        }
      } else {
        nextChar();
      }
    }
    GameLogger.debug(
        "GameLoader", "ok " + linesIndex + " " + columnIndex + " " + lines.get(linesIndex));
    // skip the [game] line
    if (lines.get(linesIndex).charAt(columnIndex) == '[') {
      if (!skipLine()) {
        return false;
      }
    }

    // skip the first turnPlayed turns, because they are already played (by board
    // creation)
    if (!skipLine()) {
      return false;
    }
    GameLogger.debug(
        "GameLoader", "ok " + linesIndex + " " + columnIndex + " " + lines.get(linesIndex));

    for (; linesIndex < lines.size()
        && lines.get(linesIndex).charAt(columnIndex) != '['
        && !engine.isEndGame()
        && !lines.get(linesIndex).startsWith("|"); linesIndex++) {
      GameLogger.debug(
          "GameLoader", "ok " + linesIndex + " " + columnIndex + " " + lines.get(linesIndex));

      skipComs();

      engine.drawTile();

      String line = lines.get(linesIndex).trim();

      // divide a line
      String[] parts = line.split(";");
      if (parts.length != 3) {
        GameLogger.error("GameLoader", "Invalid history line format: " + line);
      }

      // create a move with parts[1]
      String[] moves = parts[1].split("-");
      Move move = new Move(
          (int) Integer.parseInt(moves[0].trim()),
          (int) Integer.parseInt(moves[1].trim()),
          (int) Integer.parseInt(moves[2].trim()));

      // place the tile by the Tile(parts[0]) and his move
      engine.placeTile(move, engine.getCurrentTile());

      if (!parts[2].trim().equals("-")) {
        String[] segment = parts[2].split("-");
        engine.placeMeeple(
            new TileSegment(
                (int) Integer.parseInt(segment[0]),
                (int) Integer.parseInt(segment[1]),
                (int) Integer.parseInt(segment[2])));
      }
    }
    return true;
  }

  /**
   * Skip the line, if isn't the end of file.
   *
   * @return if not end of file
   */
  private boolean skipLine() {
    if (!endOfFile()) {
      linesIndex++;
      columnIndex = 0;
      return true;
    }
    return false;
  }

  private void nextChar() {
    columnIndex++;
  }

  /**
   * Parse a commentary to skip it. Set columnIndex and linesIndex at the next place without
   * commentary.
   */
  private boolean skipComs() {
    if (linesIndex >= lines.size()) {
      return false;
    }

    // skip block commentary
    if (lines.get(linesIndex).startsWith("{")) {
      // while don't find the end of the block keep skipping
      while (lines.get(linesIndex).charAt(columnIndex) != '}') {
        // if the end of file is reach before the end of the block it's an error
        if (endOfFile()) {
          GameLogger.error("GameLoader", "End of file in parsing of a message");
          return false;
        }
        if (lines.get(linesIndex).length() <= columnIndex + 1) {
          if (!skipLine()) {
            return false;
          }
        } else {
          nextChar();
        }
      }
      if (!skipLine()) {
        return false;
      }
      skipComs(); // recursive call to skip other coms if they are after the block
      return true;
    }

    // skip line commentary
    if (lines.get(linesIndex).startsWith("#")) {
      if (!skipLine()) {
        return false;
      }
      skipComs();
      return true;
    }
    return true;
  }

  public GameConfig getConfig() {
    return this.config;
  }

  public int getColumnIndex() {
    return this.columnIndex;
  }

  public int getLinesIndex() {
    return this.linesIndex;
  }

  private boolean endOfFile() {
    return this.linesIndex >= this.lines.size();
  }

  public int getTurnPlayed() {
    return this.turnPlayed;
  }
}
