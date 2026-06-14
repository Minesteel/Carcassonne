package fr.ubordeaux.pdp.carcassonne.model.game;

// import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import fr.ubordeaux.pdp.carcassonne.config.GameConfig;
import fr.ubordeaux.pdp.carcassonne.model.GameEngine;
import fr.ubordeaux.pdp.carcassonne.model.IPlayer;
import fr.ubordeaux.pdp.carcassonne.model.Player;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.TestInstance.Lifecycle;

/** Test class for GameSaver filename handling. */
@TestInstance(Lifecycle.PER_CLASS)
public class GameSaverFilenameTest {

  ArrayList<IPlayer> players = new ArrayList<>();
  List<String> playersList = Arrays.asList("michel", "augustin");

  @BeforeAll
  void setup() {
    players.add(new Player("michel", 0));
    players.add(new Player("augustin", 1));
  }

  @AfterAll
  void deleteTestsFolder() {
    Path path = Paths.get("games_save/test/");
    Path path2 = Paths.get("games_save/test2/");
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
    try {
      Files.walk(path2)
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
  void extentionProblem() throws IOException {
    GameConfig config1 = new GameConfig.Builder().saveFilePath("games_save/test/test1.carcassonne")
        .build();
    GameConfig config2 = new GameConfig.Builder().saveFilePath("games_save/test/test2.carcassonn")
        .build();
    GameConfig config3 = new GameConfig.Builder().saveFilePath("games_save/test/test3.").build();
    final GameConfig config4 = new GameConfig.Builder().saveFilePath("games_save/test/test4")
        .build();

    GameEngine engine1 = new GameEngine(config1);
    GameEngine engine2 = new GameEngine(config1);
    GameEngine engine3 = new GameEngine(config2);
    final GameEngine engine4 = new GameEngine(config3);

    engine1.newGame(playersList);
    engine2.newGame(playersList);
    engine3.newGame(playersList);
    engine4.newGame(playersList);

    new GameSaver(config1, "", 0, engine1.getBoard(), players);
    new GameSaver(config2, "", 0, engine2.getBoard(), players);
    new GameSaver(config3, "", 0, engine3.getBoard(), players);
    new GameSaver(config4, "", 0, engine4.getBoard(), players);

    File file1 = new File("games_save/test/test1.carcassonne");
    File file2 = new File("games_save/test/test2.carcassonne");
    File file3 = new File("games_save/test/test3.carcassonne");
    final File file4 = new File("games_save/test/test4.carcassonne");

    assertTrue(file1.exists());
    assertTrue(file2.exists());
    assertTrue(file3.exists());
    assertTrue(file4.exists());
  }

  @Test
  void folderProblem() throws IOException {
    GameConfig config1 = new GameConfig.Builder().saveFilePath("/test2/test1.carcassonne").build();
    GameConfig config2 = new GameConfig.Builder().saveFilePath("test2/test2.carcassonn").build();
    GameConfig config3 = new GameConfig.Builder().saveFilePath("games_save/test2/test3.").build();
    final GameConfig config4 = new GameConfig.Builder().saveFilePath("games_save/test2/test4")
        .build();

    GameEngine engine1 = new GameEngine(config1);
    GameEngine engine2 = new GameEngine(config1);
    GameEngine engine3 = new GameEngine(config2);
    final GameEngine engine4 = new GameEngine(config3);

    engine1.newGame(playersList);
    engine2.newGame(playersList);
    engine3.newGame(playersList);
    engine4.newGame(playersList);

    new GameSaver(config1, "", 0, engine1.getBoard(), players);
    new GameSaver(config2, "", 0, engine2.getBoard(), players);
    new GameSaver(config3, "", 0, engine3.getBoard(), players);
    new GameSaver(config4, "", 0, engine4.getBoard(), players);

    File file1 = new File("games_save/test1.carcassonne");
    File file1bis = new File("games_save/test2/test1.carcassonne");
    File file2 = new File("games_save/test2.carcassonne");
    final File file2bis = new File("games_save/test2/test2.carcassonne");
    final File file3 = new File("games_save/test2/test3.carcassonne");
    final File file4 = new File("games_save/test2/test4.carcassonne");

    assertTrue(file1.exists());
    assertFalse(file1bis.exists());
    assertTrue(file2.exists());
    assertFalse(file2bis.exists());
    assertTrue(file3.exists());
    assertTrue(file4.exists());
  }

  @Test
  void defaultFilename() throws IOException {
    deleteLastSave();
    GameConfig config1 = new GameConfig.Builder().build();
    final GameConfig config2 = new GameConfig.Builder().saveFilePath("games_save/.carssonne")
        .build();

    GameEngine engine1 = new GameEngine(config1);
    GameEngine engine2 = new GameEngine(config1);

    engine1.newGame(playersList);
    engine2.newGame(playersList);

    new GameSaver(config1, "", 0, engine1.getBoard(), players);

    File file1 = new File(config1.getSaveFilePath());
    assertTrue(file1.exists());
    deleteLastSave();

    new GameSaver(config2, "", 0, engine2.getBoard(), players);
    File file2 = new File("games_save/.carcassonne");
    assertFalse(file2.exists());
    assertTrue(file1.exists());
    deleteLastSave();
  }

  void deleteLastSave() {
    Path path = Paths.get("games_save/last_save.carcassonne");
    try {
      Files.delete(path);
    } catch (Exception ignored) {
      // expected
    }
  }
}
