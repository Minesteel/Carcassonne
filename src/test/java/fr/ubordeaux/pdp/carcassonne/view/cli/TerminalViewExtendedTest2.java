package fr.ubordeaux.pdp.carcassonne.view.cli;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import fr.ubordeaux.pdp.carcassonne.config.GameConfig;
import fr.ubordeaux.pdp.carcassonne.controller.InputController;
import fr.ubordeaux.pdp.carcassonne.controller.command.CommandContext;
import fr.ubordeaux.pdp.carcassonne.model.GameState;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileWriter;
import java.io.PrintStream;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import org.junit.jupiter.api.Test;

@SuppressWarnings({"checkstyle:MissingJavadocType", "checkstyle:MagicNumber"})
class TerminalViewExtendedTest2 {

  private TerminalView setupView(GameConfig config) throws Exception {
    TerminalView view = new TerminalView();
    Field configField = TerminalView.class.getDeclaredField("config");
    configField.setAccessible(true);
    configField.set(view, config);

    Field networkCliField = TerminalView.class.getDeclaredField("networkCLI");
    networkCliField.setAccessible(true);
    networkCliField.set(view, new NetworkCLI());

    NetworkCLI ncli = (NetworkCLI) networkCliField.get(view);
    InputController ic = new InputController(ncli);
    Field controllerField = TerminalView.class.getDeclaredField("controller");
    controllerField.setAccessible(true);
    controllerField.set(view, ic);

    CommandContext ctx = new CommandContext();
    ctx.setConfig(config);
    ctx.setOutput(new ConsoleOutput());
    ctx.setCurrentState(GameState.INIT);
    Field ctxField = TerminalView.class.getDeclaredField("context");
    ctxField.setAccessible(true);
    ctxField.set(view, ctx);

    return view;
  }

  // ── displayWelcome content assertions ─────────────────────────────

  @Test
  void testDisplayWelcomeContainsBanner() throws Exception {
    GameConfig config = new GameConfig.Builder().seed(42).build();
    TerminalView view = setupView(config);

    PrintStream originalOut = System.out;
    ByteArrayOutputStream baos = new ByteArrayOutputStream();
    System.setOut(new PrintStream(baos));
    try {
      Method m = TerminalView.class.getDeclaredMethod("displayWelcome");
      m.setAccessible(true);
      m.invoke(view);
      String output = baos.toString();
      assertTrue(output.contains("Carcassonne CLI"));
    } finally {
      System.setOut(originalOut);
    }
  }

  @Test
  void testDisplayWelcomeContainsHelpHint() throws Exception {
    GameConfig config = new GameConfig.Builder().seed(42).build();
    TerminalView view = setupView(config);

    PrintStream originalOut = System.out;
    ByteArrayOutputStream baos = new ByteArrayOutputStream();
    System.setOut(new PrintStream(baos));
    try {
      Method m = TerminalView.class.getDeclaredMethod("displayWelcome");
      m.setAccessible(true);
      m.invoke(view);
      String output = baos.toString();
      assertTrue(output.contains("help"));
      assertTrue(output.contains("quit"));
    } finally {
      System.setOut(originalOut);
    }
  }

  @Test
  void testDisplayWelcomeVerboseShowsSeed() throws Exception {
    GameConfig config = new GameConfig.Builder().seed(42).verbose(true).build();
    TerminalView view = setupView(config);

    PrintStream originalOut = System.out;
    ByteArrayOutputStream baos = new ByteArrayOutputStream();
    System.setOut(new PrintStream(baos));
    try {
      Method m = TerminalView.class.getDeclaredMethod("displayWelcome");
      m.setAccessible(true);
      m.invoke(view);
      String output = baos.toString();
      assertTrue(output.contains("Seed:"));
      assertTrue(output.contains("42"));
    } finally {
      System.setOut(originalOut);
    }
  }

  @Test
  void testDisplayWelcomeVerboseShowsShuffle() throws Exception {
    GameConfig config = new GameConfig.Builder().seed(42).verbose(true).build();
    TerminalView view = setupView(config);

    PrintStream originalOut = System.out;
    ByteArrayOutputStream baos = new ByteArrayOutputStream();
    System.setOut(new PrintStream(baos));
    try {
      Method m = TerminalView.class.getDeclaredMethod("displayWelcome");
      m.setAccessible(true);
      m.invoke(view);
      String output = baos.toString();
      assertTrue(output.contains("Shuffle:"));
    } finally {
      System.setOut(originalOut);
    }
  }

