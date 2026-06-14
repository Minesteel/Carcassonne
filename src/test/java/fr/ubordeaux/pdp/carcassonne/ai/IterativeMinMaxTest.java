package fr.ubordeaux.pdp.carcassonne.ai;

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

class IterativeMinMaxTest {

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
    IterativeMinMax iterative = new IterativeMinMax();
    Move move = iterative.findBestMove(engine, null, engine.getRemainingTiles(), player, opponent);

    assertNull(move);
    assertNull(iterative.getBestMoveSoFar());
    assertNull(iterative.getBestMeepleSegment());
  }

  @Test
  void findBestMoveReturnsBoardMoveOrNull() {
    ITile tile = AITestSupport.drawCurrentTile(engine);
    List<ITile> remaining = AITestSupport.limitedRemainingTiles(engine, 2);

    IterativeMinMax iterative = new IterativeMinMax(5_000_000L, 2);
    Move move = iterative.findBestMove(engine, tile, remaining, player, opponent);

    if (move == null) {
      return;
    }
    assertTrue(engine.getBoard().getPossibleMoves(tile).contains(move));
  }
}
