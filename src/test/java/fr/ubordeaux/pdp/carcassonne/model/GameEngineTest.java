package fr.ubordeaux.pdp.carcassonne.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import fr.ubordeaux.pdp.carcassonne.config.GameConfig;
import fr.ubordeaux.pdp.carcassonne.model.util.IShuffle;
import fr.ubordeaux.pdp.carcassonne.model.util.Seed;
import fr.ubordeaux.pdp.carcassonne.model.util.Shuffle;
import fr.ubordeaux.pdp.carcassonne.model.util.TilesConstructor;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

@SuppressWarnings("checkstyle:MissingJavadocType")
public class GameEngineTest {

  private GameEngine gameEngine;
  private GameConfig config;

  @BeforeEach
  void setUp() throws IOException {
    config =
        new GameConfig.Builder()
            .seed(54464442)
            .shuffleAlgorithm("fisher-yates")
            .riverMode(false)
            .build();
    gameEngine = new GameEngine(config);
    gameEngine.newGame(Arrays.asList("Player1", "Player2"));
  }

  /*
   * @Test void statsShuffleTest() throws IOException { GameConfig config2 = new
   * GameConfig.Builder().seed(-1).shuffleAlgorithm("fisher-yates").build(); for
   * (int i = 0; i < 15;
   * i++) { GameEngine gameEngine2 = new GameEngine(config2); //
   * gameEngine2.newGame(Arrays.asList("Player1", "Player2")); //
   * System.out.println(gameEngine2.getGameSeed()); //
   * System.out.println(gameEngine2.getTiles());
   * // System.out.println(); } }
   */

  /*
   * @Test void saveGameTest() { try { GameConfig config2 = new
   * GameConfig.Builder().seed(-1).shuffleAlgorithm("fisher-yates").build();
   * GameEngine gameEngine2
   * = new GameEngine(config2); gameEngine2.newGame(Arrays.asList("Player1",
   * "Player2")); //
   * gameEngine2.saveGame(true, "game_saves/test1.json"); } catch (IOException e)
   * {
   * e.printStackTrace(); } }
   */

  /**
   * Verifies that a game seeded with an invalid seed generates a valid seed and that seeding with
   * the same seed produces the same tile order.
   *
   * @throws IOException if the game engine fails to load tiles
   */
  @Test
  void gameSeedingTest() throws IOException {
    GameConfig config2 = new GameConfig.Builder().seed(-1).shuffleAlgorithm("fisher-yates").build();
    GameEngine gameEngine2 = new GameEngine(config2);

    assertFalse(Seed.isValidSeed(config2.getSeed()));
    assertNotEquals(config2.getSeed(), gameEngine2.getGameSeed());
    assertTrue(Seed.isValidSeed(gameEngine2.getGameSeed()));

    // Test a game seeded with the same seed produces the same tile order
    GameConfig config3 =
        new GameConfig.Builder()
            .seed(gameEngine2.getGameSeed())
            .shuffleAlgorithm("fisher-yates")
            .build();
    GameEngine gameEngine3 = new GameEngine(config3);

    assertEquals(gameEngine2.getGameSeed(), gameEngine3.getGameSeed());
    assertEquals(gameEngine2.getTiles().size(), gameEngine3.getTiles().size());

    for (int i = 0; i < gameEngine2.getTiles().size(); i++) {
      assertEquals(
          gameEngine2.getTiles().get(i).getEncoding(), gameEngine3.getTiles().get(i).getEncoding());
    }
  }

  /**
   * Verifies that when river mode is enabled, the river tiles are included in the deck The first
   * and last river tiles are in the correct positions after shuffling. The total number of tiles is
   * correct when river mode is enabled.
   *
   * @throws IOException if the game engine fails to load tiles
   */
  @Test
  void riverGame() throws IOException {
    config =
        new GameConfig.Builder()
            .shuffleAlgorithm("fisher-yates")
            .pathOfDeck("json/basic_deck.json")
            .riverMode(true)
            .build();
    gameEngine = new GameEngine(config);
    gameEngine.newGame(Arrays.asList("Player1", "Player2"));
    config.getPathOfDeck();

    TilesConstructor c = new TilesConstructor();
    ArrayList<ITile> basic = c.loadTilesFromJson("json/basic_deck.json");
    ArrayList<ITile> river = c.loadTilesFromJson("json/river_deck.json");

    assertEquals(basic.size() + river.size(), gameEngine.getTiles().size());

    assertEquals(gameEngine.getTiles().getFirst().getEncoding(), "FFSF");
    // System.out.println(gameEngine.getTiles());
    assertEquals(gameEngine.getTiles().get(11).getEncoding(), "FFSF");
  }

  @Test
  void loadRiverJson() throws IOException {
    GameConfig config2 =
        new GameConfig.Builder().shuffleAlgorithm("fisher-yates").riverMode(true).build();
    GameEngine gameEngine2 = new GameEngine(config2);
    gameEngine2.newGame(Arrays.asList("Player1", "Player2"));

    TilesConstructor constructor = new TilesConstructor();

    ArrayList<ITile> tmp = constructor.loadTilesFromJson("json/river_deck.json");

    ITile first = tmp.removeFirst();
    ITile last = tmp.removeLast();

    IShuffle<ITile> shuffle = new Shuffle<>();
    shuffle.fisherYatesShuffle(tmp);

    tmp.addFirst(first);
    tmp.addLast(last);

    assertNotEquals(gameEngine2.getTiles().size(), tmp.size());
    assertEquals(gameEngine2.getTiles().getFirst(), tmp.getFirst());
    assertEquals(gameEngine2.getTiles().getFirst(), tmp.getLast());

    ArrayList<ITile> onlyRiver = new ArrayList<>(gameEngine2.getTiles().subList(0, 12));
    assertEquals(onlyRiver.size(), tmp.size());
    assertEquals(onlyRiver.getFirst(), tmp.getFirst());
    assertEquals(onlyRiver.getFirst(), tmp.getLast());
  }

