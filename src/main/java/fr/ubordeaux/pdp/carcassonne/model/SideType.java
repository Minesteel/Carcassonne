package fr.ubordeaux.pdp.carcassonne.model;

/** Enumerates the terrain types that can appear on any side of a Carcassonne tile. */
public enum SideType {
  CITY('C'),
  FIELD('F'),
  ROAD('R'),
  STREAM('S');

  private final char code;

  SideType(char code) {
    this.code = code;
  }

  /** Returns the character code representing this side type. */
  public char getCode() {
    return code;
  }

  /** Retrieves the SideType corresponding to the given character code. */
  public static SideType fromChar(char c) {
    for (SideType type : SideType.values()) {
      if (type.code == c) {
        return type;
      }
    }
    throw new IllegalArgumentException("Unknown terrain type: " + c);
  }
}