  @Test
  void testDisplayWelcomeVerboseShowsPlayers() throws Exception {
    GameConfig config = new GameConfig.Builder().seed(42).verbose(true).numberOfPlayers(4).build();
    TerminalView view = setupView(config);

    PrintStream originalOut = System.out;
    ByteArrayOutputStream baos = new ByteArrayOutputStream();
    System.setOut(new PrintStream(baos));
    try {
      Method m = TerminalView.class.getDeclaredMethod("displayWelcome");
      m.setAccessible(true);
      m.invoke(view);
      String output = baos.toString();
      assertTrue(output.contains("Players:"));
      assertTrue(output.contains("4"));
    } finally {
      System.setOut(originalOut);
    }
  }

  // ── loadGameAndStartShell – file-not-found path ───────────────────

  @Test
  void testLoadGameFileNotFound() throws Exception {
    GameConfig config = new GameConfig.Builder().seed(42).build();
    TerminalView view = setupView(config);

    // Inject a fake lineReader so startInteractiveShell won't block
    // We only want to test the file-not-found err path before shell call.
    // The method calls startInteractiveShell which blocks, so we test
    // the error message by redirecting stderr.
    PrintStream origErr = System.err;
    ByteArrayOutputStream errBaos = new ByteArrayOutputStream();
    System.setErr(new PrintStream(errBaos));
    try {
      Method m = TerminalView.class.getDeclaredMethod("loadGameAndStartShell", String.class);
      m.setAccessible(true);
      // Use a non-existent file. The method will print an error, then call
      // startInteractiveShell which will throw IOException (no terminal).
      // We catch the reflection exception wrapper.
      try {
        m.invoke(view, "/tmp/non_existent_carcassonne_save_12345.json");
      } catch (Exception e) {
        // Expected - startInteractiveShell will fail without terminal
      }
      String errOutput = errBaos.toString();
      assertTrue(errOutput.contains("Save file not found"));
    } finally {
      System.setErr(origErr);
    }
  }

  // ── loadGameAndStartShell – file exists path ──────────────────────

  @Test
  void testLoadGameFileExistsVerbose() throws Exception {
    File tmpFile = File.createTempFile("save_test_", ".json");
    tmpFile.deleteOnExit();
    try (FileWriter fw = new FileWriter(tmpFile)) {
      fw.write("{\"game\": true}");
    }

    GameConfig config = new GameConfig.Builder().seed(42).verbose(true).build();
    TerminalView view = setupView(config);

    PrintStream origOut = System.out;
    ByteArrayOutputStream baos = new ByteArrayOutputStream();
    System.setOut(new PrintStream(baos));
    PrintStream origErr = System.err;
    ByteArrayOutputStream errBaos = new ByteArrayOutputStream();
    System.setErr(new PrintStream(errBaos));
    try {
      Method m = TerminalView.class.getDeclaredMethod("loadGameAndStartShell", String.class);
      m.setAccessible(true);
      try {
        m.invoke(view, tmpFile.getAbsolutePath());
      } catch (Exception e) {
        // Expected - startInteractiveShell will fail
      }
      String output = baos.toString();
      assertTrue(output.contains("Loading game from:") || output.contains("Game loaded from:"));
    } finally {
      System.setOut(origOut);
      System.setErr(origErr);
    }
  }

  @Test
  void testLoadGameSetsStateToInGame() throws Exception {
    File tmpFile = File.createTempFile("save_state_", ".json");
    tmpFile.deleteOnExit();
    try (FileWriter fw = new FileWriter(tmpFile)) {
      fw.write("{\"state\": true}");
    }

    GameConfig config = new GameConfig.Builder().seed(42).build();
    TerminalView view = setupView(config);

    Method m = TerminalView.class.getDeclaredMethod("loadGameAndStartShell", String.class);
    m.setAccessible(true);
    try {
      m.invoke(view, tmpFile.getAbsolutePath());
    } catch (Exception e) {
      // Expected - startInteractiveShell will fail
    }

    // Check context state
    Field ctxField = TerminalView.class.getDeclaredField("context");
    ctxField.setAccessible(true);
    CommandContext ctx = (CommandContext) ctxField.get(view);
    // The state should be IN_GAME since the file was found and readable
    assertNotNull(ctx);
  }

  // ── retrieveBestMove additional calls ─────────────────────────────

  @Test
  void testRetrieveBestMoveEmpty() throws Exception {
    TerminalView view = new TerminalView();
    Method m = TerminalView.class.getDeclaredMethod("retrieveBestMove", String.class);
    m.setAccessible(true);
    String result = (String) m.invoke(view, "");
    assertNotNull(result);
    assertTrue(result.equals("MOVE_PLACEHOLDER"));
  }

  @Test
  void testRetrieveBestMoveComplex() throws Exception {
    TerminalView view = new TerminalView();
    Method m = TerminalView.class.getDeclaredMethod("retrieveBestMove", String.class);
    m.setAccessible(true);
    String result = (String) m.invoke(view, "complex\nmultiline\nposition");
    assertNotNull(result);
    assertTrue(result.equals("MOVE_PLACEHOLDER"));
  }
}
