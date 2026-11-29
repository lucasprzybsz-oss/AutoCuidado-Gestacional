package com.example.autocuidado.firebase;
import com.example.autocuidado.callback.Callback;
import com.example.autocuidado.model.Gestante;
import com.example.autocuidado.interfaces.GestanteRepository;
import com.google.firebase.firestore.FirebaseFirestore;

// Responsabilidade: Gabriel Olimpio
public class FirebaseGestanteRepository implements GestanteRepository {
    private final FirebaseFirestore db = FirebaseFirestore.getInstance();
    @Override public void salvar(Gestante g, Callback<Void> cb){
        if (g == null || g.getId()== null){
            if(cb != null){
                cb.onError(new IllegalArgumentException("Gestante ou ID inválida"));
            }
            return;
        }

        db.collection("gestantes").document(g.getId())
                .set(g).addOnSuccessListener(aVoid -> {
                    if (cb != null){
                        cb.onSuccess(null);
                    }
                }).addOnFailureListener(e ->{
                    if(cb!=null){
                        cb.onError(e);
                    }
                });


    }
    @Override
    public void buscarPorId(String uid, Callback<Gestante> cb) {
        if (uid == null || uid.trim().isEmpty()) {
            if (cb != null) {
                cb.onError(new IllegalArgumentException("UID inválido."));
            }
            return;
        }

        db.collection("gestantes")
                .document(uid)
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (cb != null) {
                        if (documentSnapshot.exists()) {
                            Gestante gestante = documentSnapshot.toObject(Gestante.class);
                            cb.onSuccess(gestante);
                        } else {
                            cb.onSuccess(null);
                        }
                    }
                })
                .addOnFailureListener(e -> {
                    if (cb != null) {
                        cb.onError(e);
                    }
                });
    }
}
