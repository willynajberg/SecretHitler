package com.willynajberg.secrethitler.screens.menu;

import com.badlogic.gdx.Input;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.ui.TextField;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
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

        backButton = new VisTextButton(game.tu("back"));
        backButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                game.getScreenManager().findGameScreen.goingBack = true;
                game.setScreen(game.getScreenManager().findGameScreen);
            }
        });

        bg.addAction(Actions.moveBy(-150, 0));
    }

    public void showBackButton() {
        root.row();
        root.add(backButton).fillX().pad(dipY(0.05f));
    }

    public void showPasswordInput(final String address, final String name) {
        VisTextField password = new VisTextField("");
        password.setMessageText(game.t("password"));
        password.setPasswordMode(true);
        password.setOnscreenKeyboard(new TextField.OnscreenKeyboard() {
            @Override
            public void show(boolean visible) {
                game.getKeyboardController().showKeyboardText(new Input.TextInputListener() {
                    @Override
                    public void input(String text) {
                        password.setText(text);
                    }

                    @Override
                    public void canceled() {}
                }, password.getText(), true);
            }
        });

        root.row();
        root.add(password).fillX().pad(dipY(0.05f), dipY(0.05f), 0, dipY(0.05f))
                .prefHeight(dipY(0.77f));

        VisTextButton confirm = new VisTextButton(game.tu("confirm"));
        confirm.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                //game.connectClient(address, name, password.getText());
            }
        });

        root.row();
        root.add(confirm).fillX().pad(dipY(0.05f), dipY(0.05f), 0, dipY(0.05f));
    }

    public void throwError(String msg) {
        message.setText(msg);
        showBackButton();
    }
}
