package com.example.autocuidado.firebase;
import java.util.*;

import com.example.autocuidado.callback.Callback;
import com.example.autocuidado.model.RegistroPeso;
import com.example.autocuidado.interfaces.PesoRepository;
import com.google.firebase.firestore.*;

//Responsabilidade: Rodrigo
public class FirebasePesoRepository implements PesoRepository {
    private final FirebaseFirestore db = FirebaseFirestore.getInstance();
    @Override public void salvar(String uid,RegistroPeso r,Callback<Void> cb){

    }
    @Override public void listar(String uid, Callback<List<RegistroPeso>> cb){

    }
}
