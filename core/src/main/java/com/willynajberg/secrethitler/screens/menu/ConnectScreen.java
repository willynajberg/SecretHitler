package com.willynajberg.secrethitler.screens.menu;

import com.badlogic.gdx.Input;
import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.ui.TextField;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.kotcrab.vis.ui.VisUI;
import com.kotcrab.vis.ui.widget.VisLabel;
import com.kotcrab.vis.ui.widget.VisTable;
import com.kotcrab.vis.ui.widget.VisTextButton;
import com.kotcrab.vis.ui.widget.VisTextField;
import com.willynajberg.secrethitler.SecretHitler;

public class ConnectScreen extends MenuScreen {
    public ConnectScreen(SecretHitler game) {
        super(game);
    }

    @Override
    public void show() {
        super.show();

        visSkin.get(Label.LabelStyle.class).font = game.getAssets().fontRoboto;
        visSkin.get(VisTextField.VisTextFieldStyle.class).font = game.getAssets().fontRoboto;
        visSkin.get(VisTextButton.VisTextButtonStyle.class).font = game.getAssets().fontMain;

        VisLabel ipLabel = new VisLabel(game.t("accessCodeOrIP") + ":");
        final VisTextField ip = new VisTextField("");
        ip.setOnscreenKeyboard(visible -> game.getKeyboardController().showKeyboardText(new Input.TextInputListener() {
            @Override
            public void input(String text) {
                ip.setText(text);
            }

            @Override
            public void canceled() {
            }
        }, ip.getText(), false));

        VisLabel nameLabel = new VisLabel(game.t("yourName") + ":");
        final VisTextField playerName = new VisTextField(game.getPreferences().getString("last_player_name", game.t("defaultName")));
        playerName.setOnscreenKeyboard(visible -> game.getKeyboardController().showKeyboardText(new Input.TextInputListener() {
            @Override
            public void input(String text) {
                playerName.setText(text);
            }

            @Override
            public void canceled() {
            }
        }, playerName.getText(), false));

        VisTable buttonContainer = new VisTable();
        buttonContainer.left();

        VisTextButton backButton = new VisTextButton(game.tu("back"));
        backButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                game.getScreenManager().findGameScreen.goingBack = true;
                game.setScreen(game.getScreenManager().findGameScreen);
            }
        });

        VisTextButton connectButton = new VisTextButton(game.tu("connect"));
        connectButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                game.getPreferences().putString("last_player_name", playerName.getText());
                game.getPreferences().flush();
                if (ip.getText().length() > 0) {
                    game.getClient().connect(ip.getText(), playerName.getText(), "");
                }
            }
        });

        root.add(ipLabel).left().padRight(dipY(0.05f));
        root.add(ip).prefSize(dipX(6f), dipY(0.77f)).
                pad(dipY(0.05f));

        root.row();
        root.add(nameLabel).left().padRight(dipY(0.05f));
        root.add(playerName).prefSize(dipX(6f), dipY(0.77f)).
                pad(dipY(0.05f));

        root.row();
        root.add(buttonContainer).colspan(2).fillX();
        buttonContainer.add(backButton).pad(dipY(0.05f)).expandX().fillX().prefHeight(dipY(0.77f));
        buttonContainer.add(connectButton).pad(dipY(0.05f), 0, dipY(0.05f), dipY(0.05f))
                .expandX().fillX().prefHeight(dipY(0.77f));

        root.pack();

        bg.addAction(Actions.sequence(Actions.moveBy(-100, 0),
                Actions.moveBy(-50, 0, 0.75f, Interpolation.pow5Out)));
        root.addAction(Actions.sequence(Actions.alpha(0), Actions.moveBy(50, 0),
                Actions.parallel(Actions.fadeIn(0.5f), Actions.moveBy(-50, 0, 0.5f, Interpolation.pow5Out))));
    }
}
