package com.stardewValley.client.controllers;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.stardewValley.client.GameClient;
import com.stardewValley.models.Game;
import com.stardewValley.models.Player;

import java.util.List;

import static com.stardewValley.client.controllers.MapController.TILE_SIZE;
import static com.stardewValley.client.views.GameView.batch;

public class PlayerController {
    public Game game;
    public Player player;
    public PlayerController(Game game, Player player) {
        this.game = game;
        this.player = player;
        player.setCurrent(true);
        for (Player p : game.getPlayers()) {
            p.getSprite();
        }
    }
    public void update(float delta) {
        for (Player p : game.getPlayers()) {
            p.update(delta);
        }
    }
    public static int getDirection(float dx, float dy) {
        if (dy>0){
            if (dx>0) return 3;
            else if (dx<0) return 1;
            else return 2;
        } else if (dy<0){
            if (dx<0) return 7;
            else if (dx>0) return 9;
            else return 8;
        } else {
            if (dx<0) return 4;
            else if (dx>0) return 6;
            else return 5;
        }
    }
    public void draw(){
        for (Player p : game.getPlayers()) {
            p.getSprite().draw(batch);
        }
    }
}
