package com.willynajberg.secrethitler.utils;

import com.badlogic.gdx.Input;

public interface IKeyboardController {
    void showKeyboardText(final Input.TextInputListener listener, final String text, final boolean isPassword);
}
