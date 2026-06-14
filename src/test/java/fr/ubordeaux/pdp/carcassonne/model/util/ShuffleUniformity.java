package fr.ubordeaux.pdp.carcassonne.model.util;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.Test;

/** Tests for shuffle uniformity. */
public class ShuffleUniformity {

  private static final int ITERATIONS = 1000;

  @Test
  public void testFisherYatesUniformity() {
    IShuffle<Integer> shuffle = new Shuffle<>();

    Map<String, Integer> counts = new HashMap<>();

    for (int k = 0; k < ITERATIONS; k++) {
      ArrayList<Integer> list = new ArrayList<>(Arrays.asList(1, 2, 3));

      shuffle.fisherYatesShuffle(list);

      String key = list.toString();
      counts.put(key, counts.getOrDefault(key, 0) + 1);
    }
    checkUniform(counts);
  }

  @Test
  public void testNaiveShuffleBias() {
    IShuffle<Integer> shuffle = new Shuffle<>();

    Map<String, Integer> counts = new HashMap<>();

    for (int k = 0; k < ITERATIONS; k++) {
      ArrayList<Integer> list = new ArrayList<>(Arrays.asList(1, 2, 3));

      shuffle.naiveShuffle(list);

      String key = list.toString();
      counts.put(key, counts.getOrDefault(key, 0) + 1);
    }

    checkNotUniform(counts);
  }

  // ------------------------
  // Vérifications simples
  // ------------------------

  private void checkUniform(Map<String, Integer> counts) {
    int expectedPermutations = 6; // 3!
    double expected = (double) ITERATIONS / expectedPermutations;
    double tolerance = expected * 0.1; // ±10%

    System.out.println("Distribution For FisherYates");
    for (Map.Entry<String, Integer> entry : counts.entrySet()) {
      String permutation = entry.getKey();
      int count = entry.getValue();
      System.out.println(permutation + ":" + count);
    }

    for (Map.Entry<String, Integer> entry : counts.entrySet()) {
      int count = entry.getValue();
      assertTrue(Math.abs(count - expected) < tolerance);
    }
  }

  private void checkNotUniform(Map<String, Integer> counts) {
    int expectedPermutations = 6;
    double expected = (double) ITERATIONS / expectedPermutations;
    double tolerance = expected * 0.1;

    boolean nonUniform = false;

    System.out.println("Distribution For Naive");
    for (Map.Entry<String, Integer> entry : counts.entrySet()) {
      String permutation = entry.getKey();
      int count = entry.getValue();
      System.out.println(permutation + ":" + count);
    }

    for (int count : counts.values()) {
      if (Math.abs(count - expected) > tolerance) {
        nonUniform = true;
        break;
      }
    }

    assertTrue(nonUniform);
  }
}
