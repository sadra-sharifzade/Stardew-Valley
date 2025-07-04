package com.stardewValley.models;

import com.stardewValley.models.buildings.Farm;

public class GameObject implements Cloneable {
    protected boolean walkable = false;
    protected int x = 0, y = 0;
    protected boolean isCollectable;
    protected int shopPrice;
    protected int sellPrice;
    protected int amount;
    protected int energy;
    protected String representation = "";
    protected String name;

    public GameObject(int shopPrice, int sellPrice, int energy, String representation, String name) {
        this.shopPrice = shopPrice;
        this.sellPrice = sellPrice;
        this.energy = energy;
        this.representation = representation;
        this.name = name;
    }

    public boolean isWalkable(Player player) {
        if (name.equalsIgnoreCase("fence")) {
            Farm farm = player.getFarm();
            Player player2 = null;
            return (farm.getX() + farm.getWidth() > x && farm.getY() + farm.getHeight() > y) ||
                    ((player2 = player.getSpouse()) != null && player2.getFarm().getX() + player2.getFarm().getWidth() > x &&
                            player2.getFarm().getY() + player2.getFarm().getHeight() > y);
        } else return name.equalsIgnoreCase("empty");
    }

    protected boolean isEatable() {
        return energy != 0;
    }

    public int getEnergy() {
        return energy;
    }

    public void setEnergy(int energy) {this.energy = energy;}

    @Override
    public boolean equals(Object obj) {
        return name.equals(String.valueOf(obj));
    }

    @Override
    public GameObject clone() throws CloneNotSupportedException {
        return (GameObject) super.clone();
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getRepresentation() {
        return representation;
    }

    public void setRepresentation(String representation) {
        this.representation = representation;
    }

    public int getAmount() {
        return amount;
    }

    public void setAmount(int amount) {
        this.amount = amount;
    }

    public void setWalkable(boolean walkable) {this.walkable = walkable;}

    public boolean isCollectable() {return isCollectable;}

    public void setCollectable(boolean collectable) {isCollectable = collectable;}

    public int getShopPrice() {return shopPrice;}

    public void setShopPrice(int shopPrice) {this.shopPrice = shopPrice;}

    public int getSellPrice() {return sellPrice;}

    public void setSellPrice(int sellPrice) {this.sellPrice = sellPrice;}

    public int getX() {return x;}

    public void setX(int x) {this.x = x;}

    public int getY() {return y;}

    public void setY(int y) {this.y = y;}

}
