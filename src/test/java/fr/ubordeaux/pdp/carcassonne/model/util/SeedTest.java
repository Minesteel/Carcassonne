package fr.ubordeaux.pdp.carcassonne.model.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.concurrent.ThreadLocalRandom;
import org.junit.jupiter.api.Test;

/** Tests deterministic behavior of the seed generator. */
public class SeedTest {

  /** Verifies that two seeds initialized from the same value produce the same first value. */
  @Test
  public void getNextTest() {
    ISeed s = new Seed();
    ISeed s2 = new Seed(s.getSeed());
    assertEquals(s.getSeed(), s2.getSeed());

    int g1 = s.getNext();
    int g2 = s2.getNext();
    assertEquals(g1, g2);
  }

  /** Verifies that two seeds initialized from the same value produce the same sequence. */
  @Test
  public void getSameSequence() {
    ISeed s = new Seed();
    ISeed s2 = new Seed(s.getSeed());
    for (int i = 0; i < 10; i++) {
      assertEquals(s.getSeed(), s2.getSeed());
      assertEquals(s.getNext(), s2.getNext());
      assertEquals(s.getLastVal(), s2.getLastVal());
      assertEquals(s.getAlgo(), s2.getAlgo());
    }
  }

  /**
   * Verifies prng algorithm selection and that different algorithms produce different sequences.
   * Also tests valid and invalid algorithm selection.
   */
  @Test
  public void prngAlgo() {
    // Test that different algorithms produce different sequences
    int fixedSeed = 12345678;
    ISeed s0 = new Seed(fixedSeed);
    s0.setPrngAlgo(0);
    int val0 = s0.getNext();

    ISeed s1 = new Seed(fixedSeed);
    s1.setPrngAlgo(1);
    int val1 = s1.getNext();

    assertNotEquals(val0, val1);

    // Test setting valid algorithms
    ISeed s = new Seed();
    for (int i = 0; i < s.getNbAlgo(); i++) {
      assertTrue(s.setPrngAlgo(i));
    }

    // Test invalid algorithms
    assertFalse(s.setPrngAlgo(-1));
    assertFalse(s.setPrngAlgo(s.getNbAlgo()));
  }

  @Test
  public void isValidSeed() {
    assertTrue(Seed.isValidSeed(0)); // min positive value
    assertTrue(Seed.isValidSeed(1 << 31 - 1)); // max int value
    assertFalse(Seed.isValidSeed(-1));
    for (int i = 0; i < 10; i++) {
      Seed.isValidSeed(ThreadLocalRandom.current().nextInt(Seed.getMinSeed(), Seed.getMaxSeed()));
    }
  }
}
