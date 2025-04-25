package models.buildings;

import models.Recipe;

import java.util.ArrayList;

public class StarDropSaloon extends Shop {
    ArrayList<Recipe> recipes;
    private static StarDropSaloon instance;
    private StarDropSaloon() {
        super(22,36,16,12);
    }
    public static StarDropSaloon getInstance() {
        if (instance == null) {
            instance = new StarDropSaloon();
        }
        return instance;
    }
}
