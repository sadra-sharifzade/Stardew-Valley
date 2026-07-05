package com.stardewValley.client.views;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import com.stardewValley.client.GameAssetManager;
import com.stardewValley.client.GameClient;

import static com.stardewValley.client.GameAssetManager.backgroundTexture;
import static com.stardewValley.client.views.GameView.batch;

public class ChooseMapView implements Screen {
    private Stage stage;
    private Skin skin =  GameAssetManager.getInstance().getSkin();;
    private List<String> mapNames = new List<>(skin);
    private Table imageContainer  = new Table();
    private java.util.List<Image> mapImages = GameAssetManager.getInstance().getMapImages();
    private TextButton chooseMap = new TextButton("Choose", skin);
    @Override
    public void show() {
        stage = new Stage(new ScreenViewport());
        Gdx.input.setInputProcessor(stage);
        imageContainer.add(mapImages.get(0)).row();
        imageContainer.add(chooseMap);
        mapNames.setItems("1","2","3","4");
        mapNames.setSelectedIndex(0);
        mapNames.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                imageContainer.clear();
                imageContainer.add(mapImages.get(mapNames.getSelectedIndex())).row();
                imageContainer.add(chooseMap);
            }
        });
        chooseMap.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                GameClient.send("mapChoose", mapNames.getSelectedIndex());
                GameClient.getInstance().setScreen(new MessageMenuView("Waiting For Other Players To Join And Creating The Game..."));
                ChooseMapView.this.dispose();
            }
        });
        Table layout = new Table();
        layout.add(mapNames).height(Gdx.graphics.getHeight()/2).width(Gdx.graphics.getWidth()/2-50);
        SplitPane splitPane = new SplitPane(layout,imageContainer,false, skin);
        splitPane.setFillParent(true);
        stage.addActor(splitPane);
    }

    @Override
    public void render(float delta) {
        ScreenUtils.clear(Color.DARK_GRAY);
        batch.begin();
        batch.draw(backgroundTexture, 0, 0, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        batch.end();
        stage.act(delta);
        stage.draw();
    }

    @Override
    public void resize(int width, int height) {
        stage.getViewport().update(width, height, true);
    }

    @Override
    public void pause() {}

    @Override
    public void resume() {}

    @Override
    public void hide() {}

    @Override
    public void dispose() {
        stage.dispose();
    }
}
