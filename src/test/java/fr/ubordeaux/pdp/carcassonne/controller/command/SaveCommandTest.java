package fr.ubordeaux.pdp.carcassonne.controller.command;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import fr.ubordeaux.pdp.carcassonne.config.GameConfig;
import fr.ubordeaux.pdp.carcassonne.model.GameEngine;
import fr.ubordeaux.pdp.carcassonne.model.GameState;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

@SuppressWarnings({"checkstyle:MissingJavadocType", "checkstyle:MagicNumber"})
class SaveCommandTest {

  private final SaveCommand cmd = new SaveCommand();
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
    ctx.setParsedCommand(new ParsedCommand("save", List.of(), List.of(args)));
    cmd.execute(ctx);
  }

  @Test
  void testIsValidInStateInGame() {
    assertTrue(cmd.isValidInState(GameState.IN_GAME));
  }

  @Test
  void testIsNotValidInStateInit() {
    assertFalse(cmd.isValidInState(GameState.INIT));
  }

  @Test
  void testIsNotValidInStateGameOver() {
    assertFalse(cmd.isValidInState(GameState.GAME_OVER));
  }

  @Test
  void testGetName() {
    assertEquals("save", cmd.getName());
  }

  @Test
  void testGetHelp() {
    assertNotNull(cmd.getHelp());
    assertTrue(cmd.getHelp().contains("save"));
  }

  @Test
  void testNoFilenameThrows() {
    assertThrows(CommandException.class, () -> execute());
  }

  @Test
  void testSaveSuccess() throws CommandException, IOException {
    String saveFilePath = "games_save/test/test1.carcassonne";
    GameConfig config = new GameConfig.Builder().seed(42).saveFilePath(saveFilePath).build();
    ctx.setEngine(new GameEngine(config));
    ctx.getEngine().newGame(List.of("Alice", "Bob"));
    execute(saveFilePath, "test");
    assertTrue(Files.exists(Path.of(saveFilePath)));
  }

  @Test
  void testNoEngineThrows() {
    CommandException ex =
        assertThrows(CommandException.class, () -> execute("somefile.carcassonne"));
    assertTrue(ex.getMessage().contains("No game in progress"));
  }

  @Test
  void testSaveWithMessage() throws CommandException, IOException {
    String saveFilePath = "games_save/test/test_msg.carcassonne";
    GameConfig config = new GameConfig.Builder().seed(42).saveFilePath(saveFilePath).build();
    ctx.setEngine(new GameEngine(config));
    ctx.getEngine().newGame(List.of("Alice", "Bob"));
    execute(saveFilePath, "my", "comment");
    assertTrue(out.get().contains("Game saved to"));
    assertTrue(Files.exists(Path.of(saveFilePath)));
  }

  @Test
  void testSaveFallbackPath() throws IOException, CommandException {
    String saveFilePath = "games_save/test/test_err.carcassonne";
    GameConfig config = new GameConfig.Builder().seed(42).saveFilePath(saveFilePath).build();
    ctx.setEngine(new GameEngine(config));
    ctx.getEngine().newGame(List.of("Alice", "Bob"));
    execute("games_save/test/badname.txt");
    assertTrue(out.get().contains("Game saved to"));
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
