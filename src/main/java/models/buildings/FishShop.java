package models.buildings;

import models.Recipe;

import java.util.ArrayList;

public class FishShop extends Shop {
    ArrayList<Recipe> recipes;
    private static FishShop instance;

    private FishShop() {
        super(54,0,10,10,"fish shop");
    }

    public static FishShop getInstance() {
        if (instance == null) {
            instance = new FishShop();
        }
        return instance;
    }
}
