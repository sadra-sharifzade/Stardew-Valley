package models.enums;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public enum GameMenuCommands implements Command {
    ENTER_MENU("^\\s*menu\\s+enter\\s+(?P<menu>\\S+)\\s*$"),
    EXIT_MENU("^\\s*menu\\s+exit\\s*$"),
    SHOW_CURRENT_MENU("^\\s*show\\s+current\\s+menu\\s*$"),
    NEW_GAME("^\\s*new\\s+game\\s*$"),
    LOAD_GAME("^\\s*load\\s+game\\s*$"),
    EXIT_GAME("^\\s*exit\\s+game\\s*$"),
    DELETE_GAME("^\\s*delete\\s+game\\s*$"),
    NEXT_TURN("^\\s*next\\s+turn\\s*$"),
    SHOW_TIME("^\\s*time\\s*$"),
    SHOW_DATE("^\\s*date\\s*$"),
    SHOW_DATE_TIME("^\\s*datetime\\s*$"),
    SHOW_DAY_OF_THE_WEEK("^\\s*day\\s+of\\s+the\\s+week\\s*$"),
    CHEAT_ADVANCE_TIME("^\\s*cheat\\s+advance\\s+time\\s+(?P<hours>\\d+)h\\s*$"),
    CHEAT_ADVANCE_DATE("^\\s*cheat\\s+advance\\s+date\\s+(?P<days>\\d+)d\\s*$"),
    SHOW_SEASON("^\\s*season\\s*$"),
    CHEAT_THOR("^\\s*cheat\\s+Thor\\s+-l\\s+(?P<x>\\d+)\\s*,\\s*(?P<y>\\d+)\\s*$"),
    SHOW_WEATHER("^\\s*weather\\s*$"),
    FORECAST_WEATHER("^\\s*weather\\s+forecast\\s*$"),
    CHEAT_WEATHER_SET("^\\s*cheat\\s+weather\\s+set\\s+(?P<type>\\S+)\\s*$"),
    BUILD_GREENHOUSE("^\\s*greenhouse\\s+build\\s*$"),
    WALK("^\\s*walk\\s+-l\\s+(?P<x>\\d+)\\s*,\\s*(?P<y>\\d+)\\s*$"),
    PRINT_MAP("^\\s*print\\s+map\\s+-l\\s+(?P<x>\\d+)\\s*,\\s*(?P<y>\\d+)\\s+-s\\s+(?P<size>\\d+)\\s*$"),
    HELP_READING_MAP("^\\s*help\\s+reading\\s+map\\s*$"),
    SHOW_ENERGY("^\\s*energy\\s+show\\s*$"),
    CHEAT_SET_ENERGY("^\\s*energy\\s+set\\s+-v\\s+(?P<value>\\d+)\\s*$"),
    CHEAT_UNLIMITED_ENERGY("^\\s*energy\\s+unlimited\\s*$"),
    SHOW_INVENTORY("^\\s*inventory\\s+show\\s*$"),
    DELETE_FROM_INVENTORY("^\\s*inventory\\s+trash\\s+-i\\s+(?P<item>\\S+)\\s+-n\\s+(?P<number>\\d+)\\s*$"),
    EQUIP_TOOL("^\\s*tools\\s+equip\\s+(?P<tool_name>\\S+)\\s*$"),
    SHOW_CURRENT_TOOL("^\\s*tools\\s+show\\s+current\\s*$"),
    SHOW_AVAILABLE_TOOL("^\\s*tools\\s+show\\s+available\\s*$"),
    UPGRADE_TOOL("^\\s*tools\\s+upgrade\\s+(?P<tool_name>\\S+)\\s*$"),
    USE_TOOL("^\\s*tools\\s+use\\s+-d\\s+(?P<direction>\\S+)\\s*$"),
    SHOW_CRAFT_INFO("^\\s*craftinfo\\s+-n\\s+(?P<craft_name>\\S+)\\s*$"),
    PLANT("^\\s*plant\\s+-s\\s+(?P<seed>\\S+)\\s+-d\\s+(?P<direction>\\S+)\\s*$"),
    SHOW_PLANT_INFO("^\\s*showplant\\s+-l\\s+(?P<x>\\d+)\\s*,\\s*(?P<y>\\d+)\\s*$"),
    FERTILIZE("^\\s*fertilize\\s+-f\\s+(?P<fertilizer>\\S+)\\s+-d\\s+(?P<direction>\\S+)\\s*$"),
    HOW_MUCH_WATER_IN_BUCKET("^\\s*howmuch\\s+water\\s*$"),
    SHOW_CRAFTING_RECIPES("^\\s*crafting\\s+show\\s+recipes\\s*$"),
    CRAFT_ITEM("^\\s*crafting\\s+craft\\s+(?P<item_name>\\S+)\\s*$"),
    PLACE_ITEM_ON_GROUND("^\\s*place\\s+item\\s+-n\\s+(?P<item_name>\\S+)\\s+-d\\s+(?P<direction>\\S+)\\s*$"),
    CHEAT_ADD_ITEM("^\\s*cheat\\s+add\\s+item\\s+-n\\s+(?P<item_name>\\S+)\\s+-c\\s+(?P<count>\\d+)\\s*$"),
    PUT_INTO_REFRIGERATOR("^\\s*cooking\\s+refrigerator\\s+put\\s+(?P<item>\\S+)\\s*$"),
    PICK_FROM_REFRIGERATOR("^\\s*cooking\\s+refrigerator\\s+pick\\s+(?P<item>\\S+)\\s*$"),
    SHOW_COOKING_RECIPES("^\\s*cooking\\s+show\\s+recipes\\s*$"),
    PREPARE_FOOD_RECIPE("^\\s*cooking\\s+prepare\\s+(?P<recipe_name>\\S+)\\s*$"),
    EAT_FOOD("^\\s*eat\\s+(?P<food_name>\\S+)\\s*$"),
    BUILD_BUILDING("^\\s*build\\s+-a\\s+(?P<building_name>\\S+)\\s+-l\\s+(?P<x>\\d+)\\s*,\\s*(?P<y>\\d+)\\s*$"),
    BUY_ANIMAL("^\\s*buy\\s+animal\\s+-a\\s+(?P<animal>\\S+)\\s+-n\\s+(?P<name>\\S+)\\s*$"),
    PET_ANIMAL("^\\s*pet\\s+-n\\s+(?P<name>\\S+)\\s*$"),
    CHEAT_SET_ANIMAL_FRIENDSHIP_LEVEL("^\\s*cheat\\s+set\\s+friendship\\s+-n\\s+(?P<animal_name>\\S+)\\s+-c\\s+(?P<amount>\\d+)\\s*$"),
    SHOW_ALL_ANIMALS("^\\s*animals\\s*$"),
    SHEPHERD_ANIMAL("^\\s*shepherd\\s+animals\\s+-n\\s+(?P<animal_name>\\S+)\\s+-l\\s+(?P<x>\\d+)\\s*,\\s*(?P<y>\\d+)\\s*$"),
    FEED_ANIMAL("^\\s*feed\\s+hay\\s+-n\\s+(?P<animal_name>\\S+)\\s*$"),
    SHOW_REMAINING_ANIMAL_PRODUCTS("^\\s*produces\\s*$"),
    COLLECT_ANIMAL_PRODUCTS("^\\s*collect\\s+produce\\s+-n\\s+(?P<name>\\S+)\\s*$"),
    SELL_ANIMAL("^\\s*sell\\s+animal\\s+-n\\s+(?P<name>\\S+)\\s*$"),
    START_FISHING("^\\s*fishing\\s+-p\\s+(?P<pole>\\S+)\\s*$"),
    USE_ARTISAN("^\\s*artisan\\s+use\\s+(?P<artisan_name>\\S+)\\s+(?P<item_name>\\S+)\\s*$"),
    GET_FROM_ARTISAN("^\\s*artisan\\s+get\\s+(?P<artisan_name>\\S+)\\s*$"),
    SHOW_ALL_PRODUCTS("^\\s*show\\s+all\\s+products\\s*$"),
    SHOW_ALL_AVAILABLE_PRODUCTS("^\\s*show\\s+all\\s+available\\s+products\\s*$"),
    PURCHASE_PRODUCT("^\\s*purchase\\s+(?P<product_name>\\S+)\\s+-n\\s+(?P<count>\\d+)\\s*$"),
    CHEAT_ADD_MONEY("^\\s*cheat\\s+add\\s+(?P<count>\\d+)\\s+dollars\\s*$"),
    SELL_PRODUCT("^\\s*sell\\s+(?P<product_name>\\S+)\\s+-n\\s+(?P<count>\\d+)\\s*$"),
    SHOW_FRIENDSHIP_LEVELS("^\\s*friendships\\s*$"),
    TALK("^\\s*talk\\s+-u\\s+(?P<username>\\S+)\\s+-m\\s+(?P<message>.+)\\s*$"),
    SHOW_TALK_HISTORY("^\\s*talk\\s+history\\s+-u\\s+(?P<username>\\S+)\\s*$"),
    SEND_GIFT("^\\s*gift\\s+-u\\s+(?P<username>\\S+)\\s+-i\\s+(?P<item>\\S+)\\s+-a\\s+(?P<amount>\\d+)\\s*$"),
    SHOW_RECEIVED_GIFT_LIST("^\\s*gift\\s+list\\s*$"),
    RATE_GIFT("^\\s*gift\\s+rate\\s+-i\\s+(?P<gift_number>\\d+)\\s+-r\\s+(?P<rate>\\d+)\\s*$"),
    SHOW_ALL_GIFTS_HISTORY("^\\s*gift\\s+history\\s+-u\\s+(?P<username>\\S+)\\s*$"),
    HUG("^\\s*hug\\s+-u\\s+(?P<username>\\S+)\\s*$"),
    BUY_FLOWER("^\\s*flower\\s+-u\\s+(?P<username>\\S+)\\s*$"),
    ASK_FOR_MARRIAGE("^\\s*ask\\s+marriage\\s+-u\\s+(?P<username>\\S+)\\s+-r\\s+(?P<ring>\\S+)\\s*$"),
    RESPOND_TO_MARRIAGE_REQUEST("^\\s*respond\\s+(?P<decision>--accept|--reject)\\s+-u\\s+(?P<username>\\S+)\\s*$"),
    START_TRADE("^\\s*start\\s+trade\\s*$"),
    TRADE("^\\s*trade\\s+-u\\s+(?P<username>\\S+)\\s+-t\\s+(?P<type>\\S+)\\s+-i\\s+(?P<item>\\S+)\\s+-a\\s+(?P<amount>\\d+)(?:\\s+-p\\s+(?P<price>\\d+))?(?:\\s+-ti\\s+(?P<target_item>\\S+)\\s+-ta\\s+(?P<target_amount>\\d+))?\\s*$"),
    SHOW_TRADES_LIST("^\\s*trade\\s+list\\s*$"),
    RESPOND_TO_TRADE("^\\s*trade\\s+response\\s+(?P<decision>--accept|--reject)\\s+-i\\s+(?P<id>\\d+)\\s*$"),
    SHOW_TRADE_HISTORY("^\\s*trade\\s+history\\s*$"),
    MEET_NPC("^\\s*meet\\s+NPC\\s+(?P<npc_name>\\S+)\\s*$"),
    GIVE_GIFT_TO_NPC("^\\s*gift\\s+NPC\\s+(?P<npc_name>\\S+)\\s+-i\\s+(?P<item>\\S+)\\s*$"),
    LIST_NPC_FRIENDSHIP_LEVELS("^\\s*friendship\\s+NPC\\s+list\\s*$"),
    SHOW_QUESTS_LIST("^\\s*quests\\s+list\\s*$"),
    FIND_QUEST("^\\s*quests\\s+finish\\s+-i\\s+(?P<index>\\d+)\\s*$");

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
