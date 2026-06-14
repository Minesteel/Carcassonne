package fr.ubordeaux.pdp.carcassonne.config;

import fr.ubordeaux.pdp.carcassonne.model.util.Seed;
import fr.ubordeaux.pdp.carcassonne.net.server.NetworkServer;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** Configuration for a game session. */
public class GameConfig {

  private String saveFilePath;
  private int seed;
  private final boolean verbose;
  private final boolean debug;
  private final boolean guiMode;
  private final boolean blitzMode;
  private final int blitzTimeMinutes;
  private final boolean contestMode;
  private final String shuffleAlgorithm;
  private final int numberOfPlayers;
  private final boolean riverMode;
  private final String pathOfDeck;
  private final Map<Integer, String> aiStrategies;
  private final int aiTimeSeconds;
  private final String mctsSelection;
  private final List<String> playerNames;
  private NetworkServer networkServer;

  private GameConfig(Builder builder) {
    this.saveFilePath = builder.saveFilePath;
    this.seed = builder.seed;
    this.verbose = builder.verbose;
    this.debug = builder.debug;
    this.guiMode = builder.guiMode;
    this.blitzMode = builder.blitzMode;
    this.blitzTimeMinutes = builder.blitzTimeMinutes;
    this.contestMode = builder.contestMode;
    this.shuffleAlgorithm = builder.shuffleAlgorithm;
    this.numberOfPlayers = builder.numberOfPlayers;
    this.riverMode = builder.riverMode;
    this.pathOfDeck = builder.pathOfDeck;
    this.aiStrategies = builder.aiStrategies;
    this.aiTimeSeconds = builder.aiTimeSeconds;
    this.mctsSelection = normalizeMctsSelection(builder.mctsSelection);
    this.playerNames =
        builder.playerNames != null ? new ArrayList<>(builder.playerNames) : new ArrayList<>();
  }

  private static String normalizeMctsSelection(String selection) {
    if (selection == null || selection.isBlank()) {
      return "UCT";
    }
    return selection.trim().toUpperCase(Locale.ROOT);
  }

  public void setNetworkServer(NetworkServer networkServer) {
    this.networkServer = networkServer;
  }

  public NetworkServer getNetworkServer() {
    return networkServer;
  }

  /**
   * Get the save file path.
   *
   * @return The save file path, or null if not set
   */
  public String getSaveFilePath() {
    return saveFilePath;
  }

  /**
   * Get the random seed for game initialization.
   *
   * @return The seed value, or -1 if not set
   */
  public int getSeed() {
    return seed;
  }

  /**
   * Sets the random seed for game initialization.
   *
   * @param seed the new seed value
   * @return true if the seed is valid and was set, false otherwise
   */
  public boolean setSeed(int seed) {
    if (Seed.isValidSeed(seed)) {
      this.seed = seed;
      return true;
    }
    return false;
  }

  /**
   * Sets the save file path.
   *
   * @param saveFilePath the new save file path
   * @return true if the path was set successfully
   */
  public boolean setSaveFilePath(String saveFilePath) {
    this.saveFilePath = saveFilePath;
    return true;
  }

  /**
   * Check if verbose mode is enabled.
   *
   * @return true if verbose output is enabled
   */
  public boolean isVerbose() {
    return verbose;
  }

  /**
   * Check if debug mode is enabled.
   *
   * @return true if debug mode is enabled
   */
  public boolean isDebug() {
    return debug;
  }

  /**
   * Check if GUI mode is enabled.
   *
   * @return true if running in GUI mode, false for CLI
   */
  public boolean isGuiMode() {
    return guiMode;
  }

  /**
   * Check if blitz mode is enabled.
   *
   * @return true if blitz mode (timed game) is enabled
   */
  public boolean isBlitzMode() {
    return blitzMode;
  }

  /**
   * Get the blitz time limit in minutes.
   *
   * @return The time limit for blitz mode
   */
  public int getBlitzTimeMinutes() {
    return blitzTimeMinutes;
  }

  /**
   * Check if contest mode is enabled.
   *
   * @return true if contest mode is enabled
   */
  public boolean isContestMode() {
    return contestMode;
  }

  /**
   * Get the shuffle algorithm name.
   *
   * @return The name of the shuffle algorithm
   */
  public String getShuffleAlgorithm() {
    return shuffleAlgorithm;
  }

  /**
   * Get the number of players.
   *
   * @return The number of players in the game
   */
  public int getNumberOfPlayers() {
    return numberOfPlayers;
  }

  /**
   * Check if river mode is enabled.
   *
   * @return true if river expansion is included
   */
  public boolean isRiverMode() {
    return riverMode;
  }

  /**
   * Check if river mode is enabled.
   *
   * @return true if river expansion is included
   */
  public String getPathOfDeck() {
    return pathOfDeck;
  }

  /**
   * Get the AI strategy configured for a player.
   *
   * @param playerIndex Index of the player
   * @return Strategy name (for example "minimax"), or null if the player is human
   */
  public String getAiStrategy(int playerIndex) {
    return aiStrategies.get(playerIndex);
  }

  /**
   * Check whether a player is AI-controlled.
   *
   * @param playerIndex Index of the player
   * @return true if this player has an AI strategy configured
   */
  public boolean isAiPlayer(int playerIndex) {
    return aiStrategies.containsKey(playerIndex);
  }

  /**
   * Get the AI thinking time limit in seconds.
   *
   * @return The maximum number of seconds the AI search algorithm may run
   */
  public int getAiTimeSeconds() {
    return aiTimeSeconds;
  }

