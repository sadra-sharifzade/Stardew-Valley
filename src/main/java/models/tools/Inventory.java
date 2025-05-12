package models.tools;

import models.GameObject;
import models.ObjectsRegistry;
import models.enums.InventoryType;
import java.util.HashMap;

public class Inventory {
    private InventoryType type;

    public Inventory() {
        this.type = InventoryType.NORMAL;
    }

    private HashMap<GameObject,Integer> daraiy = new HashMap<>();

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
            if (gameObject.getName().equals(toolName)) {
                return gameObject;
            }
        }
        return null;
    }
    public int getQuantity(String object) {
        for (GameObject gameObject : daraiy.keySet()) {
            if (gameObject.getName().equals(object)) {
                return daraiy.get(gameObject);
            }
        }
        return 0;
    }
    public boolean addToInventory(String gameObjectName, int quantity) {
        for (GameObject gameObject : daraiy.keySet()) {
            if (gameObject.getName().equals(gameObjectName)) {
                int currentQuantity = daraiy.get(gameObject);
                daraiy.put(gameObject, currentQuantity + quantity);
                return true;
            }
        }
        if(daraiy.size() < type.getSize()) {
            daraiy.put(ObjectsRegistry.create(gameObjectName), quantity);
            return true;
        }
        return false;
    }
    public boolean addToInventory(GameObject gameObject, int quantity) {
        if(daraiy.size() < type.getSize()) {
            daraiy.put(gameObject, quantity);
            return true;
        }
        return false;
    }
    // for upgrading and stuff
    public void removeFromInventory(String gameObjectName, int quantity) {
        for (GameObject gameObject : daraiy.keySet()) {
            if (gameObject.getName().equals(gameObjectName)) {
                int currentQuantity = daraiy.get(gameObject);
                daraiy.put(gameObject, currentQuantity - quantity);
                if(daraiy.get(gameObject) == 0) {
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
    //TODO: alireza, for trash;
    //TODO: hashem, cheat code!
    public boolean deleteFromInventory(GameObject gameObject) {
        return false;
    }

    public boolean hasItem(String gameObjectName, int quantity) {
        for (GameObject gameObject : daraiy.keySet()) {
            if (gameObject.getName().equals(gameObjectName)) {
                return daraiy.get(gameObject) - quantity >= 0;
            }
        }
        return false;
    }
}
