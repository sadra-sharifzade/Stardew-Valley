package models.buildings;

import models.GameObject;
import models.ObjectsRegistry;

import java.util.Map;

public class Blacksmith extends Shop {
    private static final int UNLIMITED = Integer.MAX_VALUE;

    private static Blacksmith blacksmith;
    private Blacksmith() {
        super(46,26,10,12, 9, 16,"blacksmith");
        this.reset();
    }
    public static Blacksmith getInstance(){
        if(blacksmith == null){
            blacksmith = new Blacksmith();
        }
        return blacksmith;
    }

    @Override
    public void reset() {
        super.reset();
        products.put("copper ore", UNLIMITED);
        products.put("iron ore", UNLIMITED);
        products.put("coal", UNLIMITED);
        products.put("gold ore", UNLIMITED);
    }

}
