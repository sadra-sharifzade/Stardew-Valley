package models;

import models.buildings.Farm;

public class GameObject implements Cloneable{
    protected boolean walkable = false;
    protected int x=0,y=0;
    public boolean isWalkable(User user) {
        if (name.equalsIgnoreCase("fence")){
            Farm farm = user.getFarm();
            User user2 = null;
            if ((farm.getX()+farm.getWidth()>x && farm.getY()+farm.getHeight()>y) || ((user2=user.getSpouse())!=null && user2.getFarm().getX() + user2.getFarm().getWidth()>x && user2.getFarm().getY() + user2.getFarm().getHeight()>y)){
                return true;
            }
            return false;
        }else return name.equalsIgnoreCase("empty");
    }

    protected boolean isCollectable;
    protected boolean isEatable(){
        return energy != 0;
    }
    protected int shopPrice;
    protected int sellPrice;
    protected int amount;
    protected int energy;

    public int getEnergy() {
        return energy;
    }

    protected String representation = "";
    protected String name;

    @Override
    public GameObject clone() throws CloneNotSupportedException {
        return (GameObject) super.clone();
    }

    @Override
    public boolean equals(Object obj) {
        return name.equals(String.valueOf(obj));
    }

    public GameObject(int shopPrice, int sellPrice, int energy, String representation, String name) {
        this.shopPrice = shopPrice;
        this.sellPrice = sellPrice;
        this.energy = energy;
        this.representation = representation;
        this.name = name;
    }
    public String getName(){
        return name;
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

    public void setName(String name) {
        this.name = name;
    }

    public void setWalkable(boolean walkable) {this.walkable = walkable;}

    public boolean isCollectable() {return isCollectable;}

    public void setCollectable(boolean collectable) {isCollectable = collectable;}

    public void setShopPrice(int shopPrice) {this.shopPrice = shopPrice;}

    public void setSellPrice(int sellPrice) {this.sellPrice = sellPrice;}

    public void setEnergy(int energy) {this.energy = energy;}

    public int getShopPrice() {return shopPrice;}

    public int getSellPrice() {return sellPrice;}

    public int getX() {return x;}

    public void setX(int x) {this.x = x;}

    public int getY() {return y;}

    public void setY(int y) {this.y = y;}

}
