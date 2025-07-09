package com.stardewValley.client.controllers;

import com.badlogic.gdx.Input;
import com.stardewValley.client.GameClient;
import com.stardewValley.models.Game;
import com.stardewValley.models.Player;

import java.util.List;

public class ClientGameController {
    public Game game;
    public Player player;
    public PlayerController playerController;
    public MapController mapController;
    public ClientGameController(Game game, Player player) {
        this.game = game;
        this.player = player;
        playerController = new PlayerController(game, player);
        mapController = new MapController(game, player);
    }
    public void update(float delta) {
        mapController.update(delta);
        playerController.update(delta);
    }

    public void handleKeyPress(int keycode) {
        boolean moved = false;
        if (keycode == Input.Keys.W) {
            player.setY(player.getY() + 10);
            moved = true;
        }
        if (keycode == Input.Keys.S) {
            player.setY(player.getY() - 10);
            moved = true;
        }
        if (keycode == Input.Keys.A) {
            player.setX(player.getX() - 10);
            moved = true;
        }
        if (keycode == Input.Keys.D) {
            player.setX(player.getX() + 10);
            moved = true;
        }
        if (moved) {
            GameClient.send("playerMoved", List.of(player.getX(), player.getY()));
        }
    }

    public void playerMoved(List<Integer> objects) {
        Player p = game.getPlayerByConnectionId(objects.get(0));
        p.setX(objects.get(1));
        p.setY(objects.get(2));
    }
}
