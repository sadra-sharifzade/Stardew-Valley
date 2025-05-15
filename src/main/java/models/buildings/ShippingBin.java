package models.buildings;

import models.GameObject;
import models.Updatable;
import models.User;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class ShippingBin extends GameObject implements Updatable {
    HashMap<User, ArrayList<Map.Entry<GameObject, Integer>>> sales = new HashMap<>();

    public ShippingBin() {
        super(250, 0, 0, "SB", "shipping bin");
    }

    public void addToSales(User user, GameObject gameObject, int quantity) {
        if (!sales.containsKey(user)) {
            sales.put(user, new ArrayList<>());
            sales.get(user).add(Map.entry(gameObject, quantity));
        } else {
            sales.get(user).add(Map.entry(gameObject, quantity));
        }
    }

    @Override
    public void update() {
        for (User user : sales.keySet()) {
            for (Map.Entry<GameObject, Integer> entry : sales.get(user)) {
                user.setMoney(user.getMoney() + (entry.getValue() * entry.getKey().getSellPrice()));
                sales.get(user).remove(entry);
            }
        }
    }
}
