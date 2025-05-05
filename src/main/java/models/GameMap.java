package models;

import models.buildings.Area;
import models.buildings.Building;
import models.buildings.Farm;
import models.livingThing.Animal;
import models.livingThing.NPC;

import java.util.ArrayList;
import java.util.Map;

public class GameMap {
    private ArrayList<Building> buildings;
    private ArrayList<Farm> farms;
    private ArrayList<Area> areas;
    private final Tile[][] tiles =new Tile[100][100];
    public Tile getTile(int x, int y) {
        return tiles[y][x];
    }
    public void setTile(int x, int y, Tile tile) {
        tiles[y][x] = tile;
    }
    public Ground getGround(int x, int y) {
        return tiles[y][x].getGround();
    }
    public void setGround(int x, int y, Ground ground) {
        tiles[y][x].setGround(ground);
    }
    public GameObject getGameObject(int x, int y) {
        return tiles[y][x].getGameObject();
    }
    public void setGameObject(int x, int y, GameObject gameObject) {
        tiles[y][x].setGameObject(gameObject);
    }
    public void setBuilding(int x, int y, Area area) {tiles[y][x].setArea(area);}

    public ArrayList<Building> getBuildings() {return buildings;}

    public ArrayList<Farm> getFarms() {return farms;}

    public void addFarm(Farm farm) {
        farms.add(farm);
    }
    public void addBuilding(Building building) {
        buildings.add(building);
    }

    public ArrayList<Area> getAreas() {return areas;}

    public void addArea(Area area) {
        areas.add(area);
    }

}
