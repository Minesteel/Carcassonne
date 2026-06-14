package fr.ubordeaux.pdp.carcassonne.controller.command;

import fr.ubordeaux.pdp.carcassonne.config.I18n;
import fr.ubordeaux.pdp.carcassonne.model.GameState;

/** Help command - displays help for all commands or a specific command. */
public class HelpCommand implements Command {

  private final CommandRegistry registry;

  /**
   * Create a help command.
   *
   * @param registry The command registry to query for available commands
   */
  public HelpCommand(CommandRegistry registry) {
    this.registry = registry;
  }

  @Override
  public void execute(CommandContext context) throws CommandException {
    CommandOutput out = context.getOutput();
    ParsedCommand parsed = context.getParsedCommand();

    // If no arguments, show general help
    if (parsed.getArgumentCount() == 0) {
      showGeneralHelp(context);
    } else {
      // Show help for specific command
      String cmdName = parsed.getArguments().get(0);
      showCommandHelp(out, cmdName);
    }
  }

  /**
   * Show general help with all available commands.
   *
   * @param context The command context
   */
  private void showGeneralHelp(CommandContext context) {
    CommandOutput out = context.getOutput();
    out.println(I18n.t("cmd.help.header"));
    out.println("");
    out.println(I18n.t("cmd.help.general"));
    out.println(I18n.t("cmd.help.help"));
    out.println(I18n.t("cmd.help.quit"));
    out.println("");
    out.println(I18n.t("cmd.help.management"));
    out.println(I18n.t("cmd.help.new"));
    out.println(I18n.t("cmd.help.load"));
    out.println(I18n.t("cmd.help.save"));
    out.println(I18n.t("cmd.help.shuffle"));
    out.println("");
    out.println(I18n.t("cmd.help.gameplay"));
    out.println(I18n.t("cmd.help.hint"));
    out.println(I18n.t("cmd.help.undo"));
    out.println(I18n.t("cmd.help.redo"));
    out.println("");
    out.println(I18n.t("cmd.help.info"));
    out.println(I18n.t("cmd.help.show_hand"));
    out.println(I18n.t("cmd.help.show_score"));
    out.println(I18n.t("cmd.help.show_history"));
    out.println(I18n.t("cmd.help.show_config"));
    out.println("");
    out.println(I18n.t("cmd.help.config_section"));
    out.println(I18n.t("cmd.help.set"));
    out.println("");
    out.println(I18n.t("cmd.help.state", context.getCurrentState()));
    out.println(I18n.t("cmd.help.more"));
  }

  /**
   * Show detailed help for a specific command.
   *
   * @param out The command output
   * @param cmdName The name of the command to get help for
   * @throws CommandException if the command is not found
   */
  private void showCommandHelp(CommandOutput out, String cmdName) throws CommandException {
    Command cmd = registry.getCommand(cmdName);

    if (cmd == null) {
      throw new CommandException(I18n.t("cmd.help.unknown", cmdName));
    }

    out.println(cmd.getHelp());
  }

  @Override
  public String getHelp() {
    return new StringBuilder()
        .append("help [CMD]\n\n")
        .append("Display help information.\n\n")
        .append("Usage:\n")
        .append("  help           - Show all available commands\n")
        .append("  help <command> - Show detailed help for a specific command\n\n")
        .append("Examples:\n")
        .append("  >> help\n")
        .append("  >> help new\n")
        .append("  >> help show")
        .toString();
  }

  @Override
  public String getName() {
    return "help";
  }

  @Override
  public boolean isValidInState(GameState state) {
    // Help is always available
    return true;
  }
}
