package fr.ubordeaux.pdp.carcassonne.model.game;

import fr.ubordeaux.pdp.carcassonne.config.GameConfig;
import fr.ubordeaux.pdp.carcassonne.model.IBoard;
import fr.ubordeaux.pdp.carcassonne.model.IPlayer;
import fr.ubordeaux.pdp.carcassonne.util.GameLogger;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;

/** Saves the current game state to a JSON file. */
public class GameSaver {

  private FileWriter file;
  private GameConfig config;
  private int turnCounter = 0;
  private String message;
  private IBoard board = null;
  private ArrayList<IPlayer> players = null;

  public static final String FOLDER_NAME = "games_save/";
  public static final String DEFAULT_FILENAME = "last_save";
  public static final String EXTENTION = ".carcassonne";
  public static final String DEFAULT_FILEPATH = FOLDER_NAME + DEFAULT_FILENAME + EXTENTION;

  /**
   * Constructor of the GameSaver if the game wasn't restarted.
   *
   * @param config the game configuration
   * @param message must be "" for null message
   * @param turnCounter the number of turns played
   * @param board the current board state
   * @param players the list of players
   * @throws IOException if an I/O error occurs during saving
   */
  public GameSaver(
      GameConfig config, String message, int turnCounter, IBoard board, ArrayList<IPlayer> players)
      throws IOException {
    this.config = config;
    this.message = message;
    this.turnCounter = turnCounter;
    this.board = board;
    this.players = players;
    main();
  }

  private void main() {
    // check if the filepath contain folder "games_save" and crop it
    String tmp = config.getSaveFilePath();
    int index = tmp.indexOf(FOLDER_NAME);
    if (index != -1) {
      config.setSaveFilePath(tmp.substring(index));
    }

    GameLogger.debug("GameSaver", "Save file path: " + config.getSaveFilePath());

    try {
      if (createFile(config.getSaveFilePath()) == false) {
        config.setSaveFilePath(DEFAULT_FILEPATH);
        createFile(DEFAULT_FILEPATH);
      }

      addMessage(); // possibility to add a message, to comment our games
      addSettings();
      addGameState();
      addHistory();
      closeFile();
    } catch (IOException e) {
      GameLogger.error("GameSaver", "Save error", e);
    }
  }

  /**
   * Closes the open file.
   *
   * @throws IOException if an I/O error occurs
   */
  private void closeFile() throws IOException {
    this.file.close();
  }

  /** Adds tiles placed history of the played game in the save file. */
  private void addHistory() {
    try {
      this.file.write("[history]\n");

      this.file.write(1 + ": ");
      this.file.write(this.board.getTilesHistory().get(0) + ";");
      this.file.write("\n");

      final int length = Math.min(
          Math.min(this.board.getMovesHistory().size(), this.board.getTilesHistory().size()),
          this.board.getMeeplesHistory().size());
      for (int i = 1; i < Math.min(this.turnCounter, length); i++) {
        this.file.write((i + 1) + ": ");
        this.file.write(this.board.getTilesHistory().get(i) + ";");
        this.file.write(this.board.getMovesHistory().get(i) + ";");
        this.file.write(this.board.getMeeplesHistory().get(i));
        this.file.write("\n");
      }

      this.file.write("|");
    } catch (IOException e) {
      GameLogger.error("GameSaver", "Save error: History", e);
    }
  }

  /** Adds state of the played game in the save file. */
  private void addGameState() {
    try {
      this.file.write("[game]\n");
      this.file.write("players:");
      int i = 1;
      for (IPlayer p : players) {
        this.file.write(p.getUserName());
        if (players.size() > i) {
          this.file.write(";");
        }
        i++;
      }
      this.file.write("\nturnPlayed:" + this.turnCounter + "\n");

      if (config.isBlitzMode()) {
        // BlitzMode not yet implemented
      }

      this.file.write("|\n");
    } catch (IOException e) {
      GameLogger.error("GameSaver", "Save error: Game State", e);
    }
  }

