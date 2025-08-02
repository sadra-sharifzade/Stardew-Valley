package com.stardewValley.client.views;

import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.stardewValley.models.GameObject;
import com.stardewValley.models.Player;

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
        Table table = new Table();
        ScrollPane scrollPane = new ScrollPane(table, skin);

        for (GameObject item : player.getInventory().getDaraiy().keySet()) {
            int quantity = player.getInventory().getDaraiy().get(item);

            Image icon = new Image(item.getSprite());
            Label nameLabel = new Label(item.getName(), skin);
            Label countLabel = new Label("x" + quantity, skin);

            table.add(icon).size(40);
            table.add(nameLabel).padLeft(10);
            table.add(countLabel).padLeft(10);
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
