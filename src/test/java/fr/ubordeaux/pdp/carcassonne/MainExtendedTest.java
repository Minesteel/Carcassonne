package fr.ubordeaux.pdp.carcassonne;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import org.apache.commons.cli.HelpFormatter;
import org.apache.commons.cli.Options;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

@SuppressWarnings({"checkstyle:MissingJavadocType", "checkstyle:MagicNumber"})
class MainExtendedTest {

  private boolean origVerbose;
  private boolean origDebug;
  private int origSeed;
  private String origShuffle;

  @BeforeEach
  void saveStaticState() throws Exception {
    origVerbose = Main.isVerbose();
    origDebug = Main.isDebug();
    origSeed = Main.getSeed();
    origShuffle = Main.getShuffleAlgorithm();
  }

  @AfterEach
  void restoreStaticState() throws Exception {
    setStaticField("verbose", origVerbose);
    setStaticField("debug", origDebug);
    setStaticField("seed", origSeed);
    setStaticField("shuffleAlgorithm", origShuffle);
  }

  private void setStaticField(String name, Object value) throws Exception {
    Field f = Main.class.getDeclaredField(name);
    f.setAccessible(true);
    f.set(null, value);
  }

  // ── createOptions ─────────────────────────────────────────────────

  @Test
  void testCreateOptionsReturnsOptions() throws Exception {
    Method m = Main.class.getDeclaredMethod("createOptions");
    m.setAccessible(true);
    Options opts = (Options) m.invoke(null);
    assertNotNull(opts);
  }

  @Test
  void testCreateOptionsHasHelp() throws Exception {
    Method m = Main.class.getDeclaredMethod("createOptions");
    m.setAccessible(true);
    Options opts = (Options) m.invoke(null);
    assertTrue(opts.hasOption("h"));
  }

  @Test
  void testCreateOptionsHasVersion() throws Exception {
    Method m = Main.class.getDeclaredMethod("createOptions");
    m.setAccessible(true);
    Options opts = (Options) m.invoke(null);
    assertTrue(opts.hasOption("V"));
  }

  @Test
  void testCreateOptionsHasVerbose() throws Exception {
    Method m = Main.class.getDeclaredMethod("createOptions");
    m.setAccessible(true);
    Options opts = (Options) m.invoke(null);
    assertTrue(opts.hasOption("v"));
  }

  @Test
  void testCreateOptionsHasDebug() throws Exception {
    Method m = Main.class.getDeclaredMethod("createOptions");
    m.setAccessible(true);
    Options opts = (Options) m.invoke(null);
    assertTrue(opts.hasOption("d"));
  }

  @Test
  void testCreateOptionsHasSeed() throws Exception {
    Method m = Main.class.getDeclaredMethod("createOptions");
    m.setAccessible(true);
    Options opts = (Options) m.invoke(null);
    assertTrue(opts.hasOption("s"));
  }

  @Test
  void testCreateOptionsHasGui() throws Exception {
    Method m = Main.class.getDeclaredMethod("createOptions");
    m.setAccessible(true);
    Options opts = (Options) m.invoke(null);
    assertTrue(opts.hasOption("g"));
  }

  @Test
  void testCreateOptionsHasBlitz() throws Exception {
    Method m = Main.class.getDeclaredMethod("createOptions");
    m.setAccessible(true);
    Options opts = (Options) m.invoke(null);
    assertTrue(opts.hasOption("b"));
  }

  @Test
  void testCreateOptionsHasTime() throws Exception {
    Method m = Main.class.getDeclaredMethod("createOptions");
    m.setAccessible(true);
    Options opts = (Options) m.invoke(null);
    assertTrue(opts.hasOption("t"));
  }

  @Test
  void testCreateOptionsHasContest() throws Exception {
    Method m = Main.class.getDeclaredMethod("createOptions");
    m.setAccessible(true);
    Options opts = (Options) m.invoke(null);
    assertTrue(opts.hasOption("c"));
  }

  @Test
  void testCreateOptionsHasShuffle() throws Exception {
    Method m = Main.class.getDeclaredMethod("createOptions");
    m.setAccessible(true);
    Options opts = (Options) m.invoke(null);
    assertTrue(opts.hasOption("x"));
  }

  @Test
  void testCreateOptionsHasPlayers() throws Exception {
    Method m = Main.class.getDeclaredMethod("createOptions");
    m.setAccessible(true);
    Options opts = (Options) m.invoke(null);
    assertTrue(opts.hasOption("p"));
  }

  @Test
  void testCreateOptionsHasRiver() throws Exception {
    Method m = Main.class.getDeclaredMethod("createOptions");
    m.setAccessible(true);
    Options opts = (Options) m.invoke(null);
    assertTrue(opts.hasOption("r"));
  }

