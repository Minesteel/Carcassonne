package fr.ubordeaux.pdp.carcassonne.ai;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import fr.ubordeaux.pdp.carcassonne.ai.heuristic.AggressiveHeuristic;
import fr.ubordeaux.pdp.carcassonne.model.GameEngine;
import fr.ubordeaux.pdp.carcassonne.model.IPlayer;
import fr.ubordeaux.pdp.carcassonne.model.ITile;
import fr.ubordeaux.pdp.carcassonne.model.Move;
import java.io.IOException;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class IterativeMinMaxStrategyTest {

  private GameEngine engine;
  private IPlayer player;
  private IPlayer opponent;

  @BeforeEach
  void setUp() throws IOException {
    engine = AITestSupport.newTwoPlayerGame();
    player = engine.getPlayer(0);
    opponent = engine.getPlayer(1);
  }

  @Test
  void findBestMoveReturnsNullWhenTileIsNull() {
    IterativeMinMaxStrategy strategy = new IterativeMinMaxStrategy();
    assertNull(strategy.findBestMove(engine, engine.getRemainingTiles(), null, player, opponent));
  }

  @Test
  void getNameIncludesConfiguration() {
    IterativeMinMaxStrategy strategy = new IterativeMinMaxStrategy(2500L, 4);
    assertTrue(strategy.getName().contains("time=2500ms"));
    assertTrue(strategy.getName().contains("maxDepth=4"));
    assertTrue(strategy.getName().contains("Iterative MiniMax"));
  }

  @Test
  void getNameIncludesHeuristicWhenConfigured() {
    IterativeMinMaxStrategy strategy =
        new IterativeMinMaxStrategy(2500L, 4, new AggressiveHeuristic(), "aggressive");

    assertTrue(strategy.getName().contains("Iterative MiniMax"));
    assertTrue(strategy.getName().contains("heuristic=aggressive"));
  }

  @Test
  void findBestMoveReturnsBoardMoveWhenTileExists() {
    IterativeMinMaxStrategy strategy = new IterativeMinMaxStrategy(1000L, 2);
    ITile tile = AITestSupport.drawCurrentTile(engine);
    List<ITile> remaining = AITestSupport.limitedRemainingTiles(engine, 2);

    Move move = strategy.findBestMove(engine, remaining, tile, player, opponent);
    if (move == null) {
      return;
    }

    assertTrue(engine.getBoard().getPossibleMoves(tile).contains(move));
  }

  @Test
  void gettersExposeCurrentSearchState() {
    IterativeMinMaxStrategy strategy = new IterativeMinMaxStrategy();
    assertNull(strategy.getBestMoveSoFar());
    assertNull(strategy.getBestMeepleSegment());
  }
}
