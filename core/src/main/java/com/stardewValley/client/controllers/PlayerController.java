package com.stardewValley.client.controllers;

import com.stardewValley.models.Game;
import com.stardewValley.models.Player;

import static com.stardewValley.client.controllers.MapController.TILE_SIZE;
import static com.stardewValley.client.views.GameView.batch;

public class PlayerController {
    public Game game;
    public Player player;
    public PlayerController(Game game, Player player) {
        this.game = game;
        this.player = player;
    }
    public void update(float delta) {
        draw();
    }

    public void draw(){
        for (Player p : game.getPlayers()) {
            batch.draw(p.getSprite(), p.getX()*TILE_SIZE, p.getY()*TILE_SIZE);
        }
    }
}
