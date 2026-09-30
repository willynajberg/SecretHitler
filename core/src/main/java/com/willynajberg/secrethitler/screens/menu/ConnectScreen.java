package com.willynajberg.secrethitler.screens.menu;

import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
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
        configureTextInput(ip, false);

        VisLabel nameLabel = new VisLabel(game.t("yourName") + ":");
        final VisTextField playerName = new VisTextField(game.getPreferences().getString("last_player_name", game.t("defaultName")));
        configureTextInput(playerName, false);

        VisTable buttonContainer = new VisTable();
        buttonContainer.left();

        VisTextButton backButton = menuButton(game.tu("back"));
        onClick(backButton, () -> {
            game.getScreenManager().findGameScreen.goingBack = true;
            game.setScreen(game.getScreenManager().findGameScreen);
        });

        VisTextButton connectButton = menuButton(game.tu("connect"));
        onClick(connectButton, () -> {
            game.getPreferences().putString("last_player_name", playerName.getText());
            game.getPreferences().flush();
            if (ip.getText().length() > 0) {
                game.getClient().connect(ip.getText(), playerName.getText(), "");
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
