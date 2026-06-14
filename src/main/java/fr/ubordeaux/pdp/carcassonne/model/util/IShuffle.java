package fr.ubordeaux.pdp.carcassonne.model.util;

import java.util.ArrayList;

/** Defines the contract for shuffling an ArrayList using various randomization algorithms. */
@SuppressWarnings("checkstyle:AbbreviationAsWordInName")
public interface IShuffle<T> {

  /**
   * Shuffles the given ArrayList using the naive shuffle algorithm.
   *
   * @param t the list to shuffle
   */
  public void naiveShuffle(ArrayList<T> t);

  /**
   * Shuffles the given ArrayList using the naive shuffle algorithm with the provided seed.
   *
   * @param t the list to shuffle
   * @param s the seed controlling the shuffle sequence
   */
  public void naiveShuffle(ArrayList<T> t, ISeed s);

  /**
   * Shuffles the given ArrayList using the Fisher-Yates shuffle algorithm.
   *
   * @param t the list to shuffle
   */
  public void fisherYatesShuffle(ArrayList<T> t);

  /**
   * Shuffles the given ArrayList using the Fisher-Yates shuffle algorithm with the provided seed.
   *
   * @param t the list to shuffle
   * @param s the seed controlling the shuffle sequence
   */
  public void fisherYatesShuffle(ArrayList<T> t, ISeed s);
}
