package fr.ubordeaux.pdp.carcassonne.model.game;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import fr.ubordeaux.pdp.carcassonne.config.GameConfig;
import fr.ubordeaux.pdp.carcassonne.model.GameEngine;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

@SuppressWarnings({"checkstyle:MissingJavadocType", "checkstyle:MagicNumber"})
class GameLoaderCoverageTest {

  @TempDir Path tempDir;

  private Path writeSave(String content) throws IOException {
    Path f = tempDir.resolve("test.carcassonne");
    Files.writeString(f, content);
    return f;
  }

  @Test
  void testLoadBasicSave() throws IOException {
    String save =
        """
        [settings]
        saveFilePath:test.carcassonne;
        seed:42;
        verbose:false;
        debug:false;
        guiMode:false;
        blitzMode:false;
        blitzTimeMinutes:30;
        contestMode:false;
        shuffleAlgorithm:fisher-yates;
        numberOfPlayers:2;
        riverMode:false;
        pathOfDeck:json/basic_deck.json;
        aiStrategies:
        |
        [game]
        players:Alice;Bob
        turnPlayed:0
        |
        [history]
        1: FRFR;
        |\
        """;
    Path f = writeSave(save);
    GameConfig config = new GameConfig.Builder().seed(1).build();
    GameEngine engine = new GameEngine(config);
    GameLoader loader = new GameLoader(f.toString(), engine);
    assertNotNull(loader.getConfig());
    assertEquals(42, loader.getConfig().getSeed());
    assertEquals(0, loader.getTurnPlayed());
  }

  @Test
  void testLoadWithBlockComment() throws IOException {
    String save =
        """
        {
          This is a block comment
          spanning multiple lines
        }
        [settings]
        saveFilePath:test.carcassonne;
        seed:100;
        verbose:true;
        debug:true;
        guiMode:false;
        blitzMode:true;
        blitzTimeMinutes:5;
        contestMode:true;
        shuffleAlgorithm:naive;
        numberOfPlayers:3;
        riverMode:true;
        pathOfDeck:json/basic_deck.json;
        aiStrategies:
        |
        [game]
        players:A;B;C
        turnPlayed:0
        |
        [history]
        1: FRFR;
        |\
        """;
    Path f = writeSave(save);
    GameConfig config = new GameConfig.Builder().seed(1).build();
    GameEngine engine = new GameEngine(config);
    GameLoader loader = new GameLoader(f.toString(), engine);
    assertNotNull(loader.getConfig());
    assertEquals(100, loader.getConfig().getSeed());
    assertTrue(loader.getConfig().isVerbose());
    assertTrue(loader.getConfig().isDebug());
    assertTrue(loader.getConfig().isBlitzMode());
    assertEquals(5, loader.getConfig().getBlitzTimeMinutes());
    assertTrue(loader.getConfig().isContestMode());
    assertEquals("naive", loader.getConfig().getShuffleAlgorithm());
    assertEquals(3, loader.getConfig().getNumberOfPlayers());
  }

  @Test
  void testLoadWithLineComment() throws IOException {
    String save =
        """
        # This is a line comment
        # Another line comment
        [settings]
        saveFilePath:test.carcassonne;
        seed:77;
        verbose:false;
        debug:false;
        guiMode:false;
        blitzMode:false;
        blitzTimeMinutes:30;
        contestMode:false;
        shuffleAlgorithm:fisher-yates;
        numberOfPlayers:2;
        riverMode:false;
        pathOfDeck:json/basic_deck.json;
        aiStrategies:
        |
        [game]
        players:X;Y
        turnPlayed:0
        |
        [history]
        1: FRFR;
        |\
        """;
    Path f = writeSave(save);
    GameConfig config = new GameConfig.Builder().seed(1).build();
    GameEngine engine = new GameEngine(config);
    GameLoader loader = new GameLoader(f.toString(), engine);
    assertEquals(77, loader.getConfig().getSeed());
  }

  @Test
  void testLoadWithHistoryMoves() throws IOException {
    // Use the fullgame.carcassonne exact format with real seed
    String save =
        """
        [settings]
        saveFilePath:test.carcassonne;
        seed:1251620100;
        verbose:false;
        debug:false;
        guiMode:false;
        blitzMode:false;
        blitzTimeMinutes:30;
        contestMode:false;
        shuffleAlgorithm:fisher-yates;
        numberOfPlayers:2;
        riverMode:false;
        pathOfDeck:json/basic_deck.json;
        aiStrategies:
        |
        [game]
        players:michel;augustin
        turnPlayed:5
        |
        [history]
        1: FRFR;
        2: CFFF;0-0-0;-
        3: FFCC;0-2-0;-
        4: CCRR;0-1-0;-
        5: FFFR/m;0-3-2;-
        6: CRFR;1-0-2;-
        |\
        """;
    Path f = writeSave(save);
    GameConfig config = new GameConfig.Builder().seed(1).build();
    GameEngine engine = new GameEngine(config);
    GameLoader loader = new GameLoader(f.toString(), engine);
    assertEquals(5, loader.getTurnPlayed());
    assertTrue(engine.getBoard().getTilesByPosition().size() > 1);
  }

  @Test
  void testLoadNonExistentFile() throws IOException {
    GameConfig config = new GameConfig.Builder().seed(1).build();
    GameEngine engine = new GameEngine(config);
    // Should not throw — catches IOException internally
    GameLoader loader = new GameLoader("/nonexistent/path/file.carcassonne", engine);
    // Config will be null because parsing never happened
    assertEquals(null, loader.getConfig());
  }

  @Test
  void testGettersAfterLoad() throws IOException {
    String save =
        """
        [settings]
        saveFilePath:test.carcassonne;
        seed:42;
        verbose:false;
        debug:false;
        guiMode:false;
        blitzMode:false;
        blitzTimeMinutes:30;
        contestMode:false;
        shuffleAlgorithm:fisher-yates;
        numberOfPlayers:2;
        riverMode:false;
        pathOfDeck:json/basic_deck.json;
        aiStrategies:
        |
        [game]
        players:P1;P2
        turnPlayed:0
        |
        [history]
        1: FRFR;
        |\
        """;
    Path f = writeSave(save);
    GameConfig config = new GameConfig.Builder().seed(1).build();
    GameEngine engine = new GameEngine(config);
    GameLoader loader = new GameLoader(f.toString(), engine);
    assertTrue(loader.getLinesIndex() >= 0);
    assertTrue(loader.getColumnIndex() >= 0);
  }
}
