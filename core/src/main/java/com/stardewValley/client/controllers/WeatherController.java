package com.stardewValley.client.controllers;

import com.badlogic.gdx.math.MathUtils;
import com.stardewValley.client.views.GameView;
import com.stardewValley.models.Game;
import com.stardewValley.models.Player;

import static com.stardewValley.client.controllers.MapController.TILE_SIZE;

public class WeatherController {
    public static Game game;
    public static Player player;
    public RainEffect rainEffect;
    float lightningTime = 0;

    public WeatherController(Game game, Player player) {
        WeatherController.game = game;
        WeatherController.player = player;
        rainEffect = new RainEffect();
    }

    public void update(float delta) {
        switch (game.getCurrentWeather()) {
            case STORMY:
                lightningTime += delta;
                if (lightningTime >= 0.5) {
                    lightningTime = 0;
                    GameView.getInstance().triggerLightning(MathUtils.random(TILE_SIZE*100),MathUtils.random(TILE_SIZE*100));
                }
            case RAINY:
                rainEffect.update(delta);
        }
    }

    public void draw() {
        switch (game.getCurrentWeather()) {
            case STORMY:
            case RAINY : rainEffect.draw();
        }
    }
}
