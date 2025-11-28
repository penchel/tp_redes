package com.example.chatp2p;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class ContactAdapter extends RecyclerView.Adapter<ContactAdapter.ViewHolder> {

    private List<String> contatos;
    private OnItemClickListener listener;

    public interface OnItemClickListener {
        void onItemClick(String contato);
    }

    public ContactAdapter(List<String> contatos, OnItemClickListener listener) {
        this.contatos = contatos;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_contact, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        String contato = contatos.get(position);
        holder.tvNome.setText(contato);
        holder.itemView.setOnClickListener(v -> listener.onItemClick(contato));
    }

    @Override
    public int getItemCount() {
        return contatos.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvNome;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvNome = itemView.findViewById(R.id.tvNomeContato);
        }
    }
}
