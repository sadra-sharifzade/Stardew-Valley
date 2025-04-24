package models.buildings;

import models.Tile;

import java.util.ArrayList;
import java.util.Map;
import java.util.Map.*;

public class Building {
    int x,y;
    int width=0,height=0;
    ArrayList<Tile> tiles = new ArrayList<>();
    public Building(int x, int y, int width, int height) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
    }

    public void setPosition(int x, int y) {
        this.x = x;
        this.y = y;
    }

    public int getX() {return x;}

    public int getY() {return y;}

    public int getWidth() {return width;}

    public void setWidth(int width) {this.width = width;}

    public int getHeight() {return height;}

    public void setHeight(int height) {this.height = height;}

    public ArrayList<Tile> getTiles() {return tiles;}
}
