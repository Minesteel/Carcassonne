package fr.ubordeaux.pdp.carcassonne.model;

import fr.ubordeaux.pdp.carcassonne.config.GameConfig;
import fr.ubordeaux.pdp.carcassonne.model.game.GameLoader;
import fr.ubordeaux.pdp.carcassonne.model.game.GameSaver;
import fr.ubordeaux.pdp.carcassonne.model.scoring.CompletionChecker;
import fr.ubordeaux.pdp.carcassonne.model.scoring.ICompletionChecker;
import fr.ubordeaux.pdp.carcassonne.model.scoring.IScoringService;
import fr.ubordeaux.pdp.carcassonne.model.scoring.OwnerChecker;
import fr.ubordeaux.pdp.carcassonne.model.scoring.ScoringService;
import fr.ubordeaux.pdp.carcassonne.model.util.IShuffle;
import fr.ubordeaux.pdp.carcassonne.model.util.Seed;
import fr.ubordeaux.pdp.carcassonne.model.util.Shuffle;
import fr.ubordeaux.pdp.carcassonne.model.util.TilesConstructor;
import fr.ubordeaux.pdp.carcassonne.util.GameLogger;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.Stack;
import java.util.function.Consumer;

/** Implements the Carcassonne game engine, managing tile drawing, placement, scoring, and turns. */
@SuppressWarnings({
    "checkstyle:VariableDeclarationUsageDistance",
    "checkstyle:NeedBraces",
    "checkstyle:InvalidJavadocPosition"
})
public class GameEngine implements IGameEngine {

  private GameConfig config;

  private IBoard board;

  // For scoring, we need to check ownership of structures and calculate points
  // based on the board
  // state
  private ICompletionChecker completionChecker;
  private OwnerChecker ownerChecker;
  private IScoringService scoringService;

  private ArrayList<IPlayer> players;
  private List<IPlayer> remainingPlayers; // for blitz mode
  private int turnCounter = -1;

  private ArrayList<ITile> tiles = new ArrayList<>();
  private int indexTile = 0; // whose last Tile drawed
  private ITile currentTile;
  private int simulationDepth = 0;

  private int gameSeed;

  private BlitzClock blitzClock; // for blitz mode, manages player timers and timeouts

  /* Undo Redo moves */
  private UndoRedo lastMove; // to stock the last move for undo and redo
  private Stack<UndoRedo> undoMoves;
  private Stack<UndoRedo> redoMoves;

  private List<IObserver> observers;

  /**
   * Creates a GameEngine configured with the given game configuration and loads the tile deck.
   *
   * @param config the game configuration including seed, shuffle algorithm, and deck path
   * @throws IOException if the tile deck JSON resource cannot be read
   */
  public GameEngine(GameConfig config) throws IOException {
    this.observers = new ArrayList<>();
    initAll(config);
  }

  /**
   * Recreates the engine using a new configuration.
   *
   * @param config the configuration to load
   * @throws IOException if tile resources cannot be loaded
   */
  @Override
  public void newEngine(GameConfig config) throws IOException {
    initAll(config);
  }

  /**
   * Reinitializes all engine state and dependencies from the given configuration.
   *
   * @param config the new game configuration to apply
   * @throws IOException if tile resources cannot be loaded
   */
  private void initAll(GameConfig config) throws IOException {
    this.turnCounter = -1;
    this.indexTile = 0;
    this.simulationDepth = 0;

    this.tiles = new ArrayList<>();
    this.lastMove = new UndoRedo();
    this.undoMoves = new Stack<>();
    this.redoMoves = new Stack<>();

    this.config = config;
    this.board = new Board();
    this.players = new ArrayList<>();
    this.completionChecker = new CompletionChecker(board);
    this.scoringService = new ScoringService(board, false, completionChecker);
    this.ownerChecker = new OwnerChecker(board.getMeeples());

    this.remainingPlayers = new ArrayList<>();
    initTiles();
  }

