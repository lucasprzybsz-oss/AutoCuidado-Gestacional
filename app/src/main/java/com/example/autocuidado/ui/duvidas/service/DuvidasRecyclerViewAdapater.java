package com.example.autocuidado.ui.duvidas.service;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.DiffUtil;

import com.example.autocuidado.R;
import com.example.autocuidado.model.Duvida;
import com.example.autocuidado.ui.duvidas.OnDuvidaEstadoAlteradoListener;
import com.example.autocuidado.ui.animation.DuvidaItemAnimator;
import com.google.android.material.checkbox.MaterialCheckBox;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;

public class DuvidasRecyclerViewAdapater extends RecyclerView.Adapter<DuvidasRecyclerViewAdapater.MyViewHolder> {
    private final Context context;
    private List<Duvida> duvidaList = Collections.emptyList();
    private static final DateTimeFormatter FORMATO_DATA = DateTimeFormatter.ofPattern("dd/MM/uuuu");
    private final OnDuvidaEstadoAlteradoListener listener;
    private final Consumer<Duvida> editar;
    private final Consumer<Duvida> excluir;


    public DuvidasRecyclerViewAdapater(
            Context context,
            OnDuvidaEstadoAlteradoListener listener,
            Consumer<Duvida> editar,
            Consumer<Duvida> excluir) {
        this.context = context;
        this.listener = listener;
        this.editar = editar;
        this.excluir = excluir;
    }

    @NonNull
    @Override
    public DuvidasRecyclerViewAdapater.MyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(context);
        View view = inflater.inflate(
                R.layout.component_card_duvida,
                parent,
                false
        );

        return new DuvidasRecyclerViewAdapater.MyViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull DuvidasRecyclerViewAdapater.MyViewHolder holder, int position) {
        DuvidaItemAnimator.restaurar(holder.itemView);
        Duvida duvida = duvidaList.get(position);
        holder.txtCategory.setText(duvida.getCategoria());
        holder.txtCreationDate.setText(formatarData(duvida.getDataCriacao()));
        holder.txtDescription.setText(duvida.getDescricao());
        holder.editar.setOnClickListener(v -> editar.accept(duvida));
        holder.excluir.setOnClickListener(v -> excluir.accept(duvida));
        holder.chkDiscussed.setOnCheckedChangeListener(null);
        holder.chkDiscussed.setChecked(duvida.isConversada());
        holder.chkDiscussed.setText(duvida.isConversada() ? R.string.duvida_ja_conversada
                : R.string.duvida_marcar_conversada);
        holder.chkDiscussed.setOnCheckedChangeListener((button, marcada) ->
                listener.onEstadoAlterado(duvida, marcada));

    }

    @Override
    public void onViewRecycled(@NonNull MyViewHolder holder) {
        DuvidaItemAnimator.restaurar(holder.itemView);
        super.onViewRecycled(holder);
    }

    public void atualizar(List<Duvida> registros) {
        List<Duvida> anteriores = duvidaList;
        List<Duvida> atuais = new ArrayList<>(registros);
        DiffUtil.DiffResult diff = DiffUtil.calculateDiff(new DiffUtil.Callback() {
            @Override public int getOldListSize() { return anteriores.size(); }
            @Override public int getNewListSize() { return atuais.size(); }

            @Override
            public boolean areItemsTheSame(int velha, int nova) {
                Duvida antes = anteriores.get(velha);
                Duvida depois = atuais.get(nova);
                return antes == depois || (antes.getId() != null && antes.getId().equals(depois.getId()));
            }

            @Override
            public boolean areContentsTheSame(int velha, int nova) {
                Duvida antes = anteriores.get(velha);
                Duvida depois = atuais.get(nova);
                return antes.isConversada() == depois.isConversada()
                        && Objects.equals(antes.getCategoria(), depois.getCategoria())
                        && Objects.equals(antes.getDescricao(), depois.getDescricao())
                        && Objects.equals(antes.getDataCriacao(), depois.getDataCriacao());
            }
        });
        duvidaList = atuais;
        diff.dispatchUpdatesTo(this);
    }

    private static String formatarData(String data) {
        if (data == null || data.isEmpty()) return "";
        try {
            int separador = data.length() > 10 && (data.charAt(10) == ' ' || data.charAt(10) == 'T')
                    ? 10 : data.length();
            return LocalDate.parse(data.substring(0, separador)).format(FORMATO_DATA);
        } catch (DateTimeParseException erro) {
            return data;
        }
    }

    @Override
    public int getItemCount() {
        return duvidaList.size();
    }
    public static class MyViewHolder extends RecyclerView.ViewHolder{

        TextView txtCategory;
        TextView txtCreationDate;
        TextView txtDescription;
        MaterialCheckBox chkDiscussed;
        View editar, excluir;

        public MyViewHolder(@NonNull View itemView) {
            super(itemView);

            txtCategory = itemView.findViewById(R.id.txtCategory);
            txtCreationDate = itemView.findViewById(R.id.txtCreationDate);
            txtDescription = itemView.findViewById(R.id.txtDescription);
            chkDiscussed = itemView.findViewById(R.id.chkDiscussed);
            editar = itemView.findViewById(R.id.btnEdit);
            excluir = itemView.findViewById(R.id.btnDelete);

        }


    }
}
