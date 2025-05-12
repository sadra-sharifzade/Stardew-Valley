package models.buildings;

import models.GameObject;

import java.util.ArrayList;

public class Shop extends Building {
    ArrayList<GameObject> products = new ArrayList<>();

    public Shop(int x, int y, int width, int height,String name) {
        super(x, y, width, height,name);
    }
}
