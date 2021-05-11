package com.willynajberg.secrethitler.ui;

import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.willynajberg.secrethitler.utils.Assets;

public class Pile extends Actor {
    private final TextureRegion texture;
    private final TextureRegion policyTexture;
    private final Assets assets;
    private int number = 0;
    private final int[] cardPos = {32, 57};
    private final int[] cardSize = {188, 271};

    public Pile(TextureRegion texture, Assets assets) {
        this.texture = texture;
        this.policyTexture = assets.manager.get("textures/textures.atlas", TextureAtlas.class)
                .findRegion("policy");
        this.assets = assets;
    }

    public void setNumber(int number) {
        this.number = number;
    }

    public int getNumber() {
        return number;
    }

    public int[] getCardSlot() {
        float gWidth = getWidth(), gHeight = getHeight();
        float wFactor = gWidth / (float)texture.getRegionWidth(), hFactor = gHeight
                / (float)texture.getRegionHeight();

        return new int[] {
                (int)(getX() + (cardPos[0] * wFactor)),
                (int)(getY() + (cardPos[1] * hFactor)),
                (int)(cardSize[0] * wFactor),
                (int)(cardSize[1] * hFactor)
        };
    }

    @Override
    public void draw(Batch batch, float parentAlpha) {
        super.draw(batch, parentAlpha);
        batch.draw(texture, getX(), getY(), getWidth(), getHeight());

        assets.fontRoboto.draw(batch, Integer.toString(number), getX(), getY() + getWidth() * 0.08f);

        float gWidth = getWidth(), gHeight = getHeight();
        float wFactor = gWidth / (float)texture.getRegionWidth(), hFactor = gHeight
                / (float)texture.getRegionHeight();

        if (number > 0) {
            batch.draw(policyTexture, getX() + (cardPos[0] * wFactor), getY() + (cardPos[1] * hFactor),
                    cardSize[0] * wFactor, cardSize[1] * hFactor);
        }
    }
}
