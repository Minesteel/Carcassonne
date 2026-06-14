package fr.ubordeaux.pdp.carcassonne.ai;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import fr.ubordeaux.pdp.carcassonne.ai.heuristic.Heuristic;
import fr.ubordeaux.pdp.carcassonne.config.GameConfig;
import fr.ubordeaux.pdp.carcassonne.model.GameEngine;
import fr.ubordeaux.pdp.carcassonne.model.IPlayer;
import java.io.IOException;
import java.util.Arrays;
import org.junit.jupiter.api.Test;

@SuppressWarnings({"checkstyle:MissingJavadocType", "checkstyle:MagicNumber"})
class HeuristicNewTest {

  @Test
  void testEvaluateEqualScores() throws IOException {
    GameConfig config = new GameConfig.Builder().seed(42).build();
    GameEngine engine = new GameEngine(config);
    engine.newGame(Arrays.asList("Alice", "Bob"));
    IPlayer p1 = engine.getPlayer(0);
    IPlayer p2 = engine.getPlayer(1);

    Heuristic h = new Heuristic();
    double score = h.evaluate(engine.getBoard(), p1, p2);
    // With no meeples placed and equal scores, evaluation should be ~0
    assertEquals(0.0, score, 0.01);
  }

  @Test
  void testEvaluateSymmetric() throws IOException {
    GameConfig config = new GameConfig.Builder().seed(42).build();
    GameEngine engine = new GameEngine(config);
    engine.newGame(Arrays.asList("Alice", "Bob"));
    IPlayer p1 = engine.getPlayer(0);
    IPlayer p2 = engine.getPlayer(1);

    Heuristic h = new Heuristic();
    double scoreP1 = h.evaluate(engine.getBoard(), p1, p2);
    double scoreP2 = h.evaluate(engine.getBoard(), p2, p1);
    // Symmetric: evaluate(p1,p2) == -evaluate(p2,p1) for the score component
    assertEquals(-scoreP2, scoreP1, 0.01);
  }

  @Test
  void testEvaluateAfterScoreChange() throws IOException {
    GameConfig config = new GameConfig.Builder().seed(42).build();
    GameEngine engine = new GameEngine(config);
    engine.newGame(Arrays.asList("Alice", "Bob"));
    IPlayer p1 = engine.getPlayer(0);
    IPlayer p2 = engine.getPlayer(1);

    p1.addScore(10);
    Heuristic h = new Heuristic();
    double score = h.evaluate(engine.getBoard(), p1, p2);
    // p1 has 10 more points, so score should be positive
    assertTrue(score > 0);
  }

  @Test
  void testEvaluateOpponentAdvantage() throws IOException {
    GameConfig config = new GameConfig.Builder().seed(42).build();
    GameEngine engine = new GameEngine(config);
    engine.newGame(Arrays.asList("Alice", "Bob"));
    IPlayer p1 = engine.getPlayer(0);
    IPlayer p2 = engine.getPlayer(1);

    p2.addScore(20);
    Heuristic h = new Heuristic();
    double score = h.evaluate(engine.getBoard(), p1, p2);
    // opponent has more points, so score should be negative
    assertTrue(score < 0);
  }

  @Test
  void testEvaluateMeepleAdvantage() throws IOException {
    GameConfig config = new GameConfig.Builder().seed(42).build();
    GameEngine engine = new GameEngine(config);
    engine.newGame(Arrays.asList("Alice", "Bob"));
    IPlayer p1 = engine.getPlayer(0);
    IPlayer p2 = engine.getPlayer(1);

    // Use meeples from p2 to create meeple disadvantage
    p2.useMeeple();
    p2.useMeeple();

    Heuristic h = new Heuristic();
    double score = h.evaluate(engine.getBoard(), p1, p2);
    // p1 has more meeples so slight advantage
    assertTrue(score > 0);
  }

  @Test
  void testEvaluateNotNull() throws IOException {
    GameConfig config = new GameConfig.Builder().seed(42).build();
    GameEngine engine = new GameEngine(config);
    engine.newGame(Arrays.asList("Alice", "Bob"));
    IPlayer p1 = engine.getPlayer(0);
    IPlayer p2 = engine.getPlayer(1);

    Heuristic h = new Heuristic();
    // Just verify it doesn't throw
    double score = h.evaluate(engine.getBoard(), p1, p2);
    assertNotEquals(Double.NaN, score);
  }
}
