package com.willynajberg.secrethitler.screens.menu;

import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.Json;
import com.badlogic.gdx.utils.Timer;
import com.kotcrab.vis.ui.widget.VisLabel;
import com.kotcrab.vis.ui.widget.VisScrollPane;
import com.kotcrab.vis.ui.widget.VisTable;
import com.kotcrab.vis.ui.widget.VisTextButton;
import com.willynajberg.secrethitler.SecretHitler;
import com.willynajberg.secrethitler.utils.Ban;

public class BansScreen extends MenuScreen {
    private VisTable banList;

    public BansScreen(SecretHitler game) {
        super(game);
    }

    @Override
    public void show() {
        super.show();

        visSkin.get(Label.LabelStyle.class).font = game.getAssets().fontMainBig;
        VisLabel localL = new VisLabel(game.tu("bans"));

        banList = new VisTable();

        VisScrollPane scroll = new VisScrollPane(banList);
        scroll.setScrollingDisabled(true, false);
        scroll.getStyle().background = visSkin.getDrawable("server-list");

        visSkin.get(VisTextButton.VisTextButtonStyle.class).font = game.getAssets().fontMain;
        
        VisTextButton backButton = new VisTextButton(game.tu("back"));
        backButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                game.getScreenManager().optionsScreen.goingBack = true;
                game.setScreen(game.getScreenManager().optionsScreen);
            }
        });

        root.add(localL).pad(dipY(0.05f));
        root.row();
        root.add(scroll).fillX().pad(dipY(0.05f)).prefSize(dipX(10f), dipY(9f));
        root.row();
        root.add(backButton).pad(dipY(0.05f)).fillX();

        bg.addAction(Actions.sequence(Actions.moveBy(-50, 0),
                Actions.moveBy(-50, 0, 0.75f, Interpolation.pow5Out)));
        root.addAction(Actions.sequence(Actions.alpha(0), Actions.moveBy(50, 0),
                Actions.parallel(Actions.fadeIn(0.5f), Actions.moveBy(-50, 0, 0.5f, Interpolation.pow5Out))));

        initBans();
    }

    private void initBans() {
        banList.clear();
        banList.top().left();

        visSkin.get(Label.LabelStyle.class).font = game.getAssets().fontRoboto;
        VisLabel labelName = new VisLabel(game.t("players"));
        VisLabel labelTime = new VisLabel(game.t("dateTime"));
        VisLabel labelUnban = new VisLabel(game.t("options"));

        banList.add(labelName).expandX();
        banList.add(labelTime).expandX();
        banList.add(labelUnban).expandX();

        Json json = new Json();
        Ban[] bans = json.fromJson(Ban[].class, game.getPreferences().getString("bans", "[]"));

        if (bans != null) {
            for (int i = 0; i < bans.length; i++) {
                if (bans[i] != null) {
                    addBan(bans[i].name, bans[i].timestamp, i);
                }
            }
        }
    }

    private void addBan(String name, String timestamp, int i) {
        banList.row();

        VisLabel nameL = new VisLabel(name);
        banList.add(nameL).pad(dipY(0.15f), dipY(0.05f), 0, dipY(0.05f));

        VisLabel numPlayersL = new VisLabel(timestamp);
        banList.add(numPlayersL).pad(dipY(0.15f), dipY(0.05f), 0, dipY(0.05f));

        skin.get(VisTextButton.VisTextButtonStyle.class).font = game.getAssets().fontMainSmall;
        VisTextButton unbanButton = new VisTextButton(game.t("delete"));
        unbanButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                game.getLogicHandler().unbanPlayer(i);

                Timer.schedule(new Timer.Task() {
                    @Override
                    public void run() {
                        initBans();
                    }
                }, 0.3f);
            }
        });
        skin.get(VisTextButton.VisTextButtonStyle.class).font = game.getAssets().fontMain;
        banList.add(unbanButton).expandX().fillX().pad(dipY(0.15f), dipY(0.05f), 0, dipY(0.05f));
    }
}
