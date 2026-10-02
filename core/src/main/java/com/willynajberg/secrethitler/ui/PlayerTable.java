package com.willynajberg.secrethitler.ui;

import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.Layout;
import com.badlogic.gdx.utils.Align;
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
    private final GameScreen parent;
    public int id;

    public PlayerTable(Player ply, GameScreen parent) {
        this.ply = ply;
        this.parent = parent;

        id = ply.getId();
        Skin skin = parent.visSkin;

        image = new PlayerImage(ply, parent.textures);
        this.add(image).prefSize(parent.dipY(1.35f)).pad(parent.dipY(0.05f));

        skin.get(Label.LabelStyle.class).font = parent.game.getAssets().fontRoboto;
        int end = ply.name.offsetByCodePoints(0, Math.min(16,
                ply.name.codePointCount(0, ply.name.length())));
        name = new VisLabel(ply.name.substring(0, end) + (end < ply.name.length() ? "..." : ""));
        name.setEllipsis(true);
        name.setAlignment(Align.center);

        this.row();
        this.add(name).width(name.getPrefWidth());

        this.pack();
    }

    public void setNameWidth(float available) {
        getCell(name).width(Math.min(name.getPrefWidth(), Math.max(0, available)));
        pack();
    }

    public void revealVote() {
        if (ply.isDead) return;

        showCard(parent.textures.findRegion(ply.vote ? "ja" : "nein"));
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

        showCard(roleTex);
    }

    private void showCard(TextureRegion texture) {
        Actor container = this;
        while (container.getParent() != null && container.getParent() != parent.stage.getRoot()) {
            container = container.getParent();
        }
        if (container instanceof Layout layout) layout.validate();
        validate();
        Vector2 position = image.localToStageCoordinates(new Vector2(image.getWidth() / 2, 0));
        position.y = localToStageCoordinates(new Vector2()).y;
        float width = image.getWidth() - parent.dipY(0.1f);
        float height = width * texture.getRegionHeight() / texture.getRegionWidth();
        Image card = new VisImage(texture);
        card.setSize(width, height);
        card.setPosition(position.x - width / 2, position.y);
        parent.stage.addActor(card);

        card.addAction(Actions.sequence(Actions.alpha(0), Actions.parallel(Actions.fadeIn(0.3f),
                Actions.moveBy(0, -height - parent.dipY(0.1f), 0.75f, Interpolation.pow4Out))));
        card.addAction(Actions.sequence(Actions.delay(4.5f), Actions.fadeOut(0.3f),
                Actions.delay(0.2f), Actions.removeActor()));
    }
}
