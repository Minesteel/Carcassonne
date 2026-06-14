package fr.ubordeaux.pdp.carcassonne.model.util;

import java.util.ArrayList;

/* Contains a shuffle of Item */
/** Provides naive and Fisher-Yates shuffle implementations for ArrayList collections. */
public class Shuffle<T> implements IShuffle<T> {

  /**
   * Returns the modulo of randomValue by limit, used to bound random indices.
   *
   * @param limit the divisor
   * @param randomValue the dividend
   * @return the remainder of randomValue divided by limit
   */
  private int randomise(int limit, int randomValue) {
    return randomValue % (limit + 1);
  }

  /// NaiveAlgo(T,n)
  // For i from 0 to n-1
  /// j = random(0, n-1)
  /// swap(T[j], T[i])
  /**
   * Shuffles the given ArrayList using the naive shuffle algorithm with a random seed.
   *
   * @param t the list to shuffle
   */
  @Override
  public void naiveShuffle(ArrayList<T> t) {
    ISeed s = new Seed();
    int length = t.size();

    for (int i = 0; i < length; i++) {
      int j = randomise(length - 1, s.getNext()); // index j between 0 and length-1
      T tmp = t.get(i);
      t.set(i, t.get(j));
      t.set(j, tmp);
    }
  }

  /**
   * Shuffles the given ArrayList using the naive shuffle algorithm with the provided seed.
   *
   * @param t the list to shuffle
   * @param s the seed controlling the shuffle sequence
   */
  @Override
  public void naiveShuffle(ArrayList<T> t, ISeed s) {
    int length = t.size();

    for (int i = 0; i < length; i++) {
      int j = randomise(length - 1, s.getNext()); // index j between 0 and length-1
      T tmp = t.get(i);
      t.set(i, t.get(j));
      t.set(j, tmp);
    }
  }

  /// FisherYateAlgo(T,n)
  // For i from n-1 to 0
  /// j = random(0, i)
  /// swap(T[j], T[i])
  /**
   * Shuffles the given ArrayList using the Fisher-Yates algorithm with a random seed.
   *
   * @param t the list to shuffle
   */
  @Override
  public void fisherYatesShuffle(ArrayList<T> t) {
    ISeed s = new Seed();
    int length = t.size();

    for (int i = length - 1; i > 0; i--) {
      int j = randomise(i, s.getNext()); // index between 0 and i

      T tmp = t.get(i);
      t.set(i, t.get(j));
      t.set(j, tmp);
    }
  }

  /**
   * Shuffles the given ArrayList using the Fisher-Yates algorithm with the provided seed.
   *
   * @param t the list to shuffle
   * @param s the seed controlling the shuffle sequence
   */
  @Override
  public void fisherYatesShuffle(ArrayList<T> t, ISeed s) {
    int length = t.size();

    for (int i = length - 1; i > 0; i--) {
      int j = randomise(i, s.getNext()); // index between 0 and i
      T tmp = t.get(i);
      t.set(i, t.get(j));
      t.set(j, tmp);
    }
  }
}
