package fr.ubordeaux.pdp.carcassonne.model;

import java.util.ArrayList;
import java.util.Arrays;

/** Represents a concrete Carcassonne tile with sides, rotation, and optional special features. */
@SuppressWarnings("checkstyle:VariableDeclarationUsageDistance")
public class Tile implements ITile {

  private int id; // Instance ID, should be equal to the index in the tile set (the deck)

  private final SideType[] sides; // North=0, East=1, South=2, West=3
  private int rotation; // 0, 1, 2, or 3 (number of 90-degree clockwise turns)
  private final int[] connectedComponents;

  private boolean hasBanner;
  private boolean hasMonastery;

  private String encoding; // Original encoding string for reference (e.g., "CCRR/b" or "FSRS/m")

  /**
   * Main constructor from ASCII encoding.
   *
   * @param encoding The string representation (e.g., "CCRR/b" or "FSRS/m")
   */
  public Tile(String encoding) {
    if (encoding == null || encoding.length() < 4) {
      throw new IllegalArgumentException("Invalid tile encoding format.");
    }
    this.encoding = encoding;
    String sidesEncoding = encoding.split("/", 2)[0];

    this.sides = new SideType[4];
    this.connectedComponents = new int[4];
    // Handle suffixes
    String suffix = encoding.substring(encoding.indexOf("/") + 1);
    this.hasBanner = suffix.contains("b");
    this.hasMonastery = suffix.contains("m");

    boolean isCastleConnected = sidesEncoding.charAt(0) == 'C';
    // Roads are considered connected only when there are exactly two of them.
    long roadCount = sidesEncoding.chars().filter(c -> c == 'R').count();
    boolean isRouteConnected = roadCount == 2;

    for (int i = 0; i < 4; i++) {
      if (isCastleConnected && sidesEncoding.charAt(i) == 'C') {
        this.connectedComponents[i] = 0;
      } else if (isRouteConnected && sidesEncoding.charAt(i) == 'R') {
        this.connectedComponents[i] = 4; // Road component
      } else if (sidesEncoding.charAt(i) == 'S') {
        this.connectedComponents[i] = 5; // Stream component
      } else if (sidesEncoding.charAt(i) == 'F'
              && (sidesEncoding.charAt((i + 1) % 4) == 'F'
                  || sidesEncoding.charAt((i + 3) % 4) == 'F')
          || (sidesEncoding.charAt(i) == 'F' && suffix.contains("f"))) {
        this.connectedComponents[i] = 6; // Field component
      } else {
        this.connectedComponents[i] = i;
      }
      this.sides[i] = SideType.fromChar(sidesEncoding.charAt(i));
    }
    this.rotation = 0;
  }

  @Override
  public void setRotation(int rotation) {
    this.rotation = rotation;
  }

  @Override
  public int getRotation() {
    return rotation;
  }

  private int getIndexRotated(int direction) {
    return (direction - rotation + 4) % 4;
  }

  @Override
  public SideType getSide(int direction) {
    return sides[getIndexRotated(direction)];
  }

  @Override
  public boolean hasBanner() {
    return hasBanner;
  }

  @Override
  public boolean hasMonastery() {
    return hasMonastery;
  }

  @Override
  public boolean isStreamTile() {
    return Arrays.stream(sides).anyMatch(s -> s == SideType.STREAM);
  }

  @Override
  public boolean areConnected(int sideA, int sideB) {
    return connectedComponents[getIndexRotated(sideA)]
        == connectedComponents[getIndexRotated(sideB)];
  }

  /* Usefull for saving */
  @Override
  public String toString() {
    return this.encoding;
  }

  /**
   * Returns a list containing this tile.
   *
   * @return ArrayList with this tile as the only element
   */
  public ArrayList<ITile> getTileList() {
    ArrayList<ITile> tileList = new ArrayList<>();
    tileList.add(this);
    return tileList;
  }

  @Override
  public int getId() {
    return id;
  }

  @Override
  public void setId(int id) {
    this.id = id;
  }

  @Override
  public String getEncoding() {
    return this.encoding;
  }

  @Override
  public boolean equals(Object obj) {
    if (this == obj) {
      return true;
    }
    if (obj == null || getClass() != obj.getClass()) {
      return false;
    }
    Tile other = (Tile) obj;
    return this.toString().equals(other.toString());
  }

  @Override
  public int hashCode() {
    return java.util.Objects.hashCode(this.encoding);
  }
}
