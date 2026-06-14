package fr.ubordeaux.pdp.carcassonne.ai;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import fr.ubordeaux.pdp.carcassonne.config.GameConfig;
import fr.ubordeaux.pdp.carcassonne.model.GameEngine;
import fr.ubordeaux.pdp.carcassonne.model.IBoard;
import fr.ubordeaux.pdp.carcassonne.model.IPlayer;
import fr.ubordeaux.pdp.carcassonne.model.ITile;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

@SuppressWarnings("checkstyle:MissingJavadocType")
class SearchDepthRegressionTest {

  private GameEngine engine;
  private IPlayer player;
  private IPlayer opponent;

  @BeforeEach
  void setUp() throws IOException {
    GameConfig config =
        new GameConfig.Builder().seed(42).shuffleAlgorithm("fisher-yates").riverMode(false).build();

    engine = new GameEngine(config);
    engine.newGame(Arrays.asList("AI", "Opponent"));
    player = engine.getPlayer(0);
    opponent = engine.getPlayer(1);
  }

  @Test
  void miniMaxDepthTwoDoesNotCorruptSimulationState() {
    engine.drawTile();
    ITile tile = engine.getCurrentTile();
    assertNotNull(tile, "A tile must be available after draw");

    List<ITile> remainingTiles = engine.getRemainingTiles();
    List<ITile> limitedRemaining =
        new ArrayList<>(remainingTiles.subList(0, Math.min(2, remainingTiles.size())));
    assertFalse(limitedRemaining.isEmpty(), "Need at least one remaining tile for depth > 1");

    IBoard board = engine.getBoard();
    int tilesBefore = board.getTilesByPosition().size();
    final int graphNodesBefore = board.getGraph().getAllNodes().size();

    MiniMax miniMax = new MiniMax();
    assertDoesNotThrow(
        () -> miniMax.findBestMove(engine, tile, limitedRemaining, player, opponent, 2));
    assertDoesNotThrow(
        () -> miniMax.findBestMove(engine, tile, limitedRemaining, player, opponent, 2));

    assertEquals(
        tilesBefore,
        board.getTilesByPosition().size(),
        "MiniMax simulation must leave tile placements unchanged");
    assertEquals(
        graphNodesBefore,
        board.getGraph().getAllNodes().size(),
        "MiniMax simulation must leave graph node count unchanged");
  }
}
