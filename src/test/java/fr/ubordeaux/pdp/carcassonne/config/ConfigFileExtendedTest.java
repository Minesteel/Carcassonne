package fr.ubordeaux.pdp.carcassonne.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.Field;
import org.junit.jupiter.api.Test;

@SuppressWarnings({"checkstyle:MissingJavadocType", "checkstyle:MagicNumber"})
class ConfigFileExtendedTest {

  @Test
  void testDefaultConfigFileExists() {
    ConfigFile cf = new ConfigFile();
    assertNotNull(cf.getConfigFile());
    assertTrue(cf.isValid());
  }

  @Test
  void testGetBooleanValidKey() {
    ConfigFile cf = new ConfigFile();
    // Default config sets verbose=false
    assertFalse(cf.getBoolean("verbose", true));
  }

  @Test
  void testGetBooleanMissingKey() {
    ConfigFile cf = new ConfigFile();
    assertTrue(cf.getBoolean("nonexistent", true));
  }

  @Test
  void testGetIntMissingKey() {
    ConfigFile cf = new ConfigFile();
    assertEquals(42, cf.getInt("nonexistent", 42));
  }

  @Test
  void testGetStringMissingKey() {
    ConfigFile cf = new ConfigFile();
    assertEquals("default", cf.getString("nonexistent", "default"));
  }

  @Test
  void testGetBooleanWhenInvalid() throws Exception {
    ConfigFile cf = new ConfigFile();
    Field validField = ConfigFile.class.getDeclaredField("valid");
    validField.setAccessible(true);
    validField.set(cf, false);
    assertTrue(cf.getBoolean("verbose", true));
  }

  @Test
  void testGetIntWhenInvalid() throws Exception {
    ConfigFile cf = new ConfigFile();
    Field validField = ConfigFile.class.getDeclaredField("valid");
    validField.setAccessible(true);
    validField.set(cf, false);
    assertEquals(99, cf.getInt("something", 99));
  }

  @Test
  void testGetStringWhenInvalid() throws Exception {
    ConfigFile cf = new ConfigFile();
    Field validField = ConfigFile.class.getDeclaredField("valid");
    validField.setAccessible(true);
    validField.set(cf, false);
    assertEquals("fallback", cf.getString("something", "fallback"));
  }

  @Test
  void testGetIntNonNumericValue() throws Exception {
    ConfigFile cf = new ConfigFile();
    Field propsField = ConfigFile.class.getDeclaredField("properties");
    propsField.setAccessible(true);
    java.util.Properties props = (java.util.Properties) propsField.get(cf);
    props.setProperty("badnum", "notanumber");
    assertEquals(0, cf.getInt("badnum", 0));
  }

  @Test
  void testGetStringExistingKey() {
    ConfigFile cf = new ConfigFile();
    // verbose is "false" as string
    String val = cf.getString("verbose", "default");
    assertEquals("false", val);
  }
}
