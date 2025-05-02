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

    public GameObject(int amount, String representation, String name) {
        this.amount = amount;
        this.representation = representation;
        this.name = name;
    }
}
