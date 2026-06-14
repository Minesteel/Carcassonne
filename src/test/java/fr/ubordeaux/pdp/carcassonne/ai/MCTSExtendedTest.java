package fr.ubordeaux.pdp.carcassonne.ai;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import fr.ubordeaux.pdp.carcassonne.ai.heuristic.Heuristic;
import fr.ubordeaux.pdp.carcassonne.ai.mcts.UCTSelector;
import fr.ubordeaux.pdp.carcassonne.model.GameEngine;
import fr.ubordeaux.pdp.carcassonne.model.IPlayer;
import fr.ubordeaux.pdp.carcassonne.model.ITile;
import fr.ubordeaux.pdp.carcassonne.model.Move;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import org.junit.jupiter.api.Test;

@SuppressWarnings({
  "checkstyle:MissingJavadocType",
  "checkstyle:MagicNumber",
  "checkstyle:AbbreviationAsWordInName"
})
class MCTSExtendedTest {

  // ── constructor variants ──────────────────────────────────

  @Test
  void testDefaultConstructor() {
    MCTS mcts = new MCTS();
    assertNull(mcts.getBestMoveSoFar());
    assertNull(mcts.getBestMeepleSegment());
  }

  @Test
  void testTwoArgConstructor() {
    MCTS mcts = new MCTS(500, new Heuristic());
    assertNull(mcts.getBestMoveSoFar());
  }

  @Test
  void testThreeArgConstructor() {
    MCTS mcts = new MCTS(500, new Heuristic(), new UCTSelector());
    assertNull(mcts.getBestMoveSoFar());
  }

  @Test
  void testFourArgConstructor() {
    MCTS mcts = new MCTS(500, 10, new Heuristic(), new Random(42));
    assertNull(mcts.getBestMoveSoFar());
  }

  @Test
  void testNullHeuristicFallsBackToDefault() {
    MCTS mcts = new MCTS(500, 10, null, null);
    assertNull(mcts.getBestMoveSoFar());
  }

  @Test
  void testNullSelectionStrategyFallsBackToUCT() {
    MCTS mcts = new MCTS(500, 10, new Heuristic(), new Random(), null);
    assertNull(mcts.getBestMoveSoFar());
  }

  @Test
  void testTimeBudgetClampedToMin1() {
    MCTS mcts = new MCTS(-100, new Heuristic());
    // Should not throw; timeBudgetMs is clamped to 1
    assertNull(mcts.getBestMoveSoFar());
  }

  // ── findBestMove null / edge cases ────────────────────────

  @Test
  void testFindBestMoveNullEngine() {
    MCTS mcts = new MCTS();
    Move result = mcts.findBestMove(null, null, null, null, null);
    assertNull(result);
    assertNull(mcts.getBestMoveSoFar());
    assertNull(mcts.getBestMeepleSegment());
  }

  @Test
  void testFindBestMoveNullTile() throws IOException {
    GameEngine engine = AITestSupport.newTwoPlayerGame();
    MCTS mcts = new MCTS();
    IPlayer p = engine.getPlayer(0);
    Move result = mcts.findBestMove(engine, null, List.of(), p, engine.getPlayer(1));
    assertNull(result);
  }

  @Test
  void testFindBestMoveNullPlayer() throws IOException {
    GameEngine engine = AITestSupport.newTwoPlayerGame();
    ITile tile = AITestSupport.drawCurrentTile(engine);
    MCTS mcts = new MCTS();
    Move result = mcts.findBestMove(engine, tile, List.of(), null, null);
    assertNull(result);
  }

  // ── findBestMove with actual game ─────────────────────────

