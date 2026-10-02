package com.willynajberg.secrethitler;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Preferences;
import com.badlogic.gdx.Screen;
import com.willynajberg.secrethitler.screens.GameScreen;
import java.util.function.Consumer;
import com.badlogic.gdx.utils.Timer;
import com.esotericsoftware.minlog.Log;
import com.kotcrab.vis.ui.VisUI;
import com.willynajberg.secrethitler.game.LogicHandler;
import com.willynajberg.secrethitler.game.Player;
import com.willynajberg.secrethitler.net.SecretHitlerClient;
import com.willynajberg.secrethitler.net.SecretHitlerServer;
import com.willynajberg.secrethitler.net.RelayTokens;
import com.willynajberg.secrethitler.screens.ScreenManager;
import com.willynajberg.secrethitler.screens.SplashScreen;
import com.willynajberg.secrethitler.utils.Assets;
import com.willynajberg.secrethitler.utils.IKeyboardController;

/** {@link com.badlogic.gdx.ApplicationListener} implementation shared by all platforms. */
public class SecretHitler extends Game {
	public static final int V_WIDTH = 1280, V_HEIGHT = 720;
	public static final int NET_PORT_TCP = 46730, NET_PORT_UDP = 46730;
	public static final String RELAY_HOST = readRelaySetting("relay-host.txt");
	public static final int RELAY_PORT = Integer.parseInt(readRelaySetting("relay-port.txt"));
	public static final String PREFS_NAME = "secretHitlerPrefs";

	private static String readRelaySetting(String name) {
		try (var input = SecretHitler.class.getResourceAsStream("/" + name)) {
			if (input == null) throw new java.io.IOException("Missing " + name);
			return new String(input.readAllBytes(), java.nio.charset.StandardCharsets.UTF_8).trim();
		} catch (java.io.IOException e) {
			throw new ExceptionInInitializerError(e);
		}
	}

	public static final byte ROLE_LIBERAL = 0;
	public static final byte ROLE_FASCIST = 1;
	public static final byte ROLE_HITLER = 2;

	public static final byte LIBERAL_PARTY = 0;
	public static final byte FASCIST_PARTY = 1;

	public static final byte LIBERAL_POLICY = 0;
	public static final byte FASCIST_POLICY = 1;

	private SecretHitlerClient client;
	private SecretHitlerServer server;

	private Assets assets;
	private String version;
	private Preferences preferences;
	private RelayTokens relayTokens;
	private ScreenManager screenManager;
	private LogicHandler logicHandler;
	private Thread renderThread;
	private final IKeyboardController keyboardController;
	private final Consumer<Boolean> screenAwake;

	public int localPlayerId;

	public SecretHitler(final IKeyboardController keyboardController) {
		this(keyboardController, awake -> {});
	}

	public SecretHitler(final IKeyboardController keyboardController, Consumer<Boolean> screenAwake) {
		Log.set(Log.LEVEL_NONE);
		this.keyboardController = keyboardController;
		this.screenAwake = screenAwake;
	}

	@Override
	public void setScreen(Screen screen) {
		super.setScreen(screen);
		screenAwake.accept(screen instanceof GameScreen);
	}

	@Override
	public void create() {
		version = Gdx.files.classpath("version.txt").readString("UTF-8").trim();
		renderThread = Thread.currentThread();
		assets = new Assets(this);
		preferences = Gdx.app.getPreferences(PREFS_NAME);
		relayTokens = new RelayTokens(preferences);
		screenManager = new ScreenManager(this);

		Gdx.app.postRunnable(() -> {
			if (preferences.getBoolean("fullscreen", false)) {
				Gdx.graphics.setFullscreenMode(Gdx.graphics.getDisplayMode());
			}
		});

		Gdx.app.postRunnable(this::load);
	}

	public void load() {
		final SecretHitler game = this;
		Timer.schedule(new Timer.Task() {
			@Override
			public void run() {
				game.setScreen(new SplashScreen(game));
			}
		}, 0.05f);
	}

	public void init() {
		screenManager.init();
		logicHandler = new LogicHandler(this);
		client = new SecretHitlerClient(this);

		setScreen(screenManager.mainScreen);
	}

	public void startServer(String name, String password, int numPlayers, boolean isLocal) {
		server = new SecretHitlerServer(this, name, password, numPlayers, isLocal);
	}

	public void disconnect() {
		client.getClient().close();
		if (server != null) {
			server.close();
			server = null;
		}
	}

	public void addChatMessage(final Player player, final String msg) {
		runOnRenderThread(() -> screenManager.gameScreen.addChatMessage(player, msg));
	}

	public void throwError(String error) {
		runOnRenderThread(() -> screenManager.statusScreen.throwError(t(error)));
	}

	public void runOnRenderThread(Runnable action) {
		if (Thread.currentThread() == renderThread) action.run();
		else Gdx.app.postRunnable(action);
	}

	public void reloadScreens() {
		setScreen(null);
		screenManager.dispose();
		screenManager.init();
		setScreen(screenManager.mainScreen);
	}

	public Assets getAssets() {
		return assets;
	}

	public String getVersion() { return version; }

	public String t(String key) {
		return assets.getLocale().get(key) != null ? assets.getLocale().get(key) : key;
	}

	public String tu(String key) {
		return t(key).toUpperCase();
	}

	public String f(String key, Object[] params) {
		return assets.getLocale().format(key, params);
	}

	public String f(String key, String... params) {
		return assets.getLocale().format(key, (Object[]) params);
	}

	public Preferences getPreferences() {
		return preferences;
	}

	public String getRelayToken() { return relayTokens.get(RELAY_HOST, RELAY_PORT); }

	public void saveRelayToken(String token) { relayTokens.save(RELAY_HOST, RELAY_PORT, token); }

	public ScreenManager getScreenManager() {
		return screenManager;
	}

	public IKeyboardController getKeyboardController() {
		return keyboardController;
	}

	public SecretHitlerClient getClient() {
		return client;
	}

	public SecretHitlerServer getServer() { return server; }

	public LogicHandler getLogicHandler() {
		return logicHandler;
	}

	public Player getLocalPlayer() {
		return logicHandler.getPlayers().get(localPlayerId);
	}

	@Override
	public void dispose() {
		screenAwake.accept(false);
		super.dispose();
		if (client != null) client.dispose();
		if (server != null) server.close();
		screenManager.dispose();
		VisUI.dispose();
		assets.dispose();
	}
}
