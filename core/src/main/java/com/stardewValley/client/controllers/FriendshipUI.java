package com.stardewValley.client.controllers;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.*;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Align;
import com.stardewValley.client.GameAssetManager;
import com.stardewValley.client.GameClient;
import com.stardewValley.client.views.GameView;
import com.stardewValley.models.*;
import com.stardewValley.models.commands.clientCommands.TalkMessage;

import java.util.Map;

public class FriendshipUI {
    private static final FriendshipUI instance = new FriendshipUI();
    private boolean visible = false;
    private Table table;
    private Skin skin;

    public static FriendshipUI getInstance() {
        return instance;
    }

    public void init(Stage stage, Skin skin) {
        this.skin = skin;
        table = new Table();
        table.setFillParent(true);
        table.top().left().pad(20);
        table.setVisible(false);
        stage.addActor(table);
    }

    public void toggle() {
        visible = !visible;
        table.setVisible(visible);
        if (visible) refresh();
    }

    private void refresh() {
        table.clear();
        table.add(new Label("Friends List", skin)).left().row();

        Player player = GameView.getPlayer();
        Map<Player, Integer> friends = player.getFriendshipWithOtherUsers();

        if (friends.isEmpty()) {
            table.add(new Label("You have no friends.", skin)).left().row();
            return;
        }

        for (Map.Entry<Player, Integer> entry : friends.entrySet()) {
            Player friend = entry.getKey();
            if (friend.equals(player)) continue;

            Table friendRow = new Table();
            friendRow.align(Align.left);

            int level = getLevelByXp(entry.getValue());
            friendRow.add(new Label(friend.getUsername(), skin)).width(100).left();
            friendRow.add(new Label("Lvl: " + level, skin)).width(60);

            Texture texture =  new Texture(Gdx.files.internal("textures/gift.png"));
            ImageButton giftBtn = new ImageButton(new TextureRegionDrawable(new TextureRegion(texture)));
            giftBtn.addListener(new ClickListener() {
                public void clicked(InputEvent e, float x, float y) {
                    showMessage("Gift feature coming soon!"); // یا پیاده‌سازی کامل
                }
            });

            Texture texture1 =  new Texture(Gdx.files.internal("textures/message.png"));
            ImageButton talkBtn = new ImageButton(new TextureRegionDrawable(new TextureRegion(texture1)));
            talkBtn.addListener(new ClickListener() {
                public void clicked(InputEvent e, float x, float y) {
                    openTalkWindow(friend);
                }
            });

            friendRow.add(giftBtn).padLeft(10);
            friendRow.add(talkBtn).padLeft(10);
            table.add(friendRow).pad(5).left().row();
        }
    }

    private int getLevelByXp(int xp) {
        if (xp < 100) return 0;
        if (xp < 300) return 1;
        if (xp < 600) return 2;
        if (xp < 1000) return 3;
        return 4;
    }

    private void openTalkWindow(Player friend) {
        TextField messageInput = new TextField("", skin);
        Dialog dialog = new Dialog("Talk to " + friend.getUsername(), skin) {
            @Override
            protected void result(Object obj) {
                if (Boolean.TRUE.equals(obj)) {
                    String msg = messageInput.getText();
                    GameClient.send(new TalkMessage(friend.getUsername(), msg));
                    showMessage("Message sent to " + friend.getUsername());
                }
            }
        };

        dialog.text("Write your message:").row();
        dialog.add(messageInput).width(250).pad(10).row();

        dialog.button("Send", true);
        dialog.button("Cancel", false);

        dialog.show(GameView.hudStage);
    }



    private void showMessage(String msg) {
        Dialog d = new Dialog("Message", skin);
        d.text(msg).button("OK");
        d.show(GameView.hudStage);
    }
}
