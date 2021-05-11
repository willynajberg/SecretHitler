package com.willynajberg.secrethitler.ui;

import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.Timer;
import com.kotcrab.vis.ui.widget.VisImage;
import com.willynajberg.secrethitler.SecretHitler;
import com.willynajberg.secrethitler.net.packets.ChancellorEnacted;
import com.willynajberg.secrethitler.net.packets.PresidentDiscarded;

public class PolicyButton extends VisImage {
    private final int id;
    public byte policyId;

    public PolicyButton(final SecretHitler game, final byte policyId, TextureRegion tex, int i, final int[] moveToSlot) {
        super(tex);
        this.id = i;
        this.policyId = policyId;

        addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                addAction(Actions.parallel(
                        Actions.moveTo(moveToSlot[0], moveToSlot[1], 0.75f, Interpolation.pow5Out),
                        Actions.sizeTo(moveToSlot[2], moveToSlot[3], 0.75f, Interpolation.pow5Out)));

                Timer.schedule(new Timer.Task() {
                    @Override
                    public void run() {
                        addAction(Actions.fadeOut(0.2f));
                    }
                },0.25f);

                Timer.schedule(new Timer.Task() {
                    @Override
                    public void run() {
                        remove();
                    }
                }, 0.45f);

                if (game.getLocalPlayer().isPresident) {
                    PresidentDiscarded p = new PresidentDiscarded();
                    p.id = id;
                    game.getClient().sendTCP(p);
                } else if (game.getLocalPlayer().isChancellor) {
                    ChancellorEnacted p = new ChancellorEnacted();
                    p.id = id;
                    game.getClient().sendTCP(p);

                    Timer.schedule(new Timer.Task() {
                        @Override
                        public void run() {
                            if (policyId == SecretHitler.LIBERAL_POLICY)
                                game.getScreenManager().gameScreen.libBoard.addPolicy();
                            else if (policyId == SecretHitler.FASCIST_POLICY)
                                game.getScreenManager().gameScreen.fasBoard.addPolicy();
                        }
                    }, 0.45f);
                }
            }
        });
    }

    public void movePolicyToPlayer(float x, float y) {
        addAction(Actions.parallel(Actions.moveTo(x, y, 0.75f, Interpolation.smoother),
                Actions.fadeOut(0.75f, Interpolation.smoother)));
        Timer.schedule(new Timer.Task() {
            @Override
            public void run() {
                remove();
            }
        }, 0.75f);
    }

    public void movePolicyToSlot(int[] slot) {
        addAction(Actions.parallel(Actions.moveTo(slot[0], slot[1], 0.75f, Interpolation.smoother),
                Actions.sizeTo(slot[2], slot[3], 0.75f, Interpolation.smoother)));
        Timer.schedule(new Timer.Task() {
            @Override
            public void run() {
                remove();
            }
        }, 0.75f);
    }
}