  /**
   * Initializes the tile deck, including the river deck when enabled.
   *
   * @throws IOException if a deck resource cannot be loaded
   */
  private void initTiles() throws IOException {
    // add river tiles if needed, sort it and put it at start of the draw
    if (this.config.isRiverMode()) {
      tiles.addAll(getDeck(this.config.getShuffleAlgorithm(), "json/river_deck.json"));
    }

    tiles.addAll(getDeck(this.config.getShuffleAlgorithm(), this.config.getPathOfDeck()));
    setTilesId();
  }

  /**
   * Loads and shuffles a tile deck from the given JSON resource using the specified algorithm.
   *
   * @param algo the shuffle algorithm: "fisher-yates" or "naive"
   * @param jsonName the classpath-relative path to the deck JSON
   * @return the shuffled deck as an ArrayList of tiles
   * @throws IOException if the JSON resource cannot be read
   */
  private ArrayList<ITile> getDeck(String algo, String jsonName) throws IOException {
    TilesConstructor c = new TilesConstructor();
    ArrayList<ITile> tmp = c.loadTilesFromJson(jsonName);

    // Pin first/last tiles only for the river deck itself, not for the basic deck
    boolean isRiverDeck = config.isRiverMode() && "json/river_deck.json".equals(jsonName);

    ITile firsTile = tmp.getFirst();
    ITile lasTile = tmp.getLast();

    if (isRiverDeck) {
      tmp.removeFirst();
      tmp.removeLast();
    }

    Seed seeder;
    if (Seed.isValidSeed(config.getSeed())) { // valid seed provided in
      // config
      seeder = new Seed(this.config.getSeed());
    } else { // random seed
      seeder = new Seed();
    }

    gameSeed = seeder.getSeed();

    IShuffle<ITile> shuffle = new Shuffle<>();
    switch (algo) {
      case "fisher-yates" -> shuffle.fisherYatesShuffle(tmp, seeder);
      case "naive" -> shuffle.naiveShuffle(tmp, seeder);
      case "unshuffled" -> {
      }
      default -> throw new IllegalArgumentException(
          "Invalid shuffle algorithm: " + this.config.getShuffleAlgorithm());
    }

    if (isRiverDeck) {
      tmp.addFirst(firsTile);
      tmp.addLast(lasTile);
    }

    return tmp;
  }

  /** Assigns sequential identifiers to every tile in the current deck. */
  private void setTilesId() {
    int i = 0;
    for (ITile t : tiles) {
      t.setId(i);
      i++;
    }
  }

  /**
   * Starts a new game with the given player names and places the starting tile.
   *
   * @param playerNames the ordered list of player names
   */
  @Override
  public void newGame(List<String> playerNames) {
    initGame();
    for (int i = 0; i < playerNames.size(); i++) {
      players.addLast(new Player(playerNames.get(i), i));
    }
    this.remainingPlayers.addAll(players);
    if (config.isBlitzMode()) {
      this.blitzClock = new BlitzClock(players, config.getBlitzTimeMinutes() * 60 * 1000L,
          this::onPlayerTimeout);
    }
    // Place the first tile at the centre of the board
    if (!tiles.isEmpty()) {
      board.initializeBoard(tiles.get(indexTile));
      currentTile = tiles.get(indexTile);
    }
    GameLogger.verbose(
        "GameEngine",
        "newGame: players=" + playerNames + " seed=" + gameSeed + " deckSize=" + tiles.size());
    fireGameEvent(
        l -> l.onGameStarted(new ArrayList<>(players), tiles.isEmpty() ? null : tiles.get(0)));
  }

  /** Clears all player and board state to prepare for a new game. */
  private void initGame() {
    players.clear();
    undoMoves.clear();
    redoMoves.clear();
    board.clearBoard();
    indexTile = 0;
    currentTile = null;
    turnCounter = 0;
    lastMove = new UndoRedo();
  }

  /**
   * Handles the expiration of a player's blitz timer.
   *
   * @param player the player whose time ran out
   */
  private void onPlayerTimeout(IPlayer player) {
    GameLogger.verbose("GameEngine", "onPlayerTimeout: " + player.getUserName() + " timed out");
    fireGameEvent(l -> l.onPlayerTimedOut(player));
    // Automatically skip the player's turn on timeout
    if (whoseTurn().equals(player)) {
      skipMeeple();
    }
    remainingPlayers.remove(player);
  }

