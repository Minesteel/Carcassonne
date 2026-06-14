package fr.ubordeaux.pdp.carcassonne.ai;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import fr.ubordeaux.pdp.carcassonne.model.GameEngine;
import fr.ubordeaux.pdp.carcassonne.model.IBoard;
import fr.ubordeaux.pdp.carcassonne.model.IGameEngine;
import fr.ubordeaux.pdp.carcassonne.model.IPlayer;
import fr.ubordeaux.pdp.carcassonne.model.ITile;
import fr.ubordeaux.pdp.carcassonne.model.Move;
import fr.ubordeaux.pdp.carcassonne.model.SideType;
import java.io.IOException;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class RandomStrategyTest {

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
    List<Move> possibleMoves = engine.getBoard().getPossibleMoves(tile);

    RandomStrategy strategy = new RandomStrategy(123L);
    Move move = strategy.findBestMove(engine, engine.getRemainingTiles(), tile, player, opponent);

    if (possibleMoves.isEmpty()) {
      assertNull(move);
      return;
    }

    assertTrue(possibleMoves.contains(move));
    assertEquals(move, strategy.getBestMoveSoFar());
  }

  @Test
  void getNameIsRandom() {
    RandomStrategy strategy = new RandomStrategy(123L);
    assertEquals("Random", strategy.getName());
  }

  @Test
  void findBestMoveReturnsNullWhenNoPossibleMoveExists() {
    IGameEngine mockedEngine = mock(IGameEngine.class);
    IBoard mockedBoard = mock(IBoard.class);
    ITile mockedTile = mock(ITile.class);

    when(mockedEngine.getBoard()).thenReturn(mockedBoard);
    when(mockedBoard.getPossibleMoves(mockedTile)).thenReturn(List.of());

    RandomStrategy strategy = new RandomStrategy(1L);
    Move move = strategy.findBestMove(mockedEngine, List.of(), mockedTile, player, opponent);

    assertNull(move);
    assertNull(strategy.getBestMoveSoFar());
    assertNull(strategy.getBestMeepleSegment());
  }

  @Test
  void findBestMoveCanPickMeepleSegmentWhenValidSegmentsExist() {
    IGameEngine mockedEngine = mock(IGameEngine.class);
    IBoard mockedBoard = mock(IBoard.class);
    ITile mockedTile = mock(ITile.class);
    Move onlyMove = new Move(0, 0, 0);

    when(mockedEngine.getBoard()).thenReturn(mockedBoard);
    when(mockedBoard.getPossibleMoves(mockedTile)).thenReturn(List.of(onlyMove));
    when(mockedTile.getId()).thenReturn(7);
    when(mockedTile.getSide(0)).thenReturn(SideType.FIELD);
    when(mockedTile.getSide(1)).thenReturn(SideType.FIELD);
    when(mockedTile.getSide(2)).thenReturn(SideType.FIELD);
    when(mockedTile.getSide(3)).thenReturn(SideType.FIELD);
    when(mockedTile.hasMonastery()).thenReturn(true);
    doNothing().when(mockedTile).setRotation(0);
    doNothing().when(mockedBoard).placeTile(mockedTile, onlyMove);
    doNothing().when(mockedBoard).removeTile(onlyMove);
    when(mockedBoard.isValidMeeple(any(), eq(player))).thenReturn(true);

    boolean foundMeeplePlacement = false;
    for (long seed = 0; seed < 200; seed++) {
      RandomStrategy strategy = new RandomStrategy(seed);
      strategy.findBestMove(mockedEngine, List.of(), mockedTile, player, opponent);
      if (strategy.getBestMeepleSegment() != null) {
        foundMeeplePlacement = true;
        break;
      }
    }

    assertTrue(foundMeeplePlacement);
  }
}
