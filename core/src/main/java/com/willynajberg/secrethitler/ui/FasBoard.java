package com.willynajberg.secrethitler.ui;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.willynajberg.secrethitler.utils.Assets;

public class FasBoard extends Actor {
    public Texture tex;
    public TextureRegion policyTex;
    private int policies = 0;
    private final int slotWidth = 128, slotHeight = 193;
    private final int[][] slotPositions = new int[][] {
            new int[] {118, 106},
            new int[] {278, 106},
            new int[] {438, 106},
            new int[] {598, 106},
            new int[] {758, 106},
            new int[] {923, 106}
    };

    public FasBoard(int players, Assets assets, TextureAtlas textures) {
        loadTex(players, assets);
        tex.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        policyTex = textures.findRegion("fas-article");
    }

    public void loadTex(int players, Assets assets) {
        if (players == 5 || players == 6)
            tex = assets.manager.get(assets.texturePath("fas-board-1.png"), Texture.class);
        else if (players == 7 || players == 8)
            tex = assets.manager.get(assets.texturePath("fas-board-2.png"), Texture.class);
        else if (players == 9 || players == 10)
            tex = assets.manager.get(assets.texturePath("fas-board-3.png"), Texture.class);
    }

    public void addPolicy() { policies++; }

    public void clearPolicies() { policies = 0; }

    public int[] getNextSlot() {
        float gWidth = getWidth(), gHeight = getHeight();
        float wFactor = gWidth / (float)tex.getWidth(), hFactor = gHeight / (float)tex.getHeight();

        if (policies > 5 || policies < 0) return null;

        return new int[] {
                (int)(getX() + (slotPositions[policies][0] * wFactor)),
                (int)(getY() + (slotPositions[policies][1] * hFactor)),
                (int)(slotWidth * wFactor),
                (int)(slotHeight * hFactor)
        };
    }

    @Override
    public void draw(Batch batch, float parentAlpha) {
        super.draw(batch, parentAlpha);

        batch.setColor(1f, 1f, 1f, 1f);

        if (tex != null)
            batch.draw(tex, getX(), getY(), getWidth(), getHeight());

        float gWidth = getWidth(), gHeight = getHeight();
        float wFactor = gWidth / (float)tex.getWidth(), hFactor = gHeight / (float)tex.getHeight();

        if (policies > 0) {
            for (int i = 0; i < policies; i++) {
                batch.draw(policyTex, getX() + (slotPositions[i][0] * wFactor), getY() +
                        (slotPositions[i][1] * hFactor), slotWidth * wFactor, slotHeight * hFactor);
            }
        }
    }
}
