package com.willynajberg.secrethitler.ui;

import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.utils.Timer;
import com.kotcrab.vis.ui.widget.VisImage;
import com.kotcrab.vis.ui.widget.VisLabel;
import com.kotcrab.vis.ui.widget.VisTable;
import com.willynajberg.secrethitler.SecretHitler;
import com.willynajberg.secrethitler.game.Player;
import com.willynajberg.secrethitler.screens.GameScreen;

public class PlayerTable extends VisTable {
    public Player ply;
    private final PlayerImage image;
    private final VisLabel name;
    private VisImage vote;
    private final GameScreen parent;
    public int id;

    public PlayerTable(Player ply, GameScreen parent) {
        this.ply = ply;
        this.parent = parent;

        id = ply.getId();
        Skin skin = parent.visSkin;

        image = new PlayerImage(ply, parent.textures);
        this.add(image).prefSize(parent.dipY(1.35f)).pad(parent.dipY(0.05f));

        this.pack();

        skin.get(Label.LabelStyle.class).font = parent.game.getAssets().fontRoboto;
        GlyphLayout glyph = new GlyphLayout(parent.game.getAssets().fontRoboto, ply.name);

        String name2 = ply.name;

        while (glyph.width > (this.getWidth() + parent.dipX(2f))) {
            String subs = name2.substring(0, name2.length() - 1);
            glyph.setText(parent.game.getAssets().fontRoboto, subs);
            name2 = subs;
        }

        name = new VisLabel(!name2.equals(ply.name) ? name2 + "..." : name2);

        this.row();
        this.add(name);

        this.pack();
    }

    public void revealVote() {
        if (ply.isDead) return;

        TextureRegion voteTex = parent.textures.findRegion("vote");
        final float x = this.getParent().getParent().getX() + this.getX() + parent.dipY(0.05f),
                y = this.getParent().getParent().getY() + this.getY(),
                width = this.image.getWidth() - parent.dipY(0.1f),
                height = width * ((float)voteTex.getRegionHeight() / (float)voteTex.getRegionWidth());

        if (ply.vote)
            vote = new VisImage(parent.textures.findRegion("ja"));
        else
            vote = new VisImage(parent.textures.findRegion("nein"));

        vote.setSize(width, height);
        vote.setPosition(x + (this.image.getWidth() / 2) - (width / 2), y);
        parent.stage.addActor(vote);

        vote.addAction(Actions.sequence(Actions.alpha(0), Actions.parallel(Actions.alpha(1, 0.3f),
                Actions.moveBy(0, -height - (parent.dipY(0.1f)), 0.75f, Interpolation.pow4Out))));
        vote.addAction(Actions.delay(4.5f, Actions.fadeOut(0.3f)));
        Timer.schedule(new Timer.Task() {
            @Override
            public void run() {
                vote.remove();
            }
        }, 5f);
    }

    public void revealRole() {
        TextureRegion roleTex;

        switch (ply.roleId) {
            case SecretHitler.ROLE_LIBERAL:
                roleTex = parent.textures.findRegion("liberal-r");
                break;
            case SecretHitler.ROLE_FASCIST:
                roleTex = parent.textures.findRegion("fascist-r");
                break;
            case SecretHitler.ROLE_HITLER:
                roleTex = parent.textures.findRegion("sh-r");
                break;
            default:
                return;
        }

        final float x = this.getParent().getParent().getX() + this.getX() + this.image.getX() + parent.dipY(0.05f),
                y = this.getParent().getParent().getY() + this.getY(),
                width = this.image.getWidth() - parent.dipY(0.1f),
                height = width * ((float)roleTex.getRegionHeight() / (float)roleTex.getRegionWidth());

        final Image role = new Image(roleTex);
        role.setSize(width, height);
        role.setPosition(x + (this.image.getWidth() / 2) - (width / 2), y);
        parent.stage.addActor(role);

        role.addAction(Actions.sequence(Actions.alpha(0), Actions.parallel(Actions.alpha(1, 0.3f),
                Actions.moveBy(0, -height - (parent.dipY(0.1f)), 0.75f, Interpolation.pow4Out))));
        role.addAction(Actions.delay(4.5f, Actions.fadeOut(0.3f)));
        Timer.schedule(new Timer.Task() {
            @Override
            public void run() {
                role.remove();
            }
        }, 5f);
    }
}

