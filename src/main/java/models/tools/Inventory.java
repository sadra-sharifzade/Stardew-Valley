package models.tools;

import models.GameObject;
import models.enums.InventoryType;

import java.util.HashMap;

public class Inventory {
    private InventoryType type;
    private HashMap<GameObject,Integer> daraiy;

    public InventoryType getType() {
        return type;
    }

    public void setType(InventoryType type) {
        this.type = type;
    }

    public HashMap<GameObject, Integer> getDaraiy() {
        return daraiy;
    }

    public void setDaraiy(HashMap<GameObject, Integer> daraiy) {
        this.daraiy = daraiy;
    }

    public GameObject getGameObject(String toolName) {
        //TODO
    }

    public boolean addToInventory(String itemName , int amount) {
        //TODO add items to inventory(new or existing item) be careful about copper , iron ...(should save as ore)
        //TODO return false if doesnt have space

    }
}