  /** Draws the next tile from the deck and makes it the current tile. */
  @Override
  public void drawTile() {
    if (config.isBlitzMode()) {
      blitzClock.switchTo(whoseTurn());
    }
    if (indexTile + 1 >= tiles.size()) {
      indexTile = tiles.size();
      currentTile = null;
      return;
    }
    indexTile++;
    currentTile = tiles.get(indexTile);
    GameLogger.debug(
        "GameEngine",
        "drawTile: tile#"
            + currentTile.getId()
            + " drawn by "
            + whoseTurn().getUserName()
            + " ["
            + indexTile
            + "/"
            + (tiles.size() - 1)
            + "]");
    fireGameEvent(l -> l.onTileDrawn(whoseTurn(), getCurrentTile()));
  }

  /** Resets the current game state without rebuilding the engine configuration. */
  @Override
  public void restartGame() {
    initGame();
  }

  /** Ends the current game, scores remaining meeples, and notifies observers. */
  @Override
  public void endGame() {
    if (blitzClock != null) {
      blitzClock.shutdown();
    }
    for (TileSegment segment : new ArrayList<>(board.getMeeples().keySet())) {
      IPlayer owner = board.getOccupant(segment);
      Position tilePos = board.getTilePositionsById().get(segment.tileId());
      ITile tile = board.getTilesByPosition().get(tilePos);
      FeatureType featureType = FeatureType.getFeatureType(tile, segment.side());
      int points = scoringService.calculateFeaturePoints(segment, false, featureType);
      owner.addScore(points);
      fireGameEvent(l -> l.onScoreUpdated(owner, owner.getScore()));
      board.removeMeeple(segment);
    }
    GameLogger.verbose("GameEngine", "endGame: final scores " + playersScoreSummary());
    fireGameEvent(l -> l.onGameEnded(new ArrayList<>(players)));
  }

  /**
   * Returns whether the game has reached an end condition.
   *
   * @return {@code true} if no more tiles can be drawn or blitz mode has a single remaining player
   */
  @Override
  public boolean isEndGame() {

    return indexTile >= tiles.size() || (config.isBlitzMode() && remainingPlayers.size() <= 1);
  }

  /**
   * Returns the remaining blitz time for the given player.
   *
   * @param player the player to query
   * @return the remaining time in milliseconds, or {@code -1} when blitz mode is disabled
   */
  @Override
  public long getBlitzRemainingMs(IPlayer player) {
    if (blitzClock == null) {
      return -1L;
    }
    return blitzClock.getRemainingMs(player);
  }

  /**
   * Returns the player whose turn it currently is.
   *
   * @return the active player
   */
  @Override
  public IPlayer whoseTurn() {
    int currentTurn = idTurn();
    return remainingPlayers.get(currentTurn);
  }

  /**
   * Returns the index of the player whose turn it currently is.
   *
   * @return the zero-based player index
   */
  private int idTurn() {
    return turnCounter % remainingPlayers.size();
  }

  /** Awards points for completed monasteries around the tile played this turn. */
  private void calculateMonasteryPoints() {
    ITile tile = getCurrentTile();
    Position tilePosition = board.getTilePositionsById().get(tile.getId());
    for (int dx = -1; dx <= 1; dx++) {
      for (int dy = -1; dy <= 1; dy++) {
        Position neighborPos = new Position(tilePosition.x() + dx, tilePosition.y() + dy);
        if (board.getTilesByPosition().containsKey(neighborPos)) {
          ITile neighborTile = board.getTilesByPosition().get(neighborPos);
          if (neighborTile.hasMonastery()) {
            TileSegment monasterySegment = new TileSegment(neighborTile.getId(), 4, 0);
            if (completionChecker.isMonasteryComplete(monasterySegment)) {
              IPlayer owner = board.getOccupant(monasterySegment);
              if (owner != null) {
                int points = scoringService.calculateMonasteryPoints(monasterySegment);
                lastMove.addPlayerScore(owner, points); // stock points for undo/redo
                owner.addScore(points);
                GameLogger.debug(
                    "GameEngine", "scoreMonastery: " + points + "pts -> " + owner.getUserName());
                fireGameEvent(l -> l.onScoreUpdated(owner, owner.getScore()));
                if (!isMeeplePlacedThisTurn(monasterySegment)) {
                  lastMove.addMeeple(monasterySegment, owner);
                }
                board.removeMeeple(monasterySegment);
              }
            }
          }
        }
      }
    }
  }

