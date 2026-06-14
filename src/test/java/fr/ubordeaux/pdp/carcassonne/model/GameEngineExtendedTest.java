package fr.ubordeaux.pdp.carcassonne.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import fr.ubordeaux.pdp.carcassonne.config.GameConfig;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

@SuppressWarnings({"checkstyle:MissingJavadocType", "checkstyle:MagicNumber"})
class GameEngineExtendedTest {

  private GameConfig config;
  private GameEngine engine;

  @BeforeEach
  void setUp() throws IOException {
    config = new GameConfig.Builder().seed(42).build();
    engine = new GameEngine(config);
    engine.newGame(Arrays.asList("Alice", "Bob"));
  }

  @Test
  void testGetPlayerName() {
    String name = engine.getPlayerName();
    assertEquals("Alice", name);
  }

  @Test
  void testGetPlayerNameValidId() {
    assertEquals("Alice", engine.getPlayerName(0));
    assertEquals("Bob", engine.getPlayerName(1));
  }

  @Test
  void testGetPlayerNameInvalidId() {
    // Invalid IDs should return current player's name
    assertEquals(engine.getPlayerName(), engine.getPlayerName(-1));
    assertEquals(engine.getPlayerName(), engine.getPlayerName(99));
  }

  @Test
  void testEndGame() {
    // End game should not throw and should fire events
    engine.endGame();
    // After end game, no meeples should remain on the board
    assertTrue(engine.getBoard().getMeeples().isEmpty());
  }

  @Test
  void testRestartGame() {
    engine.drawTile();
    engine.restartGame();
    assertEquals(0, engine.getPlayerCount());
  }

  @Test
  void testDrawTileBeyondDeck() {
    // Draw all tiles until deck is exhausted
    int deckSize = engine.getTiles().size();
    for (int i = 0; i < deckSize; i++) {
      engine.drawTile();
    }
    assertTrue(engine.isEndGame());
    assertNull(engine.getCurrentTile());
  }

  @Test
  void testRedoWithoutUndo() {
    // Redo on empty redo stack should do nothing
    engine.redo();
    assertNotNull(engine);
  }

  @Test
  void testUndoWithoutMoves() {
    // Undo on empty undo stack should do nothing
    engine.undo();
    assertNotNull(engine);
  }

  @Test
  void testUndoAfterPlaceTileAndSkipMeeple() {
    engine.drawTile();
    ITile tile = engine.getCurrentTile();
    assertNotNull(tile);
    List<Move> moves = engine.getBoard().getPossibleMoves(tile);
    assertFalse(moves.isEmpty());
    engine.placeTile(moves.get(0), tile);
    engine.skipMeeple();
    // Undo should revert
    engine.undo();
    // After undo, the turn counter should be decremented
    assertEquals("Alice", engine.whoseTurn().getUserName());
  }

  @Test
  void testRedoAfterUndo() {
    engine.drawTile();
    ITile tile = engine.getCurrentTile();
    List<Move> moves = engine.getBoard().getPossibleMoves(tile);
    engine.placeTile(moves.get(0), tile);
    engine.skipMeeple();
    engine.undo();
    engine.redo();
    // After redo, turn advances again so it's Bob's turn
    assertEquals("Bob", engine.whoseTurn().getUserName());
  }

  @Test
  void testPlaceTileInvalid() {
    engine.drawTile();
    ITile tile = engine.getCurrentTile();
    // Try an invalid placement
    Move badMove = new Move(0, 0, 99);
    assertThrows(Exception.class, () -> engine.placeTile(badMove, tile));
  }

  @Test
  void testPlaceMeepleInvalid() {
    engine.drawTile();
    ITile tile = engine.getCurrentTile();
    List<Move> moves = engine.getBoard().getPossibleMoves(tile);
    engine.placeTile(moves.get(0), tile);
    // Try placing meeple on an occupied/invalid segment
    TileSegment badSegment = new TileSegment(9999, 0, 0);
    assertThrows(Exception.class, () -> engine.placeMeeple(badSegment));
  }

