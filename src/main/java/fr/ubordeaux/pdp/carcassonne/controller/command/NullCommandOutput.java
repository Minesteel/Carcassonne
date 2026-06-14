package fr.ubordeaux.pdp.carcassonne.controller.command;

/**
 * No-op {@link CommandOutput} implementation for non-CLI contexts (e.g. GUI). Silently discards all
 * output so that commands can be executed without producing console text.
 */
public class NullCommandOutput implements CommandOutput {

  @Override
  public void println(String message) {}

  @Override
  public void print(String message) {}

  @Override
  public void printf(String format, Object... args) {}
}
