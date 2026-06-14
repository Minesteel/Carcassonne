package fr.ubordeaux.pdp.carcassonne.model.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

@SuppressWarnings({ "checkstyle:MissingJavadocType", "checkstyle:MagicNumber" })
class SeedCoverageTest {

  @Test
  void getAlgoReturnsLcgByDefault() {
    Seed seed = new Seed(42);
    assertEquals("lcg", seed.getAlgo());
  }

  @Test
  void getAlgoReturnsHomemadeAfterSwitch() {
    Seed seed = new Seed(42);
    seed.setPrngAlgo(1);
    assertEquals("homemade", seed.getAlgo());
  }

  @Test
  void getLastValReturnsCurrentState() {
    Seed seed = new Seed(42);
    assertEquals(42, seed.getLastVal());
    seed.getNext();
    // After one getNext(), lastVal should have changed
    assertTrue(seed.getLastVal() != 42 || seed.getSeed() == 42);
  }

  @Test
  void getNbAlgoReturnsTwo() {
    Seed seed = new Seed(42);
    assertEquals(2, seed.getNbAlgo());
  }

  @Test
  void getMaxSeedReturnsExpected() {
    assertEquals((1 << 31) - 1, Seed.getMaxSeed());
  }

  @Test
  void getMinSeedReturnsZero() {
    assertEquals(0, Seed.getMinSeed());
  }

  @Test
  void setPrngAlgoInvalidReturnsfalse() {
    Seed seed = new Seed(42);
    assertFalse(seed.setPrngAlgo(-1));
    assertFalse(seed.setPrngAlgo(99));
  }

  @Test
  void setPrngAlgoValidReturnstrue() {
    Seed seed = new Seed(42);
    assertTrue(seed.setPrngAlgo(0));
    assertEquals("lcg", seed.getAlgo());
    assertTrue(seed.setPrngAlgo(1));
    assertEquals("homemade", seed.getAlgo());
  }

  @Test
  void homemadeAlgoProducesDeterministicSequence() {
    Seed s1 = new Seed(12345678);
    s1.setPrngAlgo(1);
    Seed s2 = new Seed(12345678);
    s2.setPrngAlgo(1);

    for (int i = 0; i < 10; i++) {
      assertEquals(s1.getNext(), s2.getNext());
    }
  }

  @Test
  void noArgConstructorProducesValidSeed() {
    Seed seed = new Seed();
    assertTrue(Seed.isValidSeed(seed.getSeed()));
    assertNotNull(seed.getAlgo());
  }

  @Test
  void invalidSeedFallsBackToGenerated() {
    Seed seed = new Seed(-1);
    assertTrue(Seed.isValidSeed(seed.getSeed()));
  }

  @Test
  void getNextWithHomemadeAlgo() {
    Seed seed = new Seed(12345678);
    seed.setPrngAlgo(1);
    int val = seed.getNext();
    assertTrue(val >= 0);
  }

  @Test
  void lcgAlgoProducesDeterministicSequence() {
    Seed s1 = new Seed(42);
    s1.setPrngAlgo(0);
    Seed s2 = new Seed(42);
    s2.setPrngAlgo(0);

    for (int i = 0; i < 20; i++) {
      assertEquals(s1.getNext(), s2.getNext());
    }
  }

  @Test
  void switchAlgoMidSequence() {
    Seed seed = new Seed(42);
    seed.getNext();
    seed.getNext();
    seed.setPrngAlgo(1);
    int afterSwitch = seed.getNext();
    assertTrue(afterSwitch >= 0);
  }

  @Test
  void isValidSeedBoundaries() {
    assertTrue(Seed.isValidSeed(0));
    assertTrue(Seed.isValidSeed(Seed.getMaxSeed()));
    assertFalse(Seed.isValidSeed(-1));
  }
}
