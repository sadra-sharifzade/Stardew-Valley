package com.stardewValley.models.buildings;

import com.stardewValley.client.GameClient;
import com.stardewValley.client.controllers.ClientGameController;
import com.stardewValley.models.*;
import com.stardewValley.models.enums.InventoryType;
import com.stardewValley.server.MainServer;

import java.util.*;

public class Shop extends Building {
    final Set<Recipe> recipes;
    public int startingHour;
    public int endingHour;
    protected HashMap<String, Integer> products = new HashMap<>();

    public Shop(int x, int y, int width, int height, int startingHour, int endingHour, String name) {
        super(x, y, width, height, name);
        this.startingHour = startingHour;
        this.endingHour = endingHour;
        recipes = new HashSet<>();
    }

    public Set<Recipe> getRecipes() {
        return recipes;
    }

    public void reset() {
        products.clear();
    }

    public HashMap<String, Integer> getProducts() {
        return products;
    }

    public Result purchase(Player currentuser, String name, int count) {
        if (name.equals("large pack")) {
            if (!(currentuser.getInventory().getType() == InventoryType.BIG)) {
                if (currentuser.getMoney() >= 2000) {
                    currentuser.getInventory().setType(InventoryType.BIG);
                    currentuser.setMoney(currentuser.getMoney() - 2000);
                    return new Result(true, "you have a large pack now!");
                }
                return new Result(false, "Not enough money!");
            }
            return new Result(false, "already have large pack");
        }
        if (name.equals("deluxe pack")) {
            if (!(currentuser.getInventory().getType() == InventoryType.DELUXE)) {
                if (currentuser.getMoney() >= 10000) {
                    currentuser.getInventory().setType(InventoryType.DELUXE);
                    currentuser.setMoney(currentuser.getMoney() - 10000);
                    return new Result(true, "you have a deluxe pack now!");
                }
                return new Result(false, "Not enough money!");
            }
            return new Result(false, "already have deluxe pack");
        }
        double coefficient = this.getName().equals("joja mart") ? 1.25 : 1;

        if (currentuser.getInventory().getDaraiy().size() < currentuser.getInventory().getType().getSize()) {
            for (String product : products.keySet()) {
                if (product.equals(name)) {
                    if (products.get(product) < count) {
                        return new Result(false, "we only have " + products.get(product) + " of " + product);
                    }
                    if (currentuser.getMoney() >=
                            (int) (ObjectsRegistry.create(name).getShopPrice() * count * coefficient)) {
                        currentuser.setMoney(currentuser.getMoney() -
                                                     (int) (ObjectsRegistry.create(name).getShopPrice() * count *
                                                             coefficient));
                        currentuser.getInventory().addToInventory(name, count);
                        GameClient.send("updateInventory",List.of(name,count));
                        products.put(product, products.get(product) - count);
                        GameClient.send("updateShop", List.of(this.name, name, products.get(product)));
                        return new Result(true, "successfully purchased");
                    }
                    return new Result(false, "Not enough money!");
                }
            }
            for (Recipe recipe : recipes) {
                if (recipe.getResult().equals(name)) {
                    if (currentuser.getMoney() >= recipe.getShopPrice()) {
                        currentuser.setMoney(currentuser.getMoney() - ObjectsRegistry.create(name).getShopPrice());
                        if (this instanceof StarDropSaloon) {
                            currentuser.getGainedCookingRecipes().add(recipe);
                        } else {
                           currentuser.getGainedCraftingRecipes().add(recipe);
                        }
                        recipes.remove(recipe);
                        return new Result(true, "successfully purchased");
                    }
                    return new Result(false, "Not enough money!");
                }
            }
            return new Result(false, "not found in the shop!");
        }
        return new Result(false, "not enough space in inventory!");
    }

}
