package fr.ubordeaux.pdp.carcassonne.model.game;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import fr.ubordeaux.pdp.carcassonne.config.GameConfig;
import fr.ubordeaux.pdp.carcassonne.model.GameEngine;
import fr.ubordeaux.pdp.carcassonne.model.IPlayer;
import fr.ubordeaux.pdp.carcassonne.model.ITile;
import fr.ubordeaux.pdp.carcassonne.model.Player;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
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

/** Test class for GameSaver and GameLoader integration. */
@TestInstance(Lifecycle.PER_CLASS)
public class GameSaverLoaderGameTest {

  ArrayList<IPlayer> players = new ArrayList<>();
  List<String> playersList = Arrays.asList("michel", "augustin");
  GameConfig config;
  GameEngine engine;

  @BeforeAll
  void setup() throws IOException {
    players.add(new Player("michel", 0));
    players.add(new Player("augustin", 1));

    config =
        new GameConfig.Builder()
            .seed(1251620100)
            .saveFilePath("games_save/test2/test.carcassonne")
            .build();
    engine = new GameEngine(config);
    engine.newGame(playersList);

    engine.drawTile();
    while (!engine.isEndGame()) {
      ITile tile = engine.getCurrentTile();
      engine.placeTile(engine.getBoard().getPossibleMoves(tile).getFirst(), tile);
      engine.drawTile();
    }
    engine.saveGame(false, config.getSaveFilePath());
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

  private static void insertHashtagBetweenLines(String filePath, int lineIndex) throws IOException {
    File file = new File(filePath);
    List<String> lines = new ArrayList<>();

    try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
      String line;
      while ((line = reader.readLine()) != null) {
        lines.add(line);
      }
    }

    if (lineIndex < 0 || lineIndex >= lines.size() - 1) {
      throw new IllegalArgumentException("invalide Index.");
    }

    lines.add(lineIndex + 1, "#");

    try (BufferedWriter writer = new BufferedWriter(new FileWriter(file))) {
      for (String l : lines) {
        writer.write(l);
        writer.newLine();
      }
    }
  }

  private static void insertCommentsBetweenLines(String filePath, int lineIndex, String comment)
      throws IOException {
    File file = new File(filePath);
    List<String> lines = new ArrayList<>();

    try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
      String line;
      while ((line = reader.readLine()) != null) {
        lines.add(line);
      }
    }

    if (lineIndex < 0 || lineIndex >= lines.size() - 1) {
      throw new IllegalArgumentException("invalide Index.");
    }

    lines.add(lineIndex + 1, "/");
    lines.add(lineIndex + 2, "  " + comment);
    lines.add(lineIndex + 3, " /");

