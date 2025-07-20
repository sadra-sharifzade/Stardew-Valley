package com.stardewValley.models.buildings;

import com.badlogic.gdx.graphics.g2d.Sprite;
import com.stardewValley.client.GameAssetManager;

import static com.stardewValley.client.controllers.MapController.TILE_SIZE;

public class JojaMart extends Shop {
    private static final int UNLIMITED = Integer.MAX_VALUE;

    private static JojaMart jojaMart;

    private JojaMart() {
        super(64, 35, 10, 31, 9, 23, "joja mart");
        reset();
    }

    public static JojaMart getInstance() {
        if (jojaMart == null) {
            jojaMart = new JojaMart();
        }
        return jojaMart;
    }

    @Override
    public Sprite getSprite() {
        if (sprite == null) {
            sprite = new Sprite(GameAssetManager.getInstance().getBuildingTexture(name));
            sprite.setPosition(x*TILE_SIZE, y*TILE_SIZE);
            sprite.setSize(width*TILE_SIZE, height*TILE_SIZE);
            sprite.rotate90(true);
        }
        return sprite;
    }

    @Override
    public void reset() {
        super.reset();

        // Non-seasonal items
        products.put("joja cola", UNLIMITED);
        products.put("ancient seeds", 1);
        products.put("grass starter", UNLIMITED);
        products.put("sugar", UNLIMITED);
        products.put("wheat flour", UNLIMITED);
        products.put("rice", UNLIMITED);
        products.put("parsnip seeds", 5);
        products.put("bean starter", 5);
        products.put("cauliflower seeds", 5);
        products.put("potato seeds", 5);
        products.put("strawberry seeds", 5);
        products.put("tulip bulb", 5);
        products.put("kale seeds", 5);
        products.put("coffee bean", 1); // Shared across seasons
        products.put("carrot seeds", 10);
        products.put("rhubarb seeds", 5);
        products.put("jazz seeds", 5);
        products.put("tomato seeds", 5);
        products.put("pepper seeds", 5);
        products.put("wheat seeds", 10);
        products.put("summer squash seeds", 10);
        products.put("radish seeds", 5);
        products.put("melon seeds", 5);
        products.put("hops starter", 5);
        products.put("poppy seeds", 5);
        products.put("spangle seeds", 5);
        products.put("starfruit seeds", 5);
        products.put("sunflower seeds", 5);
        products.put("corn seeds", 5);
        products.put("eggplant seeds", 5);
        products.put("pumpkin seeds", 5);
        products.put("broccoli seeds", 5);
        products.put("amaranth seeds", 5);
        products.put("grape starter", 5);
        products.put("beet seeds", 5);
        products.put("yam seeds", 5);
        products.put("bok choy seeds", 5);
        products.put("cranberry seeds", 5);
        products.put("fairy seeds", 5);
        products.put("rare seed", 1);
        products.put("powdermelon seeds", 10);
    }


}
