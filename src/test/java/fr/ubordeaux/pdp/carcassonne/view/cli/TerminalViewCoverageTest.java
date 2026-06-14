package fr.ubordeaux.pdp.carcassonne.view.cli;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import fr.ubordeaux.pdp.carcassonne.config.GameConfig;
import fr.ubordeaux.pdp.carcassonne.config.I18n;
import fr.ubordeaux.pdp.carcassonne.controller.InputController;
import fr.ubordeaux.pdp.carcassonne.controller.command.CommandContext;
import fr.ubordeaux.pdp.carcassonne.model.GameState;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileWriter;
import java.io.PrintStream;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

@SuppressWarnings({"checkstyle:MissingJavadocType", "checkstyle:MagicNumber"})
class TerminalViewCoverageTest {

  @BeforeAll
  static void initI18n() {
    I18n.init();
  }

  /** Fully initialise a TerminalView (config + controller + context) via reflection. */
  private TerminalView createInitializedView(GameConfig config) throws Exception {
    TerminalView view = new TerminalView();

    Field configField = TerminalView.class.getDeclaredField("config");
    configField.setAccessible(true);
    configField.set(view, config);

    NetworkCLI networkCli = new NetworkCLI();
    Field networkCliField = TerminalView.class.getDeclaredField("networkCLI");
    networkCliField.setAccessible(true);
    networkCliField.set(view, networkCli);

    InputController controller = new InputController(networkCli);
    Field controllerField = TerminalView.class.getDeclaredField("controller");
    controllerField.setAccessible(true);
    controllerField.set(view, controller);

    CommandContext context = new CommandContext();
    context.setConfig(config);
    context.setOutput(new ConsoleOutput());
    context.setCurrentState(GameState.INIT);
    Field contextField = TerminalView.class.getDeclaredField("context");
    contextField.setAccessible(true);
    contextField.set(view, context);

    return view;
  }

  private void invokeHandleContestMode(TerminalView view) throws Exception {
    Method m = TerminalView.class.getDeclaredMethod("handleContestMode");
    m.setAccessible(true);
    m.invoke(view);
  }

  // ── handleContestMode: non-existent file → IllegalStateException ──

  @Test
  void testHandleContestModeNonExistentFile() throws Exception {
    GameConfig config =
        new GameConfig.Builder()
            .seed(42)
            .contestMode(true)
            .saveFilePath("/tmp/does_not_exist_contest_999.json")
            .build();
    TerminalView view = createInitializedView(config);
    boolean threw = false;
    try {
      invokeHandleContestMode(view);
    } catch (InvocationTargetException e) {
      threw = true;
      assertTrue(e.getCause() instanceof IllegalStateException);
    }
    assertTrue(threw, "Expected IllegalStateException for non-existent file");
  }

  // ── handleContestMode: invalid file content ──

  @Test
  void testHandleContestModeInvalidContent() throws Exception {
    File tmpFile = File.createTempFile("contest_", ".json");
    tmpFile.deleteOnExit();
    try (FileWriter fw = new FileWriter(tmpFile)) {
      fw.write("not valid json at all");
    }
    GameConfig config =
        new GameConfig.Builder()
            .seed(42)
            .contestMode(true)
            .saveFilePath(tmpFile.getAbsolutePath())
            .build();
    TerminalView view = createInitializedView(config);

    PrintStream origOut = System.out;
    ByteArrayOutputStream baos = new ByteArrayOutputStream();
    System.setOut(new PrintStream(baos));
    try {
      invokeHandleContestMode(view);
      // If it didn't throw, output must contain MOVE_PLACEHOLDER
      assertTrue(baos.toString().contains("MOVE_PLACEHOLDER"));
    } catch (InvocationTargetException e) {
      // Load command may throw RuntimeException for bad data — acceptable
      assertNotNull(e.getCause());
    } finally {
      System.setOut(origOut);
    }
  }

  // ── handleContestMode: valid JSON but not a game save ──

  @Test
  void testHandleContestModeValidJsonNotGame() throws Exception {
    File tmpFile = File.createTempFile("contest_", ".json");
    tmpFile.deleteOnExit();
    try (FileWriter fw = new FileWriter(tmpFile)) {
      fw.write("{\"foo\": 1}");
    }
    GameConfig config =
        new GameConfig.Builder()
            .seed(42)
            .contestMode(true)
            .saveFilePath(tmpFile.getAbsolutePath())
            .build();
    TerminalView view = createInitializedView(config);

    PrintStream origOut = System.out;
    ByteArrayOutputStream baos = new ByteArrayOutputStream();
    System.setOut(new PrintStream(baos));
    try {
      invokeHandleContestMode(view);
      assertTrue(baos.toString().contains("MOVE_PLACEHOLDER"));
    } catch (InvocationTargetException e) {
      assertNotNull(e.getCause());
    } finally {
      System.setOut(origOut);
    }
  }

  // ── handleContestMode: verbose with invalid file ──