  @Test
  void testSkipMeepleAdvancesTurn() {
    engine.drawTile();
    ITile tile = engine.getCurrentTile();
    List<Move> moves = engine.getBoard().getPossibleMoves(tile);
    engine.placeTile(moves.get(0), tile);
    engine.skipMeeple();
    assertEquals("Bob", engine.whoseTurn().getUserName());
  }

  @Test
  void testAttachDetachObserver() {
    AtomicBoolean updated = new AtomicBoolean(false);
    IObserver observer = subject -> updated.set(true);
    engine.attach(observer);
    engine.notifyObservers();
    assertTrue(updated.get());
    // Detach and verify it's no longer called
    updated.set(false);
    engine.detach(observer);
    engine.notifyObservers();
    assertFalse(updated.get());
  }

  @Test
  void testFireGameEventWithGameEventListener() {
    AtomicBoolean tilePlacedCalled = new AtomicBoolean(false);
    GameEventListener listener =
        new GameObserverAdapter() {
          @Override
          public void onTilePlaced(IPlayer player, ITile tile, Position pos) {
            tilePlacedCalled.set(true);
          }
        };
    engine.attach(listener);
    engine.drawTile();
    ITile tile = engine.getCurrentTile();
    List<Move> moves = engine.getBoard().getPossibleMoves(tile);
    engine.placeTile(moves.get(0), tile);
    assertTrue(tilePlacedCalled.get());
  }

  @Test
  void testFireGameEventMixedObservers() {
    AtomicInteger pullCount = new AtomicInteger(0);
    AtomicInteger pushCount = new AtomicInteger(0);
    // Plain IObserver (pull)
    IObserver pullObserver = subject -> pullCount.incrementAndGet();
    // GameEventListener (push)
    GameEventListener pushObserver =
        new GameObserverAdapter() {
          @Override
          public void onTileDrawn(IPlayer player, ITile tile) {
            pushCount.incrementAndGet();
          }
        };
    engine.attach(pullObserver);
    engine.attach(pushObserver);
    engine.drawTile();
    // Pull observer should be called via fireGameEvent fallback
    assertTrue(pullCount.get() > 0);
    // Push observer should get the specific event
    assertEquals(1, pushCount.get());
  }

  @Test
  void testBeginEndSimulation() {
    engine.beginSimulation();
    engine.endSimulation();
    // Should not throw, extra end should be a no-op
    engine.endSimulation();
    assertNotNull(engine);
  }

  @Test
  void testShuffleDeckNaive() throws IOException {
    GameConfig naiveConfig = new GameConfig.Builder().seed(42).shuffleAlgorithm("naive").build();
    GameEngine naiveEngine = new GameEngine(naiveConfig);
    naiveEngine.newGame(Arrays.asList("A", "B"));
    assertFalse(naiveEngine.getTiles().isEmpty());
  }

  @Test
  void testShuffleDeckInvalid() throws IOException {
    GameConfig badConfig = new GameConfig.Builder().seed(42).shuffleAlgorithm("invalid").build();
    assertThrows(IllegalArgumentException.class, () -> new GameEngine(badConfig));
  }

  @Test
  void testGetRemainingTilesAboveProba() {
    List<ITile> remaining = engine.getRemainingTilesAboveProba(0.0f);
    assertFalse(remaining.isEmpty());
    // With proba 1.0 should return very few or none
    List<ITile> highProba = engine.getRemainingTilesAboveProba(1.0f);
    assertTrue(highProba.size() <= remaining.size());
  }

  @Test
  void testGetGameSeed() {
    int seed = engine.getGameSeed();
    assertEquals(42, seed);
  }

  @Test
  void testPlaceMeepleAndScoring() {
    engine.drawTile();
    ITile tile = engine.getCurrentTile();
    List<Move> moves = engine.getBoard().getPossibleMoves(tile);
    engine.placeTile(moves.get(0), tile);
    // Try to place a valid meeple
    TileSegment segment = new TileSegment(tile.getId(), 1, 1);
    if (engine.getBoard().isValidMeeple(segment, engine.whoseTurn())) {
      engine.placeMeeple(segment);
      // After placing meeple, Alice used one (now has 6), turn advanced to Bob
      assertEquals(6, engine.getPlayer(0).getMeeples());
    } else {
      engine.skipMeeple();
    }
    assertNotNull(engine.whoseTurn());
  }

