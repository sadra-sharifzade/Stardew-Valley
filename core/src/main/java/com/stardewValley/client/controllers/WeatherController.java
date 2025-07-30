package com.stardewValley.client.controllers;

import com.stardewValley.client.views.GameView;
import com.stardewValley.models.Game;
import com.stardewValley.models.Player;

public class WeatherController {
    public static Game game;
    public static Player player;
    public RainEffect rainEffect;
    public WeatherController(Game game, Player player) {
        WeatherController.game = game;
        WeatherController.player = player;
        rainEffect = new RainEffect();
    }
    public void update(float delta) {
        switch (game.getCurrentWeather()){
            case RAINY -> rainEffect.update(delta);
        }
    }
    public void draw() {
        switch (game.getCurrentWeather()){
            case RAINY -> rainEffect.draw();
        }
    }
}
