package fr.ubordeaux.pdp.carcassonne.ai;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import fr.ubordeaux.pdp.carcassonne.model.GameEngine;
import fr.ubordeaux.pdp.carcassonne.model.IBoard;
import fr.ubordeaux.pdp.carcassonne.model.IPlayer;
import fr.ubordeaux.pdp.carcassonne.model.ITile;
import fr.ubordeaux.pdp.carcassonne.model.Move;
import java.io.IOException;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class MiniMaxTest {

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
  void findBestMoveReturnsBoardMoveOrNull() {
    ITile tile = AITestSupport.drawCurrentTile(engine);
    List<ITile> remaining = AITestSupport.limitedRemainingTiles(engine, 2);

    MiniMax miniMax = new MiniMax();
    Move bestMove = miniMax.findBestMove(engine, tile, remaining, player, opponent, 1);

    List<Move> possibleMoves = engine.getBoard().getPossibleMoves(tile);
    if (possibleMoves.isEmpty()) {
      assertNull(bestMove);
      return;
    }

    assertTrue(possibleMoves.contains(bestMove));
    assertEquals(bestMove, miniMax.getBestMoveSoFar());
  }

  @Test
  void searchDoesNotCorruptSimulationState() {
    ITile tile = AITestSupport.drawCurrentTile(engine);
    List<ITile> remaining = AITestSupport.limitedRemainingTiles(engine, 2);

    IBoard board = engine.getBoard();
    int tilesBefore = board.getTilesByPosition().size();
    int nodesBefore = board.getGraph().getAllNodes().size();

    MiniMax miniMax = new MiniMax();
    miniMax.findBestMove(engine, tile, remaining, player, opponent, 2);

    assertEquals(tilesBefore, board.getTilesByPosition().size());
    assertEquals(nodesBefore, board.getGraph().getAllNodes().size());
  }
}
