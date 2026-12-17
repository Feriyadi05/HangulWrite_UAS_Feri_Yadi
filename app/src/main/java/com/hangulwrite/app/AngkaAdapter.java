package com.hangulwrite.app;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class AngkaAdapter extends RecyclerView.Adapter<AngkaAdapter.ViewHolder> {

    public interface OnPilih {
        void onPilih(Materi materi);
    }

    private final List<Materi> data;
    private final OnPilih listener;
    private int terpilih = 0;

    public AngkaAdapter(List<Materi> data, OnPilih listener) {
        this.data = data;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_angka, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder h, int position) {
        Materi m = data.get(position);

        h.txtNomor.setText(m.getArti());
        h.txtHangul.setText(m.getKarakter());
        h.txtBaca.setText(m.getPelafalan());

        boolean dipilih = position == terpilih;
        h.root.setBackgroundResource(dipilih
                ? R.drawable.bg_num_card_selected
                : R.drawable.bg_num_card);

        h.root.setOnClickListener(v -> {
            int posisiBaru = h.getBindingAdapterPosition();
            if (posisiBaru == RecyclerView.NO_POSITION) return;
            int posisiLama = terpilih;
            terpilih = posisiBaru;
            notifyItemChanged(posisiLama);
            notifyItemChanged(terpilih);
            if (listener != null) {
                listener.onPilih(data.get(posisiBaru));
            }
        });
    }

    @Override
    public int getItemCount() {
        return data.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final View root;
        final TextView txtNomor, txtHangul, txtBaca;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            root = itemView.findViewById(R.id.item_angka_root);
            txtNomor = itemView.findViewById(R.id.txt_nomor_kecil);
            txtHangul = itemView.findViewById(R.id.txt_hangul);
            txtBaca = itemView.findViewById(R.id.txt_baca);
        }
    }
}