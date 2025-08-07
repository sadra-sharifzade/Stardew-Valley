package com.stardewValley.client.controllers;

import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.stardewValley.client.views.GameView;
import com.stardewValley.models.*;
import com.stardewValley.models.naturalResources.Tree;


public class MapController {
    public Game game;
    public Player player;
    public static int TILE_SIZE = 64;
    public MapController(Game game, Player player) {
        this.game = game;
        this.player = player;
    }
    public void update(float delta) {

    }

    public void drawGround() {
        SpriteBatch batch = GameView.batch;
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
        SpriteBatch batch = GameView.batch;
        for (int y = 99; y >= 0; y--) {
            for (int x = 0; x < 100; x++) {
                Tile tile = game.getGameMap().getTile(x, y);
                if (!tile.getGameObject().getName().equals("empty")) {
                    Sprite objectSprite = tile.getGameObject().getSprite();
                    objectSprite.setPosition(x * TILE_SIZE, y * TILE_SIZE);
                    if (tile.getGameObject() instanceof Tree) {
                        objectSprite.setPosition((x-0.25f)*TILE_SIZE, y*TILE_SIZE);
                    }
                    objectSprite.draw(batch);
                }
            }
        }
    }
}
