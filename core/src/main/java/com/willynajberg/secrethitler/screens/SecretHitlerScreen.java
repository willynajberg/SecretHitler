package com.willynajberg.secrethitler.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.ui.TextField;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.Timer;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.kotcrab.vis.ui.VisUI;
import com.kotcrab.vis.ui.widget.VisTable;
import com.kotcrab.vis.ui.widget.VisTextField;
import com.willynajberg.secrethitler.SecretHitler;
import java.util.function.Consumer;

public abstract class SecretHitlerScreen implements Screen {
    public final SecretHitler game;
    public final Stage stage;
    protected VisTable root;
    public TextureAtlas textures;
    public Skin skin;
    public Skin visSkin;

    protected float scrW, scrH;
    private Timer screenTimer;
    private int screenGeneration;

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
        screenGeneration++;
        Gdx.input.setInputProcessor(stage);
        stage.clear();

        scrW = Gdx.graphics.getWidth();
        scrH = Gdx.graphics.getHeight();


        beforeRoot();

        root = new VisTable();
        root.setFillParent(true);
        stage.addActor(root);
    }

    public float dipX(float size) {
        return size * scrW / 23f;
    }

    public float dipY(float size) {
        return size * scrH / 13f;
    }

    protected void onClick(Actor actor, Runnable action) {
        actor.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                action.run();
            }
        });
    }

    protected void configureTextInput(VisTextField field, boolean password) {
        configureTextInput(field, password, field::setText);
    }

    protected void configureTextInput(VisTextField field, boolean password, Consumer<String> onInput) {
        field.setOnscreenKeyboard(new TextField.OnscreenKeyboard() {
            @Override
            public void show(TextField textField) {
                game.getKeyboardController().showKeyboardText(new Input.TextInputListener() {
                    @Override
                    public void input(String text) {
                        Gdx.app.postRunnable(() -> onInput.accept(text));
                    }

                    @Override
                    public void canceled() {}
                }, field.getText(), password);
            }

            @Override
            public void close() {
                Gdx.input.setOnscreenKeyboardVisible(false);
            }
        });
    }

    protected void schedule(Timer.Task task, float delay) {
        if (screenTimer == null) screenTimer = new Timer();
        int generation = screenGeneration;
        screenTimer.scheduleTask(new Timer.Task() {
            @Override
            public void run() {
                if (generation == screenGeneration && game.getScreen() == SecretHitlerScreen.this) task.run();
            }
        }, delay);
    }

    private void cancelAnimations() {
        screenGeneration++;
        if (screenTimer != null) {
            screenTimer.clear();
            screenTimer.stop();
            screenTimer = null;
        }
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
    public void hide() { cancelAnimations(); }

    @Override
    public void dispose() {
        cancelAnimations();
        stage.dispose();
    }
}
