package com.willynajberg.secrethitler.ui;

import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.willynajberg.secrethitler.game.Player;
import com.willynajberg.secrethitler.net.Packets;

public class PlayerImage extends Actor {
    private final TextureRegion image;
    private final TextureRegion chancTex;
    private final TextureRegion presTex;
    private final TextureRegion crossTex;
    private final TextureRegion bulletRed;
    private final TextureRegion bulletStar;
    private final TextureRegion bulletKey;
    private final Player ply;
    private final Packets.Color color;

    public PlayerImage(Player ply, TextureAtlas textures) {
        this.ply = ply;
        image = textures.findRegion("user-" + ply.textureId);
        color = ply.color;
        chancTex = textures.findRegion("chancellor");
        presTex = textures.findRegion("president");
        crossTex = textures.findRegion("cross");

        bulletRed = textures.findRegion("bullet-red");
        bulletStar = textures.findRegion("bullet-star");
        bulletKey = textures.findRegion("bullet-key");
    }

    private float clamp(float val) {
        return Math.max((float) 0, Math.min((float) 1, val));
    }

    @Override
    public void draw(Batch batch, float parentAlpha) {
        super.draw(batch, parentAlpha);

        batch.setColor((ply.awaitingAction || ply.isDead || !ply.active) ? clamp(color.r - 0.15f) : color.r,
                (ply.awaitingAction || ply.isDead || !ply.active) ? clamp(color.g - 0.15f) : color.g,
                (ply.awaitingAction || ply.isDead || !ply.active) ? clamp(color.b - 0.15f) : color.b,
                (ply.awaitingAction || ply.isDead || !ply.active) ? 0.25f : 0.9f);

        batch.draw(image, getX(), getY(), getWidth(), getHeight());

        batch.setColor(1, 1, 1, 0.3f);

        if (ply.wasChancellor)
            batch.draw(chancTex, getX(), getY(), getWidth(), (float)chancTex.getRegionHeight() /
                    (float)chancTex.getRegionWidth() * getWidth());

        if (ply.wasPresident)
            batch.draw(presTex, getX(), getY(), getWidth(), (float)presTex.getRegionHeight() /
                    (float)presTex.getRegionWidth() * getWidth());

        batch.setColor(1, 1, 1, 1);

        float bWidth = getWidth() * 0.25f, bHeight = getHeight() * 0.25f;

        if (ply.roleId == 1)
            batch.draw(bulletRed, getX(), getY() + getHeight() - bHeight, bWidth, bHeight);

        if (ply.roleId == 2)
            batch.draw(bulletStar, getX(), getY() + getHeight() - bHeight, bWidth, bHeight);

        if (ply.isHost)
            batch.draw(bulletKey, getX(), getY(), bWidth, bHeight);

        if (ply.isChancellor)
            batch.draw(chancTex, getX(), getY(), getWidth(), (float)chancTex.getRegionHeight() /
                    (float)chancTex.getRegionWidth() * getWidth());

        if (ply.isPresident)
            batch.draw(presTex, getX(), getY(), getWidth(), (float)presTex.getRegionHeight() /
                    (float)presTex.getRegionWidth() * getWidth());

        if (ply.isDead)
            batch.draw(crossTex, getX(), getY(), getWidth(), (float)crossTex.getRegionHeight() /
                    (float)presTex.getRegionWidth() * getWidth());
    }
}
