package com.example.autocuidado.firebase;

import com.example.autocuidado.helpers.ValidadorCadastro;
import java.time.LocalDate;
import java.util.*;

import com.example.autocuidado.callback.Callback;
import com.example.autocuidado.helpers.ValidadorData;
import com.example.autocuidado.model.RegistroPeso;
import com.example.autocuidado.interfaces.PesoRepository;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

//Responsabilidade: Rodrigo
public class FirebasePesoRepository implements PesoRepository {

    private final FirebaseFirestore db = FirebaseFirestore.getInstance();

    @Override
    public void salvar(String uid, RegistroPeso r, Callback<Void> cb) {
        if (cb == null) {
            throw new NullPointerException("Callback não pode ser nulo.");
        }
        if (!ValidadorCadastro.preenchido(uid)) {
            cb.onError(new IllegalArgumentException("UID não pode ser nulo ou em branco."));
            return;
        }
        if (r == null) {
            cb.onError(new IllegalArgumentException("Registro não pode ser nulo."));
            return;
        }

        String uidLimpo = uid.trim();
        double peso = r.getPesoKg();
        String data = r.getData().toString();

        if (!ValidadorCadastro.valorPositivo(peso)) {
            cb.onError(new IllegalArgumentException("Peso deve ser finito e maior que zero."));
            return;
        }
        if (!ValidadorData.isDataValida(data)) {
            cb.onError(new IllegalArgumentException("Formato de data inválido ou data inexistente."));
            return;
        }

        Map<String, Object> dados = new HashMap<>();
        dados.put("data", data);
        dados.put("pesoKg", peso);

        db.collection("gestantes")
                .document(uidLimpo)
                .collection("registrosPeso")
                .add(dados)
                .addOnSuccessListener(documentReference -> cb.onSuccess(null))
                .addOnFailureListener(cb::onError);
    }

    @Override
    public void listar(String uid, Callback<List<RegistroPeso>> cb) {
        if (cb == null) {
            throw new NullPointerException("Callback não pode ser nulo.");
        }
        if (!ValidadorCadastro.preenchido(uid)) {
            cb.onError(new IllegalArgumentException("UID não pode ser nulo ou em branco."));
            return;
        }

        String uidLimpo = uid.trim();

        db.collection("gestantes")
                .document(uidLimpo)
                .collection("registrosPeso")
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    List<RegistroPeso> registros = new ArrayList<>();

                    try {
                        for (QueryDocumentSnapshot doc : querySnapshot) {
                            String data = doc.getString("data");
                            Double peso = doc.getDouble("pesoKg");
                            if (!ValidadorCadastro.registroPesoValido(data, peso)) {
                                throw new IllegalStateException("Registro de peso inválido: " + doc.getId());
                            }
                            registros.add(new RegistroPeso(LocalDate.parse(data), peso));
                        }
                    } catch (RuntimeException erro) {
                        cb.onError(erro);
                        return;
                    }
                    registros.sort(Comparator.comparing(RegistroPeso::getData));
                    cb.onSuccess(registros);
                })
                .addOnFailureListener(cb::onError);
    }
}
