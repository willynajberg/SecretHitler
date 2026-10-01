package com.willynajberg.secrethitler.utils;

import com.badlogic.gdx.Application;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Window;
import com.kotcrab.vis.ui.VisUI;
import com.kotcrab.vis.ui.util.dialog.ConfirmDialogListener;
import com.kotcrab.vis.ui.util.dialog.Dialogs;
import com.kotcrab.vis.ui.widget.VisDialog;
import com.kotcrab.vis.ui.widget.VisTextButton;
import com.willynajberg.secrethitler.SecretHitler;

/** Dialog sizing for touch screens, without changing desktop skin defaults. */
public final class GameDialogs {
    private GameDialogs() {}

    // Fit the compact landscape layout even when Android reports a high density.
    public static float androidScale() {
        return Math.min(Gdx.graphics.getDensity(), Gdx.graphics.getHeight() / 400f);
    }

    public static <T> VisDialog showConfirmDialog(SecretHitler game, Stage stage, String title,
            String text, String[] buttons, T[] values, ConfirmDialogListener<T> listener) {
        if (Gdx.app.getType() != Application.ApplicationType.Android)
            return Dialogs.showConfirmDialog(stage, title, text, buttons, values, listener);

        VisDialog dialog = create(game, stage, title, listener);
        dialog.text(text);
        addButtons(game, dialog, buttons, values);
        return dialog.show(stage);
    }

    public static VisDialog showOKDialog(SecretHitler game, Stage stage, String title, String text) {
        if (Gdx.app.getType() != Application.ApplicationType.Android)
            return Dialogs.showOKDialog(stage, title, text);
        VisDialog dialog = create(game, stage, title, value -> {});
        dialog.text(text);
        addButtons(game, dialog, new String[]{"OK"}, new Object[]{null});
        return dialog.show(stage);
    }

    private static <T> VisDialog create(SecretHitler game, Stage stage, String title,
            ConfirmDialogListener<T> listener) {
        float density = androidScale();
        Window.WindowStyle style = new Window.WindowStyle(VisUI.getSkin().get(Window.WindowStyle.class));
        style.titleFont = game.getAssets().fontDialog;
        Label.LabelStyle labelStyle = new Label.LabelStyle(VisUI.getSkin().get(Label.LabelStyle.class));
        labelStyle.font = game.getAssets().fontDialog;
        VisDialog dialog = new VisDialog(title, style) {
            @Override
            @SuppressWarnings("unchecked")
            protected void result(Object value) { listener.result((T) value); }

            @Override
            public VisDialog text(String message) {
                Label label = new Label(message, labelStyle);
                label.setWrap(true);
                getContentTable().add(label).width(Math.min(300f * density,
                        stage.getWidth() * .65f - 24f * density))
                        .pad(4f * density, 8f * density, 4f * density, 0);
                return this;
            }
        };
        dialog.getContentTable().pad(4f * density);
        dialog.getButtonsTable().pad(4f * density);
        // The skin's fixed title strip was too short for the larger font.
        dialog.padTop(dialog.getTitleLabel().getPrefHeight() + 12f * density);
        dialog.getTitleTable().pad(4f * density, 10f * density, 4f * density, 10f * density);
        dialog.getTitleLabel().setAlignment(com.badlogic.gdx.utils.Align.center);
        dialog.getTitleLabel().setEllipsis(true);
        return dialog;
    }

    private static void addButtons(SecretHitler game, VisDialog dialog, String[] labels, Object[] values) {
        float density = androidScale();
        VisTextButton.VisTextButtonStyle style = new VisTextButton.VisTextButtonStyle(
                VisUI.getSkin().get(VisTextButton.VisTextButtonStyle.class));
        style.font = game.getAssets().fontDialog;
        for (int i = 0; i < labels.length; i++) {
            if (i > 0 && i % 2 == 0) dialog.getButtonsTable().row();
            VisTextButton button = new VisTextButton(labels[i], style);
            button.getLabel().setWrap(true);
            button.pad(4f * density, 10f * density, 4f * density, 10f * density);
            dialog.button(button, values[i]);
            float availableWidth = Math.min(300f * density, Gdx.graphics.getWidth() * .65f - 24f * density);
            float buttonWidth = availableWidth / Math.min(2, labels.length) - 8f * density;
            dialog.getButtonsTable().getCell(button).width(buttonWidth)
                    .minHeight(48f * density).pad(4f * density);
        }
    }
}
