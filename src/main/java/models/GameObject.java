package models;

public abstract class GameObject {
    abstract boolean isWalkable();
    abstract boolean isCollectable();
    int amount;
    String representation;
    String name;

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
