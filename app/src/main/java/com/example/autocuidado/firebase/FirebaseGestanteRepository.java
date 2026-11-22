package com.example.autocuidado.firebase;
import com.example.autocuidado.callback.Callback;
import com.example.autocuidado.model.Gestante;
import com.example.autocuidado.interfaces.GestanteRepository;
import com.google.firebase.firestore.FirebaseFirestore;

// Responsabilidade: Gabriel Olimpio
public class FirebaseGestanteRepository implements GestanteRepository {
    private final FirebaseFirestore db = FirebaseFirestore.getInstance();
    @Override public void salvar(Gestante g, Callback<Void> cb){

    }
    @Override public void buscarPorId(String uid,Callback<Gestante> cb){

    }
}
