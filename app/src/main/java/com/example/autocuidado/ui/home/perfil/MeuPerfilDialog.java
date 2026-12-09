package com.example.autocuidado.ui.home.perfil;

import android.app.Activity;
import android.app.Dialog;
import android.content.Intent;
import android.content.Context;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.core.content.res.ResourcesCompat;

import com.example.autocuidado.R;
import com.example.autocuidado.callback.Callback;
import com.example.autocuidado.data.remote.firebase.FirebaseGestanteRepository;
import com.example.autocuidado.data.repository.PerfilGestanteRepository;
import com.example.autocuidado.ui.MainActivity;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.Objects;
import com.example.autocuidado.data.remote.firebase.FirebaseAuthService;
import com.example.autocuidado.util.NomeUtils;
import com.example.autocuidado.ui.dialog.BottomDialogFactory;
import com.example.autocuidado.validation.ValidadorCadastro;
import com.example.autocuidado.model.Gestante;

import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;


public final class MeuPerfilDialog {
    private static final DateTimeFormatter FORMATO_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private MeuPerfilDialog() {}

    public static void show(Activity context, Gestante gestante) {
        Dialog dialog = BottomDialogFactory.create(context, R.layout.bottom_sheet_meu_perfil,
                R.id.folhaMeuPerfil, R.id.alcaMeuPerfil, R.id.conteudoMeuPerfil);
        String naoInformado = context.getString(R.string.perfil_nao_informado);
        String nome = gestante.getNome();
        FirebaseAuthService auth = new FirebaseAuthService();
        String uid = auth.obterUidAtual();
        String email = auth.obterEmailAtual();
        boolean temNome = ValidadorCadastro.preenchido(nome);
        LocalDate nascimento = gestante.getDataNascimento();
        NumberFormat formatoNumero = NumberFormat.getNumberInstance();

        preencher(dialog, R.id.txtPerfilIniciais, NomeUtils.iniciais(nome));
        preencher(dialog, R.id.txtPerfilNome, temNome ? nome.trim() : naoInformado);
        preencher(dialog, R.id.txtPerfilNascimento,
                nascimento == null ? naoInformado : nascimento.format(FORMATO_DATA));
        preencher(dialog, R.id.txtPerfilDum, gestante.getDataUltimaMenstruacao().format(FORMATO_DATA));
        preencher(dialog, R.id.txtPerfilAltura, context.getString(R.string.perfil_altura_format,
                formatoNumero.format(gestante.getAltura())));
        preencher(dialog, R.id.txtPerfilPesoPreGestacional,
                context.getString(R.string.dashboard_weight_format,
                        formatoNumero.format(gestante.getPesoPreGestacional())));
        preencher(dialog, R.id.txtPerfilEmail,
                ValidadorCadastro.preenchido(email) ? email : naoInformado);

        dialog.findViewById(R.id.btnFecharPerfil).setOnClickListener(v -> dialog.dismiss());
        dialog.findViewById(R.id.btnSairPerfil).setOnClickListener(v ->
                confirmarSaida(context, dialog, auth, uid));
        dialog.show();
    }

    private static void confirmarSaida(Activity activity, Dialog perfil,
                                       FirebaseAuthService auth, String uid) {
        AlertDialog confirmacao = new MaterialAlertDialogBuilder(activity)
                .setTitle(R.string.perfil_sair_titulo)
                .setMessage(R.string.perfil_sair_mensagem)
                .setNegativeButton(R.string.perfil_sair_cancelar, null)
                .setPositiveButton(R.string.perfil_sair_confirmar, null)
                .create();
        confirmacao.setOnShowListener(ignorado -> {
            TextView mensagem = confirmacao.findViewById(android.R.id.message);
            if (mensagem != null) {
                mensagem.setTypeface(ResourcesCompat.getFont(activity, R.font.nunito));
            }
            var confirmar = confirmacao.getButton(AlertDialog.BUTTON_POSITIVE);
            var cancelar = confirmacao.getButton(AlertDialog.BUTTON_NEGATIVE);
            var fonte = ResourcesCompat.getFont(activity, R.font.nunito_bold);
            confirmar.setTypeface(fonte);
            cancelar.setTypeface(fonte);
            confirmar.setOnClickListener(v -> {
                confirmar.setEnabled(false);
                confirmacao.setMessage(activity.getString(R.string.perfil_sair_sincronizando));

                new FirebaseGestanteRepository().aguardarGravacoesPendentes(new Callback<Void>() {
                    @Override
                    public void onSuccess(Void resultado) {
                        if (!podeConcluir(activity, confirmacao, auth, uid)) {
                            return;
                        }

                        auth.sair();
                        new PerfilGestanteRepository(activity).remover(uid);
                        confirmacao.dismiss();
                        perfil.dismiss();

                        Intent intent = new Intent(activity, MainActivity.class);
                        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                        activity.startActivity(intent);
                        activity.finish();
                    }

                    @Override
                    public void onError(Exception erro) {
                        if (podeConcluir(activity, confirmacao, auth, uid)) {
                            confirmacao.setMessage(activity.getString(R.string.perfil_sair_erro));
                            confirmar.setEnabled(true);
                        }
                    }
                });
            });
        });
        confirmacao.show();
    }

    private static boolean podeConcluir(Activity activity, Dialog confirmacao,
                                       FirebaseAuthService auth, String uid) {
        return !activity.isFinishing() && !activity.isDestroyed() && confirmacao.isShowing()
                && uid != null && uid.equals(auth.obterUidAtual());
    }

    private static void preencher(Dialog dialog, int id, String valor) {
        TextView campo = dialog.findViewById(id);
        campo.setText(valor);
    }
}
