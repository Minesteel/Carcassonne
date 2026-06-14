package fr.ubordeaux.pdp.carcassonne.model;

/** Represents a two-dimensional grid position identified by x and y coordinates. */
public record Position(int x, int y) {
  /**
   * Returns the neighboring position in the given cardinal direction.
   *
   * @param sideIndex the direction index (0=North, 1=East, 2=South, 3=West)
   * @return the adjacent Position in the specified direction
   */
  public Position getNeighbor(int sideIndex) {
    return switch (sideIndex) {
      case 0 -> new Position(x, y + 1); // Nord
      case 1 -> new Position(x + 1, y); // Est
      case 2 -> new Position(x, y - 1); // Sud
      case 3 -> new Position(x - 1, y); // Ouest
      default -> throw new IllegalArgumentException("Invalid side index: " + sideIndex);
    };
  }
}
