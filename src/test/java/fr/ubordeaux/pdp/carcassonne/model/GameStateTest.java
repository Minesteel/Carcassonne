package fr.ubordeaux.pdp.carcassonne.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.junit.jupiter.api.Test;

@SuppressWarnings({"checkstyle:MissingJavadocType", "checkstyle:MagicNumber"})
class GameStateTest {

  @Test
  void testAllValues() {
    assertEquals(3, GameState.values().length);
  }

  @Test
  void testInit() {
    assertNotNull(GameState.INIT);
    assertEquals("INIT", GameState.INIT.name());
  }

  @Test
  void testInGame() {
    assertNotNull(GameState.IN_GAME);
    assertEquals("IN_GAME", GameState.IN_GAME.name());
  }

  @Test
  void testGameOver() {
    assertNotNull(GameState.GAME_OVER);
    assertEquals("GAME_OVER", GameState.GAME_OVER.name());
  }

  @Test
  void testValueOf() {
    assertEquals(GameState.INIT, GameState.valueOf("INIT"));
    assertEquals(GameState.IN_GAME, GameState.valueOf("IN_GAME"));
    assertEquals(GameState.GAME_OVER, GameState.valueOf("GAME_OVER"));
  }
}