  @Test
  void testFindBestMoveReturnsMove() throws IOException {
    GameEngine engine = AITestSupport.newTwoPlayerGame();
    ITile tile = AITestSupport.drawCurrentTile(engine);
    IPlayer player = engine.getPlayer(0);
    IPlayer opponent = engine.getPlayer(1);
    List<ITile> remaining = AITestSupport.limitedRemainingTiles(engine, 5);

    // short time budget so test is fast
    MCTS mcts = new MCTS(200, 5, new Heuristic(), new Random(42));
    Move best = mcts.findBestMove(engine, tile, remaining, player, opponent);

    assertNotNull(best, "Should find at least one legal move");
    assertNotNull(mcts.getBestMoveSoFar());
  }

  @Test
  void testFindBestMoveWithNullRemainingTiles() throws IOException {
    GameEngine engine = AITestSupport.newTwoPlayerGame();
    ITile tile = AITestSupport.drawCurrentTile(engine);
    IPlayer player = engine.getPlayer(0);
    IPlayer opponent = engine.getPlayer(1);

    MCTS mcts = new MCTS(100, 3, new Heuristic(), new Random(42));
    Move best = mcts.findBestMove(engine, tile, null, player, opponent);
    // With null remaining tiles, rollout pool is empty but first legal action is returned
    assertNotNull(best);
  }

  @Test
  void testFindBestMoveWithEmptyRemainingTiles() throws IOException {
    GameEngine engine = AITestSupport.newTwoPlayerGame();
    ITile tile = AITestSupport.drawCurrentTile(engine);
    IPlayer player = engine.getPlayer(0);
    IPlayer opponent = engine.getPlayer(1);

    MCTS mcts = new MCTS(100, 3, new Heuristic(), new Random(42));
    Move best = mcts.findBestMove(engine, tile, new ArrayList<>(), player, opponent);
    assertNotNull(best);
  }

  @Test
  void testFindBestMoveWithCustomSelector() throws IOException {
    GameEngine engine = AITestSupport.newTwoPlayerGame();
    ITile tile = AITestSupport.drawCurrentTile(engine);
    IPlayer player = engine.getPlayer(0);
    IPlayer opponent = engine.getPlayer(1);
    List<ITile> remaining = AITestSupport.limitedRemainingTiles(engine, 3);

    MCTS mcts = new MCTS(150, new Heuristic(), new UCTSelector(new Random(99)));
    Move best = mcts.findBestMove(engine, tile, remaining, player, opponent);
    assertNotNull(best);
  }

  @Test
  void testMultipleSearchesAreIndependent() throws IOException {
    GameEngine engine = AITestSupport.newTwoPlayerGame();
    ITile tile = AITestSupport.drawCurrentTile(engine);
    IPlayer player = engine.getPlayer(0);
    IPlayer opponent = engine.getPlayer(1);
    List<ITile> remaining = AITestSupport.limitedRemainingTiles(engine, 3);

    MCTS mcts = new MCTS(100, 3, new Heuristic(), new Random(42));
    Move first = mcts.findBestMove(engine, tile, remaining, player, opponent);
    assertNotNull(first);

    // Second search should also work (undo restores state)
    Move second = mcts.findBestMove(engine, tile, remaining, player, opponent);
    assertNotNull(second);
  }

  @Test
  void testBoardStateRestoredAfterSearch() throws IOException {
    GameEngine engine = AITestSupport.newTwoPlayerGame();
    ITile tile = AITestSupport.drawCurrentTile(engine);
    IPlayer player = engine.getPlayer(0);
    IPlayer opponent = engine.getPlayer(1);
    List<ITile> remaining = AITestSupport.limitedRemainingTiles(engine, 3);

    int tileCountBefore = engine.getBoard().getTilesByPosition().size();
    MCTS mcts = new MCTS(100, 3, new Heuristic(), new Random(42));
    mcts.findBestMove(engine, tile, remaining, player, opponent);

    // Board state should be restored after MCTS search
    int tileCountAfter = engine.getBoard().getTilesByPosition().size();
    assertTrue(
        tileCountAfter == tileCountBefore,
        "Board tile count should be unchanged after MCTS search");
  }
}
