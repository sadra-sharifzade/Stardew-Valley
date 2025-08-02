package com.stardewValley.client.controllers;

import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.utils.Array;
import com.stardewValley.client.GameAssetManager;

import static com.stardewValley.client.controllers.MapController.TILE_SIZE;
import static com.stardewValley.client.views.GameView.batch;

public class SnowEffect {
    private Array<SnowFlake> snowFlakes = new Array<>();
    private Array<TextureRegion> snowflakesRegions = new Array<>();
    private float spawnTimer;
    private final float spawnInterval = 0.001f;

    public SnowEffect() {
        this.snowflakesRegions = GameAssetManager.getInstance().getSnowFlakes();
    }

    public void update(float delta) {
        spawnTimer += delta;
        if (spawnTimer > spawnInterval) {
            spawnTimer = 0;
            snowFlakes.add(new SnowFlake());
        }

        for (int i = snowFlakes.size - 1; i >= 0; i--) {
            SnowFlake drop = snowFlakes.get(i);
            drop.update(delta);

            if (drop.stateTime> MathUtils.random(7, 10)) {
                snowFlakes.removeIndex(i);
            }


        }

    }

    public void draw() {
        for (SnowFlake drop : snowFlakes) {
            batch.draw(drop.frame, drop.x, drop.y, drop.width, drop.height);
        }

    }

    private class SnowFlake {
        float x, y;
        float width = 18, height = 18;
        float speed = MathUtils.random(50, 150);
        float stateTime = 0;
        TextureRegion frame;

        public SnowFlake() {
            x = MathUtils.random(0, TILE_SIZE*100);
            y = MathUtils.random(0, TILE_SIZE*100);
            frame = snowflakesRegions.get(MathUtils.random(0, snowflakesRegions.size - 1));
        }

        public void update(float delta) {
            y -= speed * delta;
            stateTime += delta;
        }
    }


}
