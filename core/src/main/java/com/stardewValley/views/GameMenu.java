package com.stardewValley.views;

import com.stardewValley.controllers.GameMenuController;
import com.stardewValley.models.App;
import com.stardewValley.models.Result;
import com.stardewValley.models.enums.GameMenuCommands;

import java.util.Scanner;
import java.util.regex.Matcher;

public class GameMenu implements AppMenu {
    @Override
    public Result check(Scanner scanner) {
        if (App.isIsGameStarted()) if (!GameMenuController.handleTurns(scanner)) return new Result(false, "");
        String command = scanner.nextLine().trim();
        Matcher matcher;
        if (App.getCurrentGame() != null && App.getCurrentGame().getCurrentPlayer().isAgreedToDelete())
            return new Result(true, "");
        if ((matcher = GameMenuCommands.ENTER_MENU.getMatcher(command)) != null) {
            return AppView.EnterMenu(matcher.group("menuName"));
        } else if (GameMenuCommands.EXIT_MENU.getMatcher(command) != null) {
            return AppView.exit();

        } else if (GameMenuCommands.SHOW_CURRENT_MENU.getMatcher(command) != null) {
            return AppView.showCurrentMenu();

        } else if ((matcher = GameMenuCommands.NEW_GAME.getMatcher(command)) != null) {
            return GameMenuController.newGame(matcher.group(1), scanner);

        } else if (GameMenuCommands.LOAD_GAME.getMatcher(command) != null) {
            return GameMenuController.loadGame();

        } else if (App.getCurrentGame() == null) {
            return new Result(false, "You have not started a game!");
        } else if (GameMenuCommands.EXIT_GAME.getMatcher(command) != null) {
            return GameMenuController.exitGame();

        } else if (GameMenuCommands.DELETE_GAME.getMatcher(command) != null) {
            return GameMenuController.deleteGame();

        } else if (GameMenuCommands.NEXT_TURN.getMatcher(command) != null) {
            return GameMenuController.nextTurn();

        } else if (GameMenuCommands.SHOW_TIME.getMatcher(command) != null) {
            return GameMenuController.showTime();

        } else if (GameMenuCommands.SHOW_DATE.getMatcher(command) != null) {
            return GameMenuController.showDate();

        } else if (GameMenuCommands.SHOW_DATE_TIME.getMatcher(command) != null) {
            return GameMenuController.showDateTime();

        } else if (GameMenuCommands.SHOW_DAY_OF_THE_WEEK.getMatcher(command) != null) {
            return GameMenuController.showDayOfTheWeek();

        } else if ((matcher = GameMenuCommands.CHEAT_ADVANCE_TIME.getMatcher(command)) != null) {
            int hours = Integer.parseInt(matcher.group("hours"));
            return GameMenuController.cheatAdvanceTime(hours);

        } else if ((matcher = GameMenuCommands.CHEAT_ADD_OBJECT.getMatcher(command)) != null) {
            int x = Integer.parseInt(matcher.group("x"));
            int y = Integer.parseInt(matcher.group("y"));
            return GameMenuController.cheatAddObject(x, y, matcher.group("name"));

        } else if ((matcher = GameMenuCommands.CHEAT_ADVANCE_DATE.getMatcher(command)) != null) {
            int days = Integer.parseInt(matcher.group("days"));
            return GameMenuController.cheatAdvanceDate(days);

        } else if (GameMenuCommands.SHOW_SEASON.getMatcher(command) != null) {
            return GameMenuController.showSeason();

        } else if ((matcher = GameMenuCommands.CHEAT_THOR.getMatcher(command)) != null) {
            int x = Integer.parseInt(matcher.group("x"));
            int y = Integer.parseInt(matcher.group("y"));
            return GameMenuController.cheatThor(x, y);

        } else if (GameMenuCommands.SHOW_WEATHER.getMatcher(command) != null) {
            return GameMenuController.showWeather();

        } else if (GameMenuCommands.FORECAST_WEATHER.getMatcher(command) != null) {
            return GameMenuController.forecastWeather();

        } else if ((matcher = GameMenuCommands.CHEAT_WEATHER_SET.getMatcher(command)) != null) {
            return GameMenuController.cheatSetWeather(matcher.group("type"));

        } else if (GameMenuCommands.BUILD_GREENHOUSE.getMatcher(command) != null) {
            return GameMenuController.buildGreenhouse();

        } else if ((matcher = GameMenuCommands.SHOW_POSITION.getMatcher(command)) != null) {
            return GameMenuController.showPosition();
        } else if ((matcher = GameMenuCommands.EMPTY_AREA.getMatcher(command)) != null) {
            return GameMenuController.emptyArea(Integer.parseInt(matcher.group("x")),
                                                Integer.parseInt(matcher.group("y")),
                                                Integer.parseInt(matcher.group("width")),
                                                Integer.parseInt(matcher.group("height")));
        } else if ((matcher = GameMenuCommands.SHOW_EXPERIENCE.getMatcher(command)) != null) {
            return GameMenuController.showExperience(matcher.group("experience"));
        } else if ((matcher = GameMenuCommands.SET_EXPERIENCE.getMatcher(command)) != null) {
            return GameMenuController.setExperience(matcher.group("experience"),
                                                    Integer.parseInt(matcher.group("amount")));
        } else if ((matcher = GameMenuCommands.SHOW_MONEY.getMatcher(command)) != null) {
            return GameMenuController.showMoney();
        } else if ((matcher = GameMenuCommands.WALK.getMatcher(command)) != null) {
            int x = Integer.parseInt(matcher.group("x"));
            int y = Integer.parseInt(matcher.group("y"));
            return GameMenuController.walk(x, y, scanner);

        } else if ((matcher = GameMenuCommands.PRINT_MAP.getMatcher(command)) != null) {
            int x = Integer.parseInt(matcher.group("x"));
            int y = Integer.parseInt(matcher.group("y"));
            int size = Integer.parseInt(matcher.group("size"));
            return GameMenuController.printMap(x, y, size);

        } else if (GameMenuCommands.HELP_READING_MAP.getMatcher(command) != null) {
            return GameMenuController.helpReadingMap();

        } else if (GameMenuCommands.SHOW_ENERGY.getMatcher(command) != null) {
            return GameMenuController.showEnergy();

        } else if ((matcher = GameMenuCommands.CHEAT_SET_ENERGY.getMatcher(command)) != null) {
            int value = Integer.parseInt(matcher.group("value"));
            return GameMenuController.cheatSetEnergy(value);

        } else if (GameMenuCommands.CHEAT_UNLIMITED_ENERGY.getMatcher(command) != null) {
            return GameMenuController.cheatUnlimitedEnergy();

        } else if (GameMenuCommands.SHOW_INVENTORY.getMatcher(command) != null) {
            return GameMenuController.showInventory();

        } else if ((matcher = GameMenuCommands.DELETE_FROM_INVENTORY.getMatcher(command)) != null) {
            String item = matcher.group("item");
            int number = command.contains("-n") ? Integer.parseInt(matcher.group("number")) : 1;
            return GameMenuController.deleteFromInventory(item, number, !command.contains("-n"));

        } else if ((matcher = GameMenuCommands.GO_TO_BUILDING.getMatcher(command)) != null) {
            return GameMenuController.goToBuilding(matcher.group("name"), scanner);

        } else if ((matcher = GameMenuCommands.GO_TO_NPC.getMatcher(command)) != null) {
            return GameMenuController.goToNPC(matcher.group("name"), scanner);

        } else if ((matcher = GameMenuCommands.EQUIP_TOOL.getMatcher(command)) != null) {
            return GameMenuController.equipTool(matcher.group("toolName"));

        } else if (GameMenuCommands.SHOW_CURRENT_TOOL.getMatcher(command) != null) {
            return GameMenuController.showCurrentTool();

        } else if (GameMenuCommands.SHOW_AVAILABLE_TOOL.getMatcher(command) != null) {
            return GameMenuController.showAvailableTools();

        } else if ((matcher = GameMenuCommands.UPGRADE_TOOL.getMatcher(command)) != null) {
            return GameMenuController.upgradeTool(matcher.group("toolName"));
        } else if ((matcher = GameMenuCommands.USE_TOOL.getMatcher(command)) != null) {
            int direction = Integer.parseInt(matcher.group("direction"));
            return GameMenuController.useTool(direction);

        } else if ((matcher = GameMenuCommands.SHOW_CRAFT_INFO.getMatcher(command)) != null) {
            return GameMenuController.showCraftInfo(matcher.group("craftName"));

        } else if ((matcher = GameMenuCommands.PLANT.getMatcher(command)) != null) {
            String seed = matcher.group("seed");
            int direction = Integer.parseInt(matcher.group("direction"));
            return GameMenuController.plant(seed, direction);

        } else if ((matcher = GameMenuCommands.SHOW_PLANT_INFO.getMatcher(command)) != null) {
            int x = Integer.parseInt(matcher.group("x"));
            int y = Integer.parseInt(matcher.group("y"));
            return GameMenuController.showPlantInfo(x, y);

        } else if ((matcher = GameMenuCommands.FERTILIZE.getMatcher(command)) != null) {
            String fertilizer = matcher.group("fertilizer");
            int direction = Integer.parseInt(matcher.group("direction"));
            return GameMenuController.fertilizePlant(fertilizer, direction);

        } else if (GameMenuCommands.HOW_MUCH_WATER_IN_BUCKET.getMatcher(command) != null) {
            return GameMenuController.howMuchWaterInBucket();

        } else if (GameMenuCommands.SHOW_CRAFTING_RECIPES.getMatcher(command) != null) {
            return GameMenuController.showCraftingRecipes();

        } else if ((matcher = GameMenuCommands.CRAFT_ITEM.getMatcher(command)) != null) {
            return GameMenuController.craftItem(matcher.group("itemName"));

        } else if ((matcher = GameMenuCommands.PLACE_ITEM_ON_GROUND.getMatcher(command)) != null) {
            String itemName = matcher.group("itemName");
            int direction = Integer.parseInt(matcher.group("direction"));
            return GameMenuController.placeItemOnTheGround(itemName, direction);

        } else if ((matcher = GameMenuCommands.CHEAT_ADD_ITEM.getMatcher(command)) != null) {
            String itemName = matcher.group("itemName");
            return GameMenuController.cheatAddItem(itemName, matcher.group("count"));

        } else if ((matcher = GameMenuCommands.PUT_INTO_REFRIGERATOR.getMatcher(command)) != null) {
            return GameMenuController.putToRefrigerator(matcher.group("item"));

        } else if ((matcher = GameMenuCommands.PICK_FROM_REFRIGERATOR.getMatcher(command)) != null) {
            return GameMenuController.pickFromRefrigerator(matcher.group("item"));

        } else if (GameMenuCommands.SHOW_COOKING_RECIPES.getMatcher(command) != null) {
            return GameMenuController.showCookingRecipes();

        } else if ((matcher = GameMenuCommands.PREPARE_FOOD_RECIPE.getMatcher(command)) != null) {
            return GameMenuController.prepareFoodRecipe(matcher.group("recipeName"));

        } else if ((matcher = GameMenuCommands.EAT_FOOD.getMatcher(command)) != null) {
            return GameMenuController.eat(matcher.group("foodName"));

        } else if ((matcher = GameMenuCommands.BUILD_BUILDING.getMatcher(command)) != null) {
            String buildingName = matcher.group("buildingName");
            int x = Integer.parseInt(matcher.group("x"));
            int y = Integer.parseInt(matcher.group("y"));
            return GameMenuController.buildBuilding(buildingName, x, y);

        } else if ((matcher = GameMenuCommands.BUY_ANIMAL.getMatcher(command)) != null) {
            return GameMenuController.buyAnimal(matcher.group("animal"), matcher.group("name"));

        } else if ((matcher = GameMenuCommands.PET_ANIMAL.getMatcher(command)) != null) {
            return GameMenuController.petAnimal(matcher.group("name"));

        } else if ((matcher = GameMenuCommands.CHEAT_SET_ANIMAL_FRIENDSHIP_LEVEL.getMatcher(command)) != null) {
            String name = matcher.group("animalName");
            int amount = Integer.parseInt(matcher.group("amount"));
            return GameMenuController.cheatSetFriendshipAmount(name, amount);

        } else if (GameMenuCommands.SHOW_ALL_ANIMALS.getMatcher(command) != null) {
            return GameMenuController.showAllAnimals();

        } else if ((matcher = GameMenuCommands.SHEPHERD_ANIMAL.getMatcher(command)) != null) {
            String animalName = matcher.group("animalName");
            int x = Integer.parseInt(matcher.group("x"));
            int y = Integer.parseInt(matcher.group("y"));
            return GameMenuController.shepherdAnimals(animalName, x, y);

        } else if ((matcher = GameMenuCommands.FEED_ANIMAL.getMatcher(command)) != null) {
            return GameMenuController.feedAnimal(matcher.group("animalName"));

        } else if (GameMenuCommands.SHOW_REMAINING_ANIMAL_PRODUCTS.getMatcher(command) != null) {
            return GameMenuController.showRemainingAnimalProducts();

        } else if ((matcher = GameMenuCommands.COLLECT_ANIMAL_PRODUCTS.getMatcher(command)) != null) {
            return GameMenuController.collectAnimalProducts(matcher.group("name"));

        } else if ((matcher = GameMenuCommands.SELL_ANIMAL.getMatcher(command)) != null) {
            return GameMenuController.sellAnimal(matcher.group("name"));

        } else if ((matcher = GameMenuCommands.START_FISHING.getMatcher(command)) != null) {
            return GameMenuController.startFishing(matcher.group("pole"));

        } else if ((matcher = GameMenuCommands.USE_ARTISAN.getMatcher(command)) != null) {
            return GameMenuController.useArtisan(matcher.group("artisanName"), matcher.group("itemName"));

        } else if ((matcher = GameMenuCommands.GET_FROM_ARTISAN.getMatcher(command)) != null) {
            return GameMenuController.getFromArtisan(matcher.group("artisanName"));

        } else if (GameMenuCommands.SHOW_ALL_PRODUCTS.getMatcher(command) != null) {
            return GameMenuController.showAllProducts();

        } else if (GameMenuCommands.SHOW_ALL_AVAILABLE_PRODUCTS.getMatcher(command) != null) {
            return GameMenuController.showAllAvailableProducts();

        } else if ((matcher = GameMenuCommands.PURCHASE_PRODUCT.getMatcher(command)) != null) {
            String productName = matcher.group("productName");
            String countStr = matcher.group("count");
            int count = (countStr == null) ? 1 : Integer.parseInt(countStr);
            return GameMenuController.purchaseProduct(productName, count);

        } else if ((matcher = GameMenuCommands.CHEAT_ADD_MONEY.getMatcher(command)) != null) {
            int count = Integer.parseInt(matcher.group("count"));
            return GameMenuController.cheatAddMoney(count);

        } else if ((matcher = GameMenuCommands.SELL_PRODUCT.getMatcher(command)) != null) {
            String productName = matcher.group("productName");
            int count = command.contains("-n") ? Integer.parseInt(matcher.group("count")) : 1;
            return GameMenuController.sellProduct(productName, count, !command.contains("-n"));

        } else if (GameMenuCommands.SHOW_FRIENDSHIP_LEVELS.getMatcher(command) != null) {
            return GameMenuController.showAllFriendships();

        } else if ((matcher = GameMenuCommands.TALK.getMatcher(command)) != null) {
            return GameMenuController.talk(matcher.group("username"), matcher.group("message"));

        } else if ((matcher = GameMenuCommands.SHOW_TALK_HISTORY.getMatcher(command)) != null) {
            return GameMenuController.showTalkHistory(matcher.group("username"));

        } else if ((matcher = GameMenuCommands.SEND_GIFT.getMatcher(command)) != null) {
            String username = matcher.group("username");
            String item = matcher.group("item");
            int amount = Integer.parseInt(matcher.group("amount"));
            return GameMenuController.sendGift(username, item, amount);

        } else if (GameMenuCommands.SHOW_RECEIVED_GIFT_LIST.getMatcher(command) != null) {
            return GameMenuController.showGiftList();

        } else if ((matcher = GameMenuCommands.RATE_GIFT.getMatcher(command)) != null) {
            int giftNumber = Integer.parseInt(matcher.group("giftNumber"));
            double rate = Integer.parseInt(matcher.group("rate"));
            return GameMenuController.rateGift(giftNumber, rate);

        } else if ((matcher = GameMenuCommands.SHOW_ALL_GIFTS_HISTORY.getMatcher(command)) != null) {
            return GameMenuController.showGiftHistory(matcher.group("username"));

        } else if ((matcher = GameMenuCommands.HUG.getMatcher(command)) != null) {
            return GameMenuController.hug(matcher.group("username"));

        } else if ((matcher = GameMenuCommands.PRINT_ALL.getMatcher(command)) != null) {
            return GameMenuController.printMap(0, 0, 100);

        } else if ((matcher = GameMenuCommands.PRINT_AROUND.getMatcher(command)) != null) {
            return GameMenuController.printAround(Integer.parseInt(matcher.group("number")));

        } else if ((matcher = GameMenuCommands.BUILDING_LOCATIONS.getMatcher(command)) != null) {
            return GameMenuController.buildingLocations();

        } else if ((matcher = GameMenuCommands.SHOW_FRIENDSHIP_USER.getMatcher(command)) != null) {
            return GameMenuController.showFriendshipWithUser(matcher.group("username"));

        } else if ((matcher = GameMenuCommands.SET_FRIENDSHIP_USER.getMatcher(command)) != null) {
            return GameMenuController.cheatSetFriendshipWithUser(matcher.group("username"),
                                                                 Integer.parseInt(matcher.group("amount")));

        } else if ((matcher = GameMenuCommands.BUY_FLOWER.getMatcher(command)) != null) {
            return GameMenuController.buyFlower(matcher.group("username"));

        } else if ((matcher = GameMenuCommands.ASK_FOR_MARRIAGE.getMatcher(command)) != null) {
            return GameMenuController.askForMarriage(
                    matcher.group("username"),
                    matcher.group("ring")
            );

        } else if ((matcher = GameMenuCommands.RESPOND_TO_MARRIAGE_REQUEST.getMatcher(command)) != null) {
            return GameMenuController.respondToMarriageRequest(
                    matcher.group("username"),
                    matcher.group("decision")
            );

        } else if (GameMenuCommands.START_TRADE.getMatcher(command) != null) {
            return GameMenuController.startTrade();

        } else if ((matcher = GameMenuCommands.TRADE.getMatcher(command)) != null) {
            String username = matcher.group("username");
            String type = matcher.group("type");
            String item = matcher.group("item");
            int amount = Integer.parseInt(matcher.group("amount"));

            if (matcher.group("price") != null) {
                int price = Integer.parseInt(matcher.group("price"));
                return GameMenuController.trade(username, type, item, amount, price);
            } else if (matcher.group("targetItem") != null) {
                String targetItem = matcher.group("targetItem");
                int targetAmount = Integer.parseInt(matcher.group("targetAmount"));
                return GameMenuController.trade(username, type, item, amount, targetItem, targetAmount);
            }

        } else if (GameMenuCommands.SHOW_TRADES_LIST.getMatcher(command) != null) {
            return GameMenuController.showTradeList();

        } else if ((matcher = GameMenuCommands.RESPOND_TO_TRADE.getMatcher(command)) != null) {
            int id = Integer.parseInt(matcher.group("id"));
            return GameMenuController.respondToTradeRequest(
                    id,
                    matcher.group("decision")
            );

        } else if (GameMenuCommands.SHOW_TRADE_HISTORY.getMatcher(command) != null) {
            return GameMenuController.showTradeHistory();

        } else if ((matcher = GameMenuCommands.MEET_NPC.getMatcher(command)) != null) {
            return GameMenuController.meetNPC(matcher.group("npcName"));

        } else if ((matcher = GameMenuCommands.GIVE_GIFT_TO_NPC.getMatcher(command)) != null) {
            return GameMenuController.giveGiftToNPC(
                    matcher.group("npcName"),
                    matcher.group("item")
            );

        } else if (GameMenuCommands.LIST_NPC_FRIENDSHIP_LEVELS.getMatcher(command) != null) {
            return GameMenuController.listNPCFriendshipLevels();

        } else if (GameMenuCommands.SHOW_QUESTS_LIST.getMatcher(command) != null) {
            return GameMenuController.showQuests();

        } else if ((matcher = GameMenuCommands.FIND_QUEST.getMatcher(command)) != null) {
            int index = Integer.parseInt(matcher.group("index"));
            return GameMenuController.finishQuest(index);

        } else {
            return AppView.invalidCommand();
        }

        return null;
    }

}
