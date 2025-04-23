package models.enums;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public enum LoginMenuCommands implements Command {
    ENTER_MENU("^\\s*menu\\s+enter\\s+(?P<menu_name>\\S+)\\s*$"),
    EXIT_MENU("^\\s*menu\\s+exit\\s*$"),
    SHOW_CURRENT_MENU("^\\s*show\\s+current\\s+menu\\s*$"),
    LOGIN("^\\s*login\\s+-u\\s+(?P<username>\\S+)\\s+-p\\s+(?P<password>\\S+)(?:\\s+--stay-logged-in)?\\s*$"),
    FORGET_PASSWORD("^\\s*forget\\s+password\\s+-u\\s+(?P<username>\\S+)\\s*$");

    private final String regexPattern;

    LoginMenuCommands(String regexPattern) {
        this.regexPattern = regexPattern;
    }

    @Override
    public Matcher getMatcher(String command) {
        Matcher matcher = Pattern.compile(regexPattern).matcher(command);
        return matcher.matches() ? matcher : null;
    }
}
