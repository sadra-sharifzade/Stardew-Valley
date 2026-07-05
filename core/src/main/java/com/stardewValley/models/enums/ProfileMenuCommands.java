package com.stardewValley.models.enums;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public enum ProfileMenuCommands implements Command {
    ENTER_MENU("^\\s*menu\\s+enter\\s+(?<menuName>.+)\\s*$"),
    EXIT_MENU("^\\s*menu\\s+exit\\s*$"),
    SHOW_CURRENT_MENU("^\\s*show\\s+current\\s+menu\\s*$"),
    CHANGE_USERNAME("^\\s*change\\s+username\\s+-u\\s+(?<username>.+)\\s*$"),
    CHANGE_NICKNAME("^\\s*change\\s+nickname\\s+-u\\s+(?<nickname>.+)\\s*$"),
    CHANGE_EMAIL("^\\s*change\\s+email\\s+-e\\s+(?<email>\\S+)\\s*$"),
    CHANGE_PASSWORD("^\\s*change\\s+password\\s+-p\\s+(?<newPassword>\\S+)\\s+-o\\s+(?<oldPassword>\\S+)\\s*$"),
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
