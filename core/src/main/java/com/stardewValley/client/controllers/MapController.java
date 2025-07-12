package com.stardewValley.client.controllers;

import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.stardewValley.client.views.GameView;
import com.stardewValley.models.Game;
import com.stardewValley.models.GameMap;
import com.stardewValley.models.Player;
import com.stardewValley.models.Tile;


public class MapController {
    public Game game;
    public Player player;
    public GameMap gameMap;
    public static int TILE_SIZE = 64;
    public MapController(Game game, Player player) {
        this.game = game;
        this.player = player;
        gameMap = game.getGameMap();
    }
    public void update(float delta) {
        draw();
    }
    public void draw(){
        SpriteBatch batch = GameView.batch;
        for (int y = 0; y < 100; y++) {
            for (int x = 0; x < 100; x++) {
                Tile tile = gameMap.getTile(x, y);
                Sprite groundSprite = tile.getGround().getSprite();
                groundSprite.setPosition(x * TILE_SIZE, y * TILE_SIZE);
                groundSprite.draw(batch);

                if (!tile.getGameObject().getName().equals("empty")) {
                    Sprite objectSprite = tile.getGameObject().getSprite();
                    objectSprite.setPosition(x * TILE_SIZE, y * TILE_SIZE);
                    objectSprite.draw(batch);
                }
            }
        }
    }
}
