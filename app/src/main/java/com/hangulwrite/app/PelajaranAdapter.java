package com.hangulwrite.app;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;
import java.util.Locale;

public class PelajaranAdapter extends RecyclerView.Adapter<PelajaranAdapter.ViewHolder> {

    public interface OnItemClick {
        void onClick(Pelajaran pelajaran, boolean terkunci);
    }

    private final List<Pelajaran> data;
    private final ProgresManager progres;
    private final int idAktif;
    private final OnItemClick listener;

    public PelajaranAdapter(List<Pelajaran> data, ProgresManager progres,
                            int idAktif, OnItemClick listener) {
        this.data = data;
        this.progres = progres;
        this.idAktif = idAktif;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_pelajaran, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder h, int position) {
        Pelajaran p = data.get(position);

        h.txtNomor.setText(String.format(Locale.getDefault(), "%02d", position + 1));
        h.txtJudul.setText(p.getJudul());
        h.txtInfo.setText(p.getJumlahTahap() + " tahap");

        boolean selesai = progres.isSelesai(p.getIdPelajaran());
        boolean aktif = p.getIdPelajaran() == idAktif;
        boolean terkunci = !selesai && !aktif;

        int hijau = ContextCompat.getColor(h.itemView.getContext(), R.color.hangul_dark);
        int putih = ContextCompat.getColor(h.itemView.getContext(), R.color.white);

        if (selesai) {
            h.imgStatus.setImageResource(R.drawable.ic_check);
            h.itemRoot.setBackgroundResource(R.drawable.bg_card_white);
            h.txtNomor.setBackgroundResource(R.drawable.bg_badge);
            h.txtNomor.setTextColor(hijau);
            h.itemRoot.setAlpha(1f);
        } else if (aktif) {
            h.imgStatus.setImageResource(R.drawable.ic_play);
            h.itemRoot.setBackgroundResource(R.drawable.bg_item_active);
            h.txtNomor.setBackgroundResource(R.drawable.bg_badge_dark);
            h.txtNomor.setTextColor(putih);
            h.itemRoot.setAlpha(1f);
        } else {
            h.imgStatus.setImageResource(R.drawable.ic_lock);
            h.itemRoot.setBackgroundResource(R.drawable.bg_card_white);
            h.txtNomor.setBackgroundResource(R.drawable.bg_badge);
            h.txtNomor.setTextColor(hijau);
            h.itemRoot.setAlpha(0.55f);
        }

        h.itemRoot.setOnClickListener(v -> {
            if (listener != null) {
                listener.onClick(p, terkunci);
            }
        });
    }

    @Override
    public int getItemCount() {
        return data.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final View itemRoot;
        final TextView txtNomor;
        final TextView txtJudul;
        final TextView txtInfo;
        final ImageView imgStatus;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            itemRoot = itemView.findViewById(R.id.item_root);
            txtNomor = itemView.findViewById(R.id.txt_nomor);
            txtJudul = itemView.findViewById(R.id.txt_judul);
            txtInfo = itemView.findViewById(R.id.txt_info);
            imgStatus = itemView.findViewById(R.id.img_status);
        }
    }
}