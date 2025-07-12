package com.stardewValley.client.controllers;

import com.badlogic.gdx.Input;
import com.badlogic.gdx.math.MathUtils;
import com.stardewValley.client.GameClient;
import com.stardewValley.models.Game;
import com.stardewValley.models.Player;

import java.util.List;

import static com.stardewValley.client.controllers.MapController.TILE_SIZE;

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

    }


    public void startWalk(List<Integer> objects) {
        game.getPlayerByConnectionId(objects.get(0)).startWalking(objects.get(1));
    }

    public void stopWalking(List<Float> objects) {
        game.getPlayerByConnectionId(objects.get(0).intValue()).stopWalking(objects.get(1),objects.get(2));
    }
}
