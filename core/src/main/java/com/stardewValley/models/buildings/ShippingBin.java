package com.stardewValley.models.buildings;

import com.stardewValley.models.Game;
import com.stardewValley.models.GameObject;
import com.stardewValley.models.Player;
import com.stardewValley.models.Updatable;

import java.util.HashMap;

public class ShippingBin extends GameObject implements Updatable {
    HashMap<GameObject, Integer> sales = new HashMap<>();
    Player owner;

    public ShippingBin(Player player) {
        super(250, 0, 0, "shipping bin", "shipping bin");
        owner = player;
    }

    public void addToSales(GameObject gameObject, int quantity) {
        for (GameObject gameObject2 : sales.keySet()) {
            if (gameObject2.getName().equals(gameObject.getName())) {
                sales.put(gameObject2, quantity + sales.get(gameObject2));
                if (sales.get(gameObject2) == 0) sales.remove(gameObject2);
                return;
            }
        }
        sales.put(gameObject, quantity);
    }

    public HashMap<GameObject, Integer> getSales() {return sales;}

    @Override
    public void update() {
        for (GameObject gameObject : sales.keySet()) {
            owner.setMoney(owner.getMoney() + (sales.get(gameObject) * gameObject.getSellPrice()));
            sales.remove(gameObject);
        }
    }

    @Override
    public void update(Game game) {

    }
}
