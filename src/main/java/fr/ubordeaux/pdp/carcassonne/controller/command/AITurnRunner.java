package fr.ubordeaux.pdp.carcassonne.controller.command;

/**
 * Helper that automatically plays AI turns in the CLI.
 *
 * <p>Currently a no-op: the CLI does not yet support AI players. Once {@link CommandContext} is
 * wired with an {@code AIManager}, this class should draw, place, and handle meeples for each
 * consecutive AI player before returning control to the human.
 */
@SuppressWarnings("checkstyle:AbbreviationAsWordInName")
public final class AITurnRunner {

  private AITurnRunner() {}

  /**
   * If the current player is AI-controlled, executes their turn(s) automatically. Does nothing when
   * no AI integration is present.
   *
   * @param context the command context
   * @param out the output channel
   */
  public static void runIfAI(CommandContext context, CommandOutput out) {
    // No-op: AIManager integration not yet available in CommandContext
  }
}
