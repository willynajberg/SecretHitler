package com.willynajberg.secrethitler.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.willynajberg.secrethitler.SecretHitler;

public class SplashScreen implements Screen {
    private SpriteBatch batch;
    private ShapeRenderer shapeRenderer;
    private Texture img;
    private final SecretHitler game;

    public SplashScreen(final SecretHitler game) {
        this.game = game;
    }

    @Override
    public void show() {
        game.getAssets().load();
        batch = new SpriteBatch();
        shapeRenderer = new ShapeRenderer();
        img = new Texture("textures/splash.png");
    }

    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(0.89f, 0.38f, 0.28f, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        batch.begin();
        batch.setColor(1, 1, 1, 0.5f);
        batch.draw(img, 0, 0, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        batch.end();

        if (!game.getAssets().manager.update()) {
            int width = (int) (Gdx.graphics.getWidth() * game.getAssets().manager.getProgress());
            shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
            shapeRenderer.setColor(Color.WHITE);
            shapeRenderer.rect(0, 0, width, Gdx.graphics.getHeight() * 0.014f);
            shapeRenderer.end();
        } else {
            game.init();
        }
    }

    @Override
    public void resize(int width, int height) {}

    @Override
    public void pause() {}

    @Override
    public void resume() {}

    @Override
    public void hide() { dispose(); }

    @Override
    public void dispose() {
        batch.dispose();
        shapeRenderer.dispose();
        img.dispose();
    }
}
