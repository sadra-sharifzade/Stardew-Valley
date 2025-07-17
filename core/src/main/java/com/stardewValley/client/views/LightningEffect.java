package com.stardewValley.client.views;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;

public class LightningEffect {
    private final ShapeRenderer shapeRenderer = new ShapeRenderer();
    private final Array<LightningBolt> activeBolts = new Array<>();
    private final Array<LightningBolt> boltsToRemove = new Array<>();
    private float effectTimer = -1;
    private final Color lightningColor = new Color(0.7f, 0.8f, 1f, 1f);

    public void trigger(float screenX, float screenY) {
        effectTimer = 0.5f;
        activeBolts.clear();

        int boltCount = 2 + MathUtils.random(1);
        for (int i = 0; i < boltCount; i++) {
            LightningBolt bolt = new LightningBolt();
            bolt.generate(
                new Vector2(screenX + MathUtils.random(-100f, 100f),
                    Gdx.graphics.getHeight()),
                new Vector2(screenX + MathUtils.random(-200f, 200f),
                    screenY + MathUtils.random(-50f, 50f)),
                2
            );
            activeBolts.add(bolt);
        }
    }

    public void update(float delta) {
        if (effectTimer > 0) {
            effectTimer -= delta;

            boltsToRemove.clear();
            for (LightningBolt bolt : activeBolts) {
                bolt.aliveTime += delta;
                if (bolt.aliveTime >= bolt.maxDuration) {
                    boltsToRemove.add(bolt);
                }
            }

            activeBolts.removeAll(boltsToRemove, true);
        }
    }

    public void render() {
        if (effectTimer <= 0) return;

        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);

        for (LightningBolt bolt : activeBolts) {
            float alpha = 1 - (bolt.aliveTime / bolt.maxDuration);
            lightningColor.a = alpha * 0.8f;
            shapeRenderer.setColor(lightningColor);

            for (int i = 0; i < bolt.segments.size - 1; i++) {
                Vector2 p1 = bolt.segments.get(i);
                Vector2 p2 = bolt.segments.get(i+1);
                drawSegment(p1, p2, 3f * alpha);
            }
        }

        shapeRenderer.end();
    }

    private void drawSegment(Vector2 p1, Vector2 p2, float width) {
        Vector2 normal = new Vector2(p2.y - p1.y, p1.x - p2.x).nor().scl(width/2);
        shapeRenderer.triangle(
            p1.x + normal.x, p1.y + normal.y,
            p1.x - normal.x, p1.y - normal.y,
            p2.x + normal.x, p2.y + normal.y
        );
        shapeRenderer.triangle(
            p2.x + normal.x, p2.y + normal.y,
            p2.x - normal.x, p2.y - normal.y,
            p1.x - normal.x, p1.y - normal.y
        );
    }

    public void dispose() {
        shapeRenderer.dispose();
    }
}
