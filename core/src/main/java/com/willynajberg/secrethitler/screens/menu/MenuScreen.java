package com.willynajberg.secrethitler.screens.menu;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.Application;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.kotcrab.vis.ui.widget.VisImage;
import com.kotcrab.vis.ui.widget.VisTextButton;
import com.willynajberg.secrethitler.SecretHitler;
import com.willynajberg.secrethitler.screens.SecretHitlerScreen;

public abstract class MenuScreen extends SecretHitlerScreen {
    protected VisImage bg;

    public MenuScreen(SecretHitler game) {
        super(game);
    }

    protected VisTextButton menuButton(String text) {
        // Each button retains its font when another screen changes the default style.
        VisTextButton.VisTextButtonStyle style = new VisTextButton.VisTextButtonStyle(
                visSkin.get(VisTextButton.VisTextButtonStyle.class));
        if (Gdx.app.getType() != Application.ApplicationType.Android)
            return new VisTextButton(text, style);

        float minimumHeight = dipY(style.font == game.getAssets().fontMainBig ? 1.65f : 1.05f);
        VisTextButton button = new VisTextButton(text, style) {
            @Override
            public float getMinHeight() { return Math.max(super.getMinHeight(), minimumHeight); }

            @Override
            public float getMinWidth() { return Math.max(super.getMinWidth(), dipX(4.2f)); }
        };
        button.getLabel().setFontScale(1.15f);
        return button;
    }

    @Override
    public void beforeRoot() {
        TextureRegion bgTex = textures.findRegion("background");

        bg = new VisImage(bgTex);
        bg.setWidth((float)bgTex.getRegionWidth() * (scrW / SecretHitler.V_WIDTH));
        bg.setHeight(bg.getWidth() * ((float) bgTex.getRegionHeight() / (float) bgTex.getRegionWidth()));
        bg.setPosition(scrW / 2 - bg.getWidth() / 2, scrH / 2 - bg.getHeight() / 2);
        bg.setColor(new Color(1f, 1f, 1f, 0.08f));
        stage.addActor(bg);
    }
}
