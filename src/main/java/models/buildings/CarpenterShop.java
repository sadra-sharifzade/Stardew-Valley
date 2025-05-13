package models.buildings;

import models.ObjectsRegistry;

import java.util.ArrayList;

public class CarpenterShop extends Shop{
    private static final int UNLIMITED = Integer.MAX_VALUE;

    ArrayList<Building> buildings;
    private static CarpenterShop instance;
    private CarpenterShop() {
        super(78,60,9,10, 9, 20,"carpenter shop");
        reset();
    }
    public static CarpenterShop getInstance(){
        if(instance == null){
            instance = new CarpenterShop();
        }
        return instance;
    }

    @Override
    public void reset() {
        super.reset();
        products.put("wood", UNLIMITED);
        products.put("stone", UNLIMITED);
    }
}
