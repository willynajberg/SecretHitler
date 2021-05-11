package com.willynajberg.secrethitler.ui;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.Timer;
import com.willynajberg.secrethitler.utils.Assets;

public class SecretRoleButton extends Actor {
    private final TextureRegion tex;
    private final TextureRegion roleTex;
    private boolean isHidden, canClick;

    public SecretRoleButton(TextureRegion roleTex, Assets assets) {
        tex = assets.manager.get("textures/textures.atlas", TextureAtlas.class).findRegion("secret-role");
        this.roleTex = roleTex;
        isHidden = false;
        canClick = true;

        addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                toggleHidden();
            }
        });
    }

    public void toggleHidden() {
        if (canClick) {
            canClick = false;
            addAction(Actions.parallel(Actions.sizeTo(0, getHeight(), 0.5f, Interpolation.pow5In),
                    Actions.moveBy(getWidth() / 2, 0, 0.5f, Interpolation.pow5In)));
            final float origWidth = getWidth();
            Timer.schedule(new Timer.Task() {
                @Override
                public void run() {
                    isHidden = !isHidden;
                    addAction(Actions.sequence(Actions.sizeTo(0, getHeight()),
                            Actions.moveBy(getWidth() / 2, 0),
                            Actions.parallel(Actions.sizeTo(origWidth,
                                    getHeight(), 0.5f, Interpolation.pow5Out), Actions.moveBy(-origWidth / 2,
                                    0, 0.5f, Interpolation.pow5Out))));
                }
            }, 0.5f);
            Timer.schedule(new Timer.Task() {
                @Override
                public void run() {
                    canClick = true;
                }
            }, 1f);
        }
    }

    @Override
    public void draw(Batch batch, float parentAlpha) {
        super.draw(batch, parentAlpha);

        if (isHidden)
            batch.draw(tex, getX(), getY(), getWidth(), getHeight());
        else
            batch.draw(roleTex, getX(), getY(), getWidth(), getHeight());
    }
}
