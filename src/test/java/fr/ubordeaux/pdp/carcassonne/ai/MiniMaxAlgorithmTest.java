package fr.ubordeaux.pdp.carcassonne.ai;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import fr.ubordeaux.pdp.carcassonne.config.GameConfig;
import fr.ubordeaux.pdp.carcassonne.model.GameEngine;
import fr.ubordeaux.pdp.carcassonne.model.IPlayer;
import fr.ubordeaux.pdp.carcassonne.model.ITile;
import fr.ubordeaux.pdp.carcassonne.model.Move;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.Test;

@SuppressWarnings({"checkstyle:MissingJavadocType", "checkstyle:MagicNumber"})
class MiniMaxAlgorithmTest {

  @Test
  void testDefaultGetters() {
    MiniMax mm = new MiniMax();
    assertNull(mm.getBestMoveSoFar());
    assertNull(mm.getBestMeepleSegment());
  }

  @Test
  void testFindBestMoveEmptyMoves() throws IOException {
    GameConfig config = new GameConfig.Builder().seed(42).pathOfDeck("json/mini_deck.json").build();
    GameEngine engine = new GameEngine(config);
    engine.newGame(Arrays.asList("Alice", "Bob"));
    IPlayer p1 = engine.getPlayer(0);
    IPlayer p2 = engine.getPlayer(1);

    MiniMax mm = new MiniMax();
    // Use default depth overload
    engine.drawTile();
    ITile tile = engine.getCurrentTile();
    List<ITile> remaining = engine.getRemainingTiles();
    Move move = mm.findBestMove(engine, remaining, tile, p1, p2);
    assertNotNull(move);
  }

  @Test
  void testFindBestMoveWithDepth() throws IOException {
    GameConfig config = new GameConfig.Builder().seed(42).build();
    GameEngine engine = new GameEngine(config);
    engine.newGame(Arrays.asList("Alice", "Bob"));
    engine.drawTile();
    ITile tile = engine.getCurrentTile();
    IPlayer p1 = engine.getPlayer(0);
    IPlayer p2 = engine.getPlayer(1);
    List<ITile> remaining = engine.getRemainingTiles();

    MiniMax mm = new MiniMax();
    Move move = mm.findBestMove(engine, tile, remaining, p1, p2, 1);
    assertNotNull(move);
    assertNotNull(mm.getBestMoveSoFar());
  }

  @Test
  void testFindBestMoveDepthZero() throws IOException {
    GameConfig config = new GameConfig.Builder().seed(42).build();
    GameEngine engine = new GameEngine(config);
    engine.newGame(Arrays.asList("Alice", "Bob"));
    engine.drawTile();
    ITile tile = engine.getCurrentTile();
    IPlayer p1 = engine.getPlayer(0);
    IPlayer p2 = engine.getPlayer(1);

    MiniMax mm = new MiniMax();
    Move move = mm.findBestMove(engine, tile, List.of(), p1, p2, 1);
    assertNotNull(move);
  }
}
