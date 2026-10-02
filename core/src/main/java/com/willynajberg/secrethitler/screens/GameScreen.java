package com.willynajberg.secrethitler.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.ui.Container;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.ScrollPane.ScrollPaneStyle;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.Timer;
import com.kotcrab.vis.ui.util.dialog.ConfirmDialogListener;
import com.willynajberg.secrethitler.utils.GameDialogs;
import com.kotcrab.vis.ui.widget.VisDialog;
import com.kotcrab.vis.ui.widget.VisImage;
import com.kotcrab.vis.ui.widget.VisLabel;
import com.kotcrab.vis.ui.widget.VisScrollPane;
import com.kotcrab.vis.ui.widget.VisTable;
import com.kotcrab.vis.ui.widget.VisTextButton;
import com.kotcrab.vis.ui.widget.VisTextField;
import com.willynajberg.secrethitler.SecretHitler;
import com.willynajberg.secrethitler.game.Player;
import com.willynajberg.secrethitler.net.packets.CastVote;
import com.willynajberg.secrethitler.net.packets.ExamineParty;
import com.willynajberg.secrethitler.net.packets.ExecutePlayer;
import com.willynajberg.secrethitler.net.packets.GameEnded;
import com.willynajberg.secrethitler.net.packets.NewCandidateRequest;
import com.willynajberg.secrethitler.net.packets.NewChancellor;
import com.willynajberg.secrethitler.net.packets.PlayerStatsRequest;
import com.willynajberg.secrethitler.net.packets.StartGame;
import com.willynajberg.secrethitler.net.packets.VetoRequest;
import com.willynajberg.secrethitler.ui.FasBoard;
import com.willynajberg.secrethitler.ui.LibBoard;
import com.willynajberg.secrethitler.ui.PartyButton;
import com.willynajberg.secrethitler.ui.Pile;
import com.willynajberg.secrethitler.ui.PlayerTable;
import com.willynajberg.secrethitler.ui.PolicyButton;
import com.willynajberg.secrethitler.ui.SecretRoleButton;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.TreeMap;

public class GameScreen extends SecretHitlerScreen {
    private LinkedHashMap<Integer, PlayerTable> playerTables;
    public ArrayList<PolicyButton> policyButtons;

    private VisImage card;

    private VisTable dimBackground, popups, top, topLeft, topRight, boardContainer, chatBox, bottomLeft;
    private VisTable messages;
    private VisScrollPane chatScroll;
    public FasBoard fasBoard;
    public LibBoard libBoard;
    public Pile drawPile, discardPile;
    private SecretRoleButton secretRoleButton;
    private PartyButton partyButton;
    private VisTextButton startButton;
    public VisTextButton vetoButton;
    public VisImage ja, nein;
    public VisDialog statsDialog;

    public String accessKey;
    public int playerNum;

    public GameScreen(SecretHitler game) {
        super(game);
    }

    @Override
    public void beforeRoot() {}

    @Override
    public void resize(int width, int height) {
        super.resize(width, height);
        if (playerTables != null && topLeft != null) rebuildTopTable();
    }