  /** Awards points for every completed structure affected by the current tile. */
  private void calculateTilePoints() {
    ITile tile = getCurrentTile();
    Set<TileSegment> segments = board.getSegmentsById(tile.getId());
    for (TileSegment segment : segments) {
      FeatureType featureType = FeatureType.getFeatureType(tile, segment.side());
      Set<TileSegment> connectedSegments = board.getGraph().getConnectedComponents(segment);
      if (completionChecker.isFeatureComplete(connectedSegments, featureType)) {
        int points = scoringService.calculateFeaturePoints(segment, true, featureType);
        Set<TileSegment> meepleSegments = ownerChecker.getMeeplesSegments(connectedSegments);
        List<IPlayer> owners = ownerChecker.getMajorityOwners(meepleSegments);
        GameLogger.debug(
            "GameEngine",
            "scoreFeature: "
                + featureType
                + " "
                + points
                + "pts for tile#"
                + getCurrentTile().getId()
                + " -> "
                + ownerNames(owners));
        for (IPlayer owner : owners) {
          owner.addScore(points);
          lastMove.addPlayerScore(owner, points); // stock points for undo/redo
          fireGameEvent(l -> l.onScoreUpdated(owner, owner.getScore()));
        }
        for (TileSegment s : meepleSegments) {
          if (!isMeeplePlacedThisTurn(s)) {
            lastMove.addMeeple(s, board.getOccupant(s)); // stock meeple placement for undo/redo
          }
          board.removeMeeple(s);
        }
      }
    }
    calculateMonasteryPoints();
  }

  /** Returns true when the segment corresponds to the meeple placed during the current turn. */
  private boolean isMeeplePlacedThisTurn(TileSegment segment) {
    TileSegment placedSegment = lastMove.getSegment();
    return placedSegment != null && placedSegment.equals(segment);
  }

  /** Calculates points, increments the turn counter, and records the move for undo/redo. */
  private void nextTurn() {
    calculateTilePoints();
    turnCounter++;
    undoMoves.add(lastMove);
    lastMove = new UndoRedo(); // reset lastMove for the next move
    redoMoves.clear(); // clear redo stack after a new move
    if (config.isBlitzMode()) {
      blitzClock.switchTo(whoseTurn());
    }
    GameLogger.debug(
        "GameEngine",
        "nextTurn: turn="
            + turnCounter
            + " next="
            + whoseTurn().getUserName()
            + " scores="
            + playersScoreSummary());
    fireGameEvent(l -> l.onTurnAdvanced(whoseTurn()));
  }

  /** Returns a compact score summary, e.g. {@code {P1=12 P2=7}}. */
  private String playersScoreSummary() {
    StringBuilder sb = new StringBuilder("{");
    for (IPlayer p : players) {
      sb.append(p.getUserName()).append('=').append(p.getScore()).append(' ');
    }
    if (sb.charAt(sb.length() - 1) == ' ') {
      sb.setCharAt(sb.length() - 1, '}');
    } else {
      sb.append('}');
    }
    return sb.toString();
  }

  /** Returns a comma-separated list of player names, used in log messages. */
  private static String ownerNames(List<IPlayer> owners) {
    if (owners.isEmpty()) {
      return "(none)";
    }
    StringBuilder sb = new StringBuilder();
    for (IPlayer p : owners) {
      if (sb.length() > 0) {
        sb.append(',');
      }
      sb.append(p.getUserName());
    }
    return sb.toString();
  }

