package com.stardewValley.client.controllers;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.utils.Array;
import com.stardewValley.client.GameAssetManager;

import static com.stardewValley.client.controllers.MapController.TILE_SIZE;
import static com.stardewValley.client.views.GameView.batch;

public class RainEffect {
    private Array<RainDrop> raindrops = new Array<>();
    private Array<Splash> splashes = new Array<>();
    private Animation<TextureRegion> splashAnimation;
    private float spawnTimer;
    private final float spawnInterval = 0.001f;

    public RainEffect() {
        this.splashAnimation = GameAssetManager.getInstance().getRainSplashAnimation();
    }

    public void update(float delta) {
        spawnTimer += delta;
        if (spawnTimer > spawnInterval) {
            spawnTimer = 0;
            raindrops.add(new RainDrop());
        }

        for (int i = raindrops.size - 1; i >= 0; i--) {
            RainDrop drop = raindrops.get(i);
            drop.update(delta);

            if (drop.stateTime>MathUtils.random(3,5) && !drop.splashCreated) {
                splashes.add(new Splash(drop.x, drop.y));
                drop.splashCreated = true;
                raindrops.removeIndex(i);
            }


        }

        for (int i = splashes.size - 1; i >= 0; i--) {
            Splash splash = splashes.get(i);
            splash.update(delta);
            if (splash.isAnimationComplete()) {
                splashes.removeIndex(i);
            }
        }
    }

    public void draw() {
        for (RainDrop drop : raindrops) {
            TextureRegion frame = splashAnimation.getKeyFrame(0, true);
            batch.draw(frame, drop.x, drop.y, drop.width, drop.height);
        }

        // Draw splashes
        for (Splash splash : splashes) {
            TextureRegion frame = splashAnimation.getKeyFrame(splash.stateTime, false);
            batch.draw(frame, splash.x - splash.width/2, splash.y,
                       splash.width, splash.height);
        }
    }

    private class RainDrop {
        float x, y;
        float width = 64, height = 64;
        float speed = MathUtils.random(300, 400);
        boolean splashCreated = false;
        float stateTime = 0;

        public RainDrop() {
            x = MathUtils.random(0, TILE_SIZE*100);
            y = MathUtils.random(0, TILE_SIZE*100);
        }

        public void update(float delta) {
            y -= speed * delta;
            x -= speed * delta;
            stateTime += delta;
        }
    }

    private class Splash {
        float x, y;
        float width = 40, height = 40;
        float stateTime = 0;
        float duration;

        public Splash(float x, float y) {
            this.x = x;
            this.y = y;
            this.duration = splashAnimation.getAnimationDuration();
        }

        public void update(float delta) {
            stateTime += delta;
        }

        public boolean isAnimationComplete() {
            return stateTime >= duration;
        }
    }
}
