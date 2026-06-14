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
import org.junit.jupiter.api.Test;

@SuppressWarnings({"checkstyle:MissingJavadocType", "checkstyle:MagicNumber"})
public class MainTest {

  @Test
  void testCreateOptions() throws Exception {
    Method m = Main.class.getDeclaredMethod("createOptions");
    m.setAccessible(true);
    Options options = (Options) m.invoke(null);
    assertNotNull(options);
    assertTrue(options.hasOption("h"));
    assertTrue(options.hasOption("V"));
    assertTrue(options.hasOption("v"));
    assertTrue(options.hasOption("d"));
    assertTrue(options.hasOption("g"));
    assertTrue(options.hasOption("b"));
    assertTrue(options.hasOption("t"));
    assertTrue(options.hasOption("s"));
    assertTrue(options.hasOption("c"));
    assertTrue(options.hasOption("x"));
    assertTrue(options.hasOption("p"));
    assertTrue(options.hasOption("r"));
    assertTrue(options.hasOption("n"));
  }

  @Test
  void testPrintHelp() throws Exception {
    Method createOpts = Main.class.getDeclaredMethod("createOptions");
    createOpts.setAccessible(true);
    Options options = (Options) createOpts.invoke(null);

    Method printHelp =
        Main.class.getDeclaredMethod(
            "printHelp", HelpFormatter.class, Options.class, PrintStream.class);
    printHelp.setAccessible(true);

    ByteArrayOutputStream baos = new ByteArrayOutputStream();
    PrintStream ps = new PrintStream(baos);
    printHelp.invoke(null, new HelpFormatter(), options, ps);

    String output = baos.toString();
    assertTrue(output.contains("Usage:"));
    assertTrue(output.contains("carcassonne"));
  }

  @Test
  void testPrintVersion() throws Exception {
    Method m = Main.class.getDeclaredMethod("printVersion");
    m.setAccessible(true);

    PrintStream originalOut = System.out;
    ByteArrayOutputStream baos = new ByteArrayOutputStream();
    System.setOut(new PrintStream(baos));
    try {
      m.invoke(null);
      String output = baos.toString();
      assertTrue(output.contains("carcassonne"));
    } finally {
      System.setOut(originalOut);
    }
  }

  @Test
  void testGenerateTimeSeed() throws Exception {
    Method m = Main.class.getDeclaredMethod("generateTimeSeed");
    m.setAccessible(true);
    int seed = (int) m.invoke(null);
    assertTrue(seed >= 0);
    assertTrue(seed <= 99999999);
  }

  @Test
  void testIsVerboseDefault() {
    assertFalse(Main.isVerbose());
  }

  @Test
  void testIsDebugDefault() {
    assertFalse(Main.isDebug());
  }

  @Test
  void testGetSeedDefault() {
    Main.getSeed();
  }

  @Test
  void testGetShuffleAlgorithm() {
    String algo = Main.getShuffleAlgorithm();
    assertNotNull(algo);
  }

  @Test
  void testSetVerboseViaReflection() throws Exception {
    Field f = Main.class.getDeclaredField("verbose");
    f.setAccessible(true);
    boolean original = f.getBoolean(null);
    try {
      f.setBoolean(null, true);
      assertTrue(Main.isVerbose());
      f.setBoolean(null, false);
      assertFalse(Main.isVerbose());
    } finally {
      f.setBoolean(null, original);
    }
  }

  @Test
  void testSetDebugViaReflection() throws Exception {
    Field f = Main.class.getDeclaredField("debug");
    f.setAccessible(true);
    boolean original = f.getBoolean(null);
    try {
      f.setBoolean(null, true);
      assertTrue(Main.isDebug());
    } finally {
      f.setBoolean(null, original);
    }
  }

  @Test
  void testSetSeedViaReflection() throws Exception {
    Field f = Main.class.getDeclaredField("seed");
    f.setAccessible(true);
    int original = f.getInt(null);
    try {
      f.setInt(null, 12345);
      assertEquals(12345, Main.getSeed());
    } finally {
      f.setInt(null, original);
    }
  }

  @Test
  void testSetShuffleAlgorithmViaReflection() throws Exception {
    Field f = Main.class.getDeclaredField("shuffleAlgorithm");
    f.setAccessible(true);
    String original = (String) f.get(null);
    try {
      f.set(null, "naive");
      assertEquals("naive", Main.getShuffleAlgorithm());
    } finally {
      f.set(null, original);
    }
  }
}
