package com.example.autocuidado.data.remote.firebase;

import com.example.autocuidado.model.Duvida;
import com.example.autocuidado.data.mapper.PerfilGestanteJsonService;
import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.MetadataChanges;
import com.google.firebase.firestore.QuerySnapshot;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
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

    public Task<Void> atualizarConteudo(Duvida duvida) {
        Map<String, Object> campos = new HashMap<>();
        campos.put("categoria", duvida.getCategoria());
        campos.put("descricao", duvida.getDescricao());
        return colecao.document(duvida.getId()).update(campos);
    }

    public Task<Void> excluir(String id) {
        return colecao.document(id).delete();
    }

    public Task<Void> atualizarEstado(String id, boolean conversada) {
        return colecao.document(id).update("conversada", conversada);
    }

    public ListenerRegistration observar(Consumer<List<Duvida>> aoAtualizar,
                                         Consumer<Exception> aoFalhar) {
        return observar(false, aoAtualizar, aoFalhar);
    }

    public ListenerRegistration observarConfirmadas(Consumer<List<Duvida>> aoAtualizar,
                                                       Consumer<Exception> aoFalhar) {
        return observar(true, aoAtualizar, aoFalhar);
    }

    private ListenerRegistration observar(boolean apenasConfirmadas, Consumer<List<Duvida>> aoAtualizar,
                                           Consumer<Exception> aoFalhar) {
        MetadataChanges metadados = apenasConfirmadas ? MetadataChanges.INCLUDE : MetadataChanges.EXCLUDE;
        return colecao.orderBy("criadaEm").addSnapshotListener(metadados, (snapshot, erro) -> {
            if (erro != null) {
                aoFalhar.accept(erro);
                return;
            }
            if (snapshot == null || (apenasConfirmadas
                    && (snapshot.getMetadata().isFromCache() || snapshot.getMetadata().hasPendingWrites()))) {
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
