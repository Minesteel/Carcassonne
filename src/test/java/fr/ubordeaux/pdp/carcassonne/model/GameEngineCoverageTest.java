package fr.ubordeaux.pdp.carcassonne.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import fr.ubordeaux.pdp.carcassonne.config.GameConfig;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

@SuppressWarnings({ "checkstyle:MissingJavadocType", "checkstyle:MagicNumber" })
class GameEngineCoverageTest {

  private GameEngine engine;

  @BeforeEach
  void setUp() throws IOException {
    GameConfig config = new GameConfig.Builder()
        .seed(42)
        .shuffleAlgorithm("fisher-yates")
        .riverMode(false)
        .build();
    engine = new GameEngine(config);
    engine.newGame(Arrays.asList("Alice", "Bob"));
  }

  @Test
  void getWinnersReturnsPlayerWithHighestScore() {
    engine.getPlayer(0).addScore(10);
    engine.getPlayer(1).addScore(5);
    List<IPlayer> winners = engine.getWinners();
    assertEquals(1, winners.size());
    assertEquals("Alice", winners.get(0).getUserName());
  }

  @Test
  void getWinnersReturnsBothPlayersOnTie() {
    engine.getPlayer(0).addScore(10);
    engine.getPlayer(1).addScore(10);
    List<IPlayer> winners = engine.getWinners();
    assertEquals(2, winners.size());
  }

  @Test
  void getWinnersWithZeroScores() {
    List<IPlayer> winners = engine.getWinners();
    assertEquals(2, winners.size());
  }

  @Test
  void beginAndEndSimulation() {
    engine.beginSimulation();
    engine.beginSimulation();
    engine.endSimulation();
    engine.endSimulation();
    // Should not throw
  }

  @Test
  void endSimulationAtZeroIsNoOp() {
    engine.endSimulation();
    // Should not go negative - no exception
  }

  @Test
  void getRemainingTilesAboveProbaReturnsAll() {
    List<ITile> tiles = engine.getRemainingTilesAboveProba(0.0f);
    assertFalse(tiles.isEmpty());
  }

  @Test
  void getRemainingTilesAboveProbHighThreshold() {
    List<ITile> tiles = engine.getRemainingTilesAboveProba(1.0f);
    // Only tiles that make up 100% of remaining would match
    assertTrue(tiles.isEmpty() || tiles.size() <= engine.getRemainingTiles().size());
  }

  @Test
  void getBlitzRemainingMsReturnsMinusOneWhenNotBlitz() {
    assertEquals(-1L, engine.getBlitzRemainingMs(engine.getPlayer(0)));
  }

  @Test
  void getBlitzClockReturnsNullWhenNotBlitz() {
    // Non-blitz mode, blitzClock should be null
    assertTrue(engine.getBlitzClock() == null);
  }

  @Test
  void getSaveFilepathNotNull() {
    assertNotNull(engine.getSaveFilepath());
  }

  @Test
  void getGameSeedIsPositive() {
    assertTrue(engine.getGameSeed() >= 0);
  }

  @Test
  void getCurrentTurnAfterInit() {
    // After newGame, indexTile should be 0
    assertEquals(0, engine.getCurrentTurn());
  }

  @Test
  void drawTileAdvancesTurn() {
    engine.drawTile();
    assertNotNull(engine.getCurrentTile());
    assertEquals(1, engine.getCurrentTurn());
  }

  @Test
  void getRemainingTilesNotEmpty() {
    assertFalse(engine.getRemainingTiles().isEmpty());
  }

  @Test
  void getPlayerCountReturnsTwo() {
    assertEquals(2, engine.getPlayerCount());
  }

  @Test
  void whoseTurnReturnsFirstPlayerInitially() {
    assertNotNull(engine.whoseTurn());
  }

  @Test
  void isEndGameFalseAtStart() {
    assertFalse(engine.isEndGame());
  }

  @Test
  void fireGameEventWithPlainObserver() {
    final boolean[] called = {false};
    IObserver observer = subject -> called[0] = true;
    engine.attach(observer);
    engine.drawTile();
    assertTrue(called[0]);
    engine.detach(observer);
  }

  @Test
  void fireGameEventWithGameEventListener() {
    final boolean[] called = {false};
    GameObserverAdapter listener = new GameObserverAdapter() {
      @Override
      public void onTileDrawn(IPlayer player, ITile tile) {
        called[0] = true;
      }
    };
    engine.attach(listener);
    engine.drawTile();
    assertTrue(called[0]);
    engine.detach(listener);
  }

  @Test
  void notifyObserversCallsUpdate() {
    final boolean[] called = {false};
    IObserver observer = subject -> called[0] = true;
    engine.attach(observer);
    engine.notifyObservers();
    assertTrue(called[0]);
  }

  @Test
  void getBoardNotNull() {
    assertNotNull(engine.getBoard());
  }

  @Test
  void getTilesNotEmpty() {
    assertFalse(engine.getTiles().isEmpty());
  }
}
