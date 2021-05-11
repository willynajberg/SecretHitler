package com.willynajberg.secrethitler.screens.menu;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.kotcrab.vis.ui.widget.VisTextButton;
import com.willynajberg.secrethitler.SecretHitler;

public class PlayGameScreen extends MenuScreen {
    public boolean goingBack;

    public PlayGameScreen(SecretHitler game) {
        super(game);
        goingBack = false;
    }

    @Override
    public void show() {
        super.show();

        visSkin.get(VisTextButton.VisTextButtonStyle.class).font = game.getAssets().fontMain;
        VisTextButton hostButton = new VisTextButton(game.tu("hostNew"));
        hostButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                goingBack = false;
                game.setScreen(game.getScreenManager().hostGameScreen);
            }
        });

        VisTextButton joinButton = new VisTextButton(game.tu("joinExisting"));
        joinButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                goingBack = false;
                game.setScreen(game.getScreenManager().findGameScreen);
            }
        });

        VisTextButton backButton = new VisTextButton(game.tu("back"));
        backButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                goingBack = false;
                game.setScreen(game.getScreenManager().mainScreen);
            }
        });

        root.add(hostButton).pad(dipY(0.05f)).fillX().prefHeight(dipY(0.9f))
                .minWidth(dipX(6f));
        root.row();
        root.add(joinButton).pad(dipY(0.05f)).fillX().prefHeight(dipY(0.9f))
                .minWidth(dipX(6f));
        root.row();
        root.add(backButton).pad(dipY(0.05f)).fillX().prefHeight(dipY(0.9f))
                .minWidth(dipX(6f));

        int moveX = goingBack ? -50 : 50;

        if (goingBack) {
            bg.addAction(Actions.sequence(Actions.moveBy(-100, 0),
                    Actions.moveBy(50, 0, 0.75f, Interpolation.pow5Out)));
        } else {
            bg.addAction(Actions.moveBy(-moveX, 0, 0.75f, Interpolation.pow5Out));
        }
        root.addAction(Actions.sequence(Actions.alpha(0), Actions.moveBy(moveX, 0),
                Actions.parallel(Actions.fadeIn(0.5f), Actions.moveBy(-moveX, 0, 0.5f, Interpolation.pow5Out))));
    }
}
