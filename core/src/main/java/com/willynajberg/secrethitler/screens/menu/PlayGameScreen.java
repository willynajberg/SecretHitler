package com.willynajberg.secrethitler.screens.menu;

import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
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
        VisTextButton hostButton = menuButton(game.tu("hostNew"));
        onClick(hostButton, () -> {
            goingBack = false;
            game.setScreen(game.getScreenManager().hostGameScreen);
        });

        VisTextButton joinButton = menuButton(game.tu("joinExisting"));
        onClick(joinButton, () -> {
            goingBack = false;
            game.setScreen(game.getScreenManager().findGameScreen);
        });

        VisTextButton backButton = menuButton(game.tu("back"));
        onClick(backButton, () -> {
            goingBack = false;
            game.setScreen(game.getScreenManager().mainScreen);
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