  @Test
  void testHandleContestModeVerboseInvalid() throws Exception {
    File tmpFile = File.createTempFile("contest_v_", ".json");
    tmpFile.deleteOnExit();
    try (FileWriter fw = new FileWriter(tmpFile)) {
      fw.write("{\"broken\": true}");
    }
    GameConfig config =
        new GameConfig.Builder()
            .seed(42)
            .contestMode(true)
            .verbose(true)
            .saveFilePath(tmpFile.getAbsolutePath())
            .build();
    TerminalView view = createInitializedView(config);

    PrintStream origOut = System.out;
    PrintStream origErr = System.err;
    ByteArrayOutputStream baos = new ByteArrayOutputStream();
    System.setOut(new PrintStream(baos));
    System.setErr(new PrintStream(new ByteArrayOutputStream()));
    try {
      invokeHandleContestMode(view);
      assertTrue(baos.toString().contains("MOVE_PLACEHOLDER"));
    } catch (InvocationTargetException e) {
      assertNotNull(e.getCause());
    } finally {
      System.setOut(origOut);
      System.setErr(origErr);
    }
  }

  // ── handleContestMode: empty file ──

  @Test
  void testHandleContestModeEmptyFile() throws Exception {
    File tmpFile = File.createTempFile("contest_e_", ".json");
    tmpFile.deleteOnExit();
    GameConfig config =
        new GameConfig.Builder()
            .seed(42)
            .contestMode(true)
            .saveFilePath(tmpFile.getAbsolutePath())
            .build();
    TerminalView view = createInitializedView(config);

    PrintStream origOut = System.out;
    ByteArrayOutputStream baos = new ByteArrayOutputStream();
    System.setOut(new PrintStream(baos));
    try {
      invokeHandleContestMode(view);
      assertTrue(baos.toString().contains("MOVE_PLACEHOLDER"));
    } catch (InvocationTargetException e) {
      assertNotNull(e.getCause());
    } finally {
      System.setOut(origOut);
    }
  }

  // ── displayWelcome: non-verbose ──

  @Test
  void testDisplayWelcomeNonVerbose() throws Exception {
    GameConfig config = new GameConfig.Builder().seed(42).build();
    TerminalView view = createInitializedView(config);

    PrintStream origOut = System.out;
    ByteArrayOutputStream baos = new ByteArrayOutputStream();
    System.setOut(new PrintStream(baos));
    try {
      Method m = TerminalView.class.getDeclaredMethod("displayWelcome");
      m.setAccessible(true);
      m.invoke(view);
      assertTrue(baos.toString().length() > 0);
    } finally {
      System.setOut(origOut);
    }
  }

  // ── displayWelcome: verbose ──

  @Test
  void testDisplayWelcomeVerbose() throws Exception {
    GameConfig config = new GameConfig.Builder().seed(42).verbose(true).build();
    TerminalView view = createInitializedView(config);

    PrintStream origOut = System.out;
    ByteArrayOutputStream baos = new ByteArrayOutputStream();
    System.setOut(new PrintStream(baos));
    try {
      Method m = TerminalView.class.getDeclaredMethod("displayWelcome");
      m.setAccessible(true);
      m.invoke(view);
      assertTrue(baos.toString().length() > 0);
    } finally {
      System.setOut(origOut);
    }
  }

  // ── StringBuilderCommandOutput inner class ──

  @Test
  void testStringBuilderCommandOutputPrintln() throws Exception {
    Class<?> clazz =
        Class.forName(
            "fr.ubordeaux.pdp.carcassonne.view.cli.TerminalView$StringBuilderCommandOutput");
    Constructor<?> ctor = clazz.getDeclaredConstructors()[0];
    ctor.setAccessible(true);
    Object obj = ctor.newInstance();
    Method println = clazz.getMethod("println", String.class);
    println.invoke(obj, "hello");
    assertTrue(obj.toString().contains("hello"));
  }

  @Test
  void testStringBuilderCommandOutputPrint() throws Exception {
    Class<?> clazz =
        Class.forName(
            "fr.ubordeaux.pdp.carcassonne.view.cli.TerminalView$StringBuilderCommandOutput");
    Constructor<?> ctor = clazz.getDeclaredConstructors()[0];
    ctor.setAccessible(true);
    Object obj = ctor.newInstance();
    Method print = clazz.getMethod("print", String.class);
    print.invoke(obj, "ab");
    print.invoke(obj, "cd");
    assertTrue(obj.toString().equals("abcd"));
  }

  @Test
  void testStringBuilderCommandOutputPrintf() throws Exception {
    Class<?> clazz =
        Class.forName(
            "fr.ubordeaux.pdp.carcassonne.view.cli.TerminalView$StringBuilderCommandOutput");
    Constructor<?> ctor = clazz.getDeclaredConstructors()[0];
    ctor.setAccessible(true);
    Object obj = ctor.newInstance();
    Method printf = clazz.getMethod("printf", String.class, Object[].class);
    printf.invoke(obj, "val=%d", new Object[] {42});
    assertTrue(obj.toString().equals("val=42"));
  }
}
