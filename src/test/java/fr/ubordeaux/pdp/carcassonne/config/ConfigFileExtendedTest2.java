package fr.ubordeaux.pdp.carcassonne.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.Field;
import java.util.Properties;
import org.junit.jupiter.api.Test;

@SuppressWarnings({"checkstyle:MissingJavadocType", "checkstyle:MagicNumber"})
class ConfigFileExtendedTest2 {

  @Test
  void testDefaultConstructor() {
    ConfigFile cf = new ConfigFile();
    assertNotNull(cf);
    assertTrue(cf.isValid());
  }

  @Test
  void testGetBooleanExistingKey() {
    ConfigFile cf = new ConfigFile();
    // Default config has verbose=false
    assertFalse(cf.getBoolean("verbose", true));
  }

  @Test
  void testGetBooleanMissingKey() {
    ConfigFile cf = new ConfigFile();
    assertTrue(cf.getBoolean("nonexistent", true));
    assertFalse(cf.getBoolean("nonexistent", false));
  }

  @Test
  void testGetIntMissingKey() {
    ConfigFile cf = new ConfigFile();
    assertEquals(42, cf.getInt("nonexistent", 42));
  }

  @Test
  void testGetIntNonNumericValue() throws Exception {
    ConfigFile cf = new ConfigFile();
    // Inject a non-numeric property
    Field propsField = ConfigFile.class.getDeclaredField("properties");
    propsField.setAccessible(true);
    Properties props = (Properties) propsField.get(cf);
    props.setProperty("testkey", "notanumber");
    // Should return default
    assertEquals(99, cf.getInt("testkey", 99));
  }

  @Test
  void testGetStringExistingKey() {
    ConfigFile cf = new ConfigFile();
    assertEquals("false", cf.getString("verbose", "default"));
  }

  @Test
  void testGetStringMissingKey() {
    ConfigFile cf = new ConfigFile();
    assertEquals("default", cf.getString("missing", "default"));
  }

  @Test
  void testGetBooleanWhenInvalid() throws Exception {
    ConfigFile cf = new ConfigFile();
    // Set valid=false via reflection
    Field validField = ConfigFile.class.getDeclaredField("valid");
    validField.setAccessible(true);
    validField.setBoolean(cf, false);
    // Should return default
    assertTrue(cf.getBoolean("verbose", true));
    assertFalse(cf.getBoolean("verbose", false));
  }

  @Test
  void testGetIntWhenInvalid() throws Exception {
    ConfigFile cf = new ConfigFile();
    Field validField = ConfigFile.class.getDeclaredField("valid");
    validField.setAccessible(true);
    validField.setBoolean(cf, false);
    assertEquals(77, cf.getInt("anything", 77));
  }

  @Test
  void testGetStringWhenInvalid() throws Exception {
    ConfigFile cf = new ConfigFile();
    Field validField = ConfigFile.class.getDeclaredField("valid");
    validField.setAccessible(true);
    validField.setBoolean(cf, false);
    assertEquals("fallback", cf.getString("anything", "fallback"));
  }

  @Test
  void testGetConfigFile() {
    ConfigFile cf = new ConfigFile();
    assertNotNull(cf.getConfigFile());
    assertTrue(cf.getConfigFile().getName().equals(".carcassonnerc"));
  }
}
