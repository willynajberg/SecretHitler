package com.willynajberg.secrethitler.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.kotcrab.vis.ui.VisUI;
import com.kotcrab.vis.ui.widget.VisTable;
import com.willynajberg.secrethitler.SecretHitler;

public abstract class SecretHitlerScreen implements Screen {
    public final SecretHitler game;
    public final Stage stage;
    protected VisTable root;
    public TextureAtlas textures;
    public Skin skin;
    public Skin visSkin;

    protected float scrW, scrH;
    protected float ppcX, ppcY;
    protected float maxCentX, maxCentY;

    public SecretHitlerScreen(final SecretHitler game) {
        this.game = game;
        stage = new Stage();

        textures = game.getAssets().manager.get("textures/textures.atlas", TextureAtlas.class);
        visSkin = VisUI.getSkin();
        skin = game.getAssets().manager.get("ui/main/uiskin.json", Skin.class);
    }

    public abstract void beforeRoot();

    @Override
    public void show() {
        Gdx.input.setInputProcessor(stage);
        stage.clear();

        scrW = Gdx.graphics.getWidth();
        scrH = Gdx.graphics.getHeight();

        ppcX = Gdx.graphics.getPpcX();
        ppcY = Gdx.graphics.getPpcY();

        maxCentX = scrW / ppcX;
        maxCentY = scrH / ppcY;

        beforeRoot();

        root = new VisTable();
        root.setFillParent(true);
        stage.addActor(root);
    }

    public float dipX(float size) {
        return size * ppcX * (maxCentX / 23f);
    }

    public float dipY(float size) {
        return size * ppcY * (maxCentY / 13f);
    }

    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(0.89f, 0.38f, 0.28f, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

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
