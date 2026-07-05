package com.stardewValley.models.enums;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public enum GameMenuCommands implements Command {
    ENTER_MENU("^\\s*menu\\s+enter\\s+(?<menuName>.+)\\s*$"),
    EXIT_MENU("^\\s*menu\\s+exit\\s*$"),
    SHOW_CURRENT_MENU("^\\s*show\\s+current\\s+menu\\s*$"),
    NEW_GAME("^\\s*game\\s+new\\s+-u(.*)$"),
    LOAD_GAME("^\\s*load\\s+game\\s*$"),
    EXIT_GAME("^\\s*exit\\s+game\\s*$"),
    DELETE_GAME("^\\s*delete\\s+game\\s*$"),
    NEXT_TURN("^\\s*next\\s+turn\\s*$"),
    SHOW_TIME("^\\s*time\\s*$"),
    SHOW_DATE("^\\s*date\\s*$"),
    SHOW_DATE_TIME("^\\s*datetime\\s*$"),
    PRINT_ALL("^\\s*print\\s+all\\s*$"),
    BUILDING_LOCATIONS("^\\s*building\\s+locations\\s*$"),
    PRINT_AROUND("^\\s*print\\s+around\\s+-n\\s+(?<number>\\d+)\\s*$"),
    SHOW_DAY_OF_THE_WEEK("^\\s*day\\s+of\\s+the\\s+week\\s*$"),
    CHEAT_ADVANCE_TIME("^\\s*cheat\\s+advance\\s+time\\s+(?<hours>\\d+)h\\s*$"),
    CHEAT_ADVANCE_DATE("^\\s*cheat\\s+advance\\s+date\\s+(?<days>\\d+)d\\s*$"),
    SHOW_SEASON("^\\s*season\\s*$"),
    CHEAT_THOR("^\\s*cheat\\s+Thor\\s+-l\\s+(?<x>\\d+)\\s*,\\s*(?<y>\\d+)\\s*$"),
    SHOW_WEATHER("^\\s*weather\\s*$"),
    CHEAT_ADD_OBJECT("^\\s*cheat\\s+add\\s+object\\s*-n (?<name>.*) -l\\s+(?<x>\\d+)\\s*,\\s*(?<y>\\d+)\\s*$"),
    FORECAST_WEATHER("^\\s*weather\\s+forecast\\s*$"),
    CHEAT_WEATHER_SET("^\\s*cheat\\s+weather\\s+set\\s+(?<type>\\S+)\\s*$"),
    BUILD_GREENHOUSE("^\\s*greenhouse\\s+build\\s*$"),
    SHOW_POSITION("^show\\s*position\\s*$"),
    SHOW_MONEY("^show\\s*money\\s*$"),
    WALK("^\\s*startWalk\\s+-l\\s+(?<x>\\d+)\\s*,\\s*(?<y>\\d+)\\s*$"),
    PRINT_MAP("^\\s*print\\s+map\\s+-l\\s+(?<x>\\d+)\\s*,\\s*(?<y>\\d+)\\s+-s\\s+(?<size>\\d+)\\s*$"),
    HELP_READING_MAP("^\\s*help\\s+reading\\s+map\\s*$"),
    SHOW_ENERGY("^\\s*energy\\s+show\\s*$"),
    CHEAT_SET_ENERGY("^\\s*energy\\s+set\\s+-v\\s+(?<value>\\d+)\\s*$"),
    CHEAT_UNLIMITED_ENERGY("^\\s*energy\\s+unlimited\\s*$"),
    SHOW_INVENTORY("^\\s*inventory\\s+show\\s*$"),
    DELETE_FROM_INVENTORY("^\\s*inventory\\s+trash\\s+-i\\s+(?<item>.+?)\\s*(?:-n\\s+(?<number>\\d+))?$"),
    EQUIP_TOOL("^\\s*tools\\s+equip\\s+(?<toolName>.+)\\s*$"),
    SHOW_CURRENT_TOOL("^\\s*tools\\s+show\\s+current\\s*$"),
    SHOW_AVAILABLE_TOOL("^\\s*tools\\s+show\\s+available\\s*$"),
    UPGRADE_TOOL("^\\s*tools\\s+upgrade\\s+(?<toolName>.+)\\s*$"),
    USE_TOOL("^\\s*tools\\s+use\\s+-d\\s+(?<direction>\\S+)\\s*$"),
    SHOW_CRAFT_INFO("^\\s*craftinfo\\s+-n\\s+(?<craftName>.+)\\s*$"),
    PLANT("^\\s*plant\\s+-s\\s+(?<seed>.+)\\s+-d\\s+(?<direction>\\S+)\\s*$"),
    SHOW_PLANT_INFO("^\\s*showplant\\s+-l\\s+(?<x>\\d+)\\s*,\\s*(?<y>\\d+)\\s*$"),
    FERTILIZE("^\\s*fertilize\\s+-f\\s+(?<fertilizer>.+)\\s+-d\\s+(?<direction>\\S+)\\s*$"),
    HOW_MUCH_WATER_IN_BUCKET("^\\s*howmuch\\s+water\\s*$"),
    SHOW_CRAFTING_RECIPES("^\\s*crafting\\s+show\\s+recipes\\s*$"),
    CRAFT_ITEM("^\\s*crafting\\s+craft\\s+(?<itemName>.+)\\s*$"),
    PLACE_ITEM_ON_GROUND("^\\s*place\\s+item\\s+-n\\s+(?<itemName>.+)\\s+-d\\s+(?<direction>\\S+)\\s*$"),
    CHEAT_ADD_ITEM("^\\s*cheat\\s+add\\s+item\\s+-n\\s+(?<itemName>.+)\\s+-c\\s+(?<count>\\d+)\\s*$"),
    PUT_INTO_REFRIGERATOR("^\\s*cooking\\s+refrigerator\\s+put\\s+(?<item>.+)\\s*$"),
    PICK_FROM_REFRIGERATOR("^\\s*cooking\\s+refrigerator\\s+pick\\s+(?<item>.+)\\s*$"),
    SHOW_COOKING_RECIPES("^\\s*cooking\\s+show\\s+recipes\\s*$"),
    PREPARE_FOOD_RECIPE("^\\s*cooking\\s+prepare\\s+(?<recipeName>.+)\\s*$"),
    EAT_FOOD("^\\s*eat\\s+(?<foodName>.+)\\s*$"),
    BUILD_BUILDING("^\\s*build\\s+-a\\s+(?<buildingName>.+)\\s+-l\\s+(?<x>\\d+)\\s*,\\s*(?<y>\\d+)\\s*$"),
    BUY_ANIMAL("^\\s*buy\\s+animal\\s+-a\\s+(?<animal>.+)\\s+-n\\s+(?<name>\\S+)\\s*$"),
    PET_ANIMAL("^\\s*pet\\s+-n\\s+(?<name>.+)\\s*$"),
    CHEAT_SET_ANIMAL_FRIENDSHIP_LEVEL(
            "^\\s*cheat\\s+set\\s+friendship\\s+-n\\s+(?<animalName>.+)\\s+-c\\s+(?<amount>\\d+)\\s*$"),
    SHOW_ALL_ANIMALS("^\\s*animals\\s*$"),
    SHEPHERD_ANIMAL("^\\s*shepherd\\s+animals\\s+-n\\s+(?<animalName>.+)\\s+-l\\s+(?<x>\\d+)\\s*,\\s*(?<y>\\d+)\\s*$"),
    FEED_ANIMAL("^\\s*feed\\s+hay\\s+-n\\s+(?<animalName>.+)\\s*$"),
    SHOW_REMAINING_ANIMAL_PRODUCTS("^\\s*produces\\s*$"),
    COLLECT_ANIMAL_PRODUCTS("^\\s*collect\\s+produce\\s+-n\\s+(?<name>.+)\\s*$"),
    SELL_ANIMAL("^\\s*sell\\s+animal\\s+-n\\s+(?<name>.+)\\s*$"),
    START_FISHING("^\\s*fishing\\s+-p\\s+(?<pole>.+)\\s*$"),
    USE_ARTISAN("^\\s*artisan\\s+use\\s+(?<artisanName>.+)\\s+(?<itemName>.+)\\s*$"),
    GET_FROM_ARTISAN("^\\s*artisan\\s+get\\s+(?<artisanName>.+)\\s*$"),
    SHOW_ALL_PRODUCTS("^\\s*show\\s+all\\s+products\\s*$"),
    SHOW_ALL_AVAILABLE_PRODUCTS("^\\s*show\\s+all\\s+available\\s+products\\s*$"),
    PURCHASE_PRODUCT("^\\s*purchase\\s+(?<productName>.+?)(?:\\s+-n\\s+(?<count>\\d+))?\\s*$"),
    CHEAT_ADD_MONEY("^\\s*cheat\\s+add\\s+(?<count>\\d+)\\s+dollars\\s*$"),
    SELL_PRODUCT("^\\s*sell\\s+(?<productName>.+?)\\s*(-n\\s+(?<count>\\d+))?\\s*$"),
    SHOW_FRIENDSHIP_LEVELS("^\\s*friendships\\s*$"),
    TALK("^\\s*talk\\s+-u\\s+(?<username>.+)\\s+-m\\s+(?<message>.+)\\s*$"),
    SHOW_TALK_HISTORY("^\\s*talk\\s+history\\s+-u\\s+(?<username>.+)\\s*$"),
    SHOW_FRIENDSHIP_USER("^\\s*show\\s+friendship\\s+-u\\s+(?<username>.+)\\s*$"),
    SET_FRIENDSHIP_USER("^\\s*set\\s+friendship\\s+-u\\s+(?<username>.+)\\s+-a\\s+(?<amount>\\d+)\\s*$"),
    SEND_GIFT("^\\s*gift\\s+-u\\s+(?<username>.+)\\s+-i\\s+(?<item>.+)\\s+-a\\s+(?<amount>\\d+)\\s*$"),
    SHOW_RECEIVED_GIFT_LIST("^\\s*gift\\s+list\\s*$"),
    RATE_GIFT("^\\s*gift\\s+rate\\s+-i\\s+(?<giftNumber>\\d+)\\s+-r\\s+(?<rate>\\d+)\\s*$"),
    SHOW_ALL_GIFTS_HISTORY("^\\s*gift\\s+history\\s+-u\\s+(?<username>.+)\\s*$"),
    HUG("^\\s*hug\\s+-u\\s+(?<username>.+)\\s*$"),
    BUY_FLOWER("^\\s*flower\\s+-u\\s+(?<username>.+)\\s*$"),
    ASK_FOR_MARRIAGE("^\\s*ask\\s+marriage\\s+-u\\s+(?<username>.+)\\s+-r\\s+(?<ring>.+)\\s*$"),
    RESPOND_TO_MARRIAGE_REQUEST("^\\s*respond\\s+(?<decision>--accept|--reject)\\s+-u\\s+(?<username>.+)\\s*$"),
    START_TRADE("^\\s*start\\s+trade\\s*$"),
    TRADE("^\\s*trade\\s+-u\\s+(?<username>.+)\\s+-t\\s+(?<type>.+)\\s+-i\\s+(?<item>.+)\\s+-a\\s+(?<amount>\\d+)" +
                  "(?:\\s+-p\\s+(?<price>\\d+))?(?:\\s+-ti\\s+(?<targetItem>\\S+)\\s+-ta\\s+(?<targetAmount>\\d+))" +
                  "?\\s*$"),
    SHOW_TRADES_LIST("^\\s*trade\\s+list\\s*$"),
    RESPOND_TO_TRADE("^\\s*trade\\s+response\\s+(?<decision>--accept|--reject)\\s+-i\\s+(?<id>\\d+)\\s*$"),
    SHOW_TRADE_HISTORY("^\\s*trade\\s+history\\s*$"),
    MEET_NPC("^\\s*meet\\s+NPC\\s+(?<npcName>.+)\\s*$"),
    GIVE_GIFT_TO_NPC("^\\s*gift\\s+NPC\\s+(?<npcName>.+)\\s+-i\\s+(?<item>.+)\\s*$"),
    LIST_NPC_FRIENDSHIP_LEVELS("^\\s*friendship\\s+NPC\\s+list\\s*$"),
    SHOW_QUESTS_LIST("^\\s*quests\\s+list\\s*$"),
    FIND_QUEST("^\\s*quests\\s+finish\\s+-i\\s+(?<index>\\d+)\\s*$"),
    GO_TO_BUILDING("^\\s*go\\s+to\\s+building\\s+-n\\s+(?<name>.*)\\s*$"),
    EMPTY_AREA("^\\s*empty\\s+area\\s+-l\\s+(?<x>\\d+),(?<y>\\d+) -s (?<width>\\d+),(?<height>\\d+)\\s*$"),
    SHOW_EXPERIENCE("^\\s*show\\s+experience\\s+-e\\s+(?<experience>.*)\\s*$"),
    SET_EXPERIENCE("^\\s*set\\s+experience\\s+-e\\s+(?<experience>.*)\\s+-a (?<amount>\\d+)$"),
    GO_TO_NPC("^\\s*go\\s+to\\s+npc\\s+-n\\s+(?<name>.*)\\s*$");

    private final String regexPattern;

    GameMenuCommands(String regexPattern) {
        this.regexPattern = regexPattern;
    }

    @Override
    public Matcher getMatcher(String command) {
        Matcher matcher = Pattern.compile(regexPattern).matcher(command);
        return matcher.matches() ? matcher : null;
    }

}
