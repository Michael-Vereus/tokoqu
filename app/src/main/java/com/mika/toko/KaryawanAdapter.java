package com.mika.toko;

import android.app.AlertDialog;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class KaryawanAdapter extends RecyclerView.Adapter<KaryawanAdapter.ViewHolder> {

    private List<Karyawan> karyawanList ;
    private ClickHandler clickHandler;
    public interface ClickHandler{
        boolean OnLongClik(ViewHolder holder, Karyawan karyawan);
        void OnClick(ViewHolder holder, Karyawan karyawan);
    };
    public KaryawanAdapter(List<Karyawan> karyawanList, ClickHandler clickHandler) {
        this.karyawanList = karyawanList;
        this.clickHandler = clickHandler;
    }
    @NonNull
    @Override
    public KaryawanAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.karyawan_row, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull KaryawanAdapter.ViewHolder holder, int position) {
        Karyawan karyawan = karyawanList.get(position);

        holder.tvKode.setText(karyawan.getKode());
        holder.tvNama.setText(karyawan.getNama());
        holder.tvAlamat.setText(karyawan.getAlamat());
        holder.tvTelp.setText(karyawan.getTelp());
        holder.tvUmur.setText(String.valueOf(karyawan.getUmur()));
        holder.tvPendidikan.setText(karyawan.getPendidikan());

        holder.itemView.setOnLongClickListener(v -> clickHandler.OnLongClik(holder, karyawan));
        holder.itemView.setOnClickListener(v -> clickHandler.OnClick(holder, karyawan));
    }

    @Override
    public int getItemCount() {
        return karyawanList.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvKode, tvNama, tvAlamat, tvTelp, tvUmur, tvPendidikan;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvKode = itemView.findViewById(R.id.tvKode);
            tvNama = itemView.findViewById(R.id.tvNama);
            tvAlamat = itemView.findViewById(R.id.tvAlamat);
            tvTelp = itemView.findViewById(R.id.tvTelp);
            tvUmur = itemView.findViewById(R.id.tvUmur);
            tvPendidikan = itemView.findViewById(R.id.tvPendidikan);
        }
    }
}
