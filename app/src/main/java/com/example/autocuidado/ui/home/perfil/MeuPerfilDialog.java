package com.example.autocuidado.ui.home.perfil;

import android.app.Dialog;
import android.content.Context;
import android.widget.TextView;

import com.example.autocuidado.R;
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

    public static void show(Context context, Gestante gestante) {
        Dialog dialog = BottomDialogFactory.create(context, R.layout.bottom_sheet_meu_perfil,
                R.id.folhaMeuPerfil, R.id.alcaMeuPerfil, R.id.conteudoMeuPerfil);
        String naoInformado = context.getString(R.string.perfil_nao_informado);
        String nome = gestante.getNome();
        String email = new FirebaseAuthService().obterEmailAtual();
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
        dialog.show();
    }

    private static void preencher(Dialog dialog, int id, String valor) {
        TextView campo = dialog.findViewById(id);
        campo.setText(valor);
    }
}
