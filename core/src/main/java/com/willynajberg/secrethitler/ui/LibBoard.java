package com.willynajberg.secrethitler.ui;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.willynajberg.secrethitler.utils.Assets;

public class LibBoard extends Actor {
    public Texture tex;
    public TextureRegion policyTex, electionTex;
    private int policies = 0;
    private int elections = 0;
    private final int slotWidth = 128, slotHeight = 193;
    private final int[][] slotPositions = new int[][] {
            new int[] {196, 109},
            new int[] {356, 109},
            new int[] {516, 109},
            new int[] {676, 109},
            new int[] {841, 109}
    };
    private final int[][] electionsPositions = new int[][] {
            new int[] {378, 33},
            new int[] {486, 33},
            new int[] {594, 33},
            new int[] {703, 33}
    };

    public LibBoard(Assets assets, TextureAtlas textures) {
        tex = assets.manager.get(assets.texturePath("lib-board.png"), Texture.class);
        tex.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        policyTex = textures.findRegion("lib-article");
        electionTex = textures.findRegion("cross");
    }

    public void addPolicy() { policies++; }

    public void clearPolicies() { policies = 0; }

    public int[] getNextSlot() {
        float gWidth = getWidth(), gHeight = getHeight();
        float wFactor = gWidth / (float)tex.getWidth(), hFactor = gHeight / (float)tex.getHeight();

        if (policies > 4 || policies < 0) return null;

        return new int[] {
                (int)(getX() + (slotPositions[policies][0] * wFactor)),
                (int)(getY() + (slotPositions[policies][1] * hFactor)),
                (int)(slotWidth * wFactor),
                (int)(slotHeight * hFactor)
        };
    }

    public void addFailedElection() { elections++; }

    public void clearFailedElections() { elections = 0; }

    @Override
    public void draw(Batch batch, float parentAlpha) {
        super.draw(batch, parentAlpha);

        batch.setColor(1f, 1f, 1f, 1f);

        batch.draw(tex, getX(), getY(), getWidth(), getHeight());

        float gWidth = getWidth(), gHeight = getHeight();
        float wFactor = gWidth / (float)tex.getWidth(), hFactor = gHeight / (float)tex.getHeight();

        if (policies > 0) {
            for (int i = 0; i < policies; i++) {
                batch.draw(policyTex, getX() + (slotPositions[i][0] * wFactor), getY() +
                        (slotPositions[i][1] * hFactor), slotWidth * wFactor, slotHeight * hFactor);
            }
        }

        if (elections > 0) {
            for (int i = 0; i < elections; i++) {
                batch.draw(electionTex, getX() + (electionsPositions[i][0] * wFactor), getY() +
                        (electionsPositions[i][1] * hFactor), electionTex.getRegionWidth() * wFactor,
                        electionTex.getRegionHeight() * hFactor);
            }
        }
    }
}