  /**
   * Places a tile on the board if the move is valid.
   *
   * @param move the placement and rotation to apply
   * @param tile the tile to place
   * @throws IllegalArgumentException if the placement is invalid
   */
  @Override
  public void placeTile(Move move, ITile tile) {
    if (board.isValidTile(tile, move)) {
      lastMove.setPreviousCurrentTile(currentTile);

      board.placeTile(tile, move);
      board.addHistory(tile, move);

      lastMove.setMove(move);
      lastMove.setTile(tile);
      lastMove.setSimulated(simulationDepth > 0);
      currentTile = tile;
      Position pos = board.getTilePositionsById().get(tile.getId());
      GameLogger.debug(
          "GameEngine",
          "placeTile: tile#"
              + tile.getId()
              + " at "
              + pos
              + " rot="
              + move.rotation()
              + " by "
              + whoseTurn().getUserName()
              + (simulationDepth > 0 ? " [sim depth=" + simulationDepth + "]" : ""));
      fireGameEvent(l -> l.onTilePlaced(whoseTurn(), tile, pos));
    } else {
      throw new IllegalArgumentException(
          "Invalid tile placement at " + move.idTile() + "," + move.side() + "," + move.rotation());
    }
    // turn advances only after the meeple phase (placeMeeple or skipMeeple)
  }

  /**
   * Places a meeple on the given segment and advances the turn.
   *
   * @param segment the segment on which to place the meeple
   * @throws IllegalArgumentException if the placement is invalid
   */
  @Override
  public void placeMeeple(TileSegment segment) {
    if (board.isValidMeeple(segment, whoseTurn())) {
      // valid placement, place the meeple and advance the turn
      IPlayer player = whoseTurn();
      board.placeMeeple(segment, player);
      board.addMeepleInHistory(segment);

      lastMove.setSegment(segment);
      GameLogger.debug("GameEngine", "placeMeeple: " + player.getUserName() + " on " + segment);
      fireGameEvent(l -> l.onMeeplePlaced(player, segment));
      nextTurn(); // turn advances after meeple placement, same as skipMeeple
    } else {
      throw new IllegalArgumentException("Invalid meeple placement on segment: " + segment);
    }
  }

  /**
   * Returns the tile currently available to place.
   *
   * @return the current tile, or {@code null} if none is available
   */
  @Override
  public ITile getCurrentTile() {
    return currentTile;
  }

  /** Shuffles the current deck using the configured shuffle algorithm and seed. */
  @Override
  public void shuffleDeck() {
    IShuffle<ITile> shuffle = new Shuffle<>();
    Seed seed = new Seed(this.config.getSeed());
    switch (this.config.getShuffleAlgorithm()) {
      case "fisher-yates" -> shuffle.fisherYatesShuffle(tiles, seed);
      case "naive" -> shuffle.naiveShuffle(tiles, seed);

      default -> throw new IllegalArgumentException(
          "Invalid shuffle algorithm: " + this.config.getShuffleAlgorithm());
    }
    setTilesId();
  }

  /** Ends the meeple placement phase without placing a meeple. */
  @Override
  public void skipMeeple() {
    IPlayer player = whoseTurn();
    GameLogger.debug("GameEngine", "skipMeeple: " + player.getUserName() + " skipped");
    fireGameEvent(l -> l.onMeepleSkipped(player));
    nextTurn();
  }

  /**
   * Returns the number of players in the current game.
   *
   * @return the player count
   */
  @Override
  public int getPlayerCount() {
    return players.size();
  }

  /******** GETTER & SETTER *******. */

  /** Returns the complete tile deck including all drawn and undrawn tiles. */
  public ArrayList<ITile> getTiles() {
    return this.tiles;
  }

  /**
   * Returns the username of the player whose turn it currently is.
   *
   * @return the current player's username
   */
  public String getPlayerName() {
    return players.get(idTurn()).getUserName();
  }

  /**
   * Returns the username of the player with the given ID, or the current player if ID is invalid.
   *
   * @param id the player's index
   * @return the player's username
   */
  public String getPlayerName(int id) {
    if (0 <= id && id < players.size()) {
      return players.get(id).getUserName();
    } else {
      return getPlayerName();
    }
  }

  /**
   * Returns the player with the given identifier.
   *
   * @param playerId the player index
   * @return the corresponding player
   */
  @Override
  public IPlayer getPlayer(int playerId) {
    return players.get(playerId);
  }

  /**
   * Returns the board managed by this engine.
   *
   * @return the game board
   */
  @Override
  public IBoard getBoard() {
    return this.board;
  }

