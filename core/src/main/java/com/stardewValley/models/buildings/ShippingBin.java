package com.stardewValley.models.buildings;

import com.stardewValley.models.Game;
import com.stardewValley.models.GameObject;
import com.stardewValley.models.Player;
import com.stardewValley.models.Updatable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class ShippingBin extends GameObject implements Updatable {
    HashMap<Player, ArrayList<Map.Entry<GameObject, Integer>>> sales = new HashMap<>();

    public ShippingBin() {
        super(250, 0, 0, "SB", "shipping bin");
    }

    public void addToSales(Player player, GameObject gameObject, int quantity) {
        if (!sales.containsKey(player)) {
            sales.put(player, new ArrayList<>());
            sales.get(player).add(Map.entry(gameObject, quantity));
        } else {
            sales.get(player).add(Map.entry(gameObject, quantity));
        }
    }

    @Override
    public void update() {
        for (Player player : sales.keySet()) {
            for (Map.Entry<GameObject, Integer> entry : sales.get(player)) {
                player.setMoney(player.getMoney() + (entry.getValue() * entry.getKey().getSellPrice()));
                sales.get(player).remove(entry);
            }
        }
    }

    @Override
    public void update(Game game) {

    }
}
