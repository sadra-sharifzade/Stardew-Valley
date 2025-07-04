package com.stardewValley.models.enums;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public enum RegisterLoginMenuCommands implements Command {
    ENTER_MENU("^\\s*menu\\s+enter\\s+(?<menuName>.+)\\s*$"),
    EXIT_MENU("^\\s*menu\\s+exit\\s*$"),
    SHOW_CURRENT_MENU("^\\s*show\\s+current\\s+menu\\s*$"),
    REGISTER("^\\s*register" +
                     "\\s+-u\\s+(?<username>.+)" +
                     "\\s+-p\\s+(?<password>\\S+)\\s+(?<passwordConfirm>\\S+)" +
                     "\\s+-n\\s+(?<nickname>.+)" +
                     "\\s+-e\\s+(?<email>\\S+)" +
                     "\\s+-g\\s+(?<gender>\\S+)" +
                     "\\s*$"),
    LOGIN("^\\s*login\\s+-u\\s+(?<username>.+)\\s+-p\\s+(?<password>\\S+)(?:\\s+--stay-logged-in)?\\s*$"),
    FORGET_PASSWORD("^\\s*forget\\s+password\\s+-u\\s+(?<username>.+)\\s*$");
    private final String regexPattern;

    RegisterLoginMenuCommands(String regexPattern) {this.regexPattern = regexPattern;}

    @Override
    public Matcher getMatcher(String command) {
        Matcher matcher = Pattern.compile(regexPattern).matcher(command);
        if (matcher.matches()) return matcher;
        return null;
    }
}
