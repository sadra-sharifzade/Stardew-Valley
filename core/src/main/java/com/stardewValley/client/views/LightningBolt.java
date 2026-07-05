package com.stardewValley.client.views;

import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;

public class LightningBolt {
    public Array<Vector2> segments = new Array<>();
    public float aliveTime;
    public float maxDuration = 0.15f;
    private static final int MAX_RECURSION = 8;
    public void generate(Vector2 start, Vector2 end, int branches) {
        segments.clear();
        segments.add(start);
        createBolt(start, end, 0, MAX_RECURSION, branches);
        aliveTime = 0;
    }

    private void createBolt(Vector2 start, Vector2 end, int currentDepth, int maxDepth, int branches) {
        if (currentDepth >= maxDepth) {
            segments.add(end);
            return;
        }

        Vector2 mid = new Vector2()
            .set(start).add(end).scl(0.5f)
            .add(MathUtils.random(-50f, 50f),
                MathUtils.random(-30f, 30f));

        createBolt(start, mid, currentDepth+1, maxDepth, branches);
        createBolt(mid, end, currentDepth+1, maxDepth, branches);

        if (branches > 0 && MathUtils.random() > 0.7f) {
            Vector2 dir = new Vector2(end).sub(start)
                .rotateDeg(MathUtils.random(30f, 150f))
                .nor().scl(MathUtils.random(30f, 80f));
            createBolt(mid, mid.cpy().add(dir), currentDepth+2, maxDepth, branches-1);
        }
    }
}
