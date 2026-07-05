package com.stardewValley.models.buildings;

import com.stardewValley.models.Player;

import java.util.ArrayList;
import java.util.List;

public class Farm {
    private final Home home;
    private final Greenhouse greenhouse;
    private final List<Quarry> quarries;
    private final List<Lake> lakes;
    private final List<Building> buildings = new ArrayList<>();
    private ShippingBin shippingBin;
    int x, y, width, height;
    private Farm(Home home, Greenhouse greenhouse, List<Quarry> quarries,
                 List<Lake> lakes) {
        x = 0;
        y = 0;
        width = 30;
        height = 25;
        this.home = home;
        this.greenhouse = greenhouse;
        this.quarries = quarries;
        this.lakes = lakes;
    }

    public ShippingBin getShippingBin() {return shippingBin;}

    public void setShippingBin(ShippingBin shippingBin) {this.shippingBin = shippingBin;}

    public static Farm getInstance1() {
        return new Farm(new Home(20, 1), new Greenhouse(11, 2), List.of(new Quarry(1, 1, 5, 6)),
                        List.of(new Lake(4, 11, 5, 4), new Lake(1, 21, 5, 3), new Lake(19, 14, 7, 6)));
    }

    public static Farm getInstance2() {
        return new Farm(new Home(9, 10), new Greenhouse(16, 8),
                        List.of(new Quarry(1, 1, 5, 6), new Quarry(24, 1, 5, 5), new Quarry(1, 17, 4, 7),
                                new Quarry(25, 20, 4, 4)), List.of(new Lake(1, 10, 3, 5), new Lake(11, 1, 4, 3)));
    }

    public static Farm getInstance3() {
        return new Farm(new Home(14, 19), new Greenhouse(1, 1), List.of(new Quarry(23, 1, 6, 7)),
                        List.of(new Lake(1, 19, 7, 5)));
    }

    public static Farm getInstance4() {
        return new Farm(new Home(24, 19), new Greenhouse(22, 1), List.of(new Quarry(22, 11, 7, 3)),
                        List.of(new Lake(1, 1, 15, 6), new Lake(1, 18, 15, 6)));
    }

    public int getWidth() {return width;}

    public int getHeight() {return height;}

    public Home getHome() {return home;}

    public Greenhouse getGreenhouse() {return greenhouse;}


    public List<Quarry> getQuarries() {return quarries;}


    public List<Lake> getLakes() {return lakes;}

    public int getX() {return x;}

    public int getY() {return y;}

    public void setPosition(int x, int y) {
        this.x = x;
        this.y = y;
        this.home.increasePosition(x, y);
        this.greenhouse.increasePosition(x, y);
        this.quarries.forEach(q -> q.increasePosition(x, y));
        this.lakes.forEach(l -> l.increasePosition(x, y));
    }

    public void addBuilding(Building building) {
        buildings.add(building);
    }

    public List<Building> getBuildings() {return buildings;}
}
