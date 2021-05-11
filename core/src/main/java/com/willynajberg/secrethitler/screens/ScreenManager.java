package com.willynajberg.secrethitler.screens;

import com.kotcrab.vis.ui.util.dialog.Dialogs;
import com.willynajberg.secrethitler.SecretHitler;
import com.willynajberg.secrethitler.screens.*;
import com.willynajberg.secrethitler.screens.menu.*;

public class ScreenManager {
    private final SecretHitler game;

    public MainScreen mainScreen;
    public PlayGameScreen playGameScreen;
    public HostGameScreen hostGameScreen;
    public FindGameScreen findGameScreen;
    public ConnectScreen connectScreen;
    public StatusScreen statusScreen;
    public StatsScreen statsScreen;
    public OptionsScreen optionsScreen;
    public BansScreen bansScreen;

    public GameScreen gameScreen;

    public ScreenManager(final SecretHitler game) {
        this.game = game;
    }

    public void init() {
        mainScreen = new MainScreen(game);
        playGameScreen = new PlayGameScreen(game);
        hostGameScreen = new HostGameScreen(game);
        findGameScreen = new FindGameScreen(game);
        connectScreen = new ConnectScreen(game);
        statusScreen = new StatusScreen(game);
        statsScreen = new StatsScreen(game);
        optionsScreen = new OptionsScreen(game);
        bansScreen = new BansScreen(game);

        gameScreen = new GameScreen(game);
    }

    public void dispose() {
        mainScreen.dispose();
        playGameScreen.dispose();
        hostGameScreen.dispose();
        findGameScreen.dispose();
        connectScreen.dispose();
        statusScreen.dispose();
        statsScreen.dispose();
        optionsScreen.dispose();
        bansScreen.dispose();

        gameScreen.dispose();
    }
}