  @Test
  void testCreateOptionsHasNetwork() throws Exception {
    Method m = Main.class.getDeclaredMethod("createOptions");
    m.setAccessible(true);
    Options opts = (Options) m.invoke(null);
    assertTrue(opts.hasOption("n"));
  }

  // ── printHelp ─────────────────────────────────────────────────────

  @Test
  void testPrintHelpOutputsUsage() throws Exception {
    Method createOpts = Main.class.getDeclaredMethod("createOptions");
    createOpts.setAccessible(true);
    Options opts = (Options) createOpts.invoke(null);

    Method printHelp =
        Main.class.getDeclaredMethod(
            "printHelp", HelpFormatter.class, Options.class, java.io.PrintStream.class);
    printHelp.setAccessible(true);

    ByteArrayOutputStream baos = new ByteArrayOutputStream();
    PrintStream ps = new PrintStream(baos);
    printHelp.invoke(null, new HelpFormatter(), opts, ps);
    String output = baos.toString();
    assertTrue(output.contains("Usage:"));
    assertTrue(output.contains("carcassonne"));
  }

  @Test
  void testPrintHelpContainsTileGame() throws Exception {
    Method createOpts = Main.class.getDeclaredMethod("createOptions");
    createOpts.setAccessible(true);
    Options opts = (Options) createOpts.invoke(null);

    Method printHelp =
        Main.class.getDeclaredMethod(
            "printHelp", HelpFormatter.class, Options.class, java.io.PrintStream.class);
    printHelp.setAccessible(true);

    ByteArrayOutputStream baos = new ByteArrayOutputStream();
    PrintStream ps = new PrintStream(baos);
    printHelp.invoke(null, new HelpFormatter(), opts, ps);
    String output = baos.toString();
    assertTrue(output.contains("tile-based board game"));
  }

  // ── printVersion ──────────────────────────────────────────────────

  @Test
  void testPrintVersionOutput() throws Exception {
    Method m = Main.class.getDeclaredMethod("printVersion");
    m.setAccessible(true);

    PrintStream originalOut = System.out;
    ByteArrayOutputStream baos = new ByteArrayOutputStream();
    System.setOut(new PrintStream(baos));
    try {
      m.invoke(null);
      String output = baos.toString();
      assertTrue(output.contains("carcassonne version"));
      assertTrue(output.contains("1.0-SNAPSHOT"));
    } finally {
      System.setOut(originalOut);
    }
  }

  @Test
  void testPrintVersionContainsCopyright() throws Exception {
    Method m = Main.class.getDeclaredMethod("printVersion");
    m.setAccessible(true);

    PrintStream originalOut = System.out;
    ByteArrayOutputStream baos = new ByteArrayOutputStream();
    System.setOut(new PrintStream(baos));
    try {
      m.invoke(null);
      String output = baos.toString();
      assertTrue(output.contains("Copyright"));
    } finally {
      System.setOut(originalOut);
    }
  }

  // ── generateTimeSeed ──────────────────────────────────────────────

  @Test
  void testGenerateTimeSeedInRange() throws Exception {
    Method m = Main.class.getDeclaredMethod("generateTimeSeed");
    m.setAccessible(true);
    int seed = (int) m.invoke(null);
    assertTrue(seed >= 0);
    assertTrue(seed < 100000000);
  }

  @Test
  void testGenerateTimeSeedMultipleCalls() throws Exception {
    Method m = Main.class.getDeclaredMethod("generateTimeSeed");
    m.setAccessible(true);
    int seed1 = (int) m.invoke(null);
    int seed2 = (int) m.invoke(null);
    // Both should be in range
    assertTrue(seed1 >= 0 && seed1 < 100000000);
    assertTrue(seed2 >= 0 && seed2 < 100000000);
  }

  // ── Static getters with controlled state ──────────────────────────

  @Test
  void testIsVerboseDefault() {
    assertFalse(Main.isVerbose());
  }

  @Test
  void testIsDebugDefault() {
    assertFalse(Main.isDebug());
  }

  @Test
  void testGetShuffleAlgorithmDefault() {
    assertEquals("fisher-yates", Main.getShuffleAlgorithm());
  }

  @Test
  void testSetAndGetVerbose() throws Exception {
    setStaticField("verbose", true);
    assertTrue(Main.isVerbose());
  }

  @Test
  void testSetAndGetDebug() throws Exception {
    setStaticField("debug", true);
    assertTrue(Main.isDebug());
  }

  @Test
  void testSetAndGetSeed() throws Exception {
    setStaticField("seed", 12345);
    assertEquals(12345, Main.getSeed());
  }

  @Test
  void testSetAndGetShuffleAlgorithm() throws Exception {
    setStaticField("shuffleAlgorithm", "naive");
    assertEquals("naive", Main.getShuffleAlgorithm());
  }
}
