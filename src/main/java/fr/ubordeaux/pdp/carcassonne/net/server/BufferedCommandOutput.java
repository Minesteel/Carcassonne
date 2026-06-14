package fr.ubordeaux.pdp.carcassonne.net.server;

import fr.ubordeaux.pdp.carcassonne.controller.command.CommandOutput;
import java.util.ArrayList;
import java.util.List;

/** CommandOutput implementation that buffers output lines for network transport. */
public class BufferedCommandOutput implements CommandOutput {

  private final List<String> lines = new ArrayList<>();
  private final StringBuilder current = new StringBuilder();

  @Override
  public synchronized void println(String message) {
    flushCurrentIfNeeded();
    lines.add(message == null ? "" : message);
  }

  @Override
  public synchronized void print(String message) {
    current.append(message == null ? "" : message);
  }

  @Override
  public synchronized void printf(String format, Object... args) {
    String rendered = String.format(format, args);
    current.append(rendered);
  }

  /** Returns buffered lines and clears the buffer. */
  public synchronized List<String> drainLines() {
    flushCurrentIfNeeded();
    List<String> out = new ArrayList<>(lines);
    lines.clear();
    return out;
  }

  private void flushCurrentIfNeeded() {
    if (current.length() > 0) {
      lines.add(current.toString());
      current.setLength(0);
    }
  }
}