  /**
   * Get the configured MCTS selection strategy.
   *
   * @return the selection strategy name, normalized to upper case
   */
  public String getMctsSelection() {
    return mctsSelection;
  }

  /**
   * Get the configured player names.
   *
   * @return list of player names (may be empty if not configured)
   */
  public List<String> getPlayerNames() {
    return playerNames;
  }

  /** Builder for creating immutable {@link GameConfig} instances. */
  public static class Builder {
    private String saveFilePath = "games_save/lastSave.json";
    private int seed = -1;
    private boolean verbose = false;
    private boolean debug = false;
    private boolean guiMode = false;
    private boolean blitzMode = false;
    private int blitzTimeMinutes = 30;
    private boolean contestMode = false;
    private String shuffleAlgorithm = "fisher-yates";
    private int numberOfPlayers = 2;
    private boolean riverMode = false;
    private String pathOfDeck = "json/basic_deck.json";
    private Map<Integer, String> aiStrategies = new HashMap<>();
    private int aiTimeSeconds = 5;
    private String mctsSelection = "UCT";
    private List<String> playerNames = new ArrayList<>();

    /**
     * Set the save file path.
     *
     * @param saveFilePath Path to the save file
     * @return This builder for method chaining
     */
    public Builder saveFilePath(String saveFilePath) {
      this.saveFilePath = saveFilePath;
      return this;
    }

    /**
     * Set the random seed.
     *
     * @param seed Random seed for game initialization
     * @return This builder for method chaining
     */
    public Builder seed(int seed) {
      this.seed = seed;
      return this;
    }

    /**
     * Set verbose mode.
     *
     * @param verbose Whether to enable verbose output
     * @return This builder for method chaining
     */
    public Builder verbose(boolean verbose) {
      this.verbose = verbose;
      return this;
    }

    /**
     * Set debug mode.
     *
     * @param debug Whether to enable debug mode
     * @return This builder for method chaining
     */
    public Builder debug(boolean debug) {
      this.debug = debug;
      return this;
    }

    /**
     * Set GUI mode.
     *
     * @param guiMode Whether to run in GUI mode (true) or CLI mode (false)
     * @return This builder for method chaining
     */
    public Builder guiMode(boolean guiMode) {
      this.guiMode = guiMode;
      return this;
    }

    /**
     * Set blitz mode.
     *
     * @param blitzMode Whether to enable blitz (timed) mode
     * @return This builder for method chaining
     */
    public Builder blitzMode(boolean blitzMode) {
      this.blitzMode = blitzMode;
      return this;
    }

    /**
     * Set the blitz time limit.
     *
     * @param blitzTimeMinutes Time limit in minutes for blitz mode
     * @return This builder for method chaining
     */
    public Builder blitzTimeMinutes(int blitzTimeMinutes) {
      this.blitzTimeMinutes = blitzTimeMinutes;
      return this;
    }

    /**
     * Set contest mode.
     *
     * @param contestMode Whether to enable contest mode
     * @return This builder for method chaining
     */
    public Builder contestMode(boolean contestMode) {
      this.contestMode = contestMode;
      return this;
    }

    /**
     * Set the shuffle algorithm.
     *
     * @param shuffleAlgorithm Name of the shuffle algorithm to use
     * @return This builder for method chaining
     */
    public Builder shuffleAlgorithm(String shuffleAlgorithm) {
      this.shuffleAlgorithm = shuffleAlgorithm;
      return this;
    }

    /**
     * Set the number of players.
     *
     * @param numberOfPlayers Number of players in the game
     * @return This builder for method chaining
     */
    public Builder numberOfPlayers(int numberOfPlayers) {
      this.numberOfPlayers = numberOfPlayers;
      return this;
    }

    /**
     * Set river mode.
     *
     * @param riverMode Whether to include the river expansion
     * @return This builder for method chaining
     */
    public Builder riverMode(boolean riverMode) {
      this.riverMode = riverMode;
      return this;
    }

    /**
     * Set whose deck we will use.
     *
     * @param pathOfDeck Whether to include the different game than the basic
     * @return This builder for method chaining
     */
    public Builder pathOfDeck(String pathOfDeck) {
      this.pathOfDeck = pathOfDeck;
      return this;
    }

    /**
     * Set all the used ai player.
     *
     * @param aiStrategies the map of player index to AI strategy name
     * @return this builder for method chaining
     */
    public Builder aiStrategies(Map<Integer, String> aiStrategies) {
      this.aiStrategies = aiStrategies;
      return this;
    }

    /**
     * Set the AI thinking time limit.
     *
     * @param aiTimeSeconds maximum seconds the AI search algorithm may run per move
     * @return this builder for method chaining
     */
    public Builder aiTimeSeconds(int aiTimeSeconds) {
      this.aiTimeSeconds = aiTimeSeconds;
      return this;
    }

    /**
     * Set the MCTS selection strategy.
     *
     * @param mctsSelection the selection strategy to use, for example "UCT" or "ML"
     * @return this builder for method chaining
     */
    public Builder mctsSelection(String mctsSelection) {
      this.mctsSelection = mctsSelection;
      return this;
    }

    /**
     * Set the player names.
     *
     * @param playerNames list of player names indexed by player position
     * @return this builder for method chaining
     */
    public Builder playerNames(List<String> playerNames) {
      this.playerNames = playerNames;
      return this;
    }

    /**
     * Build the GameConfig instance.
     *
     * @return A new GameConfig with the configured settings
     */
    public GameConfig build() {
      return new GameConfig(this);
    }
  }
}
