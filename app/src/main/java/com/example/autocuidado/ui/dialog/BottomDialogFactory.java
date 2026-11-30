package com.example.autocuidado.ui.dialog;

import android.app.Dialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.view.Gravity;
import android.view.ViewGroup;
import android.view.Window;

import androidx.annotation.LayoutRes;

import com.example.autocuidado.R;

public final class BottomDialogFactory {

    private BottomDialogFactory() {}

    public static Dialog create(
            Context context,
            @LayoutRes int layout
    ) {
        Dialog dialog = new Dialog(context);

        dialog.requestWindowFeature(
                Window.FEATURE_NO_TITLE
        );

        dialog.setContentView(layout);

        Window window = dialog.getWindow();

        if (window != null) {
            window.setBackgroundDrawable(
                    new ColorDrawable(Color.TRANSPARENT)
            );

            window.setGravity(Gravity.BOTTOM);

            window.setWindowAnimations(
                    R.style.DialogAnimator
            );
        }

        dialog.setOnShowListener(d -> {
            Window w = dialog.getWindow();

            if (w != null) {
                w.setLayout(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                );
            }
        });

        return dialog;
    }
}