package fr.ubordeaux.pdp.carcassonne.model.game;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import fr.ubordeaux.pdp.carcassonne.config.GameConfig;
import fr.ubordeaux.pdp.carcassonne.model.GameEngine;
import fr.ubordeaux.pdp.carcassonne.model.IPlayer;
import fr.ubordeaux.pdp.carcassonne.model.ITile;
import fr.ubordeaux.pdp.carcassonne.model.Player;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.TestInstance.Lifecycle;

/** Test class for GameLoader. */
@TestInstance(Lifecycle.PER_CLASS)
public class GameLoaderTest {
  private GameConfig config;
  private GameConfig config2;
  ArrayList<IPlayer> players = new ArrayList<>();
  List<String> playersNames = new ArrayList<>();

  @BeforeAll
  void setUpGame() throws IOException {
    players.add(new Player("michel", 0));
    players.add(new Player("augustin", 1));

    playersNames.add(players.get(0).getUserName());
    playersNames.add(players.get(1).getUserName());

    config =
        new GameConfig.Builder()
            .seed(0)
            .saveFilePath("games_save/testLoad/test1.carcassonne")
            .build();

    config2 = new GameConfig.Builder().seed(1).build();
  }

  // @AfterAll
  void deleteTestsFolder() {
    Path path = Paths.get("games_save/testLoad/");
    try {
      Files.walk(path)
          .sorted(Comparator.reverseOrder())
          .forEach(
              p -> {
                try {
                  Files.delete(p);
                } catch (IOException e) {
                  System.err.println("File doesn't exist :" + p);
                }
              });
    } catch (IOException ignored) {
      // expected
    }
  }

  @Test
  void finishGameTest() throws IOException {
    GameEngine engine1 = new GameEngine(config);
    engine1.newGame(playersNames);
    int index = 0;
    engine1.drawTile();
    while (!engine1.isEndGame()) {
      ITile tile = engine1.getCurrentTile();
      System.out.println(tile);
      engine1.placeTile(engine1.getBoard().getPossibleMoves(tile).getFirst(), tile);
      index++;
      engine1.drawTile();
    }
    engine1.saveGame(false, config.getSaveFilePath());
    System.out.println(index);
    assertTrue(engine1.isEndGame());
  }

  @Test
  void test1GameTest() throws IOException {
    GameEngine engine1 = new GameEngine(config);
    engine1.newGame(playersNames);
    int index = 0;
    engine1.drawTile();
    for (int i = 0; i < 20; i++) {
      ITile tile = engine1.getCurrentTile();
      // System.out.println(tile);
      engine1.placeTile(engine1.getBoard().getPossibleMoves(tile).getFirst(), tile);
      index++;
      engine1.drawTile();
    }
    engine1.saveGame(false, "games_save/testLoad/test3.carcassonne");
    // System.out.println(index);
    assertFalse(engine1.isEndGame());

    GameEngine engine2 = new GameEngine(config2);
    engine2.loadGame("games_save/testLoad/test3.carcassonne");

    for (int i = 0; i < 20; i++) {
      System.out.println(
          i
              + " :engine1 : "
              + engine1.getTiles().get(i)
              + ", engine2 : "
              + engine2.getTiles().get(i));
      assertEquals(engine1.getTiles().get(i), engine2.getTiles().get(i));
    }
    // System.out.println(engine2.getTiles());
    // System.out.println(engine2.getCurrentTurn());

  }
}
