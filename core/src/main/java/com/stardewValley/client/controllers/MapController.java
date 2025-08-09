package com.stardewValley.client.controllers;

import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.stardewValley.client.GameAssetManager;
import com.stardewValley.client.views.GameView;
import com.stardewValley.models.*;
import com.stardewValley.models.naturalResources.Tree;

import java.util.ArrayList;

import static com.stardewValley.client.views.GameView.batch;


public class MapController {
    public static Game game;
    public static Player player;
    public static int TILE_SIZE = 64;
    public static ArrayList<Harvest> harvests = new ArrayList<>();
    public MapController(Game game, Player player) {
        MapController.game = game;
        MapController.player = player;
    }

    public static void startHarvestAnimation(int x, int y) {
        harvests.add(new Harvest(x, y));
    }

    public void update(float delta) {
        harvests.removeIf(harvest -> harvest.update(delta));
    }

    public void drawGround() {
        for (int y = 99; y >= 0; y--) {
            for (int x = 0; x < 100; x++) {
                Tile tile = game.getGameMap().getTile(x, y);
                Sprite groundSprite = tile.getGround().getSprite();
                groundSprite.setPosition(x * TILE_SIZE, y * TILE_SIZE);
                groundSprite.draw(batch);
            }
        }
    }

    public void drawObjects() {
        for (int y = 99; y >= 0; y--) {
            for (int x = 0; x < 100; x++) {
                Tile tile = game.getGameMap().getTile(x, y);
                if (!tile.getGameObject().getName().equals("empty") && !(tile.getGameObject() instanceof Tree)) {
                    Sprite objectSprite = tile.getGameObject().getSprite();
                    objectSprite.setPosition(x * TILE_SIZE, y * TILE_SIZE);
                    objectSprite.draw(batch);
                }
            }
        }
        for (Harvest harvest : harvests) {
            harvest.getSprite().draw(batch);
        }
    }
    public void drawTrees() {
        for (int y = 99; y >= 0; y--) {
            for (int x = 0; x < 100; x++) {
                Tile tile = game.getGameMap().getTile(x, y);
                if (tile.getGameObject() instanceof Tree tree) {
                    Sprite objectSprite = tree.getSprite();
                    objectSprite.setPosition(x * TILE_SIZE, y * TILE_SIZE);
                    objectSprite.setPosition((x-0.25f)*TILE_SIZE, y*TILE_SIZE);
                    objectSprite.draw(batch);
                }
            }
        }
    }
    static class Harvest {
        int x,y;
        Sprite sprite = new Sprite();
        float time = 0;

        public Harvest(int x, int y) {
            this.x = x;
            this.y = y;
            sprite.setPosition(x*TILE_SIZE, y*TILE_SIZE);
            sprite.setSize(TILE_SIZE, TILE_SIZE);
            sprite.setTexture(GameAssetManager.getInstance().getHarvestAnimation().getKeyFrame(0).getTexture());
        }
        public Sprite getSprite() {
            sprite.setRegion(GameAssetManager.getInstance().getHarvestAnimation().getKeyFrame(time,false));
            return sprite;
        }
        public boolean update(float delta) {
            time += delta;
            return time >= 2.1;
        }

    }
}
