package com.willynajberg.secrethitler.screens.menu;

import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.kotcrab.vis.ui.widget.VisLabel;
import com.kotcrab.vis.ui.widget.VisTextButton;
import com.willynajberg.secrethitler.SecretHitler;
import com.willynajberg.secrethitler.net.packets.relay.StatsRequest;

public class StatsScreen extends MenuScreen {
    private VisLabel plyGamesPlayed, plyGamesPlayedF, plyGamesPlayedH, plyGamesPlayedL,
            globalGamesPlayed, globalGamesWonF, globalGamesWonL, globalUsers;

    public StatsScreen(SecretHitler game) {
        super(game);
    }

    @Override
    public void show() {
        super.show();


        visSkin.get(Label.LabelStyle.class).font = game.getAssets().fontMainBig;
        VisLabel localL = new VisLabel(game.tu("yourStats"));
        VisLabel globalL = new VisLabel(game.tu("globalStats"));

        visSkin.get(Label.LabelStyle.class).font = game.getAssets().fontRoboto;
        plyGamesPlayed = new VisLabel(game.f("gamesPlayed", "0"));
        plyGamesPlayedF = new VisLabel(game.f("gamesWonFascist", "0", "0"));
        plyGamesPlayedH = new VisLabel(game.f("gamesWonSecretHitler", "0", "0"));
        plyGamesPlayedL = new VisLabel(game.f("gamesWonLiberal", "0", "0"));
        globalGamesPlayed = new VisLabel(game.f("gamesPlayed", "0"));
        globalUsers = new VisLabel(game.f("totalUsers", "0"));
        globalGamesWonF = new VisLabel(game.f("gamesWonFascists", "0"));
        globalGamesWonL = new VisLabel(game.f("gamesWonLiberals", "0"));

        visSkin.get(VisTextButton.VisTextButtonStyle.class).font = game.getAssets().fontMain;
        VisTextButton backButton = new VisTextButton(game.tu("back"));
        backButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                game.setScreen(game.getScreenManager().mainScreen);
            }
        });

        root.add(localL).pad(dipY(0.05f));
        root.row();
        root.add(plyGamesPlayed).pad(dipY(0.1f), dipY(0.05f), dipY(0.05f), dipY(0.05f));
        root.row();
        root.add(plyGamesPlayedF).pad(dipY(0.05f));
        root.row();
        root.add(plyGamesPlayedH).pad(dipY(0.05f));
        root.row();
        root.add(plyGamesPlayedL).pad(dipY(0.05f));

        root.row();
        root.add(globalL).pad(dipY(0.4f), dipY(0.05f), dipY(0.05f), dipY(0.05f));

        root.row();
        root.add(globalGamesPlayed).pad(dipY(0.1f), dipY(0.05f), dipY(0.05f), dipY(0.05f));
        root.row();
        root.add(globalUsers).pad(dipY(0.05f));
        root.row();
        root.add(globalGamesWonF).pad(dipY(0.05f));
        root.row();
        root.add(globalGamesWonL).pad(dipY(0.05f));

        root.row();
        root.add(backButton).pad(dipY(0.2f), dipY(0.05f), dipY(0.05f), dipY(0.05f)).fillX();

        bg.addAction(Actions.moveBy(-50, 0, 0.75f, Interpolation.pow5Out));
        root.addAction(Actions.sequence(Actions.alpha(0), Actions.moveBy(50, 0),
                Actions.parallel(Actions.fadeIn(0.5f), Actions.moveBy(-50, 0, 0.5f, Interpolation.pow5Out))));

        new Thread(() -> {
            try {
                game.getClient().connect(SecretHitler.RELAY_IP);

                StatsRequest p = new StatsRequest();
                p.token = game.getPreferences().getString("clientToken", null);
                game.getClient().getClient().sendTCP(p);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
    }

    public void setValues(int plyGamesPlayed, int plyGamesPlayedF, int plyGamesPlayedH,
                          int plyGamesPlayedL, int plyGamesWonF, int plyGamesWonH,
                          int plyGamesWonL, int globalGamesPlayed, int globalGamesWonF,
                          int globalGamesWonL, int globalUsers) {
        this.plyGamesPlayed.setText(game.f("gamesPlayed", String.valueOf(plyGamesPlayed)));
        this.plyGamesPlayedF.setText(game.f("gamesWonFascist", String.valueOf(plyGamesWonF), String.valueOf(plyGamesPlayedF)));
        this.plyGamesPlayedH.setText(game.f("gamesWonSecretHitler", String.valueOf(plyGamesWonH), String.valueOf(plyGamesPlayedH)));
        this.plyGamesPlayedL.setText(game.f("gamesWonLiberal", String.valueOf(plyGamesWonL), String.valueOf(plyGamesPlayedL)));
        this.globalGamesPlayed.setText(game.f("gamesPlayed", String.valueOf(globalGamesPlayed)));
        this.globalUsers.setText(game.f("totalUsers", String.valueOf(globalUsers)));
        this.globalGamesWonF.setText(game.f("gamesWonFascists", String.valueOf(globalGamesWonF)));
        this.globalGamesWonL.setText(game.f("gamesWonLiberals", String.valueOf(globalGamesWonL)));
    }
}
