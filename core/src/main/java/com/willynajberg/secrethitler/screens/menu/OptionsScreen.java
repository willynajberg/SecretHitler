package com.willynajberg.secrethitler.screens.menu;

import com.badlogic.gdx.Application;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.List;
import com.badlogic.gdx.scenes.scene2d.ui.SelectBox;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.kotcrab.vis.ui.VisUI;
import com.kotcrab.vis.ui.widget.VisLabel;
import com.kotcrab.vis.ui.widget.VisSelectBox;
import com.kotcrab.vis.ui.widget.VisTable;
import com.kotcrab.vis.ui.widget.VisTextButton;
import com.willynajberg.secrethitler.SecretHitler;

import java.util.ArrayList;
import java.util.Locale;

public class OptionsScreen extends MenuScreen {
    private final ArrayList<String> localesList;
    private VisSelectBox<String> box, displayMode;

    public boolean goingBack = false;

    public OptionsScreen(SecretHitler game) {
        super(game);

        localesList = new ArrayList<>();

        FileHandle localeFile = Gdx.files.internal("locales.list");
        for (String str : localeFile.readString().split("\n")) {
            localesList.add(str.trim());
        }
    }

    @Override
    public void show() {
        super.show();

        String[] displayLanguages = new String[localesList.size()];

        for (int i = 0; i < localesList.size(); i++) {
            String languageName = new Locale(localesList.get(i)).getDisplayLanguage(new Locale(localesList.get(i)));
            languageName = languageName.substring(0, 1).toUpperCase() + languageName.substring(1);
            displayLanguages[i] = languageName.toUpperCase();
        }

        visSkin.get(Label.LabelStyle.class).font = game.getAssets().fontRoboto;
        visSkin.get(SelectBox.SelectBoxStyle.class).font = game.getAssets().fontMain;
        visSkin.get(SelectBox.SelectBoxStyle.class).listStyle.font = game.getAssets().fontRobotoSelectBox;

        VisLabel language = new VisLabel(game.t("language") + ":");

        box = new VisSelectBox<>();
        box.setItems(displayLanguages);
        box.getList().setAlignment(1);
        box.setAlignment(1);
        for (int i = 0; i < localesList.size() ; i++) {
            if (localesList.get(i).equals(game.getPreferences().getString("language",
                    Locale.getDefault().getLanguage()))) {
                box.setSelectedIndex(i);
            }
        }

        if (Gdx.app.getType() == Application.ApplicationType.Desktop) {
            VisLabel displayModeL = new VisLabel(game.t("displayMode") + ":");
            displayMode = new VisSelectBox<>();
            displayMode.setItems(game.tu("windowed"), game.tu("fullscreen"));
            displayMode.getList().setAlignment(1);
            displayMode.setAlignment(1);
            displayMode.setSelectedIndex(game.getPreferences().getBoolean("fullscreen", false) ? 1 : 0);

            root.add(displayModeL).left().pad(dipY(0.05f));
            root.add(displayMode).prefSize(dipX(5f), dipY(0.77f))
                    .pad(dipY(0.05f), dipY(0.05f), dipY(0.05f), 0);
            root.row();
        }

        visSkin.get(VisTextButton.VisTextButtonStyle.class).font = game.getAssets().fontMain;
        VisTextButton backButton = new VisTextButton(game.tu("back"));
        backButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                goingBack = false;
                game.setScreen(game.getScreenManager().mainScreen);
            }
        });

        VisTextButton bansButton = new VisTextButton(game.tu("bans"));
        bansButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                goingBack = false;
                game.setScreen(game.getScreenManager().bansScreen);
            }
        });

        VisTextButton applyButton = new VisTextButton(game.tu("apply"));
        applyButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                goingBack = false;
                game.getPreferences().putString("language", localesList.get(box.getSelectedIndex()));
                game.getAssets().initLocale();

                if (displayMode != null) {
                    game.getPreferences().putBoolean("fullscreen", displayMode.getSelectedIndex() == 1);

                    if (displayMode.getSelectedIndex() == 1) {
                        Gdx.graphics.setFullscreenMode(Gdx.graphics.getDisplayMode());
                    } else {
                        Gdx.graphics.setWindowedMode(SecretHitler.V_WIDTH, SecretHitler.V_HEIGHT);
                    }
                }

                game.getPreferences().flush();
                game.getScreenManager().dispose();
                VisUI.dispose();
                game.load();
            }
        });


        root.add(language).left().left().pad(dipY(0.05f));

        root.add(box).prefSize(dipX(5f), dipY(0.77f))
                .pad(dipY(0.05f), dipY(0.05f), dipY(0.05f), 0);
        root.row();

        root.add(bansButton).colspan(2).fillX().pad(dipY(0.05f), dipY(0.05f), 0, dipY(0.05f))
                .prefHeight(dipY(0.77f));
        root.row();

        VisTable buttonContainer = new VisTable();
        buttonContainer.left();
        root.add(buttonContainer).colspan(2).fillX();
        root.pack();

        buttonContainer.add(backButton).pad(dipY(0.05f)).expandX().fillX()
                .prefSize(buttonContainer.getWidth() / 2, dipY(0.77f));
        buttonContainer.add(applyButton).pad(dipY(0.05f)).expandX().fillX()
                .prefSize(buttonContainer.getWidth() / 2, dipY(0.77f));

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
