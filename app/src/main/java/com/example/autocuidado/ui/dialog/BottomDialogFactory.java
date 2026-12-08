package com.example.autocuidado.ui.dialog;

import android.app.Dialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.animation.AnimationUtils;

import androidx.annotation.IdRes;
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
            window.setLayout(ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);

            window.setWindowAnimations(
                    R.style.DialogAnimator
            );
        }

        return dialog;
    }

    public static Dialog create(Context context, @LayoutRes int layout,
                                @IdRes int folhaId, @IdRes int alcaId) {
        Dialog dialog = create(context, layout);
        configurarArraste(dialog, dialog.findViewById(folhaId), dialog.findViewById(alcaId));
        return dialog;
    }

    public static Dialog create(Context context, @LayoutRes int layout,
                                @IdRes int folhaId, @IdRes int alcaId, @IdRes int conteudoId) {
        Dialog dialog = create(context, layout, folhaId, alcaId);
        View conteudo = dialog.findViewById(conteudoId);
        conteudo.startAnimation(AnimationUtils.loadAnimation(
                conteudo.getContext(), R.anim.revelar_conteudo_dialog));
        return dialog;
    }

    private static void configurarArraste(Dialog dialog, View folha, View alca) {
        alca.setOnTouchListener(new View.OnTouchListener() {
            private float inicioY;

            @Override
            public boolean onTouch(View view, MotionEvent evento) {
                switch (evento.getActionMasked()) {
                    case MotionEvent.ACTION_DOWN:
                        folha.animate().cancel();
                        inicioY = evento.getRawY() - folha.getTranslationY();
                        view.getParent().requestDisallowInterceptTouchEvent(true);
                        return true;
                    case MotionEvent.ACTION_MOVE:
                        folha.setTranslationY(Math.max(0f, evento.getRawY() - inicioY));
                        return true;
                    case MotionEvent.ACTION_UP:
                        if (folha.getTranslationY() >= folha.getHeight() / 4f) {
                            folha.animate().translationY(folha.getHeight()).setDuration(160)
                                    .withEndAction(() -> {
                                        Window janela = dialog.getWindow();
                                        if (janela != null) {
                                            janela.setWindowAnimations(0);
                                        }
                                        dialog.dismiss();
                                    }).start();
                            return true;
                        }
                        folha.animate().translationY(0f).setDuration(160).start();
                        return true;
                    case MotionEvent.ACTION_CANCEL:
                        folha.animate().translationY(0f).setDuration(160).start();
                        return true;
                    default:
                        return false;
                }
            }
        });
    }
}
