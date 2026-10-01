package com.willynajberg.secrethitler.screens.menu;

import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.kotcrab.vis.ui.widget.VisLabel;
import com.kotcrab.vis.ui.widget.VisTextButton;
import com.kotcrab.vis.ui.widget.VisTextField;
import com.willynajberg.secrethitler.SecretHitler;

public class StatusScreen extends MenuScreen {
    public VisLabel title;
    private VisLabel message;
    private VisTextButton backButton;

    public StatusScreen(SecretHitler game) {
        super(game);
    }

    @Override
    public void show() {
        super.show();

        visSkin.get(Label.LabelStyle.class).font = game.getAssets().fontMainBig;

        title = new VisLabel(game.tu("connecting"));
        root.add(title);
        root.row();

        visSkin.get(Label.LabelStyle.class).font = game.getAssets().fontRoboto;

        message = new VisLabel(game.t("connectingServer"));
        root.add(message).padTop(dipY(0.05f));

        root.pack();

        visSkin.get(VisTextField.VisTextFieldStyle.class).font = game.getAssets().fontRoboto;
        visSkin.get(VisTextButton.VisTextButtonStyle.class).font = game.getAssets().fontMain;

        backButton = menuButton(game.tu("back"));
        onClick(backButton, () -> {
            game.getScreenManager().findGameScreen.goingBack = true;
            game.setScreen(game.getScreenManager().findGameScreen);
        });

        bg.addAction(Actions.moveBy(-150, 0));
    }

    public void showBackButton() {
        if (backButton.getParent() != null) return;
        root.row();
        root.add(backButton).fillX().pad(dipY(0.05f));
    }

    public void showPasswordInput(final String address, final String name) {
        VisTextField password = new VisTextField("");
        password.setMessageText(game.t("password"));
        password.setPasswordMode(true);
        configureTextInput(password, true);

        root.row();
        root.add(password).fillX().pad(dipY(0.05f), dipY(0.05f), 0, dipY(0.05f))
                .prefHeight(dipY(0.77f));

        VisTextButton confirm = menuButton(game.tu("confirm"));
        onClick(confirm, () -> {
            game.getClient().connect(address, name, password.getText());
        });

        root.row();
        root.add(confirm).fillX().pad(dipY(0.05f), dipY(0.05f), 0, dipY(0.05f));
    }

    public void throwError(String msg) {
        message.setText(msg);
        showBackButton();
    }
}
