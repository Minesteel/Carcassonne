package fr.ubordeaux.pdp.carcassonne.ai;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import fr.ubordeaux.pdp.carcassonne.ai.heuristic.AggressiveHeuristic;
import fr.ubordeaux.pdp.carcassonne.ai.heuristic.DefensiveHeuristic;
import fr.ubordeaux.pdp.carcassonne.model.GameEngine;
import fr.ubordeaux.pdp.carcassonne.model.IBoard;
import fr.ubordeaux.pdp.carcassonne.model.IGameEngine;
import fr.ubordeaux.pdp.carcassonne.model.IPlayer;
import fr.ubordeaux.pdp.carcassonne.model.ITile;
import fr.ubordeaux.pdp.carcassonne.model.Move;
import java.io.IOException;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

@SuppressWarnings({"checkstyle:MissingJavadocType", "checkstyle:AbbreviationAsWordInName"})
class MiniMaxFallbackPathsTest {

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
  void findBestMoveReturnsNullWhenBoardIsNullOnGenericEngine() {
    IGameEngine genericEngine = mock(IGameEngine.class);
    ITile tile = mock(ITile.class);

    when(genericEngine.getBoard()).thenReturn(null);

    MiniMax miniMax = new MiniMax();
    Move move =
        miniMax.findBestMove(genericEngine, tile, List.of(), player, opponent, 2, Long.MAX_VALUE);

    assertNull(move);
  }

  @Test
  void findBestMoveReturnsNullWhenNoPossibleMoveOnGenericEngine() {
    IGameEngine genericEngine = mock(IGameEngine.class);
    IBoard board = mock(IBoard.class);
    ITile tile = mock(ITile.class);

    when(genericEngine.getBoard()).thenReturn(board);
    when(board.getPossibleMoves(tile)).thenReturn(List.of());

    MiniMax miniMax = new MiniMax();
    Move move =
        miniMax.findBestMove(genericEngine, tile, List.of(), player, opponent, 2, Long.MAX_VALUE);

    assertNull(move);
  }

  @Test
  void findBestMoveReturnsFirstPossibleMoveOnGenericEngine() {
    IGameEngine genericEngine = mock(IGameEngine.class);
    IBoard board = mock(IBoard.class);
    ITile tile = mock(ITile.class);
    Move first = new Move(0, 0, 0);
    Move second = new Move(0, 1, 2);

    when(genericEngine.getBoard()).thenReturn(board);
    when(board.getPossibleMoves(tile)).thenReturn(List.of(first, second));

    MiniMax miniMax = new MiniMax();
    Move move =
        miniMax.findBestMove(genericEngine, tile, List.of(), player, opponent, 2, Long.MAX_VALUE);

    assertEquals(first, move);
  }

  @Test
  void findBestMoveReturnsNullImmediatelyWhenDeadlineAlreadyExpired() {
    ITile tile = AITestSupport.drawCurrentTile(engine);

    MiniMax miniMax = new MiniMax();
    Move move =
        miniMax.findBestMove(
            engine, tile, engine.getRemainingTiles(), player, opponent, 2, Long.MIN_VALUE);

    assertNull(move);
    assertNull(miniMax.getBestMoveSoFar());
    assertNull(miniMax.getBestMeepleSegment());
  }

  @Test
  void miniMaxStrategyReturnsNullWhenTileIsNull() {
    MiniMaxStrategy strategy = new MiniMaxStrategy(2, 2500L);

    Move move = strategy.findBestMove(engine, engine.getRemainingTiles(), null, player, opponent);

    assertNull(move);
    assertNull(strategy.getBestMoveSoFar());
    assertNull(strategy.getBestMeepleSegment());
  }

  @Test
  void miniMaxStrategyNameCoversAllFormattingBranches() {
    MiniMaxStrategy defaultStrategy = new MiniMaxStrategy();
    MiniMaxStrategy timedStrategy = new MiniMaxStrategy(3, 1200L);
    MiniMaxStrategy profiledStrategy =
        new MiniMaxStrategy(3, new AggressiveHeuristic(), "aggressive");
    final MiniMaxStrategy fullStrategy =
        new MiniMaxStrategy(4, 900L, new DefensiveHeuristic(), "defensive");

    assertEquals("MiniMax (depth=2)", defaultStrategy.getName());
    assertEquals("MiniMax (depth=3, time=1200ms)", timedStrategy.getName());
    assertEquals("MiniMax (depth=3, heuristic=aggressive)", profiledStrategy.getName());
    assertTrue(
        fullStrategy.getName().contains("MiniMax (depth=4, time=900ms, heuristic=defensive)"));
  }
}
