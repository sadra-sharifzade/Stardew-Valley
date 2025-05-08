package models;

import models.buildings.Area;
import models.buildings.Building;

public class Tile {
    private Ground ground = Ground.SOIL;
    private GameObject gameObject = ObjectsRegistry.create("empty");
    private Area area = null;

    public Ground getGround() {return ground;}

    public void setGround(Ground ground) {this.ground = ground;}

    public GameObject getGameObject() {return gameObject;}

    public void setGameObject(GameObject gameObject) {this.gameObject = gameObject;}

    public Area getArea() {return area;}

    public void setArea(Area area) {this.area = area;}
}
