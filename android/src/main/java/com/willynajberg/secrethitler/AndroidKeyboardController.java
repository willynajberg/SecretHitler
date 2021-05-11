package com.willynajberg.secrethitler;

import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.os.Handler;
import android.text.InputType;
import android.view.KeyEvent;
import android.view.View;
import android.view.WindowManager;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.utils.Timer;
import com.willynajberg.secrethitler.utils.IKeyboardController;

public class AndroidKeyboardController implements IKeyboardController {
    private final AndroidLauncher launcher;
    Handler handler;

    public AndroidKeyboardController(AndroidLauncher launcher) {
        this.launcher = launcher;
        handler = new Handler();
    }

    @Override
    public void showKeyboardText(final Input.TextInputListener listener, final String text, final boolean isPassword) {

        if (!Gdx.input.isPeripheralAvailable(Input.Peripheral.HardwareKeyboard)) {
            handler.post(new Runnable() {
                public void run() {
                    AlertDialog.Builder alert = new AlertDialog.Builder(launcher);
                    final EditText input = new EditText(launcher);
                    input.setImeOptions(input.getImeOptions() | EditorInfo.IME_FLAG_NO_EXTRACT_UI);
                    input.setText(text);
                    input.setImeActionLabel(launcher.getString(android.R.string.ok), KeyEvent.KEYCODE_ENTER);
                    input.setSingleLine();
                    input.setInputType(isPassword ? (android.text.InputType.TYPE_CLASS_TEXT
                            | InputType.TYPE_TEXT_VARIATION_PASSWORD) : InputType.TYPE_CLASS_TEXT);
                    alert.setView(input);
                    alert.setPositiveButton(launcher.getString(android.R.string.ok), new DialogInterface.OnClickListener() {
                        public void onClick(final DialogInterface dialog, int whichButton) {
                            Gdx.app.postRunnable(new Runnable() {
                                @Override
                                public void run() {
                                    listener.input(input.getText().toString());
                                    //dialog.dismiss();
                                }
                            });
                        }
                    });
                    alert.setOnCancelListener(new DialogInterface.OnCancelListener() {
                        @Override
                        public void onCancel(DialogInterface arg0) {
                            Gdx.app.postRunnable(new Runnable() {
                                @Override
                                public void run() {
                                    listener.canceled();
                                }
                            });
                        }
                    });

                    final AlertDialog alertDialog = alert.create();
                    alertDialog.getWindow().clearFlags(WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE | WindowManager.LayoutParams.FLAG_ALT_FOCUSABLE_IM);
                    alertDialog.getWindow().setSoftInputMode(
                            WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_VISIBLE);
                    alertDialog.show();

                    input.setOnKeyListener(new View.OnKeyListener() {
                        public boolean onKey(View v, int keyCode, KeyEvent event) {
                            if ((event.getAction() == KeyEvent.ACTION_DOWN) &&
                                    (keyCode == KeyEvent.KEYCODE_ENTER)) {
                                listener.input(input.getText().toString());
                                alertDialog.dismiss();
                                return true;
                            }
                            return false;
                        }
                    });

                    input.setFocusable(true);
                    input.setFocusableInTouchMode(true);
                    input.requestFocus();

                    Timer.schedule(new Timer.Task() {
                        public void run() {
                            InputMethodManager inputManager = (InputMethodManager) launcher.getSystemService(Context.INPUT_METHOD_SERVICE);
                            inputManager.showSoftInput(input, 0);
                        }
                    }, 0.2f);
                }
            });
        }
    }
}
