package com.willynajberg.secrethitler.lwjgl3;

import com.badlogic.gdx.Input;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Application;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration;
import com.willynajberg.secrethitler.SecretHitler;
import com.willynajberg.secrethitler.utils.IKeyboardController;

/** Launches the desktop (LWJGL3) application. */
public class Lwjgl3Launcher {
	public static void main(String[] args) {
		createApplication();
		System.exit(0);
	}

	private static Lwjgl3Application createApplication() {
		return new Lwjgl3Application(new SecretHitler(new IKeyboardController() {
			@Override
			public void showKeyboardText(final Input.TextInputListener listener, final String text, final boolean isPassword) {}
		}), getDefaultConfiguration());
	}

	private static Lwjgl3ApplicationConfiguration getDefaultConfiguration() {
		Lwjgl3ApplicationConfiguration configuration = new Lwjgl3ApplicationConfiguration();
		configuration.setTitle("Secret Hitler");
		configuration.setResizable(false);
		configuration.setWindowedMode(SecretHitler.V_WIDTH, SecretHitler.V_HEIGHT);
		configuration.setWindowIcon("icons/icon128.png", "icons/icon32.png", "icons/icon16.png");
		return configuration;
	}
}