package fr.ubordeaux.pdp.carcassonne.ai;

import fr.ubordeaux.pdp.carcassonne.config.GameConfig;
import fr.ubordeaux.pdp.carcassonne.model.GameEngine;
import fr.ubordeaux.pdp.carcassonne.model.ITile;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@SuppressWarnings("checkstyle:AbbreviationAsWordInName")
final class AITestSupport {

  private AITestSupport() {}

  static GameEngine newTwoPlayerGame() throws IOException {
    GameConfig config =
        new GameConfig.Builder().seed(42).shuffleAlgorithm("fisher-yates").riverMode(false).build();
    GameEngine engine = new GameEngine(config);
    engine.newGame(Arrays.asList("AI", "Opponent"));
    return engine;
  }

  static ITile drawCurrentTile(GameEngine engine) {
    engine.drawTile();
    return engine.getCurrentTile();
  }

  static List<ITile> limitedRemainingTiles(GameEngine engine, int maxSize) {
    List<ITile> remaining = engine.getRemainingTiles();
    return new ArrayList<>(remaining.subList(0, Math.min(maxSize, remaining.size())));
  }
}
