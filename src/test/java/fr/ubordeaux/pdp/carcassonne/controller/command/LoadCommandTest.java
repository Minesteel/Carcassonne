package fr.ubordeaux.pdp.carcassonne.controller.command;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import fr.ubordeaux.pdp.carcassonne.config.GameConfig;
import fr.ubordeaux.pdp.carcassonne.model.Board;
import fr.ubordeaux.pdp.carcassonne.model.GameState;
import fr.ubordeaux.pdp.carcassonne.model.IPlayer;
import fr.ubordeaux.pdp.carcassonne.model.ITile;
import fr.ubordeaux.pdp.carcassonne.model.Player;
import fr.ubordeaux.pdp.carcassonne.model.Tile;
import fr.ubordeaux.pdp.carcassonne.model.game.GameSaver;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

@SuppressWarnings({"checkstyle:MissingJavadocType", "checkstyle:MagicNumber"})
class LoadCommandTest {

  private final LoadCommand cmd = new LoadCommand();
  private CommandContext ctx;
  private CapturingOutput out;

  @TempDir Path tempDir;

  @BeforeEach
  void setUp() {
    ctx = new CommandContext();
    ctx.setConfig(new GameConfig.Builder().seed(42).build());
    out = new CapturingOutput();
    ctx.setOutput(out);
  }

  private void execute(String... args) throws CommandException {
    ctx.setParsedCommand(new ParsedCommand("load", List.of(), List.of(args)));
    cmd.execute(ctx);
  }

  @Test
  void testIsValidInStateInit() {
    assertTrue(cmd.isValidInState(GameState.INIT));
  }

  @Test
  void testIsValidInStateGameOver() {
    assertTrue(cmd.isValidInState(GameState.GAME_OVER));
  }

  @Test
  void testIsNotValidInStateInGame() {
    assertFalse(cmd.isValidInState(GameState.IN_GAME));
  }

  @Test
  void testGetName() {
    assertEquals("load", cmd.getName());
  }

  @Test
  void testGetHelp() {
    assertNotNull(cmd.getHelp());
    assertTrue(cmd.getHelp().contains("load"));
  }

  @Test
  void testNoFilenameThrows() {
    assertThrows(CommandException.class, () -> execute());
  }

  @Test
  void testFileNotFoundThrows() {
    CommandException ex =
        assertThrows(CommandException.class, () -> execute("/nonexistent/file.txt"));
    assertTrue(ex.getMessage().contains("File not found"));
  }

  void createClassicGame(String fileName) throws IOException {
    ArrayList<IPlayer> players = new ArrayList<>();
    final GameConfig config1 = new GameConfig.Builder().saveFilePath(fileName).build();
    players.add(new Player("michel", 0));
    players.add(new Player("augustin", 1));
    // Create a minimal board with one tile
    Board board = new Board();
    ITile initialTile = new Tile("CCCC/");
    board.initializeBoard(initialTile);
    new GameSaver(config1, "", 0, board, players);
  }

  void deleteFolder(String filepath) {
    Path path = Paths.get(filepath);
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
      // intentionally ignored
    }
  }

  @Test
  void testTooManyArgumentsThrows() {
    CommandException ex =
        assertThrows(CommandException.class, () -> execute("file1.carcassonne", "extra"));
    assertTrue(ex.getMessage().contains("Too many arguments"));
  }

  @Test
  void testUnreadableFileThrows() throws IOException {
    Path unreadable = tempDir.resolve("noperm.carcassonne");
    Files.writeString(unreadable, "data");
    unreadable.toFile().setReadable(false);
    CommandException ex =
        assertThrows(CommandException.class, () -> execute(unreadable.toString()));
    assertTrue(ex.getMessage().contains("Cannot read file"));
    unreadable.toFile().setReadable(true);
  }

  @Test
  void testLoadSuccess() throws IOException, CommandException {
    String saveFilePath = "games_save/test/test1.carcassonne";
    createClassicGame(saveFilePath);

    assertTrue(Files.exists(Paths.get(saveFilePath)), "Save file should exist at: " + saveFilePath);

    execute(saveFilePath);
    assertTrue(out.get().contains("New game started"));
    assertEquals(GameState.IN_GAME, ctx.getCurrentState());
  }

  @Test
  void testLoadSetsCurrentPlayer() throws IOException, CommandException {
    String saveFilePath = "games_save/test/test_player.carcassonne";
    createClassicGame(saveFilePath);
    execute(saveFilePath);
    assertNotNull(ctx.getCurrentPlayer());
  }

  @Test
  void testLoadSetsTurnPhase() throws IOException, CommandException {
    String saveFilePath = "games_save/test/test_phase.carcassonne";
    createClassicGame(saveFilePath);
    execute(saveFilePath);
    assertEquals(fr.ubordeaux.pdp.carcassonne.model.TurnPhase.AWAIT_DRAW, ctx.getTurnPhase());
  }

  @Test
  void testLoadOutputContainsPlayerTurnInfo() throws IOException, CommandException {
    String saveFilePath = "games_save/test/test_turn.carcassonne";
    createClassicGame(saveFilePath);
    execute(saveFilePath);
    assertTrue(out.get().contains("turn"));
  }

  private static class CapturingOutput implements CommandOutput {
    private final StringBuilder buf = new StringBuilder();

    @Override
    public void println(String msg) {
      buf.append(msg).append('\n');
    }

    @Override
    public void print(String msg) {
      buf.append(msg);
    }

    @Override
    public void printf(String fmt, Object... args) {
      buf.append(String.format(fmt, args));
    }

    public String get() {
      return buf.toString();
    }
  }
}
