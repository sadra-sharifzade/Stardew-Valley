package models.buildings;


import models.Recipe;

import java.util.ArrayList;

public class PierreGeneralStore extends Shop {
    ArrayList<Recipe> recipes;

    private static PierreGeneralStore instance;
    private PierreGeneralStore() {
        super(38,65,18,14,"pierre general store");
        this.recipes = new ArrayList<>();
        this.recipes.add(Recipe.DEHYDRATOR);
        this.recipes.add(Recipe.GRASS_STARTER);
    }
    public static PierreGeneralStore getInstance() {
        if (instance == null) {
            instance = new PierreGeneralStore();
        }
        return instance;
    }
}
