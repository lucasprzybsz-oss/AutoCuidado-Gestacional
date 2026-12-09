package com.example.autocuidado.ui.animation;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AccelerateInterpolator;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.LinearInterpolator;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;

import com.example.autocuidado.R;

public final class DuvidaItemAnimator {
    private static final AccelerateInterpolator SAIDA = new AccelerateInterpolator();
    private static final DecelerateInterpolator ENTRADA = new DecelerateInterpolator();

    private DuvidaItemAnimator() {}

    public static void animarConclusao(View view, Runnable aoConcluir) {
        animar(view, true, aoConcluir);
    }

    public static void animarExclusao(View view, Runnable aoConcluir) {
        animar(view, false, aoConcluir);
    }

    private static void animar(View view, boolean conclusao, Runnable aoConcluir) {
        restaurar(view);
        if (!ValueAnimator.areAnimatorsEnabled() || !view.isAttachedToWindow()
                || view.getWidth() == 0 || !(view.getParent() instanceof ViewGroup)) {
            aoConcluir.run();
            return;
        }

        ViewGroup pai = (ViewGroup) view.getParent();
        Particulas particulas = conclusao ? new Particulas(pai, view) : null;
        if (particulas != null) pai.getOverlay().add(particulas);
        float densidade = view.getResources().getDisplayMetrics().density;

        ValueAnimator animacao = ValueAnimator.ofFloat(0f, 1f);
        animacao.setDuration(conclusao ? 400 : 250);
        animacao.setInterpolator(new LinearInterpolator());
        animacao.addUpdateListener(valor -> {
            float progresso = (float) valor.getAnimatedValue();
            if (conclusao && progresso < 0.25f) {
                float escala = 1f + 0.04f * ENTRADA.getInterpolation(progresso * 4f);
                view.setScaleX(escala);
                view.setScaleY(escala);
                return;
            }

            float saida = conclusao ? (progresso - 0.25f) / 0.75f : progresso;
            float acelerado = SAIDA.getInterpolation(saida);
            float escala = conclusao ? 1.04f - 0.29f * acelerado : 1f - 0.05f * acelerado;
            view.setScaleX(escala);
            view.setScaleY(escala);
            view.setAlpha(1f - acelerado);
            if (conclusao) {
                view.setTranslationY(-24f * densidade * acelerado);
                particulas.atualizar(saida);
            } else {
                view.setTranslationX(view.getWidth() * acelerado
                        * (view.getLayoutDirection() == View.LAYOUT_DIRECTION_RTL ? -1 : 1));
            }
        });
        animacao.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animator) {
                if (particulas != null) pai.getOverlay().remove(particulas);
                if (view.getTag(R.id.animacaoItemDuvida) == animacao) {
                    view.setTag(R.id.animacaoItemDuvida, null);
                }
                // A conclusão pode disparar um diff. Rode fora do bind/reciclagem do RecyclerView.
                pai.post(aoConcluir);
            }
        });
        view.setTag(R.id.animacaoItemDuvida, animacao);
        animacao.start();
    }

    public static void restaurar(View view) {
        ValueAnimator animacao = (ValueAnimator) view.getTag(R.id.animacaoItemDuvida);
        if (animacao != null) animacao.cancel();
        view.setAlpha(1f);
        view.setScaleX(1f);
        view.setScaleY(1f);
        view.setTranslationX(0f);
        view.setTranslationY(0f);
    }

    private static final class Particulas extends Drawable {
        private static final int QUANTIDADE = 14;
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final int[] cores;
        private final float centroX;
        private final float centroY;
        private final float densidade;
        private float progresso;

        Particulas(ViewGroup pai, View card) {
            Context context = card.getContext();
            cores = new int[] {
                    ContextCompat.getColor(context, R.color.color_accent),
                    ContextCompat.getColor(context, R.color.color_panel),
                    ContextCompat.getColor(context, R.color.chart_line)
            };
            densidade = card.getResources().getDisplayMetrics().density;
            Rect area = new Rect(0, 0, card.getWidth(), card.getHeight());
            pai.offsetDescendantRectToMyCoords(card, area);
            centroX = area.exactCenterX();
            centroY = area.exactCenterY();
            setBounds(0, 0, pai.getWidth(), pai.getHeight());
        }

        void atualizar(float progresso) {
            this.progresso = progresso;
            invalidateSelf();
        }

        @Override
        public void draw(@NonNull Canvas canvas) {
            if (progresso <= 0f || progresso >= 1f) return;
            float afastamento = ENTRADA.getInterpolation(progresso);
            for (int i = 0; i < QUANTIDADE; i++) {
                double angulo = 2 * Math.PI * i / QUANTIDADE;
                float distancia = (24f + 8f * (i % 4)) * densidade * afastamento;
                paint.setColor(cores[i % cores.length]);
                paint.setAlpha((int) (180f * (1f - progresso)));
                canvas.drawCircle(centroX + (float) Math.cos(angulo) * distancia,
                        centroY + (float) Math.sin(angulo) * distancia,
                        (1.6f + 0.45f * (i % 3)) * densidade, paint);
            }
        }

        @Override public void setAlpha(int alpha) { paint.setAlpha(alpha); }
        @Override public void setColorFilter(ColorFilter filter) { paint.setColorFilter(filter); }
        @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
    }
}
