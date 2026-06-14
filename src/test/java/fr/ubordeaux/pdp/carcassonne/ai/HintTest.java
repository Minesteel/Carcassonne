package fr.ubordeaux.pdp.carcassonne.ai;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import fr.ubordeaux.pdp.carcassonne.model.GameEngine;
import fr.ubordeaux.pdp.carcassonne.model.IGameEngine;
import fr.ubordeaux.pdp.carcassonne.model.IPlayer;
import fr.ubordeaux.pdp.carcassonne.model.ITile;
import fr.ubordeaux.pdp.carcassonne.model.Move;
import java.io.IOException;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

@SuppressWarnings("checkstyle:AbbreviationAsWordInName")
class HintTest {

  private GameEngine engine;
  private IPlayer player;

  @BeforeEach
  void setUp() throws IOException {
    engine = AITestSupport.newTwoPlayerGame();
    player = engine.getPlayer(0);
  }

  @Test
  void suggestMoveReturnsNullOnInvalidArguments() {
    Hint hint = new Hint();
    assertNull(hint.suggestMove(null, null, null));
  }

  @Test
  void suggestMoveReturnsAValidMoveWhenPossible() {
    ITile tile = AITestSupport.drawCurrentTile(engine);
    Hint hint = new Hint();

    Move suggested = hint.suggestMove(engine, tile, player);
    List<Move> possibleMoves = engine.getBoard().getPossibleMoves(tile);

    if (possibleMoves.isEmpty()) {
      assertNull(suggested);
      return;
    }
    assertTrue(possibleMoves.contains(suggested));
  }

  @Test
  void suggestMeepleSegmentIsNullBeforeAnySearch() {
    Hint hint = new Hint();
    assertNull(hint.suggestMeepleSegment());
  }

  @Test
  void suggestMoveReturnsNullWithSinglePlayerAndNoBoard() {
    final Hint hint = new Hint();
    IGameEngine mockedEngine = mock(IGameEngine.class);
    final ITile mockedTile = mock(ITile.class);

    when(mockedEngine.getPlayerCount()).thenReturn(1);
    when(mockedEngine.getPlayer(0)).thenReturn(player);
    when(mockedEngine.getRemainingTiles()).thenReturn(List.of());
    when(mockedEngine.getBoard()).thenReturn(null);

    assertNull(hint.suggestMove(mockedEngine, mockedTile, player));
  }
}
