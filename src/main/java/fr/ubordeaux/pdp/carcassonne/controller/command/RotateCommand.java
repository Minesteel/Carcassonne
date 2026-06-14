package fr.ubordeaux.pdp.carcassonne.controller.command;

import fr.ubordeaux.pdp.carcassonne.controller.GameActionService;
import fr.ubordeaux.pdp.carcassonne.model.GameState;
import fr.ubordeaux.pdp.carcassonne.model.ITile;
import fr.ubordeaux.pdp.carcassonne.model.TurnPhase;

/** Rotate command - rotates the tile currently in hand by N quarter-turns clockwise (default 1). */
public class RotateCommand implements Command {

  private final GameActionService actionService;

  public RotateCommand(GameActionService actionService) {
    this.actionService = actionService;
  }

  @Override
  public void execute(CommandContext context) throws CommandException {
    final CommandOutput out = context.getOutput();

    int steps = 1;
    ParsedCommand parsed = context.getParsedCommand();
    if (parsed.getArgumentCount() > 0) {
      try {
        steps = Integer.parseInt(parsed.getArguments().get(0));
        if (steps < 1 || steps > 3) {
          throw new CommandException("Rotation steps must be between 1 and 3.");
        }
      } catch (NumberFormatException e) {
        throw new CommandException("Invalid number: " + parsed.getArguments().get(0));
      }
    }

    actionService.rotateTile(context, steps);

    ITile tile = context.getCurrentTile();
    int newRotation = tile.getRotation();
    out.println(
        "Tile rotated "
            + (steps * 90)
            + "° clockwise (total rotation: "
            + (newRotation * 90)
            + "°).");
    DrawCommand.printTile(out, tile);
  }

  @Override
  @SuppressWarnings("checkstyle:Indentation")
  public String getHelp() {
    return """

        Rotate the tile currently in hand by N quarter-turns clockwise (default: 1).

        Arguments:
          N - Number of quarter-turns (1-3, default: 1)

        Usage:
          >> rotate        (rotate 90°)
          >> rotate 2      (rotate 180°)
          >> rotate 3      (rotate 270°)\
        """;
  }

  @Override
  public String getName() {
    return "rotate";
  }

  @Override
  public boolean isValidInPhase(TurnPhase phase) {
    return phase == TurnPhase.AWAIT_PLACE;
  }

  @Override
  public boolean isValidInState(GameState state) {
    return state == GameState.IN_GAME;
  }
}
