package com.stardewValley.models;

import com.stardewValley.models.buildings.Area;
import com.stardewValley.models.buildings.Building;
import com.stardewValley.models.buildings.Farm;

import java.util.ArrayList;

public class GameMap {
    private final ArrayList<Building> buildings = new ArrayList<>();
    private final ArrayList<Farm> farms = new ArrayList<>();
    private final ArrayList<Area> areas = new ArrayList<>();
    private final Tile[][] tiles = new Tile[100][100];

    public GameMap() {
        for (int x = 0; x < 100; x++) {
            for (int y = 0; y < 100; y++) {
                tiles[y][x] = new Tile(x, y);
            }
        }
    }

    public Tile getTile(int x, int y) {
        return (x > 99 || y > 99 || x < 0 || y < 0) ? null : tiles[y][x];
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

    public void setGameObject(int x, int y, String gameObject) {
        tiles[y][x].setGameObject(ObjectsRegistry.create(gameObject));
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

    public Tile[][] getTiles() {return tiles;}

    public void addBuilding(Building building) {
        buildings.add(building);
    }

    public ArrayList<Area> getAreas() {return areas;}

    public void addArea(Area area) {
        areas.add(area);
    }

}
