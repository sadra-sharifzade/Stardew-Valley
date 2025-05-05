package models;

public class GameObject implements Cloneable{
    protected boolean isWalkable;
    protected boolean isCollectable;
    protected boolean isEatable(){
        return energy != 0;
    }
    protected int shopPrice;
    protected int sellPrice;
    protected int amount;
    protected int energy;
    protected String representation = "";
    protected String name;

    @Override
    public GameObject clone() throws CloneNotSupportedException {
        return (GameObject) super.clone();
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

    public GameObject(int amount, String representation, String name) {
        this.amount = amount;
        this.representation = representation;
        this.name = name;
    }
}
