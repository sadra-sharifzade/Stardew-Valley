package com.stardewValley.client.views;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.utils.Timer;
import com.stardewValley.client.GameClient;
import com.stardewValley.client.controllers.ClientGameController;
import com.stardewValley.models.Game;
import com.stardewValley.models.Player;

import java.util.List;

public class ScoreboardWindow extends Window {
    private final Skin skin;
    private Table scoreTable;

    public ScoreboardWindow(Skin skin) {
        super("Scoreboard", skin);
        this.skin = skin;

        setupWindow();
        createContentArea();
    }

    private void setupWindow() {
        setModal(false);
        setMovable(true);
        setResizable(false);
        setSize(500, 600);
        pad(10);
        defaults().pad(5);
    }

    private void createContentArea() {
        scoreTable = new Table();
        ScrollPane scroll = new ScrollPane(scoreTable, skin);
        scroll.setFadeScrollBars(false);
        scroll.setScrollingDisabled(true, false); // فقط اسکرول عمودی
        add(scroll).expand().fill().row();
        populateScores(); // اولین بار پر کردن
    }

    private void populateScores() {
        scoreTable.clear();

        // درخواست آپدیت از سرور

        List<Player> players = ClientGameController.game.getPlayers();
        // مرتب‌سازی بر اساس پول
        players.sort((a, b) -> Integer.compare(b.getMoney(), a.getMoney()));

        int rank = 1;
        for (Player p : players) {
            Label lbl = new Label(rank + ". " + p.getUsername() + " - $" + p.getMoney(), skin);
            scoreTable.add(lbl).left().padBottom(5).row();
            rank++;
        }
    }

    public void centerWindow() {
        setPosition(
            (getStage().getWidth() - getWidth()) / 2,
            (getStage().getHeight() - getHeight()) / 2
        );
    }
}
