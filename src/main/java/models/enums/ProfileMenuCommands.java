package models.enums;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public enum ProfileMenuCommands implements Command {
    ENTER_MENU("^\\s*menu\\s+enter\\s+(?P<menu_name>\\S+)\\s*$"),
    EXIT_MENU("^\\s*menu\\s+exit\\s*$"),
    SHOW_CURRENT_MENU("^\\s*show\\s+current\\s+menu\\s*$"),
    CHANGE_USERNAME("^\\s*change\\s+username\\s+-u\\s+(?P<username>\\S+)\\s*$"),
    CHANGE_NICKNAME("^\\s*change\\s+nickname\\s+-u\\s+(?P<nickname>\\S+)\\s*$"),
    CHANGE_EMAIL("^\\s*change\\s+email\\s+-e\\s+(?P<email>\\S+)\\s*$"),
    CHANGE_PASSWORD("^\\s*change\\s+password\\s+-p\\s+(?P<new_password>\\S+)\\s+-o\\s+(?P<old_password>\\S+)\\s*$"),
    USER_INFO("^\\s*user\\s+info\\s*$");

    private final String regexPattern;

    ProfileMenuCommands(String regexPattern) {this.regexPattern = regexPattern;}

    @Override
    public Matcher getMatcher(String command) {
        Matcher matcher = Pattern.compile(regexPattern).matcher(command);
        if (matcher.matches()) return matcher;
        return null;
    }

}
