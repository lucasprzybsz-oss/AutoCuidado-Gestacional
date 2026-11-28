package com.example.autocuidado.ui.recyclerview;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.autocuidado.R;
import com.example.autocuidado.model.Duvida;
import com.google.android.material.checkbox.MaterialCheckBox;

import java.util.List;

public class DuvidasRecyclerViewAdapater extends RecyclerView.Adapter<DuvidasRecyclerViewAdapater.MyViewHolder> {
    Context context;
    List<Duvida> duvidaList;
    private final OnDuvidaEstadoAlteradoListener listener;


    public DuvidasRecyclerViewAdapater(
            List<Duvida> duvidaList,
            Context context,
            OnDuvidaEstadoAlteradoListener listener) {
        this.duvidaList = duvidaList;
        this.context = context;
        this.listener = listener;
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
        holder.txtCategory.setText(duvidaList.get(position).getCategoria());
        holder.txtCreationDate.setText(duvidaList.get(position).getDataCriacao());
        holder.txtDescription.setText(duvidaList.get(position).getDescricao());

        Duvida duvida = duvidaList.get(position);
        holder.chkDiscussed.setOnCheckedChangeListener(null);
        holder.chkDiscussed.setChecked(duvida.isConversada());
        holder.chkDiscussed.setOnCheckedChangeListener((button, marcada) ->
                listener.onEstadoAlterado(duvida, marcada));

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

        public MyViewHolder(@NonNull View itemView) {
            super(itemView);

            txtCategory = itemView.findViewById(R.id.txtCategory);
            txtCreationDate = itemView.findViewById(R.id.txtCreationDate);
            txtDescription = itemView.findViewById(R.id.txtDescription);
            chkDiscussed = itemView.findViewById(R.id.chkDiscussed);

        }


    }
}


