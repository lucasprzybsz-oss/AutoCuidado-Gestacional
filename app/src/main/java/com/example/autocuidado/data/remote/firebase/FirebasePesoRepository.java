package com.example.autocuidado.data.remote.firebase;

import com.example.autocuidado.validation.ValidadorCadastro;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

import com.example.autocuidado.data.mapper.PerfilGestanteJsonService;
import com.google.firebase.Timestamp;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.DocumentSnapshot.ServerTimestampBehavior;

import com.example.autocuidado.callback.Callback;
import com.example.autocuidado.validation.ValidadorData;
import com.example.autocuidado.model.RegistroPeso;
import com.example.autocuidado.data.repository.PesoRepository;
import com.example.autocuidado.service.peso.PesoService;
import com.example.autocuidado.model.Gestante;
import com.example.autocuidado.service.peso.PesoServiceImpl;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.Source;

//Responsabilidade: Rodrigo
public class FirebasePesoRepository implements PesoRepository {

    private final FirebaseFirestore db = FirebaseFirestore.getInstance();
    private final PesoService pesoService = new PesoServiceImpl();

    @Override
    public void salvar(String uid, Gestante gestante, RegistroPeso r, Callback<Void> cb) {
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
        if (!pesoService.validarDataRegistro(gestante, r.getData())) {
            cb.onError(new IllegalArgumentException("Data do peso fora do período gestacional."));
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

        Map<String, Object> dados = PerfilGestanteJsonService.pesoParaFirestore(r);
        dados.put("criadoEm", FieldValue.serverTimestamp());

        db.collection("gestantes")
                .document(uidLimpo)
                .collection("registrosPeso")
                .add(dados)
                .addOnSuccessListener(documentReference -> cb.onSuccess(null))
                .addOnFailureListener(cb::onError);
    }

    @Override
    public void listar(String uid, Callback<List<RegistroPeso>> cb) {
        listar(uid, Source.DEFAULT, cb);
    }

    public void listarDoServidor(String uid, Callback<List<RegistroPeso>> cb) {
        listar(uid, Source.SERVER, cb);
    }

    private void listar(String uid, Source origem, Callback<List<RegistroPeso>> cb) {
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
                .get(origem)
                .addOnSuccessListener(querySnapshot -> {
                    List<RegistroPeso> registros = new ArrayList<>();

                    List<QueryDocumentSnapshot> documentos = new ArrayList<>();
                    for (QueryDocumentSnapshot doc : querySnapshot) {
                        documentos.add(doc);
                    }
                    try {
                        documentos.sort(Comparator
                                .comparing((QueryDocumentSnapshot doc) -> doc.getString("data"),
                                        Comparator.nullsFirst(Comparator.naturalOrder()))
                                .thenComparing(doc -> doc.getTimestamp("criadoEm",
                                                ServerTimestampBehavior.ESTIMATE),
                                        Comparator.nullsFirst(Comparator.<Timestamp>naturalOrder())));
                        for (QueryDocumentSnapshot doc : documentos) {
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
                    cb.onSuccess(registros);
                })
                .addOnFailureListener(cb::onError);
    }
}