  @Test
  void testEndGame() throws IOException {
    GameConfig config2 =
        new GameConfig.Builder().seed(000000000).pathOfDeck("json/mini_deck.json").build();
    GameEngine gameEngine2 = new GameEngine(config2);
    gameEngine2.newGame(Arrays.asList("Player1", "Player2"));

    int index = 0;
    TilesConstructor c = new TilesConstructor();
    ArrayList<ITile> tiles = c.loadTilesFromJson("json/mini_deck.json");

    assertFalse(gameEngine2.isEndGame());

    while (!gameEngine2.isEndGame()) {

      ITile tile = gameEngine2.getCurrentTile();
      List<Move> moves = gameEngine2.getBoard().getPossibleMoves(tile);
      if (!moves.isEmpty()) {
        gameEngine2.placeTile(moves.getFirst(), tile);
      }
      gameEngine2.drawTile();
      index++;
    }

    assertEquals(index, tiles.size());
    assertTrue(gameEngine2.isEndGame());
  }

  @Test
  void testGetRemainingTiles() throws IOException {
    GameConfig localConfig =
        new GameConfig.Builder().seed(000000000).pathOfDeck("json/basic_deck.json").build();
    GameEngine localEngine = new GameEngine(localConfig);
    localEngine.newGame(Arrays.asList("Player1", "Player2"));

    int nbDifferentTiles = 24;

    assertEquals(nbDifferentTiles, localEngine.getRemainingTiles().size());
  }

  @Test
  void testGetRemainingTilesAboveProba() throws IOException {
    GameConfig localConfig =
        new GameConfig.Builder().seed(000000000).pathOfDeck("json/basic_deck.json").build();
    GameEngine localEngine = new GameEngine(localConfig);
    localEngine.newGame(Arrays.asList("Player1", "Player2"));

    int nbTilesAbove3Percent = 13;

    assertEquals(nbTilesAbove3Percent, localEngine.getRemainingTilesAboveProba(0.03f).size());
    assertEquals(24, localEngine.getRemainingTilesAboveProba(0.0f).size());
  }

  // @Test
  // void testUndoAfterPlacingTile() {
  // // Draw the next tile (tile 0 is on the board as the starting tile)
  // gameEngine.drawTile();
  // ITile currentTile = gameEngine.getCurrentTile();
  // assertNotNull(currentTile, "Current tile should not be null");

  // // Place the tile North of tile 0 → position (0, 1)
  // Move move = new Move(0, 0, 0);
  // gameEngine.placeTile(move, currentTile);
  // gameEngine.skipMeeple(); // Complete the turn

  // // Verify the tile was placed
  // assertNotNull(gameEngine.getBoard().getTileAt(0, 1), "Tile should be placed
  // at (0,1)");

  // // Undo the move
  // gameEngine.undo();

  // // Verify the tile was removed
  // assertNull(gameEngine.getBoard().getTileAt(0, 1), "Tile should be removed
  // after undo");
  // }

  // @Test
  // void testRedoAfterUndo() {
  // // Draw the next tile (tile 0 is on the board as the starting tile)
  // gameEngine.drawTile();
  // ITile currentTile = gameEngine.getCurrentTile();
  // assertNotNull(currentTile, "Current tile should not be null");

  // // Place the tile North of tile 0 → position (0, 1)
  // Move move = new Move(0, 0, 0);
  // gameEngine.placeTile(move, currentTile);
  // gameEngine.skipMeeple();

  // // Undo the move
  // gameEngine.undo();
  // assertNull(gameEngine.getBoard().getTileAt(0, 1), "Tile should be removed
  // after undo");

  // // Redo the move
  // gameEngine.redo();

  // // Verify the tile is back
  // assertNotNull(gameEngine.getBoard().getTileAt(0, 1), "Tile should be placed
  // back after redo");
  // }

  // @Test
  // void testUndoRedoWithMeeple() {
  // // Draw the next tile (tile 0 is on the board as the starting tile)
  // gameEngine.drawTile();
  // ITile currentTile = gameEngine.getCurrentTile();
  // assertNotNull(currentTile, "Current tile should not be null");

  // // Place the tile North of tile 0 → position (0, 1)
  // Move move = new Move(0, 0, 0);
  // gameEngine.placeTile(move, currentTile);

  // // Place a meeple on a segment (assuming segment 0 exists)
  // TileSegment segment = new TileSegment(0, 1, 0); // x=0, y=1, segmentId=0
  // gameEngine.placeMeeple(segment);

  // // Verify tile and meeple are placed
  // assertNotNull(gameEngine.getBoard().getTileAt(0, 1), "Tile should be
  // placed");
  // // Note: Checking meeple might require additional board methods

  // // Undo
  // gameEngine.undo();
  // assertNull(gameEngine.getBoard().getTileAt(0, 1), "Tile should be removed
  // after undo");

  // // Redo
  // gameEngine.redo();
  // assertNotNull(gameEngine.getBoard().getTileAt(0, 1), "Tile should be placed
  // back after redo");
  // }
}
