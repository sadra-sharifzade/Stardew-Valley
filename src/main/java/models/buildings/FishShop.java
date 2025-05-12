package models.buildings;

import models.ObjectsRegistry;
import models.Recipe;

import java.util.ArrayList;

public class FishShop extends Shop {
    private static final int UNLIMITED = Integer.MAX_VALUE;
    //ArrayList<Recipe> recipes;

    //public ArrayList<Recipe> getRecipes() {
    //    return recipes;
    //}

    private static FishShop instance;

    private FishShop() {
        super(54,0,10,10, 9, 17,"fish shop");
        //recipes = new ArrayList<>();
        recipes.add(Recipe.FISH_SMOKER);
        reset();
    }

    public static FishShop getInstance() {
        if (instance == null) {
            instance = new FishShop();
        }
        return instance;
    }

    @Override
    public void reset() {
        super.reset();

        products.put("trout soup", 1);
        products.put("bamboo pole", 1);
        products.put("training rod", 1);
        products.put("fiberglass rod", 1);
        products.put("iridium rod", 1);
    }
}
