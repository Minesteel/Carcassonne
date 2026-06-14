package fr.ubordeaux.pdp.carcassonne.controller.command;

import org.junit.jupiter.api.Test;

@SuppressWarnings({ "checkstyle:MissingJavadocType", "checkstyle:MagicNumber" })
class NullCommandOutputCoverageTest {

  @Test
  void printlnDoesNotThrow() {
    NullCommandOutput output = new NullCommandOutput();
    output.println("test");
    output.println("");
    output.println(null);
  }

  @Test
  void printDoesNotThrow() {
    NullCommandOutput output = new NullCommandOutput();
    output.print("test");
    output.print("");
    output.print(null);
  }

  @Test
  void printfDoesNotThrow() {
    NullCommandOutput output = new NullCommandOutput();
    output.printf("hello %s %d", "world", 42);
    output.printf("no args");
  }
}
