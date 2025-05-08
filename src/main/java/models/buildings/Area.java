package models.buildings;

import models.Ground;
import models.Tile;

import java.util.ArrayList;

public class Area {
    protected int x,y;
    protected int width=0,height=0;
    protected Ground defaultGround;
    public Area(int x, int y, int width, int height) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
    }

    public Ground getDefaultGround() {return defaultGround;}

    public void setPosition(int x, int y) {
        this.x = x;
        this.y = y;
    }
    public void increasePosition(int x, int y) {
        this.x += x;
        this.y += y;
    }

    public int getX() {return x;}

    public int getY() {return y;}

    public int getWidth() {return width;}

    public void setWidth(int width) {this.width = width;}

    public int getHeight() {return height;}

    public void setHeight(int height) {this.height = height;}

}
