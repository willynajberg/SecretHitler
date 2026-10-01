package com.willynajberg.secrethitler.utils;

import com.badlogic.gdx.Application;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.utils.I18NBundle;
import com.badlogic.gdx.Version;
import com.kotcrab.vis.ui.VisUI;
import com.willynajberg.secrethitler.SecretHitler;

import java.util.Locale;

public class Assets {
    public static final String POLISH_CHARS = "ąĄćĆęĘłŁńŃśŚźŹżŻ";

    private final SecretHitler game;
    public final AssetManager manager;

    public BitmapFont fontMain, fontMainSmall, fontMainBig, fontMainMedium, fontCourier,
            fontRoboto, fontCourier2, fontRobotoSelectBox, fontDialog;

    private I18NBundle locale;

    public Assets(SecretHitler game) {
        this.game = game;
        manager = new AssetManager();
    }

    public void load() {
        manager.load("textures/textures.atlas", TextureAtlas.class);
        manager.load("textures/lib-board.png", Texture.class);
        manager.load("textures/fas-board-1.png", Texture.class);
        manager.load("textures/fas-board-2.png", Texture.class);
        manager.load("textures/fas-board-3.png", Texture.class);
        for (String language : new String[] {"es", "pl"}) {
            for (String name : new String[] {"cards.atlas", "background.png", "lib-board.png", "fas-board-1.png",
                    "fas-board-2.png", "fas-board-3.png"}) {
                String path = "textures/" + language + "/" + name;
                if (Gdx.files.internal(path).exists()) {
                    if (name.endsWith(".atlas")) manager.load(path, TextureAtlas.class);
                    else manager.load(path, Texture.class);
                }
            }
        }
        manager.load("ui/visui/uiskin.json", Skin.class);
        manager.load("ui/main/uiskin.json", Skin.class);

        manager.load("sounds/ding.mp3", Sound.class);
        manager.load("sounds/ding2.mp3", Sound.class);
        manager.load("sounds/type.wav", Sound.class);

        // VisUI 1.5.9 checks for exactly 1.14.1; allow the 1.14.2 patch release.
        // Keep the warning enabled for other libGDX versions.
        VisUI.setSkipGdxVersionCheck("1.14.2".equals(Version.VERSION));
        VisUI.load(Gdx.files.internal("ui/visui/tinted/x1/tinted.json"));

        loadFonts();
        initLocale();
    }

    public void initLocale() {
        String lang = game.getPreferences().getString("language");

        if (lang != null && Gdx.files.internal("locales/locale_" + lang + ".properties").exists()) {
            locale = I18NBundle.createBundle(Gdx.files.internal("locales/locale"), new Locale(lang));
        } else {
            locale = I18NBundle.createBundle(Gdx.files.internal("locales/locale"));
        }
    }

    public int dp(float size) {
        return (int) (size * Gdx.graphics.getDensity() *
                ((Gdx.graphics.getHeight() / Gdx.graphics.getPpcY()) / 13f));
    }

    public void loadFonts() {
        FreeTypeFontGenerator gen = new FreeTypeFontGenerator(Gdx.files.internal("secularone.ttf"));
        FreeTypeFontGenerator.FreeTypeFontParameter params = new FreeTypeFontGenerator.FreeTypeFontParameter();

        params.characters += POLISH_CHARS;
        params.size = dp(24f);
        params.shadowColor = new Color(0.1f, 0.1f, 0.1f, 1f);
        params.shadowOffsetX = 1;
        params.shadowOffsetY = 1;
        params.color = new Color(0.9f, 0.9f, 0.9f, 1);
        fontMain = gen.generateFont(params);

        params.size = dp(18f);
        fontMainSmall = gen.generateFont(params);

        params.size = dp(22f);
        fontMainMedium = gen.generateFont(params);

        params.size = dp(32f);
        fontMainBig = gen.generateFont(params);

        gen.dispose();
        gen = new FreeTypeFontGenerator(Gdx.files.internal("roboto.ttf"));
        params.size = dp(17f);
        fontRoboto = gen.generateFont(params);

        // Dialog text uses physical density rather than the board's compact scale.
        params.size = Math.max(1, Math.round(16f * GameDialogs.androidScale()));
        fontDialog = gen.generateFont(params);

        if (Gdx.app.getType() == Application.ApplicationType.Android)
            params.size = dp(30f);
        else
            params.size = dp(28f);
        params.color = new Color(0.9f, 0.9f, 0.9f, 1);
        params.shadowColor = new Color(0.1f, 0.1f, 0.1f, 1f);
        params.shadowOffsetX = 1;
        params.shadowOffsetY = 1;
        fontRobotoSelectBox = gen.generateFont(params);

        gen.dispose();
        gen = new FreeTypeFontGenerator(Gdx.files.internal("courierprime.ttf"));
        params.size = dp(16f);
        params.shadowColor = null;
        params.shadowOffsetX = 0;
        params.shadowOffsetY = 0;
        params.color = new Color(0.1f, 0.1f, 0.1f, 1);
        fontCourier = gen.generateFont(params);

        gen.dispose();
        gen = new FreeTypeFontGenerator(Gdx.files.internal("courierprime-italic.ttf"));
        fontCourier2 = gen.generateFont(params);
        gen.dispose();
    }

    public I18NBundle getLocale() {
        return locale;
    }

    public String texturePath(String name) {
        String path = "textures/" + locale.getLocale().getLanguage() + "/" + name;
        return Gdx.files.internal(path).exists() ? path : "textures/" + name;
    }

    public TextureAtlas getTextures() {
        TextureAtlas original = manager.get("textures/textures.atlas", TextureAtlas.class);
        String path = texturePath("cards.atlas");
        if (!manager.isLoaded(path)) return original;

        TextureAtlas translated = manager.get(path, TextureAtlas.class);
        String backgroundPath = texturePath("background.png");
        if (translated.findRegion("background") == null && manager.isLoaded(backgroundPath)) {
            Texture background = manager.get(backgroundPath, Texture.class);
            background.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
            TextureAtlas.AtlasRegion region = new TextureAtlas.AtlasRegion(background, 0, 0,
                    background.getWidth(), background.getHeight());
            region.name = "background";
            translated.getRegions().add(region);
        }
        // Share unchanged regions; their textures remain owned by the original atlas.
        for (TextureAtlas.AtlasRegion region : original.getRegions()) {
            if (translated.findRegion(region.name) == null) {
                translated.getRegions().add(new TextureAtlas.AtlasRegion(region));
            }
        }
        return translated;
    }

    public void dispose() {
        manager.dispose();
        for (BitmapFont font : new BitmapFont[] {fontMain, fontMainSmall, fontMainBig,
                fontMainMedium, fontCourier, fontRoboto, fontCourier2, fontRobotoSelectBox, fontDialog}) {
            if (font != null) font.dispose();
        }
    }
}