  @Test
  void testUndoWithScoring() {
    // Play a full turn with potential scoring
    engine.drawTile();
    ITile tile = engine.getCurrentTile();
    List<Move> moves = engine.getBoard().getPossibleMoves(tile);
    engine.placeTile(moves.get(0), tile);
    engine.skipMeeple();
    int score0 = engine.getPlayer(0).getScore();
    engine.undo();
    // After undo, scores should be reverted (or remain 0 if no scoring happened)
    assertTrue(engine.getPlayer(0).getScore() <= score0);
  }

  @Test
  void testSaveGameRestart() throws IOException {
    // saveGame with restart should not throw
    engine.saveGame(true, "games_save/test_save.json");
  }

  @Test
  void testSaveGameWithNullFileName() throws IOException {
    engine.saveGame(true, null);
  }

  @Test
  void testEndGameWithMeeples() {
    // Place a meeple then end game
    engine.drawTile();
    ITile tile = engine.getCurrentTile();
    List<Move> moves = engine.getBoard().getPossibleMoves(tile);
    engine.placeTile(moves.get(0), tile);
    TileSegment segment = new TileSegment(tile.getId(), 1, 1);
    if (engine.getBoard().isValidMeeple(segment, engine.whoseTurn())) {
      engine.placeMeeple(segment);
    } else {
      engine.skipMeeple();
    }
    engine.endGame();
    assertTrue(engine.getBoard().getMeeples().isEmpty());
  }

  @Test
  void testOnGameStartedEvent() {
    AtomicBoolean called = new AtomicBoolean(false);
    GameEventListener listener =
        new GameObserverAdapter() {
          @Override
          public void onGameStarted(List<IPlayer> players, ITile startTile) {
            called.set(true);
          }
        };
    engine.attach(listener);
    engine.restartGame();
    engine.newGame(Arrays.asList("X", "Y"));
    assertTrue(called.get());
  }

  @Test
  void testOnTurnAdvancedEvent() {
    AtomicBoolean called = new AtomicBoolean(false);
    GameEventListener listener =
        new GameObserverAdapter() {
          @Override
          public void onTurnAdvanced(IPlayer nextPlayer) {
            called.set(true);
          }
        };
    engine.attach(listener);
    engine.drawTile();
    ITile tile = engine.getCurrentTile();
    List<Move> moves = engine.getBoard().getPossibleMoves(tile);
    engine.placeTile(moves.get(0), tile);
    engine.skipMeeple();
    assertTrue(called.get());
  }

  @Test
  void testOnUndoRedoEvents() {
    AtomicBoolean undoCalled = new AtomicBoolean(false);
    AtomicBoolean redoCalled = new AtomicBoolean(false);
    GameEventListener listener =
        new GameObserverAdapter() {
          @Override
          public void onUndoPerformed() {
            undoCalled.set(true);
          }

          @Override
          public void onRedoPerformed() {
            redoCalled.set(true);
          }
        };
    engine.attach(listener);
    engine.drawTile();
    ITile tile = engine.getCurrentTile();
    List<Move> moves = engine.getBoard().getPossibleMoves(tile);
    engine.placeTile(moves.get(0), tile);
    engine.skipMeeple();
    engine.undo();
    assertTrue(undoCalled.get());
    engine.redo();
    assertTrue(redoCalled.get());
  }

  @Test
  void testOnGameEndedEvent() {
    AtomicBoolean called = new AtomicBoolean(false);
    GameEventListener listener =
        new GameObserverAdapter() {
          @Override
          public void onGameEnded(List<IPlayer> players) {
            called.set(true);
          }
        };
    engine.attach(listener);
    engine.endGame();
    assertTrue(called.get());
  }
}
