package fr.ubordeaux.pdp.carcassonne.ai;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import fr.ubordeaux.pdp.carcassonne.model.GameEngine;
import fr.ubordeaux.pdp.carcassonne.model.IPlayer;
import fr.ubordeaux.pdp.carcassonne.model.ITile;
import fr.ubordeaux.pdp.carcassonne.model.Move;
import java.io.IOException;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class MiniMaxStrategyTest {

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
    MiniMaxStrategy strategy = new MiniMaxStrategy();
    assertNull(strategy.findBestMove(engine, engine.getRemainingTiles(), null, player, opponent));
  }

  @Test
  void findBestMoveTracksBestMoveSoFar() {
    ITile tile = AITestSupport.drawCurrentTile(engine);
    List<ITile> remaining = AITestSupport.limitedRemainingTiles(engine, 2);
    MiniMaxStrategy strategy = new MiniMaxStrategy(1);

    Move move = strategy.findBestMove(engine, remaining, tile, player, opponent);

    if (move == null) {
      return;
    }
    assertTrue(engine.getBoard().getPossibleMoves(tile).contains(move));
    assertEquals(move, strategy.getBestMoveSoFar());
  }

  @Test
  void getNameContainsDepth() {
    MiniMaxStrategy strategy = new MiniMaxStrategy(3);
    assertTrue(strategy.getName().contains("depth=3"));
  }
}