  /**
   * Returns the seed used to initialize the current deck order.
   *
   * @return the game seed
   */
  @Override
  public int getGameSeed() {
    return this.gameSeed;
  }

  /**
   * Returns the blitz clock associated with the current game.
   *
   * @return the blitz clock, or {@code null} if blitz mode is disabled
   */
  @Override
  public BlitzClock getBlitzClock() {
    return this.blitzClock;
  }

  /**
   * Returns the configured save file path.
   *
   * @return the current save file path
   */
  @Override
  public String getSaveFilepath() {
    return this.config.getSaveFilePath();
  }

  /**
   * Returns the player or players with the highest score.
   *
   * @return the winners of the game
   */
  @Override
  public List<IPlayer> getWinners() {
    List<IPlayer> winners = new ArrayList<>();
    int maxScore = -1;
    for (IPlayer player : players) {
      if (config.isBlitzMode() && blitzClock.isEliminated(player)) {
        continue;
      }
      if (player.getScore() > maxScore) {
        maxScore = player.getScore();
        winners.clear();
        winners.add(player);
      } else if (player.getScore() == maxScore) {
        winners.add(player);
      }
    }
    return winners;
  }

  /****** UNDO REDO ******. */
  /** Reverts the most recent move if one exists, restoring the previous game state. */
  @Override
  public void undo() {
    if (!undoMoves.empty()) {
      UndoRedo move = undoMoves.pop();
      if (!move.isSimulated()) {
        indexTile--;
        currentTile = null;
      } else {
        currentTile = move.getPreviousCurrentTile();
      }
      turnCounter--; // revert turn counter to previous player
      if (move.getSegment() != null) {
        board.removeMeeple(move.getSegment());
      }
      board.removeTile(move.getMove());
      this.board.doUndo(); // increment number of undo

      if (move.getPlayerScores() != null) {
        for (IPlayer player : move.getPlayerScores().keySet()) {
          int score = move.getPlayerScores().get(player);
          player.addScore(-score); // revert the score
        }
      }
      if (move.getMeeples() != null) {
        for (TileSegment segment : move.getMeeples().keySet()) {
          IPlayer player = move.getMeeples().get(segment);
          board.placeMeeple(segment, player); // revert meeple placement
        }
      }
      redoMoves.add(move);
      GameLogger.debug(
          "GameEngine",
          "undo: rolled back to turn=" + turnCounter + " player=" + whoseTurn().getUserName());
      fireGameEvent(l -> l.onUndoPerformed());
    }
  }

  /** Reapplies the most recently undone move if one exists. */
  @Override
  public void redo() {
    if (!redoMoves.empty()) {
      UndoRedo move = redoMoves.pop();
      if (!move.isSimulated()) {
        indexTile++;
      }
      ITile tile = move.getTile();
      currentTile = tile;
      board.placeTile(tile, move.getMove());
      board.doRedo();
      if (move.getSegment() != null) {
        board.placeMeeple(move.getSegment(), whoseTurn());
      }
      undoMoves.add(move);
      calculateTilePoints();
      turnCounter++;
      GameLogger.debug(
          "GameEngine",
          "redo: restored turn=" + turnCounter + " player=" + whoseTurn().getUserName());
      fireGameEvent(l -> l.onRedoPerformed());
    }
  }

  /**
   * Saves the current game state to a file, optionally resetting the game.
   *
   * @param restartGame whether to reset the game state after saving
   * @param saveFileName the file path to save the game to
   * @throws IOException if an I/O error occurs during saving
   */
  @Override
  public void saveGame(boolean restartGame, String saveFileName) throws IOException {
    saveGame(restartGame, saveFileName, "");
  }

  /**
   * Saves the current game state to a file, optionally resetting the game and add a message to the
   * save metadata.
   *
   * @param restartGame whether to reset the game state after saving
   * @param saveFileName the file path to save the game to
   * @param message an optional message to include in the save metadata
   * @throws IOException if an I/O error occurs during saving
   */
  @Override
  public void saveGame(boolean restartGame, String saveFileName, String message)
      throws IOException {
    this.config.setSeed(this.gameSeed);
    board.removeUndoMoves();
    if (saveFileName != null) {
      this.config.setSaveFilePath(saveFileName);
    }
    if (restartGame) {
      new GameSaver(this.config, message, 0, this.board, this.players);
    } else {
      new GameSaver(this.config, message, this.indexTile, this.board, this.players);
    }
  }

