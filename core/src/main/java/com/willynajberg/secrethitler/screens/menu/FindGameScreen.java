package com.willynajberg.secrethitler.screens.menu;

import com.badlogic.gdx.Input;
import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.ui.TextField;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.kotcrab.vis.ui.VisUI;
import com.kotcrab.vis.ui.widget.VisImage;
import com.kotcrab.vis.ui.widget.VisLabel;
import com.kotcrab.vis.ui.widget.VisScrollPane;
import com.kotcrab.vis.ui.widget.VisTable;
import com.kotcrab.vis.ui.widget.VisTextButton;
import com.kotcrab.vis.ui.widget.VisTextField;
import com.willynajberg.secrethitler.SecretHitler;
import com.willynajberg.secrethitler.net.Packets;

import java.util.Set;

public class FindGameScreen extends MenuScreen {
    private VisTable serverList;
    private VisImage loading;
    private VisTextButton updateButton;
    private VisTextField playerNameT;
    protected boolean goingBack;

    public FindGameScreen(SecretHitler game) {
        super(game);
        goingBack = false;
    }

    @Override
    public void show() {
        super.show();

        visSkin.get(VisTextButton.VisTextButtonStyle.class).font = game.getAssets().fontMain;
        visSkin.get(Label.LabelStyle.class).font = game.getAssets().fontRoboto;
        visSkin.get(VisTextField.VisTextFieldStyle.class).font = game.getAssets().fontRoboto;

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

        serverList = new VisTable();

        VisScrollPane scroll = new VisScrollPane(serverList);
        scroll.setScrollingDisabled(true, false);
        scroll.getStyle().background = visSkin.getDrawable("server-list");

        VisTable buttonContainer = new VisTable();
        buttonContainer.left();

        updateButton = new VisTextButton(game.tu("updateList"));
        updateButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                populateServerList();
            }
        });

        VisTextButton connectButton = new VisTextButton(game.tu("connectManually"));
        connectButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                goingBack = false;
                game.setScreen(game.getScreenManager().connectScreen);
            }
        });

        VisTextButton backButton = new VisTextButton(game.tu("back"));
        backButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                goingBack = false;
                game.getScreenManager().playGameScreen.goingBack = true;
                game.setScreen(game.getScreenManager().playGameScreen);
            }
        });

        root.add(playerNameL).left().pad(dipY(0.05f));
        root.add(playerNameT).prefSize(dipX(10f), dipY(0.77f)).
                pad(dipY(0.05f));
        root.row();

        root.row();
        root.add(scroll).colspan(2).fillX().pad(dipY(0.05f)).prefHeight(dipY(9f));

        root.row();
        root.add(buttonContainer).colspan(2).fillX().maxWidth(buttonContainer.getWidth());

        buttonContainer.add(updateButton).pad(dipY(0.05f)).expandX().fillX().prefHeight(dipY(0.77f));
        buttonContainer.add(connectButton).pad(dipY(0.05f), 0, dipY(0.05f), dipY(0.05f)).expandX().fillX().prefHeight(dipY(0.77f));

        root.row();
        root.add(backButton).pad(0, dipY(0.05f), dipY(0.05f), dipY(0.05f))
                .colspan(2).fillX().prefHeight(dipY(0.77f));

        root.pack();

        int moveX = goingBack ? -50 : 50;

        if (goingBack)
            bg.addAction(Actions.sequence(Actions.moveBy(-150, 0),
                    Actions.moveBy(50, 0, 0.75f, Interpolation.pow5Out)));
        else
            bg.addAction(Actions.sequence(Actions.moveBy(-50, 0),
                    Actions.moveBy(-moveX, 0, 0.75f, Interpolation.pow5Out)));

        root.addAction(Actions.sequence(Actions.alpha(0), Actions.moveBy(moveX, 0),
                Actions.parallel(Actions.fadeIn(0.5f), Actions.moveBy(-moveX, 0, 0.5f, Interpolation.pow5Out))));

        populateServerList();
    }

    private void initServerList() {
        serverList.clear();
        serverList.top().left();
        visSkin.get(VisTextField.VisTextFieldStyle.class).font = game.getAssets().fontRoboto;
        VisLabel labelName = new VisLabel(game.t("serverName"));
        VisLabel labelPlayers = new VisLabel(game.t("players"));
        VisLabel labelPassworded = new VisLabel(game.t("private"));
        VisLabel labelJoin = new VisLabel(game.t("options"));
        serverList.add(labelName).expandX().padTop(dipY(0.05f));
        serverList.add(labelPlayers).expandX().padTop(dipY(0.05f));
        serverList.add(labelPassworded).expandX().padTop(dipY(0.05f));
        serverList.add(labelJoin).expandX().padTop(dipY(0.05f));
    }

    private void showUpdating() {
        loading = new VisImage(textures.findRegion("loading"));
        serverList.row();
        serverList.add(loading).center().expand().colspan(4);

        serverList.pack();

        loading.setOrigin(loading.getWidth()/2, loading.getHeight()/2);
        loading.addAction(Actions.forever(Actions.rotateBy(-10f)));
    }

    private void stopUpdating() {
        if (loading != null && loading.isVisible()) {
            initServerList();
        }
    }

    public void gameFinderStopped() {
        stopUpdating();

        if (updateButton != null) {
            updateButton.clearListeners();
            updateButton.setDisabled(false);
            updateButton.addListener(new ClickListener() {
                @Override
                public void clicked(InputEvent event, float x, float y) {
                    populateServerList();
                }
            });
        }
    }

    private void populateServerList() {
        initServerList();
        showUpdating();
        game.getClient().startGameFinder();
        updateButton.clearListeners();
        updateButton.setDisabled(true);
    }

    public void addServer(String name, final String address, int players, int maxPlayers, boolean passworded) {
        serverList.row();

        VisLabel nameL = new VisLabel(name);
        serverList.add(nameL).pad(dipY(0.15f), dipY(0.05f), 0, dipY(0.05f));

        VisLabel numPlayersL = new VisLabel(players + "/" + maxPlayers);
        serverList.add(numPlayersL).pad(dipY(0.15f), dipY(0.05f), 0, dipY(0.05f));

        VisLabel passwordedL = new VisLabel(passworded ? game.t("yes") : game.t("no"));
        serverList.add(passwordedL).pad(dipY(0.15f), dipY(0.05f), 0, dipY(0.05f));

        visSkin.get(VisTextButton.VisTextButtonStyle.class).font = game.getAssets().fontMainSmall;
        VisTextButton joinButton = new VisTextButton(game.t("connect"));

        joinButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                game.getPreferences().putString("last_player_name", playerNameT.getText());
                game.getPreferences().flush();
                game.getClient().connect(address, playerNameT.getText(), "");
            }
        });

        serverList.add(joinButton).expandX().fillX().pad(dipY(0.15f), dipY(0.05f), 0, dipY(0.05f));
    }

    public void retrieveServers(Set<Packets.ServerInfo> servers) {
        for (Packets.ServerInfo s : servers) {
            if (s.accessKey != null) {
                addServer(s.name, s.accessKey, s.players, s.maxPlayers, s.passworded);
            } else {
                addServer(s.name, s.address, s.players, s.maxPlayers, s.passworded);
            }
        }
    }

    @Override
    public void hide() {
        super.hide();
        game.getClient().stopGameFinder();
    }
}
