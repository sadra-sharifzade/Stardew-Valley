package models.buildings;

import models.ObjectsRegistry;
import models.Recipe;

import java.util.ArrayList;
import java.util.Set;

public class StarDropSaloon extends Shop {
    private static final int UNLIMITED = Integer.MAX_VALUE;

    //Set<Recipe> recipes;
    private static StarDropSaloon instance;

    public Set<Recipe> getRecipes() {
        return recipes;
    }

    private StarDropSaloon() {
        super(22,36,16,12,12, 24,"stardrop saloon");
        reset();
        //this.recipes = new ArrayList<>();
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
    @Override
    public void reset() {
        super.reset();

        products.put("beer", UNLIMITED);
        products.put("salad", UNLIMITED);
        products.put("bread", UNLIMITED);
        products.put("spaghetti", UNLIMITED);
        products.put("pizza", UNLIMITED);
        products.put("coffe", UNLIMITED);
    }

}
