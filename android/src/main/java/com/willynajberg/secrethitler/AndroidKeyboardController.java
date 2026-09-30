package com.willynajberg.secrethitler;

import android.app.AlertDialog;
import android.content.Context;
import android.text.InputType;
import android.view.KeyEvent;
import android.view.Window;
import android.view.WindowManager;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.willynajberg.secrethitler.utils.IKeyboardController;

public class AndroidKeyboardController implements IKeyboardController {
    private final AndroidLauncher launcher;

    public AndroidKeyboardController(AndroidLauncher launcher) {
        this.launcher = launcher;
    }

    @Override
    public void showKeyboardText(Input.TextInputListener listener, String text, boolean password) {
        if (Gdx.input.isPeripheralAvailable(Input.Peripheral.HardwareKeyboard)) return;
        launcher.runOnUiThread(() -> {
            EditText input = new EditText(launcher);
            input.setSingleLine();
            input.setInputType(InputType.TYPE_CLASS_TEXT
                    | (password ? InputType.TYPE_TEXT_VARIATION_PASSWORD : InputType.TYPE_TEXT_VARIATION_NORMAL));
            input.setImeOptions(EditorInfo.IME_ACTION_DONE | EditorInfo.IME_FLAG_NO_EXTRACT_UI);
            input.setText(text);
            input.setSelection(input.length());
            Runnable submit = () -> {
                String value = input.getText().toString();
                Gdx.app.postRunnable(() -> listener.input(value));
            };
            AlertDialog dialog = new AlertDialog.Builder(launcher)
                    .setView(input)
                    .setPositiveButton(android.R.string.ok, (ignored, button) -> submit.run())
                    .setOnCancelListener(ignored -> Gdx.app.postRunnable(listener::canceled))
                    .create();
            input.setOnEditorActionListener((view, action, event) -> {
                if (action == EditorInfo.IME_ACTION_DONE || (event != null
                        && event.getAction() == KeyEvent.ACTION_DOWN && event.getKeyCode() == KeyEvent.KEYCODE_ENTER)) {
                    submit.run();
                    dialog.dismiss();
                    return true;
                }
                return false;
            });
            dialog.show();
            Window window = dialog.getWindow();
            if (window != null) {
                window.clearFlags(WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                        | WindowManager.LayoutParams.FLAG_ALT_FOCUSABLE_IM);
                window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_VISIBLE);
            }
            input.requestFocus();
            // Android views and input methods must run on the Android UI thread.
            input.postDelayed(() -> {
                if (!dialog.isShowing()) return;
                InputMethodManager keyboard = (InputMethodManager) launcher.getSystemService(Context.INPUT_METHOD_SERVICE);
                if (keyboard != null) keyboard.showSoftInput(input, 0);
            }, 200);
        });
    }
}