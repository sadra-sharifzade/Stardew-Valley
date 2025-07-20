package com.stardewValley.client.controllers;

import com.stardewValley.models.Game;
import com.stardewValley.models.Player;

import java.util.List;

public class ClientGameController {
    public static Game game;
    public static Player player;
    public static PlayerController playerController;
    public static MapController mapController;
    public static BuildingController buildingController;
    public ClientGameController(Game game, Player player) {
        this.game = game;
        this.player = player;
        playerController = new PlayerController(game, player);
        mapController = new MapController(game, player);
        buildingController = new BuildingController(game, player);
    }
    public void update(float delta) {
        mapController.update(delta);
        playerController.update(delta);
        buildingController.update(delta);
    }

    public void handleKeyPress(int keycode) {

    }


    public void startWalk(List<Integer> objects) {
        game.getPlayerByConnectionId(objects.get(0)).startWalking(objects.get(1));
    }

    public void stopWalking(List<Float> objects) {
        game.getPlayerByConnectionId(objects.get(0).intValue()).stopWalking(objects.get(1),objects.get(2));
    }

    public void touched(float x, float y) {
        buildingController.touched(x,y);
    }

    public void draw() {
        mapController.draw();
        playerController.draw();
        buildingController.draw();
    }
}
