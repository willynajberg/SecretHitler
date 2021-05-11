package com.willynajberg.secrethitler.screens.menu;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.kotcrab.vis.ui.widget.VisImage;
import com.kotcrab.vis.ui.widget.VisLabel;
import com.kotcrab.vis.ui.widget.VisTextButton;
import com.willynajberg.secrethitler.SecretHitler;

public class MainScreen extends MenuScreen {
    private boolean firstShown;

    public MainScreen(final SecretHitler game) {
        super(game);
        firstShown = true;
    }

    @Override
    public void show() {
        super.show();

        TextureRegion titleTex = textures.findRegion("title");

        VisImage title = new VisImage(titleTex);
        root.add(title).size(dipY(4f) * ((float)titleTex.getRegionWidth()
                / (float)titleTex.getRegionHeight()), dipY(4f))
                .padTop(dipY(0.4f));

        if (firstShown) {
            title.addAction(Actions.sequence(Actions.alpha(0f), Actions.alpha(1f, 0.5f)));
        } else {
            bg.addAction(Actions.sequence(Actions.moveBy(-50, 0),
                    Actions.moveBy(50, 0, 0.75f, Interpolation.pow5Out)));
        }

        root.row();

        visSkin.get(VisTextButton.VisTextButtonStyle.class).font = game.getAssets().fontMainBig;
        VisTextButton playButton = new VisTextButton(game.tu("play"));
        playButton.setFocusBorderEnabled(false);
        playButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                game.setScreen(game.getScreenManager().playGameScreen);
            }
        });

        if (firstShown) {
            playButton.addAction(Actions.sequence(Actions.alpha(0f), Actions.delay(0.5f), Actions.alpha(1f, 0.5f)));
        }

        root.add(playButton).pad(dipY(0.05f)).padTop(dipY(0.5f)).prefSize(
                dipX(4.25f), dipY(1.45f));
        root.row();

        visSkin.get(VisTextButton.VisTextButtonStyle.class).font = game.getAssets().fontMain;
        VisTextButton statsButton = new VisTextButton(game.tu("stats"));
        statsButton.setFocusBorderEnabled(false);

        if (firstShown) {
            statsButton.addAction(Actions.sequence(Actions.alpha(0f), Actions.delay(0.55f),
                    Actions.alpha(1f, 0.5f)));
        }

        statsButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                game.setScreen(game.getScreenManager().statsScreen);
            }
        });

        root.add(statsButton).pad(dipY(0.05f)).prefSize(dipX(3.75f), dipY(0.9f));
        root.row();

        VisTextButton optButton = new VisTextButton(game.tu("options"));
        optButton.setFocusBorderEnabled(false);

        if (firstShown) {
            optButton.addAction(Actions.sequence(Actions.alpha(0f), Actions.delay(0.6f),
                    Actions.alpha(1f, 0.5f)));
        }

        optButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                game.setScreen(game.getScreenManager().optionsScreen);
            }
        });

        root.add(optButton).pad(dipY(0.05f)).prefSize(dipX(3.75f),  dipY(0.9f));
        root.row();

        VisTextButton exitButton = new VisTextButton(game.tu("exit"));
        exitButton.setFocusBorderEnabled(false);
        exitButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                Gdx.app.exit();
            }
        });

        if (firstShown) {
            exitButton.addAction(Actions.sequence(Actions.alpha(0f), Actions.delay(0.65f),
                    Actions.alpha(1f, 0.5f)));
        }

        root.add(exitButton).pad(dipY(0.05f)).prefSize(dipX(3.75f),  dipY(0.9f));
        root.row();

        visSkin.get(Label.LabelStyle.class).font = game.getAssets().fontRoboto;
        VisLabel info = new VisLabel("Secret Hitler " + SecretHitler.VERSION + " © CC BY-NC-SA 4.0");
        info.addAction(Actions.sequence(Actions.alpha(0f), Actions.delay(0.7f), Actions.alpha(0.9f, 0.5f)));
        root.add(info).padTop(dipY(0.05f));

        if (!firstShown) {
            root.addAction(Actions.sequence(Actions.alpha(0), Actions.moveBy(-50, 0),
                    Actions.parallel(Actions.fadeIn(0.5f),
                    Actions.moveBy(50, 0, 0.5f, Interpolation.pow5Out))));
        }

        firstShown = false;
    }
}
