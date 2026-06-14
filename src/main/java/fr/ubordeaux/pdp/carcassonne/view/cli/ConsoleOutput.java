package fr.ubordeaux.pdp.carcassonne.view.cli;

import fr.ubordeaux.pdp.carcassonne.controller.command.CommandOutput;

/** CLI implementation of CommandOutput that writes to System.out. */
public class ConsoleOutput implements CommandOutput {

  @Override
  public void println(String message) {
    System.out.println(message);
  }

  @Override
  public void print(String message) {
    System.out.print(message);
  }

  @Override
  public void printf(String format, Object... args) {
    System.out.printf(format, args);
  }
}
