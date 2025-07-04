package com.stardewValley.models.tools;

import com.stardewValley.models.GameObject;
import com.stardewValley.models.ObjectsRegistry;
import com.stardewValley.models.enums.InventoryType;

import java.util.HashMap;

public class Inventory {
    private final HashMap<GameObject, Integer> daraiy = new HashMap<>();
    private InventoryType type;

    public Inventory() {
        this.type = InventoryType.NORMAL;
    }

    public InventoryType getType() {
        return type;
    }

    public void setType(InventoryType type) {
        this.type = type;
    }

    public HashMap<GameObject, Integer> getDaraiy() {
        return daraiy;
    }

    public GameObject getGameObject(String toolName) {
        for (GameObject gameObject : daraiy.keySet()) {
            if (gameObject.getName().equalsIgnoreCase(toolName)) {
                return gameObject;
            }
        }
        return null;
    }

    public int getQuantity(String object) {
        for (GameObject gameObject : daraiy.keySet()) {
            if (gameObject.getName().equalsIgnoreCase(object)) {
                return daraiy.get(gameObject);
            }
        }
        return 0;
    }

    public boolean addToInventory(String gameObjectName, int quantity) {
        for (GameObject gameObject : daraiy.keySet()) {
            if (gameObject.getName().equalsIgnoreCase(gameObjectName)) {
                int currentQuantity = daraiy.get(gameObject);
                daraiy.put(gameObject, currentQuantity + quantity);
                return true;
            }
        }
        if (daraiy.size() < type.getSize()) {
            daraiy.put(ObjectsRegistry.create(gameObjectName), quantity);
            return true;
        }
        return false;
    }

    public boolean addToInventory(GameObject gameObject, int quantity) {
        if (daraiy.size() < type.getSize()) {
            daraiy.put(gameObject, quantity);
            return true;
        }
        return false;
    }

    // for upgrading and stuff
    public void removeFromInventory(String gameObjectName, int quantity) {
        for (GameObject gameObject : daraiy.keySet()) {
            if (gameObject.getName().equalsIgnoreCase(gameObjectName)) {
                int currentQuantity = daraiy.get(gameObject);
                daraiy.put(gameObject, currentQuantity - quantity);
                if (daraiy.get(gameObject) == 0) {
                    daraiy.remove(gameObject);
                } else if (daraiy.get(gameObject) < 0) {
                    daraiy.remove(gameObject);
                    break;
                }
                return;
            }
        }
        throw new RuntimeException("use hasItem!");
    }

    public boolean hasItem(String gameObjectName, int quantity) {
        for (GameObject gameObject : daraiy.keySet()) {
            if (gameObject.getName().equalsIgnoreCase(gameObjectName)) {
                return daraiy.get(gameObject) - quantity >= 0;
            }
        }
        return false;
    }
}
