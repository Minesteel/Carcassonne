package fr.ubordeaux.pdp.carcassonne.ai;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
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

@SuppressWarnings({
    "checkstyle:MissingJavadocType",
    "checkstyle:MagicNumber",
    "checkstyle:AbbreviationAsWordInName"
})
class AICoverageTest {

  private GameEngine engine;
  private IPlayer player;
  private IPlayer opponent;

  @BeforeEach
  void setUp() throws IOException {
    engine = AITestSupport.newTwoPlayerGame();
    player = engine.getPlayer(0);
    opponent = engine.getPlayer(1);
  }

  // ── RandomStrategy additional coverage ──

  @Test
  void randomStrategyGetBestMoveSoFarNullBeforeSearch() {
    RandomStrategy strategy = new RandomStrategy(42L);
    assertNull(strategy.getBestMoveSoFar());
  }

  @Test
  void randomStrategyGetBestMeepleSegmentNullBeforeSearch() {
    RandomStrategy strategy = new RandomStrategy(42L);
    assertNull(strategy.getBestMeepleSegment());
  }

  @Test
  void randomStrategyDefaultConstructor() {
    RandomStrategy strategy = new RandomStrategy();
    assertEquals("Random", strategy.getName());
  }

  // ── MiniMaxStrategy additional coverage ──

  @Test
  void miniMaxStrategyGetNameIncludesDepth() {
    MiniMaxStrategy strategy = new MiniMaxStrategy(3);
    assertTrue(strategy.getName().contains("3"));
  }

  @Test
  void miniMaxStrategyDefaultConstructor() {
    MiniMaxStrategy strategy = new MiniMaxStrategy();
    assertNotNull(strategy.getName());
  }

  @Test
  void miniMaxStrategyGetBestMoveSoFarNullBeforeSearch() {
    MiniMaxStrategy strategy = new MiniMaxStrategy();
    assertNull(strategy.getBestMoveSoFar());
  }

  @Test
  void miniMaxStrategyGetBestMeepleSegmentNullBeforeSearch() {
    MiniMaxStrategy strategy = new MiniMaxStrategy();
    assertNull(strategy.getBestMeepleSegment());
  }

  @Test
  void miniMaxStrategyWithTimeBudget() {
    MiniMaxStrategy strategy = new MiniMaxStrategy(2, 1000L);
    assertTrue(strategy.getName().contains("MiniMax"));
  }

  // ── IterativeMinMaxStrategy additional coverage ──

  @Test
  void iterativeMinMaxStrategyDefaultConstructor() {
    IterativeMinMaxStrategy strategy = new IterativeMinMaxStrategy();
    assertNotNull(strategy.getName());
  }

  @Test
  void iterativeMinMaxStrategyGetBestMoveSoFarNull() {
    IterativeMinMaxStrategy strategy = new IterativeMinMaxStrategy();
    assertNull(strategy.getBestMoveSoFar());
  }

  @Test
  void iterativeMinMaxStrategyGetBestMeepleSegmentNull() {
    IterativeMinMaxStrategy strategy = new IterativeMinMaxStrategy();
    assertNull(strategy.getBestMeepleSegment());
  }

  // ── MCTSStrategy additional coverage ──

  @Test
  void mctsStrategyDefaultConstructor() {
    MCTSStrategy strategy = new MCTSStrategy();
    assertTrue(strategy.getName().contains("MCTS"));
  }

  @Test
  void mctsStrategyGetBestMoveSoFarNull() {
    MCTSStrategy strategy = new MCTSStrategy();
    assertNull(strategy.getBestMoveSoFar());
  }

  @Test
  void mctsStrategyGetBestMeepleSegmentNull() {
    MCTSStrategy strategy = new MCTSStrategy();
    assertNull(strategy.getBestMeepleSegment());
  }

  // ── MiniMax core coverage ──

  @Test
  void miniMaxDefaultConstructor() {
    MiniMax mm = new MiniMax();
    assertNull(mm.getBestMoveSoFar());
    assertNull(mm.getBestMeepleSegment());
  }

  @Test
  void miniMaxFindBestMoveWithValidTile() {
    ITile tile = AITestSupport.drawCurrentTile(engine);
    List<Move> moves = engine.getBoard().getPossibleMoves(tile);
    if (!moves.isEmpty()) {
      MiniMax mm = new MiniMax();
      Move result = mm.findBestMove(engine, engine.getRemainingTiles(), tile, player, opponent);
      assertNotNull(result);
    }
  }

  // ── IterativeMinMax core coverage ──

  @Test
  void iterativeMinMaxDefaultConstructor() {
    IterativeMinMax imm = new IterativeMinMax();
    assertNull(imm.getBestMoveSoFar());
    assertNull(imm.getBestMeepleSegment());
  }

  // ── Hint coverage ──

  @Test
  void hintSuggestMoveWithValidTile() {
    ITile tile = AITestSupport.drawCurrentTile(engine);
    List<Move> moves = engine.getBoard().getPossibleMoves(tile);
    if (!moves.isEmpty()) {
      Hint hint = new Hint();
      Move result = hint.suggestMove(engine, tile, player);
      assertNotNull(result);
    }
  }

  @Test
  void hintSuggestMeepleSegmentNullBeforeSearch() {
    Hint hint = new Hint();
    assertNull(hint.suggestMeepleSegment());
  }
}
