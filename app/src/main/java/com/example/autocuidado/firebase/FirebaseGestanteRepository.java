package com.example.autocuidado.firebase;

import com.example.autocuidado.helpers.ValidadorCadastro;

import com.example.autocuidado.callback.Callback;
import com.example.autocuidado.interfaces.GestanteRepository;
import com.example.autocuidado.model.Gestante;
import com.example.autocuidado.model.PerfilGestante;
import com.example.autocuidado.model.RegistroPeso;
import com.example.autocuidado.service.PerfilGestanteJsonService;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.SetOptions;
import com.google.firebase.firestore.Source;
import com.google.firebase.firestore.WriteBatch;

import org.json.JSONException;

import java.util.Collections;
import java.util.List;

// Responsabilidade: Gabriel Olimpio
public class FirebaseGestanteRepository implements GestanteRepository {

    private final FirebaseFirestore db = FirebaseFirestore.getInstance();

    @Override
    public void salvar(Gestante gestante, String uid, Callback<Void> callback) {
        if (gestante == null) {
            callback.onError(new IllegalArgumentException("Gestante inválida."));
            return;
        }
        salvarCadastro(new PerfilGestante(gestante, Collections.emptyList()), uid, callback);
    }

    public void salvarCadastro(PerfilGestante perfil, String uid, Callback<Void> callback) {
        if (perfil == null || !ValidadorCadastro.preenchido(uid)) {
            callback.onError(new IllegalArgumentException("Perfil ou UID inválido."));
            return;
        }

        DocumentReference documento = db.collection("gestantes").document(uid.trim());
        WriteBatch lote = db.batch();
        lote.set(documento, Collections.singletonMap("gestante",
                PerfilGestanteJsonService.gestanteParaFirestore(perfil.getGestante())),
                SetOptions.merge());

        List<RegistroPeso> pesos = perfil.getPesos();
        if (!pesos.isEmpty()) {
            lote.set(documento.collection("registrosPeso").document("cadastro"),
                    PerfilGestanteJsonService.pesoParaFirestore(pesos.get(0)));
        }

        lote.commit()
                .addOnSuccessListener(ignorado -> callback.onSuccess(null))
                .addOnFailureListener(callback::onError);
    }

    @Override
    public void buscarPorId(String uid, Callback<PerfilGestante> callback) {
        if (!ValidadorCadastro.preenchido(uid)) {
            callback.onError(new IllegalArgumentException("UID inválido."));
            return;
        }

        String uidLimpo = uid.trim();
        db.collection("gestantes").document(uidLimpo)
                .get(Source.SERVER)
                .addOnSuccessListener(documento -> {
                    if (!documento.exists()) {
                        callback.onSuccess(null);
                        return;
                    }
                    Gestante gestante;
                    try {
                        gestante = PerfilGestanteJsonService.gestanteDeFirestore(documento.getData());
                    } catch (JSONException | RuntimeException erro) {
                        callback.onError(erro);
                        return;
                    }

                    new FirebasePesoRepository().listar(uidLimpo, new Callback<List<RegistroPeso>>() {
                        @Override
                        public void onSuccess(List<RegistroPeso> pesos) {
                            new FirebaseDuvidaRepository(uidLimpo).listar()
                                    .addOnSuccessListener(duvidas -> callback.onSuccess(
                                            new PerfilGestante(gestante, pesos, duvidas)))
                                    .addOnFailureListener(erro -> callback.onSuccess(
                                            new PerfilGestante(gestante, pesos)));
                        }

                        @Override
                        public void onError(Exception erro) {
                            callback.onError(erro);
                        }
                    });
                })
                .addOnFailureListener(callback::onError);
    }
}
