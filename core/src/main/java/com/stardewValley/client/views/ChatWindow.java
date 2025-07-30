package com.stardewValley.client.views;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.Array;
import com.stardewValley.client.GameAssetManager;
import com.stardewValley.client.GameClient;
import com.stardewValley.models.Player;


public class ChatWindow extends Window {
    private Skin skin;
    private List<String> chatList;
    private ScrollPane chatScrollPane;
    private Table chatContentTable;
    private TextField inputField;
    private TextButton sendButton;
    private Player player;

    public ChatWindow(Player player) {
        super("Chat", GameAssetManager.getInstance().getSkin());
        this.setSize(Gdx.graphics.getWidth()/2, Gdx.graphics.getHeight()/2);
        this.setMovable(true);
        this.setResizable(true);
        this.setPosition(Gdx.graphics.getWidth()/4, Gdx.graphics.getHeight()/4);
        this.player = player;
        skin = GameAssetManager.getInstance().getSkin();
        chatList = new List<>(skin);
        Array<String> chats = new Array<>();
        chats.add("Public");
        for (String s : player.getChats().keySet()) {
            chats.add(s);
        }
        chatList.setItems(chats);
        chatList.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                switchChat(chatList.getSelected());
            }
        });


        chatContentTable = new Table(skin);
        chatContentTable.top().left();
        chatContentTable.defaults().left();


        chatScrollPane = new ScrollPane(chatContentTable, skin);
        chatScrollPane.setFadeScrollBars(false);
        chatScrollPane.setScrollingDisabled(true, false);

        inputField = new TextField("", skin);
        inputField.setMessageText("Type your message...");
        sendButton = new TextButton("Send", skin);
        sendButton.addListener(new ClickListener() {
            public void clicked(InputEvent event, float x, float y) {
                String message = inputField.getText();
                if (!message.trim().isEmpty()) {
                    addMessage("You: " + message);
                    inputField.setText("");
                    if (chatList.getSelected().equals("Public")) {
                        GameClient.send("publicChat", message);
                    } else{
                        player.addToChat(chatList.getSelected(),message,true);
                        GameClient.send("privateChat", chatList.getSelected()+": "+message);
                    }
                }
            }
        });

        Table inputTable = new Table();
        inputTable.add(inputField).expandX().fillX().padRight(10);
        inputTable.add(sendButton);

        Table contentTable = new Table();
        contentTable.add(chatList).width(200).fillY();
        contentTable.add(chatScrollPane).expand().fill();

        this.row().expand().fill();
        this.add(contentTable).colspan(2).expand().fill().pad(10);

        this.row().padTop(5);
        this.add(inputTable).colspan(2).expandX().fillX().pad(10, 10, 10, 10);
        switchChat("Public");
    }

    public void addMessage(String message) {
        Label label = new Label(message, getSkin());
        chatContentTable.row();
        if (message.contains("@")){
            label.setColor(Color.BLUE);
        }
        chatContentTable.add(label).left().pad(2);
        chatScrollPane.layout();
        chatScrollPane.setScrollPercentY(1f);
    }

    private void switchChat(String chatId) {
        chatContentTable.clear();
        if (chatId.equals("Public")) {
            for(String i : player.getGame().getPublicChat().split("\n")) addMessage(i.replace(player.getUsername(),"You"));
        } else {
            for (String i: player.getChats().get(chatId).split("\n")) addMessage(i);
        }
    }
    public void refreshChat() {
        chatContentTable.clear();
        String chatId = chatList.getSelected();
        if (chatId.equals("Public")) {
            for(String i : player.getGame().getPublicChat().split("\n")) addMessage(i.replace(player.getUsername(),"You"));
        } else {
            for (String i: player.getChats().get(chatId).split("\n")) addMessage(i);
        }
    }
}

