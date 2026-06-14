package fr.ubordeaux.pdp.carcassonne.model.util;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.Collections;
import org.junit.jupiter.api.Test;

/** Tests for shuffle algorithms. */
public class ShuffleTest {
  @Test
  public void stats() {
    IShuffle<Integer> shuffle = new Shuffle<>();
    for (int k = 0; k < 10; k++) {
      ArrayList<Integer> list = new ArrayList<>();
      for (int i = 1; i <= 72; i++) {
        list.add(i);
      }
      shuffle.fisherYatesShuffle(list);
      // System.out.println(list);
      // System.out.println();
    }
  }

  @Test
  public void naiveShuffleTest() {
    IShuffle<Integer> shuffle = new Shuffle<>();

    // Fill array with index
    ArrayList<Integer> original = new ArrayList<>();
    for (int i = 0; i < 10; i++) {
      original.add(i);
    }

    ArrayList<Integer> shuffled = new ArrayList<>(original);
    shuffle.naiveShuffle(shuffled);

    // Same size before and after the shuffle
    assertEquals(original.size(), shuffled.size());

    // Same elements before and after the shuffle
    Collections.sort(original);
    Collections.sort(shuffled);
    assertEquals(original, shuffled);
  }

  @Test
  public void fisherYatesShuffleTest() {
    IShuffle<Integer> shuffle = new Shuffle<>();

    // Fill array with index
    ArrayList<Integer> original = new ArrayList<>();
    for (int i = 0; i < 10; i++) {
      original.add(i);
    }

    ArrayList<Integer> shuffled = new ArrayList<>(original);
    shuffle.fisherYatesShuffle(shuffled);

    // Same size before and after the shuffle
    assertEquals(original.size(), shuffled.size());

    // Same elements before and after the shuffle
    Collections.sort(original);
    Collections.sort(shuffled);
    assertEquals(original, shuffled);
  }

  // Tests for empty array
  @Test
  public void naiveEmptyArray() {
    IShuffle<Integer> shuffle = new Shuffle<>();

    ArrayList<Integer> original = new ArrayList<>();
    ArrayList<Integer> shuffled = new ArrayList<>(original);
    shuffle.naiveShuffle(shuffled);

    assertEquals(original.size(), shuffled.size());
    assertEquals(original, shuffled);
  }

  @Test
  public void fisherYatesEmptyArray() {
    IShuffle<Integer> shuffle = new Shuffle<>();

    ArrayList<Integer> original = new ArrayList<>();
    ArrayList<Integer> shuffled = new ArrayList<>(original);
    shuffle.fisherYatesShuffle(shuffled);

    assertEquals(original.size(), shuffled.size());
    assertEquals(original, shuffled);
  }
}