    @Override
    public void show() {
        super.show();
        root.top();
        playerTables = new LinkedHashMap<>();

        card = new VisImage(textures.findRegion("policy"));
        card.setVisible(false);
        stage.addActor(card);

        dimBackground = new VisTable();
        dimBackground.setFillParent(true);
        dimBackground.setBackground("dim");
        dimBackground.setColor(dimBackground.getColor().r, dimBackground.getColor().g, dimBackground.getColor().b, 0);
        stage.addActor(dimBackground);

        popups = new VisTable();
        popups.setFillParent(true);
        stage.addActor(popups);

        top = new VisTable();
        top.setBackground("game-top");
        top.left();
        root.add(top).colspan(2).expandX().fillX();
        root.row();

        topLeft = new VisTable();
        topLeft.left();
        top.add(topLeft).expand().fill();

        topRight = new VisTable();
        topRight.right();
        top.add(topRight).expand().fill();

        boardContainer = new VisTable();
        root.add(boardContainer).left();

        libBoard = new LibBoard(game.getAssets(), textures);

        int boardWidth = (int) ((scrW / 2) * ((scrH / scrW) /
                ((float) SecretHitler.V_HEIGHT / (float) SecretHitler.V_WIDTH)));

        boardContainer.add(libBoard).left().prefSize(boardWidth,
                ((float)libBoard.tex.getHeight() / (float)libBoard.tex.getWidth()) * boardWidth);

        fasBoard = new FasBoard(5, game.getAssets(), textures);
        boardContainer.row();
        boardContainer.add(fasBoard).left().prefSize(boardWidth,
                ((float)fasBoard.tex.getHeight() / (float)fasBoard.tex.getWidth()) * boardWidth);

        root.pack();

        chatBox = new VisTable();
        chatBox.setBackground("chatbox-bg");
        root.add(chatBox).left().expandX().fill().maxHeight(boardContainer.getHeight());

        messages = new VisTable();
        messages.top().left();
        messages.pad(dipY(0.05f), dipY(0.05f), 0, dipY(0.05f));

        root.pack();

        ScrollPaneStyle chatStyle = new ScrollPaneStyle(visSkin.get(ScrollPaneStyle.class));
        chatStyle.background = visSkin.getDrawable("chat-rect");
        chatStyle.vScroll = visSkin.newDrawable("scroll");
        chatStyle.vScrollKnob = visSkin.newDrawable("scroll-knob-vertical");
        chatStyle.vScroll.setMinWidth(dipY(0.12f));
        chatStyle.vScrollKnob.setMinWidth(dipY(0.12f));
        chatScroll = new VisScrollPane(messages, chatStyle);
        chatScroll.setFadeScrollBars(false);
        chatScroll.setScrollingDisabled(true, false);
        chatBox.add(chatScroll).expand().fill().pad(dipY(0.1f), dipY(0.1f),
                0, dipY(0.05f));

        final VisTextField textInput = new VisTextField("");
        textInput.setMessageText(game.t("typeToChat"));

        textInput.setTextFieldListener((textField, c) -> {
            if ((c == '\r' || c == '\n')){
                game.getClient().sendChatMessage(textField.getText());
                textField.setText("");
            }
        });

        configureTextInput(textInput, false, text -> {
            game.getClient().sendChatMessage(text);
            textInput.setText("");
        });

        chatBox.row();
        chatBox.add(textInput).bottom().expandX().fillX()
                .pad(dipY(0.1f), dipY(0.1f), dipY(0.1f), dipY(0.05f))
                .prefHeight(dipY(0.75f));

        VisTable bottom = new VisTable();
        bottom.left();
        bottom.setBackground("game-bottom");

        bottomLeft = new VisTable();
        bottomLeft.left();
        VisTable bottomRight = new VisTable();
        bottomRight.right();

        bottom.add(bottomLeft).expand().fill();
        bottom.add(bottomRight).expandY().fill().pad(dipY(0.05f));

        root.row();
        root.add(bottom).bottom().expandY().colspan(2).fill();

        root.pack();

        TextureRegion drawTex = textures.findRegion("draw");
        drawPile = new Pile(drawTex, game.getAssets());
        bottomLeft.add(drawPile).pad(dipY(0.05f), dipY(0.2f), dipY(0.05f), dipY(0.05f))
                .size(dipY(2f) * ((float)drawTex.getRegionWidth() /
                        (float)drawTex.getRegionHeight()), dipY(2f));

        TextureRegion discTex = textures.findRegion("discard");
        discardPile = new Pile(discTex, game.getAssets());
        bottomLeft.add(discardPile).pad(dipY(0.05f))
                .size(dipY(2f) * ((float)discTex.getRegionWidth() /
                        (float)discTex.getRegionHeight()), dipY(2f));

        visSkin.get(Label.LabelStyle.class).font = game.getAssets().fontCourier;

        VisLabel akLabel = new VisLabel(game.tu("accessKey") + ":\n" + accessKey);
        akLabel.setAlignment(0);
        akLabel.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                if (accessKey != null) {
                    Gdx.app.getClipboard().setContents(accessKey);
                    addChatMessage(null, game.t("accessKeyCopied"));
                }
            }
        });

        Container<VisLabel> container = new Container<>(akLabel);
        container.setBackground(visSkin.getDrawable("chat-rect"));
        container.pack();
        bottomRight.add(container).expandY().fillY().pad(dipY(0.05f))
                .prefWidth(container.getWidth() + dipY(0.1f));

        visSkin.get(VisTextButton.VisTextButtonStyle.class).font = game.getAssets().fontMain;
        VisTextButton disconnect = new VisTextButton(game.tu("exit"));
        disconnect.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                visSkin.get(VisTextButton.VisTextButtonStyle.class).font = game.getAssets().fontMainMedium;
                visSkin.get(Label.LabelStyle.class).font = game.getAssets().fontRoboto;
                GameDialogs.showConfirmDialog(game, stage, game.t("disconnecting"), game.t("confirmDisconnect"),
                        new String[]{game.t("yes"), game.t("no")},
                        new Integer[]{0, 1},
                        result -> {
                            if (result == 0) {
                                game.disconnect();
                            }
                        });
            }
        });

        bottomRight.row();
        bottomRight.add(disconnect).pad(0, dipY(0.05f), dipY(0.05f), dipY(0.05f))
                .expand(false, Gdx.graphics.getDensity() > 1.5f).fill();

        root.pack();
    }

    public void showStartButton() {
        if (startButton != null) return;

        startButton = new VisTextButton(game.tu("start"));
        startButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                game.getClient().sendTCP(new StartGame());
            }
        });
        topRight.add(startButton).pad(dipY(0.05f)).expandY().fill()
                .prefWidth(dipY(0.9f));
        rebuildTopTable();
    }

    public void hideStartButton() {
        if (startButton == null) return;

        topRight.removeActor(startButton);
        startButton.remove();
        startButton = null;
        rebuildTopTable();
    }

    public void rebuildTopTable() {
        topLeft.clearChildren();
        Object[] arr = playerTables.values().toArray();
        if (arr.length == 0) return;
        float available = stage.getWidth() - topRight.getPrefWidth() - top.getPadLeft()
                - top.getPadRight() - topLeft.getPadLeft() - topLeft.getPadRight() - dipX(0.2f);
        float nameWidth = available / arr.length - dipY(0.1f);
        for (int i = 0; i < arr.length; i++) {
            ((PlayerTable) arr[i]).setNameWidth(nameWidth);
            if (i == 0) {
                topLeft.add((PlayerTable) arr[i]).pad(dipY(0.05f)).padLeft(dipX(0.2f));
            } else {
                topLeft.add((PlayerTable) arr[i]).pad(dipY(0.05f));
            }
        }
    }

    public void rebuildBottomTable() {
        float drawWidth = drawPile.getWidth(), drawHeight = drawPile.getHeight();
        float discardWidth = discardPile.getWidth(), discardHeight = discardPile.getHeight();
        float secretRoleWidth = 0, secretRoleHeight = 0, partyWidth = 0, partyHeight = 0;

        if (secretRoleButton != null) {
            secretRoleWidth = secretRoleButton.getWidth();
            secretRoleHeight = secretRoleButton.getHeight();
        }

        if (partyButton != null) {
            partyWidth = partyButton.getWidth();
            partyHeight = partyButton.getHeight();
        }

        bottomLeft.clear();
        bottomLeft.pack();

        bottomLeft.add(drawPile).pad(dipY(0.05f), dipY(0.2f), dipY(0.05f), dipY(0.05f))
                .size(drawWidth, drawHeight);

        bottomLeft.add(discardPile).pad(dipY(0.05f)).size(discardWidth, discardHeight);

        if (secretRoleButton != null) {
            bottomLeft.add(secretRoleButton).pad(dipY(0.05f), dipY(0.1f), dipY(0.05f), dipY(0.05f))
                    .size(secretRoleWidth, secretRoleHeight);
        }

        if (partyButton != null) {
            bottomLeft.add(partyButton).pad(dipY(0.05f), dipY(0.1f), dipY(0.05f), dipY(0.05f))
                    .size(partyWidth, partyHeight);
        }

        bottomLeft.pack();
    }

    public void addChatMessage(Player player, String msg) {
        if (player != null) {
            game.getAssets().manager.get("sounds/type.wav", Sound.class).play(0.15f);
        }

        visSkin.get(Label.LabelStyle.class).font = player != null ? game.getAssets().fontCourier :
                game.getAssets().fontCourier2;
        VisLabel message = new VisLabel((player != null ? player.name + ": " : "") + msg);
        message.setWrap(true);
        messages.add(message).growX().fillX().left();
        messages.row();
        schedule(new Timer.Task() {
            @Override
            public void run() {
                chatScroll.scrollTo(0, 0, 0, 0);
            }
        }, 0.05f);
    }

    public void addPlayer(Player ply) {
        final PlayerTable player = new PlayerTable(ply, this);

        playerTables.put(ply.getId(), player);

        rebuildTopTable();
        root.pack();
        game.getAssets().manager.get("sounds/ding.mp3", Sound.class).play(0.15f);

        player.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                showPlayerDialog(player.ply);
            }
        });
    }

    public void removePlayer(int id) {
        PlayerTable player = playerTables.get(id);

        if (player != null) {
            topLeft.removeActor(player);
            playerTables.remove(id);
            player.remove();
            rebuildTopTable();
        }
    }

    public void showSecretRole(byte id) {
        TextureRegion roleTex;

        switch (id) {
            case SecretHitler.ROLE_LIBERAL:
                roleTex = textures.findRegion("liberal-r");
                break;
            case SecretHitler.ROLE_FASCIST:
                roleTex = textures.findRegion("fascist-r");
                break;
            case SecretHitler.ROLE_HITLER:
                roleTex = textures.findRegion("sh-r");
                break;
            default:
                return;
        }

        final VisImage secretRole1 = new VisImage(textures.findRegion("secret-role"));
        final VisImage secretRole2 = new VisImage(roleTex);

        secretRoleButton = new SecretRoleButton(roleTex, game.getAssets());
        secretRoleButton.setVisible(false);

        bottomLeft.add(secretRoleButton).pad(dipY(0.05f), dipY(0.1f), dipY(0.05f), dipY(0.05f))
                .size(dipY(2f) * ((float)roleTex.getRegionWidth() / (float)roleTex.getRegionHeight()),
                        dipY(2f));
        bottomLeft.pack();

        popups.add(secretRole1).padRight(dipX(0.2f));
        dimBackground.addAction(Actions.alpha(0.8f, 0.5f));

        secretRole1.addAction(Actions.sequence(Actions.fadeOut(0), Actions.fadeIn(0.5f), Actions.delay(0.5f),
                Actions.parallel(Actions.sizeTo(0, secretRole1.getHeight(), 0.75f, Interpolation.pow5In),
                        Actions.moveBy(secretRole1.getWidth() / 2 - dipX(0.1f),
                                0, 0.75f, Interpolation.pow5In))));

        schedule(new Timer.Task() {
            @Override
            public void run() {
                popups.removeActor(secretRole1);
                secretRole1.remove();
                popups.add(secretRole2);
                popups.pack();
                secretRole2.addAction(Actions.sequence(Actions.sizeTo(0, secretRole2.getHeight()),
                        Actions.moveBy( secretRole2.getWidth() / 2 - dipX(0.1f), 0),
                        Actions.parallel(Actions.sizeTo(secretRole2.getWidth(),
                                secretRole2.getHeight(), 0.75f, Interpolation.pow5Out), Actions.moveBy(
                                - secretRole2.getWidth() / 2 - dipX(0.1f),
                                0, 0.75f, Interpolation.pow5Out))));
            }
        }, 1.75f);

        schedule(new Timer.Task() {
            @Override
            public void run() {
                dimBackground.addAction(Actions.alpha(0f, 0.5f));
                secretRole2.addAction(Actions.parallel(Actions.sizeTo(secretRoleButton.getWidth(), secretRoleButton.getHeight(),
                        0.75f, Interpolation.pow5Out), Actions.moveTo(secretRoleButton.getX() +
                                dipY(0.075f), secretRoleButton.getY() + dipY(0.075f),
                        0.75f, Interpolation.pow5Out)));
            }
        }, 3f);

        schedule(new Timer.Task() {
            @Override
            public void run() {
                popups.removeActor(secretRole2);
                secretRole2.remove();
                secretRoleButton.setVisible(true);
            }
        }, 3.75f);
    }

    public void showParty(byte id) {
        if (id != SecretHitler.LIBERAL_PARTY && id != SecretHitler.FASCIST_PARTY) return;

        TextureRegion partyTex = textures.findRegion((id == SecretHitler.LIBERAL_PARTY) ?
                "liberal" : "fascist");

        final VisImage party1 = new VisImage(textures.findRegion("party"));
        final VisImage party2 = new VisImage(partyTex);
        partyButton = new PartyButton(partyTex, game.getAssets());
        partyButton.setVisible(false);

        bottomLeft.add(partyButton).pad(dipY(0.05f), dipY(0.1f), dipY(0.05f), dipY(0.05f))
                .size(dipY(2f) * ((float)partyTex.getRegionWidth() /
                        (float)partyTex.getRegionHeight()), dipY(2f));
        bottomLeft.pack();

        popups.add(party1);
        popups.pack();

        party1.addAction(Actions.sequence(Actions.fadeOut(0), Actions.fadeIn(0.5f), Actions.delay(0.5f),
                Actions.parallel(Actions.sizeTo(0, party1.getHeight(), 0.75f, Interpolation.pow5In),
                        Actions.moveBy(party1.getWidth() / 2, 0, 0.75f, Interpolation.pow5In))));
        schedule(new Timer.Task() {
            @Override
            public void run() {
                party1.remove();
                popups.add(party2);
                popups.pack();
                party2.addAction(Actions.sequence(Actions.sizeTo(0, party2.getHeight()),
                        Actions.moveBy( party2.getWidth() / 2, 0),
                        Actions.parallel(Actions.sizeTo(party2.getWidth(),
                                party2.getHeight(), 0.75f, Interpolation.pow5Out),
                                Actions.moveBy(- party2.getWidth() / 2,
                                0, 0.75f, Interpolation.pow5Out))));
            }
        }, 1.75f);

        schedule(new Timer.Task() {
            @Override
            public void run() {
                party2.addAction(Actions.parallel(Actions.sizeTo(partyButton.getWidth(), partyButton.getHeight(),
                        0.75f, Interpolation.pow5Out), Actions.moveTo(partyButton.getX() + dipY(0.075f),
                        partyButton.getY() + dipY(0.075f), 0.75f, Interpolation.pow5Out)));
            }
        }, 3f);

        schedule(new Timer.Task() {
            @Override
            public void run() {
                party2.remove();
                partyButton.setVisible(true);
            }
        }, 3.75f);
    }

    public void requestChancellor() {
        for (final PlayerTable tbl : playerTables.values()) {
            tbl.clearListeners();
            tbl.addListener(new ClickListener() {
                @Override
                public void clicked(InputEvent event, float x, float y) {
                    Player ply = game.getLogicHandler().getPlayers().get(tbl.id);

                    if (ply == null || ply.getId() == game.getLocalPlayer().getId() || ply.wasChancellor || ply.isDead
                            || !ply.active) return;

                    visSkin.get(VisTextButton.VisTextButtonStyle.class).font = game.getAssets().fontMainMedium;
                    visSkin.get(Label.LabelStyle.class).font = game.getAssets().fontRoboto;
                    GameDialogs.showConfirmDialog(game, stage, game.t("confirmSelection"),
                            game.f("confirmChancellor", ply.name),
                            new String[]{game.t("confirm"), game.t("cancel")},
                            new Integer[]{0, 1},
                            result -> {
                                if (result == 0) {
                                    NewChancellor packet = new NewChancellor();
                                    packet.id = tbl.id;
                                    game.getClient().sendTCP(packet);
                                }
                            });
                }
            });
        }
    }

    public void clearPlayerTableListeners() {
        for (final PlayerTable tbl : playerTables.values()) {
            tbl.clearListeners();
            tbl.addListener(new ClickListener() {
                @Override
                public void clicked(InputEvent event, float x, float y) {
                    showPlayerDialog(tbl.ply);
                }
            });
        }
    }

    public void requestVote() {
        TextureRegion jaTex = textures.findRegion("ja");
        TextureRegion neinTex = textures.findRegion("nein");

        ja = new VisImage(jaTex);
        ja.setVisible(false);

        nein = new VisImage(neinTex);
        nein.setVisible(false);

        bottomLeft.add(ja).pad(dipY(0.05f)).size(dipY(2f) *
                ((float)jaTex.getRegionWidth() / (float)jaTex.getRegionHeight()), dipY(2f));

        bottomLeft.add(nein).pad(dipY(0.05f)).size(dipY(2f) *
                ((float)neinTex.getRegionWidth() / (float)neinTex.getRegionHeight()), dipY(2f));

        root.pack();

        ja.addListener(new ClickListener() {
            public void clicked(InputEvent event, float x, float y) {
                CastVote packet = new CastVote();
                packet.vote = true;
                game.getClient().sendTCP(packet);
            }
        });

        nein.addListener(new ClickListener() {
            public void clicked(InputEvent event, float x, float y) {
                CastVote packet = new CastVote();
                packet.vote = false;
                game.getClient().sendTCP(packet);
            }
        });

        schedule(new Timer.Task() {
            @Override
            public void run() {
                float origX = ja.getX(), origY = ja.getY();
                ja.setVisible(true);

                ja.addAction(Actions.sequence(Actions.moveTo(origX, -ja.getHeight()),
                        Actions.moveTo(origX, origY, 0.75f, Interpolation.pow5Out)));
            }
        }, 0.1f);

        schedule(new Timer.Task() {
            @Override
            public void run() {
                float origX = nein.getX(), origY = nein.getY();
                nein.setVisible(true);

                nein.addAction(Actions.sequence(Actions.moveTo(origX, -nein.getHeight()),
                        Actions.moveTo(origX, origY, 0.75f, Interpolation.pow5Out)));
            }
        }, 0.2f);
    }

    public void hideVotes(boolean firstJa) {
        if (firstJa) {
            ja.addAction(Actions.moveTo(ja.getX(), -ja.getHeight(), 0.75f, Interpolation.pow5In));
            nein.addAction(Actions.delay(0.1f,
                    Actions.moveTo(nein.getX(), -nein.getHeight(), 0.75f, Interpolation.pow5In)));
        } else {
            nein.addAction(Actions.moveTo(nein.getX(), -nein.getHeight(), 0.75f, Interpolation.pow5In));
            ja.addAction(Actions.delay(0.1f,
                    Actions.moveTo(ja.getX(), -ja.getHeight(), 0.75f, Interpolation.pow5In)));
        }

        schedule(new Timer.Task() {
            @Override
            public void run() {
                Gdx.app.postRunnable(() -> {
                    ja.remove();
                    ja = null;
                    nein.remove();
                    nein = null;

                    rebuildBottomTable();
                });
            }
        }, 0.85f);
    }

    public void revealVotes() {
        for (PlayerTable playerTable : playerTables.values()) {
            playerTable.revealVote();
        }
    }

    public void failedElection() {
        libBoard.addFailedElection();
    }

    public void clearFailedElections() {
        libBoard.clearFailedElections();
    }

    public void policiesDrawn() {
        drawPile.setNumber(drawPile.getNumber() - 3);
    }

    public void policiesGivenBack() {
        if (game.getLogicHandler().getPresident() == null) return;

        if (!card.isVisible())
            card.setVisible(true);

        int[] slot = drawPile.getCardSlot();
        card.setSize(slot[2], slot[3]);

        PlayerTable tbl = playerTables.get(game.getLogicHandler().getPresident().getId());

        float x = top.getX() + topLeft.getX() + tbl.getX() + (tbl.getWidth() / 2) - (card.getWidth() / 2);
        float y = top.getY() + topLeft.getY() + tbl.getY();

        card.setPosition(x, y);

        card.addAction(Actions.sequence(Actions.alpha(1),
                Actions.parallel(Actions.moveTo(slot[0], slot[1], 1f, Interpolation.smoother),
                        Actions.delay(0.5f, Actions.fadeOut(0.5f, Interpolation.pow5In)))));
    }

    public void drawCardTo(Player ply) {
        if (ply == null) return;

        if (!card.isVisible())
            card.setVisible(true);

        int[] slot = drawPile.getCardSlot();
        card.setPosition(slot[0], slot[1]);
        card.setSize(slot[2], slot[3]);

        PlayerTable tbl = playerTables.get(ply.getId());

        float x = top.getX() + topLeft.getX() + tbl.getX() + (tbl.getWidth() / 2) - (card.getWidth() / 2);

        card.addAction(Actions.sequence(Actions.alpha(1),
                Actions.parallel(Actions.moveTo(x, top.getY() + topLeft.getY() + tbl.getY(), 1f, Interpolation.smoother),
                        Actions.delay(0.5f, Actions.fadeOut(0.5f, Interpolation.pow5In)))));
    }

    public void showPolicies(final byte[] policies, Player ply) {
        policyButtons = new ArrayList<>();

        for (int i = 0; i < policies.length; i++) {
            TextureRegion policyTex = textures.findRegion((policies[i] == SecretHitler.LIBERAL_POLICY) ?
                    "lib-article" : "fas-article");

            final VisImage policy = new VisImage(policyTex);
            policy.setVisible(false);

            int[] slot = drawPile.getCardSlot();
            policy.setSize(slot[2], slot[3]);

            if (ply == null) {
                policy.setPosition(slot[0], slot[1]);
            } else {
                PlayerTable presTable = playerTables.get(ply.getId());
                if (presTable != null) {
                    policy.setPosition(top.getX() + topLeft.getX() + presTable.getX() + (policy.getWidth() / 2)
                            - (policy.getWidth() / 2), top.getY() + topLeft.getY() + presTable.getY());
                }
            }

            stage.addActor(policy);

            int[] boardSlot;

            if (policies[i] == 0) {
                boardSlot = libBoard.getNextSlot();
            } else {
                boardSlot = fasBoard.getNextSlot();
            }

            boardSlot[0] = (int) (boardContainer.getX() + boardSlot[0]);
            boardSlot[1] = (int) (boardContainer.getY() + boardSlot[1]);

            final PolicyButton policyButton = new PolicyButton(game, policies[i], policyTex, i,
                    (ply == null) ? discardPile.getCardSlot() : boardSlot);
            policyButton.setVisible(false);

            bottomLeft.add(policyButton).pad(dipY(0.05f)).size(dipY(2f) *
                    ((float)policyTex.getRegionWidth() / (float)policyTex.getRegionHeight()), dipY(2f));
            policyButtons.add(policyButton);
            bottomLeft.pack();

            // this is really weird but it's the only way I found to avoid strange glitches when moving the policy buttons:
            schedule(new Timer.Task() {
                @Override
                public void run() {
                    policyButton.setX(policyButton.getX());
                    policyButton.setY(policyButton.getY());
                    policyButton.setSize(policyButton.getWidth(), policyButton.getHeight());
                    policyButton.getParent().removeActor(policyButton);
                    stage.addActor(policyButton);
                }
            }, 0.05f);

            if (ply == null) {
                final PlayerTable tbl = playerTables.get(game.getLogicHandler().getChancellor().getId());
                if (tbl != null) {
                    policyButton.addListener(new ClickListener() {
                        @Override
                        public void clicked(InputEvent event, float x, float y) {
                            for (PolicyButton button : policyButtons) {
                                if (!button.equals(policyButton))
                                    button.movePolicyToPlayer(top.getX() + topLeft.getX() + tbl.getX() + (tbl.getWidth() / 2) -
                                            (policyButton.getWidth() / 2), top.getY() + topLeft.getY() + tbl.getY());

                            }
                            if (vetoButton != null) {
                                vetoButton.remove();
                                vetoButton = null;
                            }
                        }
                    });
                }
            } else {
                policyButton.addListener(new ClickListener() {
                    @Override
                    public void clicked(InputEvent event, float x, float y) {
                        for (final PolicyButton button : policyButtons) {
                            if (!button.equals(policyButton)) {
                                button.movePolicyToSlot(discardPile.getCardSlot());
                                rebuildBottomTable();
                            }
                        }
                        if (vetoButton != null) {
                            vetoButton.remove();
                            vetoButton = null;
                        }
                    }
                });
            }

            schedule(new Timer.Task() {
                @Override
                public void run() {
                    policy.setVisible(true);
                    policy.addAction(Actions.parallel(
                            Actions.moveTo(policyButton.getX(), policyButton.getY(), 0.75f, Interpolation.pow5Out),
                            Actions.sizeTo(policyButton.getWidth(), policyButton.getHeight(), 0.75f, Interpolation.pow5Out)));
                }
            }, 0.25f * (i + 1));

            schedule(new Timer.Task() {
                @Override
                public void run() {
                    policy.remove();
                    policyButton.setVisible(true);
                }
            }, (0.25f * (i + 1)) + 0.75f);
        }

        if (game.getLocalPlayer().isChancellor && game.getLogicHandler().fasPolicies >= 5) {
            visSkin.get(VisTextButton.VisTextButtonStyle.class).font = game.getAssets().fontMainSmall;

            vetoButton = new VisTextButton(game.tu("veto"));

            bottomLeft.add(vetoButton).prefSize(drawPile.getWidth(), drawPile.getHeight()).pad(dipY(0.05f));

            vetoButton.addListener(new ClickListener() {
                public void clicked(InputEvent event, float x, float y) {
                    game.getClient().sendTCP(new VetoRequest());
                }
            });
        }
    }

    public void policyEnacted(final int id, boolean fromFailedElection) {
        rebuildBottomTable();

        TextureRegion tex = textures.findRegion((id == SecretHitler.LIBERAL_POLICY) ?
                "lib-article" : "fas-article");

        final VisImage policyCard = new VisImage(tex);
        float x, y;

        if (!fromFailedElection) {
            PlayerTable tbl = playerTables.get(game.getLogicHandler().getChancellor().getId());
            x = top.getX() + topLeft.getX() + tbl.getX() + (tbl.getWidth() / 2) - (policyCard.getWidth() / 2);
            y = top.getY() + topLeft.getY() + tbl.getY();
        } else {
            int[] drawPileSlot = drawPile.getCardSlot();
            x = drawPileSlot[0];
            y = drawPileSlot[1];
        }

        int[] slot;

        if (id == 0)
            slot = libBoard.getNextSlot();
        else
            slot = fasBoard.getNextSlot();

        policyCard.setSize(slot[2], slot[3]);
        policyCard.setPosition(x, y);
        stage.addActor(policyCard);

        policyCard.addAction(Actions.parallel(Actions.moveTo(boardContainer.getX() + slot[0],
                boardContainer.getY() +slot[1], 0.75f, Interpolation.smoother)));

        schedule(new Timer.Task() {
            @Override
            public void run() {
                policyCard.remove();

                if (id == 0) {
                    libBoard.addPolicy();
                } else if (id == 1) {
                    fasBoard.addPolicy();
                }
            }
        }, 0.75f);
    }

    public void policyDiscarded() {
        discardPile.setNumber(discardPile.getNumber() + 1);
    }

    public void playerDiscarded(Player ply) {
        if (ply == null) return;

        if (!card.isVisible()) {
            card.setVisible(true);
        }

        int[] slot = discardPile.getCardSlot();
        card.setSize(slot[2], slot[3]);

        PlayerTable tbl = playerTables.get(ply.getId());

        float x = top.getX() + topLeft.getX() + tbl.getX() + (tbl.getWidth() / 2) - (card.getWidth() / 2);
        float y = top.getY() + topLeft.getY() + tbl.getY();

        card.setPosition(x, y);

        card.addAction(Actions.sequence(Actions.alpha(1),
                Actions.parallel(Actions.moveTo(slot[0], slot[1], 1f, Interpolation.smoother),
                        Actions.delay(0.5f, Actions.fadeOut(0.5f, Interpolation.pow5In)))));
    }

    public void examinePolicies(byte[] policies) {
        for (int i = policies.length - 1; i >= 0; i--) {
            TextureRegion policyTex = textures.findRegion((i == SecretHitler.LIBERAL_POLICY) ?
                    "lib-article" : "fas-article");

            final VisImage policy = new VisImage(policyTex);
            policy.setVisible(false);

            popups.add(policy).padRight(dipX(0.2f));
            dimBackground.addAction(Actions.alpha(0.8f, 0.5f));
            popups.pack();

            final int[] slot = drawPile.getCardSlot();

            schedule(new Timer.Task() {
                @Override
                public void run() {
                    policy.setVisible(true);
                    float x = policy.getX(), y = policy.getY();
                    float width = policy.getWidth(), height = policy.getHeight();
                    policy.addAction(Actions.sequence(Actions.alpha(0),
                            Actions.sizeTo(slot[2], slot[3]), Actions.moveTo(slot[0], slot[1]),
                            Actions.parallel(Actions.alpha(1, 0.35f),
                                    Actions.moveTo(x, y, 0.75f, Interpolation.smoother),
                                    Actions.sizeTo(width, height, 0.75f, Interpolation.smoother))));
                }
            }, 0.25f * (i + 1));

            schedule(new Timer.Task() {
                @Override
                public void run() {
                    policy.addAction(Actions.parallel(Actions.moveTo(slot[0], slot[1], 0.75f, Interpolation.smoother),
                            Actions.sizeTo(slot[2], slot[3], 0.75f, Interpolation.smoother),
                            Actions.delay(0.35f, Actions.fadeOut(0.4f))));
                }
            }, 5f + (0.25f * (i + 1)));

            schedule(new Timer.Task() {
                @Override
                public void run() {
                    popups.removeActor(policy);
                    policy.remove();
                    popups.pack();
                }
            }, 5.75f + (0.25f * (i + 1)));
        }
        schedule(new Timer.Task() {
            @Override
            public void run() {
                game.getLogicHandler().getPresident().awaitingAction = false;
            }
        }, 6f);

        dimBackground.addAction(Actions.delay(5f, Actions.alpha(0f, 0.5f)));
    }

    public void requestExamineParty() {
        for (final PlayerTable tbl : playerTables.values()) {
            tbl.clearListeners();
            tbl.addListener(new ClickListener() {
                @Override
                public void clicked(InputEvent event, float x, float y) {
                    Player ply = game.getLogicHandler().getPlayers().get(tbl.id);

                    if (ply == null || ply.getId() == game.getLocalPlayer().getId()) return;

                    visSkin.get(VisTextButton.VisTextButtonStyle.class).font = game.getAssets().fontMainMedium;
                    visSkin.get(Label.LabelStyle.class).font = game.getAssets().fontRoboto;
                    GameDialogs.showConfirmDialog(game, stage, game.t("confirmSelection"),
                            game.f("confirmExamine", ply.name),
                            new String[]{game.t("confirm"), game.t("cancel")},
                            new Integer[]{0, 1},
                            result -> {
                                if (result == 0) {
                                    ExamineParty packet = new ExamineParty();
                                    packet.id = tbl.id;
                                    game.getClient().sendTCP(packet);
                                }
                            });
                }
            });
        }
    }

    public void examineParty(Player ply, byte id) {
        if (id != SecretHitler.LIBERAL_PARTY && id != SecretHitler.FASCIST_PARTY) return;

        TextureRegion partyTex = textures.findRegion((id == SecretHitler.LIBERAL_PARTY) ? "liberal" : "fascist");
        PlayerTable tbl = playerTables.get(ply.getId());

        if (tbl != null) {
            final VisImage party = new VisImage(partyTex);
            popups.add(party);
            dimBackground.addAction(Actions.alpha(0.8f, 0.5f));
            popups.pack();

            final float width = tbl.getWidth() - dipY(0.1f), width2 = party.getWidth();
            final float height = width * ((float) partyTex.getRegionHeight() / (float) partyTex.getRegionWidth()),
                    height2 = party.getHeight();
            final float x = top.getX() + topLeft.getX() + tbl.getX() + (tbl.getWidth() / 2) - (width / 2), x2 = party.getX();
            final float y = top.getY() + topLeft.getY() + tbl.getY(), y2 = party.getY();

            party.addAction(Actions.sequence(Actions.alpha(0), Actions.moveTo(x, y), Actions.sizeTo(width, height),
                    Actions.parallel(Actions.alpha(1, 0.3f), Actions.moveTo(x2, y2, 0.75f, Interpolation.smoother),
                            Actions.sizeTo(width2, height2, 0.75f, Interpolation.smoother))));

            schedule(new Timer.Task() {
                @Override
                public void run() {
                    dimBackground.addAction(Actions.alpha(0f, 0.5f));
                    party.addAction(Actions.parallel(Actions.moveTo(x, y, 0.75f, Interpolation.smoother),
                            Actions.sizeTo(width, height, 0.75f, Interpolation.smoother),
                            Actions.delay(0.35f, Actions.fadeOut(0.3f))));
                }
            }, 5f);

            schedule(new Timer.Task() {
                @Override
                public void run() {
                    popups.removeActor(party);
                    party.remove();
                    popups.pack();
                }
            }, 5.75f);
        }
    }

    public void requestNewCandidate() {
        for (final PlayerTable tbl : playerTables.values()) {
            tbl.clearListeners();
            tbl.addListener(new ClickListener() {
                @Override
                public void clicked(InputEvent event, float x, float y) {
                    Player ply = game.getLogicHandler().getPlayers().get(tbl.id);

                    if (ply == null || ply.getId() == game.getLocalPlayer().getId() || ply.isDead || !ply.active) return;

                    visSkin.get(VisTextButton.VisTextButtonStyle.class).font = game.getAssets().fontMainMedium;
                    visSkin.get(Label.LabelStyle.class).font = game.getAssets().fontRoboto;
                    GameDialogs.showConfirmDialog(game, stage, game.t("confirmSelection"),
                            game.f("confirmSuccessor", ply.name),
                            new String[]{game.t("confirm"), game.t("cancel")},
                            new Integer[]{0, 1},
                            result -> {
                                if (result == 0) {
                                    NewCandidateRequest packet = new NewCandidateRequest();
                                    packet.id = tbl.id;
                                    game.getClient().sendTCP(packet);
                                }
                            });
                }
            });
        }
    }

    public void requestExecution() {
        for (final PlayerTable tbl : playerTables.values()) {
            tbl.clearListeners();
            tbl.addListener(new ClickListener() {
                @Override
                public void clicked(InputEvent event, float x, float y) {
                    Player ply = game.getLogicHandler().getPlayers().get(tbl.id);

                    if (ply == null || ply.getId() == game.getLocalPlayer().getId() || ply.isDead || !ply.active) return;

                    visSkin.get(VisTextButton.VisTextButtonStyle.class).font = game.getAssets().fontMainMedium;
                    visSkin.get(Label.LabelStyle.class).font = game.getAssets().fontRoboto;
                    GameDialogs.showConfirmDialog(game, stage, game.t("confirmSelection"),
                            game.f("confirmExecution", ply.name),
                            new String[]{game.t("confirm"), game.t("cancel")},
                            new Integer[]{0, 1},
                            result -> {
                                if (result == 0) {
                                    ExecutePlayer packet = new ExecutePlayer();
                                    packet.id = tbl.id;
                                    game.getClient().sendTCP(packet);
                                }
                            });
                }
            });
        }
    }

    public void endGame(GameEnded.GameResult gameResult) {
        switch (gameResult) {
            case FAS_WIN_POLICIES:
                for (PlayerTable playerTable : playerTables.values()) {
                    playerTable.revealRole();
                }

                addChatMessage(null, game.t("fascistsWinPolicies"));
                break;
            case LIB_WIN_POLICIES:
                for (PlayerTable playerTable : playerTables.values()) {
                    playerTable.revealRole();
                }

                addChatMessage(null, game.t("liberalsWinPolicies"));
                break;
            case LIB_WIN_KILLED:
                for (final PlayerTable playerTable : playerTables.values()) {
                    if (playerTable.ply.roleId == SecretHitler.ROLE_HITLER) {
                        playerTable.revealRole();
                    } else {
                        schedule(new Timer.Task() {
                            @Override
                            public void run() {
                                playerTable.revealRole();
                            }
                        }, 1f);
                    }
                }

                addChatMessage(null, game.t("liberalsWinKilled"));
                break;
            case FAS_WIN_ELECTED:
                for (final PlayerTable playerTable : playerTables.values()) {
                    if (playerTable.ply.roleId == SecretHitler.ROLE_HITLER) {
                        playerTable.revealRole();
                    } else {
                        schedule(new Timer.Task() {
                            @Override
                            public void run() {
                                playerTable.revealRole();
                            }
                        }, 1f);
                    }
                }

                addChatMessage(null, game.t("fascistsWinElected"));
                break;
            case PLAYER_LEFT:
                addChatMessage(null, game.t("gameEndPlayerLeft"));
                break;
            default:
        }

        schedule(new Timer.Task() {
            @Override
            public void run() {
                libBoard.clearPolicies();
                libBoard.clearFailedElections();
                drawPile.setNumber(0);
                discardPile.setNumber(0);
                fasBoard.clearPolicies();

                if (secretRoleButton != null) {
                    secretRoleButton.remove();
                    secretRoleButton = null;
                }

                if (partyButton != null) {
                    partyButton.remove();
                    partyButton = null;
                }

                rebuildBottomTable();
            }
        }, 3f);
    }

    private void showPlayerDialog(Player player) {
        TreeMap<Integer, String> options = new TreeMap<>();

        options.put(0, game.t("showStats"));

        if (game.getLocalPlayer().isHost && game.getLocalPlayer() != player) {
            if (!game.getServer().isLocal()) {
                options.put(1, game.t("ban"));
            }

            options.put(2, game.t("kick"));
        }

        options.put(3, game.t("close"));

        visSkin.get(VisTextButton.VisTextButtonStyle.class).font = game.getAssets().fontMainMedium;
        visSkin.get(Label.LabelStyle.class).font = game.getAssets().fontRoboto;
        GameDialogs.showConfirmDialog(game, stage, game.t("playerMenu"), game.f("playerMenuOf", player.name),
                options.values().toArray(new String[]{}), options.keySet().toArray(new Integer[]{}),
                result -> {
                    switch (result) {
                        case 0:
                            showPlayerStats(player);
                            break;
                        case 1:
                            visSkin.get(VisTextButton.VisTextButtonStyle.class).font = game.getAssets().fontMainMedium;
                            visSkin.get(Label.LabelStyle.class).font = game.getAssets().fontRoboto;
                            GameDialogs.showConfirmDialog(game, stage, game.t("confirm"),
                                    game.f("confirmBanPlayer", player.name),
                                    new String[]{game.t("yes"), game.t("no")},
                                    new Integer[]{0, 1},
                                    new ConfirmDialogListener<Integer>() {
                                        @Override
                                        public void result(Integer result) {
                                            if (result == 0) {
                                                game.getLogicHandler().banPlayer(player);
                                            }
                                        }
                                    });
                            break;
                        case 2:
                            visSkin.get(VisTextButton.VisTextButtonStyle.class).font = game.getAssets().fontMainMedium;
                            visSkin.get(Label.LabelStyle.class).font = game.getAssets().fontRoboto;
                            GameDialogs.showConfirmDialog(game, stage, game.t("confirm"),
                                    game.f("confirmKickPlayer", player.name),
                                    new String[]{game.t("yes"), game.t("no")},
                                    new Integer[]{0, 1},
                                    new ConfirmDialogListener<Integer>() {
                                        @Override
                                        public void result(Integer result) {
                                            if (result == 0) {
                                                game.getLogicHandler().kickPlayer(player);
                                            }
                                        }
                                    });
                            break;
                        default:
                    }
                });
    }

    public void showPlayerStats(Player player) {
        visSkin.get(VisTextButton.VisTextButtonStyle.class).font = game.getAssets().fontMainMedium;
        visSkin.get(Label.LabelStyle.class).font = game.getAssets().fontRoboto;
        statsDialog = GameDialogs.showOKDialog(game, stage, game.f("playerStatsFor", player.name), "...");

        PlayerStatsRequest p = new PlayerStatsRequest();
        p.id = player.getId();
        game.getClient().sendTCP(p);
    }

    public void parsePlayerStats(int plyGamesPlayed, int plyGamesPlayedF, int plyGamesPlayedH,
                                 int plyGamesPlayedL, int plyGamesWonF, int plyGamesWonH, int plyGamesWonL) {
        if (statsDialog != null) {
            visSkin.get(Label.LabelStyle.class).font = game.getAssets().fontRoboto;
            statsDialog.getContentTable().clearChildren();

            statsDialog.text(game.f("gamesPlayed", String.valueOf(plyGamesPlayed)));
            statsDialog.getContentTable().row();

            statsDialog.text(game.f("gamesWonFascist", String.valueOf(plyGamesWonF), String.valueOf(plyGamesPlayedF)));
            statsDialog.getContentTable().row();

            statsDialog.text(game.f("gamesWonSecretHitler", String.valueOf(plyGamesWonH), String.valueOf(plyGamesPlayedH)));
            statsDialog.getContentTable().row();

            statsDialog.text(game.f("gamesWonLiberal", String.valueOf(plyGamesWonL), String.valueOf(plyGamesPlayedL)));
            statsDialog.pack();
        }
    }
}
