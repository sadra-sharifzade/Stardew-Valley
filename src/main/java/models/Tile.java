package models;

import models.buildings.Area;
import models.buildings.Building;

public class Tile {
    private int x,y;
    private Ground ground = Ground.SOIL;
    private GameObject gameObject = ObjectsRegistry.create("empty");
    private Area area = null;

    public Tile(int x, int y) {
        this.x = x;
        this.y = y;
    }

    public Ground getGround() {return ground;}

    public void setGround(Ground ground) {this.ground = ground;}

    public GameObject getGameObject() {return gameObject;}

    public void setGameObject(GameObject gameObject) {this.gameObject = gameObject;
        this.gameObject.setX(this.x);
        this.gameObject.setY(this.y);
    }

    public Area getArea() {return area;}

    public void setArea(Area area) {this.area = area;}
    public int getX() {return x;}
    public int getY() {return y;}
}
