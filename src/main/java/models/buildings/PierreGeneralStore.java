package models.buildings;


import models.ObjectsRegistry;
import models.Recipe;

import java.util.ArrayList;

public class PierreGeneralStore extends Shop {
    private static final int UNLIMITED = Integer.MAX_VALUE;
    //ArrayList<Recipe> recipes;

    //public ArrayList<Recipe> getRecipes() {
    //    return recipes;
    //}

    private static PierreGeneralStore instance;
    private PierreGeneralStore() {
        super(38,65,18,14, 9, 17,"pierre general store");
        reset();
        //this.recipes = new ArrayList<>();
        this.recipes.add(Recipe.DEHYDRATOR);
        this.recipes.add(Recipe.GRASS_STARTER);
    }
    public static PierreGeneralStore getInstance() {
        if (instance == null) {
            instance = new PierreGeneralStore();
        }
        return instance;
    }

    @Override
    public void reset() {
        super.reset();

        products.put("rice", UNLIMITED);
        products.put("wheat flour", UNLIMITED);
        products.put("bouquet", 2);
        products.put("wedding ring", 2);
        products.put("sugar", UNLIMITED);
        products.put("oil", UNLIMITED);
        products.put("vinegar", UNLIMITED);
        products.put("deluxe retaining soil", UNLIMITED);
        products.put("grass starter", UNLIMITED);
        products.put("speed-gro", UNLIMITED);
        products.put("apple sapling", UNLIMITED);
        products.put("apricot sapling", UNLIMITED);
        products.put("cherry sapling", UNLIMITED);
        products.put("orange sapling", UNLIMITED);
        products.put("peach sapling", UNLIMITED);
        products.put("pomegranate sapling", UNLIMITED);
        products.put("basic retaining soil", UNLIMITED);
        products.put("quality retaining soil", UNLIMITED);
    }

}
