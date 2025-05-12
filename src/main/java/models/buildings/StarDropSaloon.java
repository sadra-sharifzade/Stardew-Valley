package models.buildings;

import models.Recipe;

import java.util.ArrayList;

public class StarDropSaloon extends Shop {
    ArrayList<Recipe> recipes;
    private static StarDropSaloon instance;
    private StarDropSaloon() {
        super(22,36,16,12,"stardrop saloon");
        this.recipes = new ArrayList<>();
        this.recipes.add(Recipe.OMELET);
        this.recipes.add(Recipe.PUMPKIN_PIE);
        this.recipes.add(Recipe.SPAGHETTI);
        this.recipes.add(Recipe.PIZZA);
        this.recipes.add(Recipe.TORTILLA);
        this.recipes.add(Recipe.MAKI_ROLL);
        this.recipes.add(Recipe.TRIPLE_SHOT_ESPRESSO);
        this.recipes.add(Recipe.COOKIE);
        this.recipes.add(Recipe.HASH_BROWNS);
        this.recipes.add(Recipe.PANCAKES);
        this.recipes.add(Recipe.FRUIT_SALAD);
        this.recipes.add(Recipe.RED_PLATE);
        this.recipes.add(Recipe.BREAD);
    }
    public static StarDropSaloon getInstance() {
        if (instance == null) {
            instance = new StarDropSaloon();
        }
        return instance;
    }
}
