package fr.ubordeaux.pdp.carcassonne.ai;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import fr.ubordeaux.pdp.carcassonne.ai.heuristic.AggressiveHeuristic;
import fr.ubordeaux.pdp.carcassonne.model.GameEngine;
import fr.ubordeaux.pdp.carcassonne.model.IPlayer;
import java.io.IOException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class AggressiveHeuristicTest {

  private GameEngine engine;
  private IPlayer player;
  private IPlayer opponent;
  private AggressiveHeuristic heuristic;

  @BeforeEach
  void setUp() throws IOException {
    engine = AITestSupport.newTwoPlayerGame();
    player = engine.getPlayer(0);
    opponent = engine.getPlayer(1);
    heuristic = new AggressiveHeuristic();
  }

  @Test
  void evaluateIsZeroOnInitialBoard() {
    double score = heuristic.evaluate(engine.getBoard(), player, opponent);
    assertEquals(0.0, score, 0.001);
  }

  @Test
  void evaluateReflectsScoreDifference() {
    player.addScore(8);
    double score = heuristic.evaluate(engine.getBoard(), player, opponent);
    assertTrue(score > 0.0);
  }

  @Test
  void evaluatePenalizesOpponentLead() {
    opponent.addScore(8);
    double score = heuristic.evaluate(engine.getBoard(), player, opponent);
    assertTrue(score < 0.0);
  }
}
