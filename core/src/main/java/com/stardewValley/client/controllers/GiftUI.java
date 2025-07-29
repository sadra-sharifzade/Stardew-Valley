package com.stardewValley.client.controllers;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.*;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Array;
import com.stardewValley.client.GameClient;
import com.stardewValley.client.views.GameView;
import com.stardewValley.models.*;
import com.stardewValley.models.commands.clientCommands.*;

import java.util.List;

public class GiftUI {
    private static final GiftUI instance = new GiftUI();
    private Skin skin;
    private Stage stage;
    private Window currentWindow;

    public static GiftUI getInstance() {
        return instance;
    }

    public void init(Stage stage, Skin skin) {
        this.stage = stage;
        this.skin = skin;
    }

    public void showGiftMenu(Player friend) {
        if (currentWindow != null) {
            currentWindow.remove();
        }

        currentWindow = new Window("Gift Options", skin);
        currentWindow.setModal(true);
        currentWindow.setMovable(false);

        Table content = new Table();
        content.pad(20);

        TextButton sendGiftBtn = new TextButton("Send", skin);
        sendGiftBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                currentWindow.remove();
                GiftUI.getInstance().showInteractionMenu(friend);

            }
        });

        TextButton viewHistoryBtn = new TextButton("History", skin);
        viewHistoryBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                requestGiftHistory(friend);
                currentWindow.remove();
            }
        });

        content.add(sendGiftBtn).width(200).height(50).pad(10).row();
        content.add(viewHistoryBtn).width(200).height(50).pad(10).row();

        currentWindow.add(content);
        currentWindow.pack();
        currentWindow.setPosition(
            (stage.getWidth() - currentWindow.getWidth()) / 2,
            (stage.getHeight() - currentWindow.getHeight()) / 2
        );

        stage.addActor(currentWindow);
    }

    private void showSendGiftDialog(Player friend) {
        Window dialog = new Window("Send Gift", skin);
        dialog.setModal(true);
        dialog.setMovable(false);

        Table content = new Table();
        content.pad(20);

        SelectBox<String> itemSelect = new SelectBox<>(skin);
        Array<String> items = new Array<>();
        for (GameObject item : GameView.getPlayer().getInventory().getDaraiy().keySet()) {
            items.add(item.getName());
        }
        itemSelect.setItems(items);

        TextField amountField = new TextField("1", skin);
        amountField.setTextFieldFilter(new TextField.TextFieldFilter.DigitsOnlyFilter());

        TextButton sendBtn = new TextButton("Send", skin);
        sendBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                String itemName = itemSelect.getSelected();
                int amount = parseInt(amountField.getText(), 1);

                if (amount > 0) {
                    // Debug log
                    Gdx.app.log("GiftUI", "Attempting to send gift: " + itemName + " x" + amount);

                    // Send the gift command
                    List<Object> giftData = List.of(
                        friend.getUsername(),
                        itemName,
                        amount
                    );
                    GameClient.send("sendGift", giftData);

                    dialog.remove();
                }
            }
        });

        TextButton cancelBtn = new TextButton("Cancel", skin);
        cancelBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                dialog.remove();
            }
        });

        content.add(new Label("Item:", skin)).right().padRight(10);
        content.add(itemSelect).width(200).padBottom(10).row();
        content.add(new Label("Amount:", skin)).right().padRight(10);
        content.add(amountField).width(200).padBottom(20).row();

        Table buttons = new Table();
        buttons.add(sendBtn).width(100).pad(5);
        buttons.add(cancelBtn).width(100).pad(5);
        content.add(buttons).colspan(2);

        dialog.add(content);
        dialog.pack();
        dialog.setPosition(
            (stage.getWidth() - dialog.getWidth()) / 2,
            (stage.getHeight() - dialog.getHeight()) / 2
        );

        stage.addActor(dialog);
    }

    private int parseInt(String text, int defaultValue) {
        try {
            return Integer.parseInt(text);
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    private void requestGiftHistory(Player friend) {
        Gdx.app.log("GiftUI", "Requesting gift history for: " + friend.getUsername());
        GameClient.send(new RequestGiftHistory(friend.getUsername()));
    }

    public void showGiftHistory(List<Gift> sentGifts, List<Gift> receivedGifts) {
        if (currentWindow != null) {
            currentWindow.remove();
        }

        currentWindow = new Window("Gift History", skin);
        currentWindow.setModal(true);
        currentWindow.setMovable(false);
        currentWindow.pad(20);

        ScrollPane scrollPane;
        Table content = new Table(skin);
        content.top().left();

        content.add(new Label("Received Gifts:", skin, "default")).left().row();
        for (Gift gift : receivedGifts) {
            Table row = new Table(skin);
            row.left();
            row.add(new Label(gift.getName() + " x" + gift.getAmount(), skin)).left();

            if (gift.getRate() <= 0) {
                TextButton rateBtn = new TextButton("Rate", skin);
                rateBtn.addListener(new ClickListener() {
                    @Override
                    public void clicked(InputEvent event, float x, float y) {
                        showRatingDialog(gift.getId());
                        currentWindow.remove();
                    }
                });
                row.add(rateBtn).padLeft(10);
            } else {
                row.add(new Label("Rated: " + gift.getRate(), skin)).padLeft(10);
            }
            content.add(row).padBottom(5).left().row();
        }

        content.add(new Label("Sent Gifts:", skin, "default")).padTop(20).left().row();
        for (Gift gift : sentGifts) {
            String line = gift.getName() + " x" + gift.getAmount();
            content.add(new Label(line, skin)).left().row();
        }

        scrollPane = new ScrollPane(content, skin);
        scrollPane.setScrollingDisabled(true, false);
        scrollPane.setFadeScrollBars(false);

        currentWindow.add(scrollPane).width(400).height(300).row();

        TextButton closeBtn = new TextButton("Close", skin);
        closeBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                currentWindow.remove();
            }
        });
        currentWindow.add(closeBtn).padTop(10);

        currentWindow.pack();
        currentWindow.setPosition(
            (stage.getWidth() - currentWindow.getWidth()) / 2,
            (stage.getHeight() - currentWindow.getHeight()) / 2
        );

        stage.addActor(currentWindow);
    }



    private void showRatingDialog(int giftId) {
        SelectBox<Integer> ratingBox = new SelectBox<>(skin);
        ratingBox.setItems(1, 2, 3, 4, 5);

        Dialog dialog = new Dialog("Rate Gift", skin) {
            @Override
            protected void result(Object obj) {
                if (Boolean.TRUE.equals(obj)) {
                    int rate = ratingBox.getSelected();
                    GameClient.send(new RateGiftMessage(giftId, rate));
                }
            }
        };

        dialog.text("Rate this gift:");
        dialog.getContentTable().row();
        dialog.getContentTable().add(ratingBox).pad(10).width(150);

        dialog.button("Submit", true);
        dialog.button("Cancel", false);
        dialog.show(stage);
    }



    public void showNotification(String message) {
        Dialog dialog = new Dialog("Notification", skin);
        dialog.text(message).pad(20);

        TextButton okBtn = new TextButton("OK", skin);
        okBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                dialog.hide();
            }
        });

        dialog.button(okBtn);
        dialog.show(stage);
    }

    public void showInteractionMenu(Player friend) {
        if (currentWindow != null) {
            currentWindow.remove();
        }

        currentWindow = new Window("Interact with " + friend.getUsername(), skin);
        currentWindow.setModal(true);
        currentWindow.setMovable(false);
        currentWindow.pad(20);

        Table content = new Table();

        Texture hugTexture = new Texture(Gdx.files.internal("textures/hug.png"));
        ImageButton hugButton = new ImageButton(new TextureRegionDrawable(new TextureRegion(hugTexture)));
        hugButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                GameClient.send(new HugMessage(friend.getUsername()));
                currentWindow.remove();
            }
        });

        Texture flowerTexture = new Texture(Gdx.files.internal("textures/flower.png"));
        ImageButton flowerButton = new ImageButton(new TextureRegionDrawable(new TextureRegion(flowerTexture)));
        flowerButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                GameClient.send(new BuyFlowerMessage(friend.getUsername()));
                currentWindow.remove();
            }
        });

        if (GameView.getPlayer().getFriendshipWithOtherUsers().getOrDefault(friend, 0) >= 300 &&
            GameView.getPlayer().getInventory().hasItem("wedding_ring", 1)) {

            Texture marriageTexture = new Texture(Gdx.files.internal("textures/marriage.png"));
            ImageButton marriageButton = new ImageButton(new TextureRegionDrawable(new TextureRegion(marriageTexture)));
            marriageButton.addListener(new ClickListener() {
                @Override
                public void clicked(InputEvent event, float x, float y) {
                    GameClient.send(new AskMarriageMessage(friend.getUsername(), "wedding_ring"));
                    currentWindow.remove();
                }
            });

            content.add(marriageButton).size(64).pad(10);
            content.row();
        }

        content.add(hugButton).size(64).pad(10);
        content.row();
        content.add(flowerButton).size(64).pad(10);
        content.row();

        currentWindow.add(content);
        currentWindow.pack();
        currentWindow.setPosition(
            (stage.getWidth() - currentWindow.getWidth()) / 2,
            (stage.getHeight() - currentWindow.getHeight()) / 2
        );

        stage.addActor(currentWindow);
    }



    public void showMarriageProposalDialog(String fromUsername, String ringName) {
        Dialog dialog = new Dialog("Marriage Proposal", skin);
        dialog.text(fromUsername + " proposed to you with a " + ringName + ". Accept?");

        TextButton accept = new TextButton("Accept", skin);
        TextButton reject = new TextButton("Reject", skin);

        accept.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                GameClient.send(new RespondMarriageMessage(fromUsername, true));
                dialog.hide();
            }
        });

        reject.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                GameClient.send(new RespondMarriageMessage(fromUsername, false));
                dialog.hide();
            }
        });

        dialog.button(accept);
        dialog.button(reject);
        dialog.show(stage);
    }


}
