package com.willynajberg.secrethitler.screens.menu;

import com.badlogic.gdx.Input;
import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.List;
import com.badlogic.gdx.scenes.scene2d.ui.SelectBox;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextField;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.kotcrab.vis.ui.widget.VisLabel;
import com.kotcrab.vis.ui.widget.VisList;
import com.kotcrab.vis.ui.widget.VisSelectBox;
import com.kotcrab.vis.ui.widget.VisSlider;
import com.kotcrab.vis.ui.widget.VisTable;
import com.kotcrab.vis.ui.widget.VisTextButton;
import com.kotcrab.vis.ui.widget.VisTextField;
import com.willynajberg.secrethitler.SecretHitler;

public class HostGameScreen extends MenuScreen {
    public boolean goingBack;
    public VisTextField passwordT;
    public VisTextField playerNameT;

    public HostGameScreen(SecretHitler game) {
        super(game);
        goingBack = false;
    }

    @Override
    public void show() {
        super.show();

        visSkin.get(VisTextButton.VisTextButtonStyle.class).font = game.getAssets().fontMain;
        visSkin.get(VisTextField.VisTextFieldStyle.class).font = game.getAssets().fontRoboto;
        visSkin.get(Label.LabelStyle.class).font = game.getAssets().fontRoboto;
        visSkin.get(SelectBox.SelectBoxStyle.class).font = game.getAssets().fontMain;
        visSkin.get(SelectBox.SelectBoxStyle.class).listStyle.font = game.getAssets().fontRobotoSelectBox;

        VisLabel serverNameL = new VisLabel(game.t("serverName") + ":");
        VisTextField serverNameT = new VisTextField(game.t("defaultServerName"));
        serverNameT.setOnscreenKeyboard(visible -> game.getKeyboardController().showKeyboardText(new Input.TextInputListener() {
            @Override
            public void input(String text) {
                serverNameT.setText(text);
            }

            @Override
            public void canceled() {}
        }, serverNameT.getText(), false));

        VisLabel passwordL = new VisLabel(game.t("password") + ":");
        passwordT = new VisTextField("");
        passwordT.setMessageText(game.t("noPassword"));
        passwordT.setPasswordMode(true);
        passwordT.setPasswordCharacter('*');
        passwordT.setOnscreenKeyboard(visible -> game.getKeyboardController().showKeyboardText(new Input.TextInputListener() {
            @Override
            public void input(String text) {
                passwordT.setText(text);
            }

            @Override
            public void canceled() {}
        }, passwordT.getText(), true));

        VisSlider numPlayersS = new VisSlider(5, 10, 1, false);
        VisLabel numPlayersL = new VisLabel(game.t("players") + " (" + (int) numPlayersS.getValue() + "):");
        numPlayersS.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                numPlayersL.setText(game.t("players") + " (" + (int) numPlayersS.getValue() + "):");
            }
        });

        VisLabel playerNameL = new VisLabel(game.t("yourName") + ":");
        playerNameT = new VisTextField(game.getPreferences().getString("last_player_name", game.t("defaultName")));
        playerNameT.setOnscreenKeyboard(visible -> game.getKeyboardController().showKeyboardText(new Input.TextInputListener() {
            @Override
            public void input(String text) {
                playerNameT.setText(text);
            }

            @Override
            public void canceled() {
            }
        }, playerNameT.getText(), false));

        VisSelectBox<String> box = new VisSelectBox<>();
        box.setItems(game.tu("local"), game.tu("online"));
        box.setAlignment(1);
        box.getList().setAlignment(1);
        box.getList().pack();
        box.setSelectedIndex(0);

        VisTextButton startButton = new VisTextButton(game.tu("start"));
        startButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                game.getPreferences().putString("last_player_name", playerNameT.getText());

                if (box.getSelectedIndex() == 0) {
                    game.startServer(serverNameT.getText(), passwordT.getText(), (int) numPlayersS.getValue(), true);
                    game.getClient().connect("localhost", playerNameT.getText(), passwordT.getText());
                } else if (box.getSelectedIndex() == 1) {
                    game.startServer(serverNameT.getText(), passwordT.getText(), (int) numPlayersS.getValue(), false);
                }

                game.getPreferences().flush();
            }
        });

        VisTextButton backButton = new VisTextButton(game.tu("back"));
        backButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                game.getScreenManager().playGameScreen.goingBack = true;
                game.setScreen(game.getScreenManager().playGameScreen);
            }
        });

        root.add(serverNameL).left().pad(dipY(0.05f));
        root.add(serverNameT).prefSize(dipX(6f), dipY(0.77f)).
                pad(dipY(0.05f));
        root.row();

        root.add(passwordL).left().pad(dipY(0.05f));
        root.add(passwordT).prefSize(dipX(6f), dipY(0.77f)).
                pad(dipY(0.05f));
        root.row();

        root.add(numPlayersL).left().pad(dipY(0.05f));
        root.add(numPlayersS).prefSize(dipX(6f), dipY(0.77f)).
                pad(dipY(0.05f));
        root.row();

        root.add(playerNameL).left().pad(dipY(0.05f));
        root.add(playerNameT).prefSize(dipX(6f), dipY(0.77f)).
                pad(dipY(0.05f));
        root.row();

        root.add(box).pad(dipY(0.05f)).colspan(2).fillX().prefHeight(dipY(0.77f));
        root.row();

        VisTable buttonContainer = new VisTable();
        buttonContainer.left();
        root.add(buttonContainer).colspan(2).fillX();

        root.pack();

        buttonContainer.add(backButton).pad(dipY(0.05f)).expandX().fillX()
                .prefSize(buttonContainer.getWidth() / 2, dipY(0.77f));
        buttonContainer.add(startButton).pad(dipY(0.05f)).expandX().fillX()
                .prefSize(buttonContainer.getWidth() / 2, dipY(0.77f));

        bg.addAction(Actions.sequence(Actions.moveBy(-50, 0),
                Actions.moveBy(-50, 0, 0.75f, Interpolation.pow5Out)));
        root.addAction(Actions.sequence(Actions.alpha(0), Actions.moveBy(50, 0),
                Actions.parallel(Actions.fadeIn(0.5f), Actions.moveBy(-50, 0, 0.5f, Interpolation.pow5Out))));
    }

    @Override
    public void hide() {
        super.hide();
        game.getPreferences().flush();
    }
}