  /**
   * Loads a game state from the given save file.
   *
   * @param loadFileName the save file to load
   * @throws IOException if loading fails
   */
  @Override
  public void loadGame(String loadFileName) throws IOException {
    this.completionChecker = new CompletionChecker(board);
    this.scoringService = new ScoringService(board, false, completionChecker);
    this.ownerChecker = new OwnerChecker(board.getMeeples());
    new GameLoader(loadFileName, this);
    GameLogger.verbose("GameEngine", "Game loaded from " + loadFileName);
  }

  /*******
   * GETTER & SETTER
   *
   ******/

  /**
   * Return how many players play.
   *
   * @return the current Turn
   */
  @Override
  public int getCurrentTurn() {
    return indexTile;
  }

  /**
   * Returns all tiles that remain to be drawn, including duplicates.
   *
   * @return the remaining tiles in draw order
   */
  private List<ITile> getAllRemainingTiles() {
    int start = Math.min(indexTile + 1, tiles.size());
    return new ArrayList<>(tiles.subList(start, tiles.size()));
  }

  /**
   * Returns the list of distinct tile types that are still left to draw.
   *
   * @return the remaining tiles without duplicates
   */
  @Override
  public List<ITile> getRemainingTiles() {
    List<ITile> remaining = getAllRemainingTiles();
    List<ITile> result = new ArrayList<>();
    for (ITile t : remaining) {
      if (!result.contains(t)) {
        result.add(t);
      }
    }
    return result;
  }

  /** Marks the start of an AI simulation branch. */
  public void beginSimulation() {
    simulationDepth++;
  }

  /** Marks the end of an AI simulation branch. */
  public void endSimulation() {
    if (simulationDepth > 0) {
      simulationDepth--;
    }
  }

  /**
   * Registers an observer on this engine.
   *
   * @param observer the observer to attach
   */
  @Override
  public void attach(IObserver observer) {
    observers.add(observer);
    GameLogger.debug(
        "GameEngine",
        "attach: " + observer.getClass().getSimpleName() + " (total=" + observers.size() + ")");
  }

  /**
   * Unregisters an observer from this engine.
   *
   * @param observer the observer to detach
   */
  @Override
  public void detach(IObserver observer) {
    observers.remove(observer);
    GameLogger.debug(
        "GameEngine",
        "detach: " + observer.getClass().getSimpleName() + " (total=" + observers.size() + ")");
  }

  /**
   * Canonical Subject notification (pull model). Calls {@link IObserver#update(ISubject)} on every
   * registered observer, allowing each to query this engine's current state.
   */
  @Override
  public void notifyObservers() {
    for (IObserver o : observers) {
      o.update(this);
    }
  }

  /**
   * Domain-specific notification (push model). Dispatches a fine-grained event to every observer
   * that implements {@link GameEventListener}; plain {@link IObserver} instances are notified via
   * the generic {@link #notifyObservers()} pull instead.
   *
   * @param action the specific event callback to invoke on each {@link GameEventListener}
   */
  private void fireGameEvent(Consumer<GameEventListener> action) {
    for (IObserver o : observers) {
      if (o == null) {
        continue;
      }
      if (o instanceof GameEventListener gl) {
        action.accept(gl);
      } else {
        o.update(this);
      }
    }
  }

  /**
   * Returns the remaining tile types whose probability is at least the given threshold.
   *
   * @param proba the minimum probability to keep
   * @return the remaining tile types meeting the threshold
   */
  @Override
  public List<ITile> getRemainingTilesAboveProba(float proba) {
    List<ITile> remaining = getAllRemainingTiles();
    List<ITile> uniqueTiles = new ArrayList<>();
    int totalRemaining = remaining.size();
    for (ITile t : remaining) {
      long count = remaining.stream().filter(rt -> rt.equals(t)).count();
      float probability = (float) count / totalRemaining;
      if (probability >= proba && !uniqueTiles.contains(t)) {
        uniqueTiles.add(t);
      }
    }
    return uniqueTiles;
  }
}
