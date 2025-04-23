package models.enums;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public enum RegisterMenuCommands implements Command {
    ENTER_MENU("^\\s*menu\\s+enter\\s+(?P<menu_name>\\S+)\\s*$"),
    EXIT_MENU("^\\s*menu\\s+exit\\s*$"),
    SHOW_CURRENT_MENU("^\\s*show\\s+current\\s+menu\\s*$"),
    REGISTER("^\\s*register" +
            "\\s+-u\\s+(?P<username>\\S+)" +
            "\\s+-p\\s+(?P<password>\\S+)\\s+(?P<password_confirm>\\S+)" +
            "\\s+-n\\s+(?P<nickname>\\S+)" +
            "\\s+-e\\s+(?P<email>\\S+)" +
            "\\s+-g\\s+(?P<gender>\\S+)" +
            "\\s*$");
    private final String regexPattern;

    RegisterMenuCommands(String regexPattern) {this.regexPattern = regexPattern;}

    @Override
    public Matcher getMatcher(String command) {
        Matcher matcher = Pattern.compile(regexPattern).matcher(command);
        if (matcher.matches()) return matcher;
        return null;
    }
}
