package com.example.autocuidado.firebase;

import com.example.autocuidado.model.Duvida;
import com.example.autocuidado.service.PerfilGestanteJsonService;
import com.google.android.gms.tasks.Task;
import com.google.android.gms.tasks.Tasks;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.QuerySnapshot;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

public final class FirebaseDuvidaRepository {
    private final CollectionReference colecao;

    public FirebaseDuvidaRepository(String uid) {
        colecao = FirebaseFirestore.getInstance().collection("gestantes")
                .document(uid).collection("duvidas");
    }

    public Task<Void> salvar(Duvida duvida) {
        Map<String, Object> dados = PerfilGestanteJsonService.duvidaParaFirestore(duvida);
        dados.put("criadaEm", FieldValue.serverTimestamp());
        return colecao.document(duvida.getId()).set(dados);
    }

    public Task<Void> atualizarEstado(String id, boolean conversada) {
        return colecao.document(id).update("conversada", conversada);
    }

    public Task<List<Duvida>> listar() {
        return colecao.orderBy("criadaEm").get().onSuccessTask(snapshot ->
                Tasks.forResult(converter(snapshot)));
    }

    public ListenerRegistration observar(Consumer<List<Duvida>> aoAtualizar,
                                         Consumer<Exception> aoFalhar) {
        return colecao.orderBy("criadaEm").addSnapshotListener((snapshot, erro) -> {
            if (erro != null) {
                aoFalhar.accept(erro);
                return;
            }
            List<Duvida> duvidas;
            try {
                duvidas = converter(snapshot);
            } catch (JSONException e) {
                aoFalhar.accept(e);
                return;
            }
            aoAtualizar.accept(duvidas);
        });
    }

    private List<Duvida> converter(QuerySnapshot snapshot) throws JSONException {
        List<Duvida> duvidas = new ArrayList<>();
        for (DocumentSnapshot documento : snapshot.getDocuments()) {
            duvidas.add(PerfilGestanteJsonService.duvidaDeJson(new JSONObject(documento.getData())));
        }
        return duvidas;
    }
}