  /** Adds parameters of the played game in the save file. */
  private void addSettings() {
    try {
      this.file.write("[settings]\n");
      this.file.write("saveFilePath:" + config.getSaveFilePath() + ";\n");
      this.file.write("seed:" + config.getSeed() + ";\n");
      this.file.write("verbose:" + config.isVerbose() + ";\n");
      this.file.write("debug:" + config.isDebug() + ";\n");
      this.file.write("guiMode:" + config.isGuiMode() + ";\n");
      this.file.write("blitzMode:" + config.isBlitzMode() + ";\n");
      this.file.write("blitzTimeMinutes:" + config.getBlitzTimeMinutes() + ";\n");
      this.file.write("contestMode:" + config.isContestMode() + ";\n");
      this.file.write("shuffleAlgorithm:" + config.getShuffleAlgorithm() + ";\n");
      this.file.write("numberOfPlayers:" + config.getNumberOfPlayers() + ";\n");
      this.file.write("riverMode:" + config.isRiverMode() + ";\n");
      this.file.write("pathOfDeck:" + config.getPathOfDeck() + ";\n");
      this.file.write("aiStrategies:");
      // for (Map.Entry<Integer, String> entry : config.getAiStrategies().entrySet())
      // {
      // this.file.write(entry.getKey() + ":" + entry.getValue() + ";");
      // }
      this.file.write("\n");
      this.file.write("|\n");
    } catch (IOException e) {
      GameLogger.error("GameSaver", "Save error: Settings", e);
    }
  }

  /**
   * Adds a message if given.
   */
  private void addMessage() {
    try {
      if (this.message.length() > 0) {
        this.file.write("{\n");
        this.file.write("  " + this.message + "\n");
        this.file.write("}\n");
      }
    } catch (IOException e) {
      GameLogger.error("GameSaver", "Save error: Message", e);
    }
  }

  /**
   * Creates a WriterFile if the saveFilePath is correct, else corrects it.
   *
   * @param saveFilePath the file path for saving
   * @return whether the creation was successful
   * @throws IOException if an I/O error occurs
   */
  private boolean createFile(String saveFilePath) throws IOException {
    // Name is correct
    if (isValidName(saveFilePath)) {
      createFolderIfNeeded(saveFilePath);
      this.file = new FileWriter(saveFilePath);
      config.setSaveFilePath(saveFilePath);
      return true;
    }
    // incorrect name

    // Folder problem
    String fullName = saveFilePath;

    if (saveFilePath.startsWith(FOLDER_NAME)) {
      createFolderIfNeeded(saveFilePath);
      fullName = fullName.substring(FOLDER_NAME.length());
    } else {
      fullName = fullName.substring(fullName.lastIndexOf("/"));
    }

    GameLogger.debug("GameSaver", "Resolving filename: " + fullName);

    // Extention problem
    int dotIndex = fullName.lastIndexOf('.');
    if (dotIndex != -1) {
      fullName = fullName.substring(0, dotIndex); // remove .carcassonne or other extension
    }

    if (fullName.length() <= 0) {
      return false; // if no name gived
    }

    GameLogger.debug("GameSaver", "Final filename: " + fullName);
    config.setSaveFilePath(FOLDER_NAME + fullName + EXTENTION);
    this.file = new FileWriter(FOLDER_NAME + fullName + EXTENTION);
    return true;
  }

  /**
   * Creates a folder in games_save if needed for a file creation.
   *
   * @param fileName the file name that may require a parent folder
   */
  private void createFolderIfNeeded(String fileName) {
    File tmpFile = new File(fileName);
    File parentDir = tmpFile.getParentFile();
    if (parentDir != null && !parentDir.exists()) {
      parentDir.mkdirs();
    }
  }

  /**
   * Checks if a path of a game save is valid.
   *
   * @param saveFilePath the path to validate
   * @return true if the path is valid
   */
  public static boolean isValidName(String saveFilePath) {
    return saveFilePath.startsWith("games_save/") && saveFilePath.endsWith(".json");
  }
}