    try (BufferedWriter writer = new BufferedWriter(new FileWriter(file))) {
      for (String l : lines) {
        writer.write(l);
        writer.newLine();
      }
    }
  }

  @Test
  void halfGameSave() throws IOException {
    GameConfig config =
        new GameConfig.Builder()
            .seed(1251620100)
            .saveFilePath("games_save/fullgame.carcassonne")
            .build();
    GameEngine engine = new GameEngine(config);
    engine.newGame(playersList);

    int index = 0;
    engine.drawTile();
    for (int i = 0; i < 20 && !engine.isEndGame(); i++) {
      ITile tile = engine.getCurrentTile();
      engine.placeTile(engine.getBoard().getPossibleMoves(tile).getFirst(), tile);
      index++;
      engine.drawTile();
    }
    engine.saveGame(false, config.getSaveFilePath());
    assertFalse(engine.isEndGame());

    engine.saveGame(false, config.getSaveFilePath(), "full game save test");

    File saveFile = new File(config.getSaveFilePath());
    assertTrue(saveFile.exists());
  }

  @Test
  void fullGameSaveSuccessfullyWithComments() throws IOException {
    assertTrue(engine.isEndGame());
    engine.saveGame(false, config.getSaveFilePath(), "full game save test");

    File saveFile = new File(config.getSaveFilePath());
    assertTrue(saveFile.exists());

    List<String> lines = Files.readAllLines(Paths.get(config.getSaveFilePath()));
    assertTrue(
        lines.size() >= 3, "Save file should contain at least 3 lines for the message block");
    assertEquals("{", lines.get(0));
    assertEquals("full game save test", lines.get(1).trim());
    assertEquals("}", lines.get(2));

    int settingsIndex = lines.indexOf("[settings]");
    assertTrue(settingsIndex >= 0, "Save file must contain a [settings] section");
    assertEquals("saveFilePath:" + config.getSaveFilePath() + ";", lines.get(settingsIndex + 1));
    assertEquals("seed:" + config.getSeed() + ";", lines.get(settingsIndex + 2));
    assertEquals(
        "numberOfPlayers:" + config.getNumberOfPlayers() + ";", lines.get(settingsIndex + 10));
    assertEquals("pathOfDeck:" + config.getPathOfDeck() + ";", lines.get(settingsIndex + 12));

    int gameStateIndex = lines.indexOf("[game]");
    assertTrue(gameStateIndex >= 0, "Save file must contain a [game] section");
    assertEquals("players:michel;augustin", lines.get(gameStateIndex + 1));
    assertEquals("turnPlayed:" + engine.getCurrentTurn(), lines.get(gameStateIndex + 2));

    int historyIndex = lines.indexOf("[history]");
    assertTrue(historyIndex >= 0, "Save file must contain a [history] section");
    int historyLineCount = 0;
    for (int i = historyIndex + 1; i < lines.size(); i++) {
      if (lines.get(i).equals("|")) {
        break;
      }
      historyLineCount++;
    }
    assertEquals(
        engine.getBoard().getTilesHistory().size(),
        historyLineCount,
        "Saved history lines must match the board tile history size");
    assertTrue(engine.isEndGame(), "Game state should remain ended after save");
  }

  @Test
  void checkSkipComments() throws IOException {
    assertTrue(engine.isEndGame());
    engine.saveGame(false, config.getSaveFilePath(), "full game save test");

    String filePath = config.getSaveFilePath();
    insertHashtagBetweenLines(filePath, 0);
    insertCommentsBetweenLines(filePath, 1, "parasite comment");
    insertHashtagBetweenLines(filePath, 3);
    insertCommentsBetweenLines(filePath, 4, "another parasite comment");

    File saveFile = new File(filePath);
    assertTrue(saveFile.exists());

    List<String> lines = Files.readAllLines(Paths.get(filePath));
    assertTrue(lines.contains("#"), "Save file must contain inserted hash comments");
    assertTrue(lines.stream().anyMatch(l -> l.contains("parasite comment")));
    assertTrue(lines.stream().anyMatch(l -> l.contains("another parasite comment")));
    assertTrue(lines.stream().anyMatch(l -> l.trim().equals("full game save test")));

    assertTrue(lines.contains("saveFilePath:" + config.getSaveFilePath() + ";"));
    assertTrue(lines.contains("seed:" + config.getSeed() + ";"));
    assertTrue(lines.contains("numberOfPlayers:" + config.getNumberOfPlayers() + ";"));
    assertTrue(lines.contains("pathOfDeck:" + config.getPathOfDeck() + ";"));
    assertTrue(lines.contains("players:michel;augustin"));
    assertTrue(lines.stream().anyMatch(l -> l.startsWith("turnPlayed:")));

    int historyIndex = lines.indexOf("[history]");
    assertTrue(historyIndex >= 0, "Save file must contain a [history] section");
    int historyLineCount = 0;
    for (int i = historyIndex + 1; i < lines.size(); i++) {
      if (lines.get(i).equals("|")) {
        break;
      }
      historyLineCount++;
    }
    assertEquals(
        engine.getBoard().getTilesHistory().size(),
        historyLineCount,
        "Saved history lines must match the board tile history size");
    assertTrue(engine.isEndGame(), "Game state should remain ended after save");
  }
}
