package fr.ubordeaux.pdp.carcassonne.model.util;

import fr.ubordeaux.pdp.carcassonne.util.GameLogger;

/** Pseudo-random number generator seed for deterministic shuffling. */
public class Seed implements ISeed {
  private final int seed; // first value of the sequence, length of SEED_SIZE
  private int lastVal; // last value of the sequence, long format (8 numbers)

  static final int SEED_MAX = (1 << 31) - 1; // 2 147 483 647
  static final int SEED_SIZE = 8;
  static final int RETURN_SIZE = 4;

  private String prngAlgo = "lcg";

  // LCG variables
  private static final int MUL = 1103515245; // multiplicator
  private static final int CON = 12345; // constant
  // private static final int MOD = 1 << 31; // modulo = 2^31
  private static final int MASK = SEED_MAX; // 0xFFFFFFFFL = 2 147 483 647

  private static final int NB_ALGO = 2;

  /** Initializes the seed from the current system time and sets lastVal to that seed. */
  public Seed() {
    this.seed = generateSeed();
    lastVal = this.seed;
  }

  /**
   * Initializes the seed from the provided integer value and sets lastVal to that seed.
   *
   * @param seed the initial seed value
   */
  public Seed(int seed) {
    if (isValidSeed(seed)) {
      this.seed = seed;
    } else {
      this.seed = generateSeed();
    }
    lastVal = this.seed;
  }

  /**
   * Retains only the last x digits of the absolute value of n.
   *
   * @param n the number to truncate
   * @param x the number of digits to keep
   * @return the last x digits of n
   */
  private int keepLastDigits(int n, int x) {
    int mod = (int) Math.pow(10, x) - 1; // -1 for euclidian division with only 9 numbers
    return Math.abs(n) % mod;
  }

  /**
   * Creates a randomised seed derived from the current POSIX time.
   *
   * @return the seed of the sequence, at least 1
   */
  private int generateSeed() {
    // wait a millisecond to avoid uniformity
    try {
      Thread.sleep(1);
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
    }
    long now = System.currentTimeMillis();
    // keep 8 last number
    return applyFun(keepLastDigits((int) now, SEED_SIZE));
  }

  /**
   * Applies the deterministic squaring function to produce the next sequence value.
   *
   * @param val the input value
   * @return the transformed value derived from val
   */
  private int applyFun(int val) {
    switch (this.prngAlgo) {
      case "lcg" -> {
        return lcg(val, MUL, CON, MASK);
      }
      case "homemade" -> {
        return homeMade(val);
      }
      default -> {
        System.err.print("algo" + this.prngAlgo + " not defined");
        return -1;
      }
    }
  }

  private int lcg(int val, int a, int c, int mask) {
    return (a * val + c) & mask; // mask for 31 bits, remove the sign bit
  }

  private int homeMade(int val) {
    int res = val * val;
    res = res / (int) Math.pow(10, SEED_SIZE / 2);
    return keepLastDigits(res, SEED_SIZE);
  }

  /**
   * Computes and returns the next value in the seed sequence.
   *
   * @return the next value of the sequence
   */
  @Override
  public int getNext() {
    this.lastVal = applyFun(this.lastVal); // save the real length of seed in lastVal
    return keepLastDigits(this.lastVal, RETURN_SIZE); // lenght from 8 digits to 4
  }

  @Override
  public int getSeed() {
    return this.seed;
  }

  @Override
  public int getLastVal() {
    return this.lastVal;
  }

  /**
   * Returns the current PRNG algorithm name.
   *
   * @return the algorithm name
   */
  @Override
  public String getAlgo() {
    return this.prngAlgo;
  }

  /**
   * Choose your PRNG algo, by default Linear Congruential Generator.
   *
   * @param algo 0 for LCG; 1 for HomeMade
   * @return if the algo gived is valid
   */
  @Override
  public boolean setPrngAlgo(int algo) {
    switch (algo) {
      case 0 -> {
        // LCG
        this.prngAlgo = "lcg";
        return true;
      }
      case 1 -> {
        this.prngAlgo = "homemade";
        return true;
      }
      default -> {
        GameLogger.warn("Seed", "algo: " + algo + " not defined");
        return false;
      }
    }
  }

  /**
   * Returns the maximum allowed seed value.
   *
   * @return the maximum seed value
   */
  public static int getMaxSeed() {
    return SEED_MAX;
    // return (int) Math.pow(10, SEED_SIZE);
  }

  /**
   * Returns the minimum allowed seed value.
   *
   * @return the minimum seed value
   */
  public static int getMinSeed() {
    return 0;
  }

  /**
   * Checks if the given seed value is valid.
   *
   * @param seed the seed value to validate
   * @return true if the seed is between 0 and SEED_MAX inclusive, false otherwise
   */
  public static boolean isValidSeed(int seed) {
    return seed >= 0 && seed <= SEED_MAX;
  }

  /**
   * Gived how many algo of seding are implemented.
   *
   * @return the number of implemented PRNG algo
   */
  @Override
  public int getNbAlgo() {
    return Seed.NB_ALGO;
  }
}
