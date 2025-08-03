package com.stardewValley.client.views;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.stardewValley.client.GameClient;
import com.stardewValley.models.GameObject;
import com.stardewValley.models.Player;

import java.util.List;

public class RefrigeratorWindow extends Window {
    private final Player player;
    private final Skin skin;

    public RefrigeratorWindow(Player player, Skin skin) {
        super("REFRIGERATOR", skin);
        this.player = player;
        this.skin = skin;
        setupWindow();
        showItems();
    }

    private void setupWindow() {
        setModal(true);
        setMovable(false);
        setResizable(false);
        setSize(800, 600);
        pad(15);
    }

    private void showItems() {
        clearChildren();
        Table table = new Table();
        ScrollPane scrollPane = new ScrollPane(table, skin);

        for (GameObject item : player.getRefrigerator().keySet()) {
            int quantity = player.getRefrigerator().get(item);

            Image icon = new Image(item.getSprite());
            Label nameLabel = new Label(item.getName(), skin);
            Label countLabel = new Label("x" + quantity, skin);

            table.add(icon).size(40);
            table.add(nameLabel).padLeft(10);
            table.add(countLabel).padLeft(10).right();

            Texture trashTexture = new Texture(Gdx.files.internal("textures/trash.png"));
            ImageButton removeButton = new ImageButton(new TextureRegionDrawable(new TextureRegion(trashTexture)));
            removeButton.addListener(new ClickListener() {
                @Override
                public void clicked(InputEvent event, float x, float y) {
                    player.getRefrigerator().remove(item);
                    showItems();
                }
            });
            table.add(removeButton).size(40);

            Texture refrigeratorTexture = new Texture(Gdx.files.internal("textures/backpack.png"));
            ImageButton refrigeratorButton = new ImageButton(new TextureRegionDrawable(new TextureRegion(refrigeratorTexture)));
            refrigeratorButton.addListener(new ClickListener() {
                @Override
                public void clicked(InputEvent event, float x, float y) {
                    player.getInventory().addToInventory(item, quantity);
                    player.getRefrigerator().remove(item);
                    GameClient.send("updateInventory", List.of(item.getName(), quantity));
                    showItems();
                }
            });
            table.add(refrigeratorButton).size(40);

            table.row();
        }

        add(scrollPane).expand().fill();

        TextButton closeBtn = new TextButton("COOK", skin);
        closeBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                for (Actor actor : getStage().getActors()) {
                    if (actor instanceof CookingWindow) {
                        actor.setVisible(true); // نمایش پنجره موجود
                        break;
                    }
                }
                remove();

            }
        });
        add(closeBtn).padTop(10);
    }

    public void centerWindow() {
        // مطمئن می‌شیم پنجره به استیج اضافه شده
        if (getStage() != null) {
            setPosition(
                (getStage().getWidth() - getWidth()) / 2,
                (getStage().getHeight() - getHeight()) / 2
            );
        }
    }

}
