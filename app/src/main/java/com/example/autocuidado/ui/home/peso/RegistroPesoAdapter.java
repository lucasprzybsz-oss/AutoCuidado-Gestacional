package com.example.autocuidado.ui.home.peso;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.autocuidado.R;
import com.example.autocuidado.model.Gestante;
import com.example.autocuidado.model.RegistroPeso;
import com.example.autocuidado.service.peso.PesoService;

import java.text.NumberFormat;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.List;

public final class RegistroPesoAdapter extends RecyclerView.Adapter<RegistroPesoAdapter.Linha> {
    private static final DateTimeFormatter FORMATO_DATA = DateTimeFormatter.ofPattern("dd/MM/uuuu");
    private final Gestante gestante;
    private final PesoService calculos;
    private final NumberFormat formatoPeso;
    private List<RegistroPeso> registros = Collections.emptyList();

    public RegistroPesoAdapter(Gestante gestante, PesoService calculos, NumberFormat formatoPeso) {
        this.gestante = gestante;
        this.calculos = calculos;
        this.formatoPeso = formatoPeso;
    }

    public void mostrar(List<RegistroPeso> registros) {
        this.registros = registros;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public Linha onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_registro_peso, parent, false);
        return new Linha(view);
    }

    @Override
    public void onBindViewHolder(@NonNull Linha linha, int position) {
        RegistroPeso registro = registros.get(position);
        int semana = calculos.calcularIdadeGestacional(gestante, registro).semanasCompletas();
        linha.semana.setText(linha.itemView.getContext().getString(R.string.painel_semana_ordinal, semana));
        linha.data.setText(registro.getData().format(FORMATO_DATA));
        linha.peso.setText(linha.itemView.getContext().getString(R.string.dashboard_weight_format,
                formatoPeso.format(registro.getPesoKg())));
    }

    @Override
    public int getItemCount() {
        return registros.size();
    }

    static final class Linha extends RecyclerView.ViewHolder {
        final TextView semana;
        final TextView data;
        final TextView peso;

        Linha(View view) {
            super(view);
            semana = view.findViewById(R.id.semanaRegistroPeso);
            data = view.findViewById(R.id.dataRegistroPeso);
            peso = view.findViewById(R.id.valorRegistroPeso);
        }
    }
}
