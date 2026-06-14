package fr.ubordeaux.pdp.carcassonne.model.util;

import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.util.ArrayList;
import java.util.Arrays;
import org.junit.jupiter.api.Test;

@SuppressWarnings({"checkstyle:MissingJavadocType", "checkstyle:MagicNumber"})
class ShuffleExtendedTest {

  @Test
  void testNaiveShuffleWithSeed() {
    ArrayList<String> list = new ArrayList<>(Arrays.asList("A", "B", "C", "D", "E", "F", "G"));
    ArrayList<String> original = new ArrayList<>(list);
    Seed seed = new Seed(42);
    Shuffle<String> shuffle = new Shuffle<>();
    shuffle.naiveShuffle(list, seed);
    // Shuffled list should have the same elements
    assertEquals(original.size(), list.size());
    assertTrue(list.containsAll(original));
  }

  @Test
  void testNaiveShuffleWithoutSeed() {
    ArrayList<String> list = new ArrayList<>(Arrays.asList("A", "B", "C", "D", "E", "F", "G"));
    Shuffle<String> shuffle = new Shuffle<>();
    shuffle.naiveShuffle(list);
    assertNotNull(list);
    assertEquals(7, list.size());
  }

  @Test
  void testFisherYatesShuffleWithoutSeed() {
    ArrayList<String> list = new ArrayList<>(Arrays.asList("A", "B", "C", "D", "E", "F", "G"));
    Shuffle<String> shuffle = new Shuffle<>();
    shuffle.fisherYatesShuffle(list);
    assertNotNull(list);
    assertEquals(7, list.size());
  }

  @Test
  void testNaiveShuffleDeterministic() {
    ArrayList<String> list1 = new ArrayList<>(Arrays.asList("A", "B", "C", "D", "E"));
    ArrayList<String> list2 = new ArrayList<>(Arrays.asList("A", "B", "C", "D", "E"));
    Shuffle<String> shuffle = new Shuffle<>();
    shuffle.naiveShuffle(list1, new Seed(42));
    shuffle.naiveShuffle(list2, new Seed(42));
    assertEquals(list1, list2);
  }

  @Test
  void testFisherYatesDeterministic() {
    ArrayList<String> list1 = new ArrayList<>(Arrays.asList("A", "B", "C", "D", "E"));
    ArrayList<String> list2 = new ArrayList<>(Arrays.asList("A", "B", "C", "D", "E"));
    Shuffle<String> shuffle = new Shuffle<>();
    shuffle.fisherYatesShuffle(list1, new Seed(42));
    shuffle.fisherYatesShuffle(list2, new Seed(42));
    assertEquals(list1, list2);
  }

  @Test
  void testEmptyListShuffleNaive() {
    ArrayList<String> list = new ArrayList<>();
    Shuffle<String> shuffle = new Shuffle<>();
    shuffle.naiveShuffle(list, new Seed(42));
    assertTrue(list.isEmpty());
  }

  @Test
  void testSingleElementShuffleNaive() {
    ArrayList<String> list = new ArrayList<>(Arrays.asList("A"));
    ArrayList<String> original = new ArrayList<>(list);
    Shuffle<String> shuffle = new Shuffle<>();
    shuffle.naiveShuffle(list, new Seed(42));
    // Single element list should remain unchanged after shuffle
    assertEquals(original, list);
  }

  private static void assertEquals(Object expected, Object actual) {
    org.junit.jupiter.api.Assertions.assertEquals(expected, actual);
  }

  private static void assertTrue(boolean condition) {
    org.junit.jupiter.api.Assertions.assertTrue(condition);
  }
}
