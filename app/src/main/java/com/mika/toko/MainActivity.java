package com.mika.toko;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.mika.toko.api.ApiClient;
import com.mika.toko.api.ApiService;
import com.mika.toko.api.KaryawanListResponse;
import com.mika.toko.karyawan.Karyawan;
import com.mika.toko.karyawan.KaryawanAdapter;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity extends AppCompatActivity {
    EditText etKode, etNama, etAlamat, etTelp, etUmur, etPendidikan;
    RecyclerView rvKaryawans;
    Button creatBtn;
    TextView tvRes, conTv;
    private KaryawanAdapter adapter;
    private final List<Karyawan> karyawanList = new ArrayList<>();
    private WebSocketManager socketManager;
    private boolean screenactive = false;
    private ApiService api;

    @Override
    protected void onStart() {
        super.onStart();
        screenactive = true;
        if (socketManager != null) socketManager.connect();
    }

    @Override
    protected void onStop() {
        screenactive = false;
        if (socketManager != null) socketManager.disconnect();
        super.onStop();
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        SharedPreferences prefs = getSharedPreferences("auth", MODE_PRIVATE);
        if (prefs.getString("token", "").isEmpty()) {
            Toast.makeText(this, "Token Kosong", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }
        api = ApiClient.get(this);

        etKode = findViewById(R.id.etKode);
        etNama = findViewById(R.id.etNama);
        etAlamat = findViewById(R.id.etAlamat);
        etTelp = findViewById(R.id.etTelp);
        etUmur = findViewById(R.id.etUmur);
        etPendidikan = findViewById(R.id.etPendidikan);
        rvKaryawans = findViewById(R.id.rvItem);
        tvRes = findViewById(R.id.tvRes);
        conTv = findViewById(R.id.koneksiTv);
        creatBtn = findViewById(R.id.creatBtn);

        adapter = new KaryawanAdapter(karyawanList, new KaryawanAdapter.ClickHandler() {
            @Override
            public boolean OnLongClik(KaryawanAdapter.ViewHolder holder, Karyawan karyawan) {
                new AlertDialog.Builder(holder.itemView.getContext())
                        .setTitle("Hapus Produk")
                        .setMessage("Yakin ingin menghapus \"" + karyawan.getNama() + "\"?")
                        .setPositiveButton("Hapus", (d, which) -> deleteKaryawan(karyawan.getKode()))
                        .setNegativeButton("Batal", (d, which) -> d.dismiss())
                        .show();
                return true;
            }

            @Override
            public void OnClick(KaryawanAdapter.ViewHolder holder, Karyawan karyawan) {
                showEditDialog(holder, karyawan);
            }
        });
        rvKaryawans.setLayoutManager(new LinearLayoutManager(this));
        rvKaryawans.setAdapter(adapter);

        fetchFromDb();
        creatBtn.setOnClickListener(v -> createKaryawan());

        socketManager = new WebSocketManager("172.16.55.250", "0klwbsury7wusyipmzg5", () -> runOnUiThread(() -> {
            if (screenactive) fetchFromDb();
        }), status -> runOnUiThread(() -> {
            if (screenactive) conTv.setText(status);
        }));
    }

    private void showEditDialog(KaryawanAdapter.ViewHolder holder, Karyawan karyawan) {
        View dialogView = LayoutInflater.from(holder.itemView.getContext()).inflate(R.layout.dialog_karyawan_edit, null);
        EditText etEditKode       = dialogView.findViewById(R.id.etEditKode);
        EditText etEditNama       = dialogView.findViewById(R.id.etEditNama);
        EditText etEditAlamat     = dialogView.findViewById(R.id.etEditAlamat);
        EditText etEditTelp       = dialogView.findViewById(R.id.etEditTelp);
        EditText etEditUmur       = dialogView.findViewById(R.id.etEditUmur);
        EditText etEditPendidikan = dialogView.findViewById(R.id.etEditPendidikan);

        etEditKode.setText(karyawan.getKode());
        etEditNama.setText(karyawan.getNama());
        etEditAlamat.setText(karyawan.getAlamat());
        etEditTelp.setText(karyawan.getTelp());
        etEditUmur.setText(String.valueOf(karyawan.getUmur()));
        etEditPendidikan.setText(karyawan.getPendidikan());

        android.app.AlertDialog dialog = new android.app.AlertDialog.Builder(holder.itemView.getContext())
                .setTitle("Edit Karyawan")
                .setView(dialogView)
                .setPositiveButton("Update", null)
                .setNegativeButton("Cancel", (d, which) -> d.dismiss())
                .create();

        dialog.setOnShowListener(d ->
                dialog.getButton(android.app.AlertDialog.BUTTON_POSITIVE).setOnClickListener(vd -> {
                    String kode       = getAndTrim(etEditKode);
                    String nama       = getAndTrim(etEditNama);
                    String alamat     = getAndTrim(etEditAlamat);
                    String telp       = getAndTrim(etEditTelp);
                    String umurStr    = getAndTrim(etEditUmur);
                    String pendidikan = getAndTrim(etEditPendidikan);

                    if (nama.isEmpty() || alamat.isEmpty() || telp.isEmpty()
                            || umurStr.isEmpty() || pendidikan.isEmpty()) {
                        Toast.makeText(this, "Semua field wajib diisi", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    int umur;
                    try {
                        umur = Integer.parseInt(umurStr);
                    } catch (NumberFormatException ex) {
                        Toast.makeText(this, "Umur tidak valid", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    if (umur <= 0) {
                        Toast.makeText(this, "Umur harus lebih dari 0", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    // kode lama untuk path URL, data baru untuk body
                    updateKaryawan(karyawan.getKode(),
                            new Karyawan(kode, nama, alamat, telp, pendidikan, umur));
                    dialog.dismiss();
                }));
        dialog.show();
    }

    public void fetchFromDb() {
        tvRes.setText("Mengambil data . . .");
        api.getKaryawans().enqueue(new Callback<KaryawanListResponse>() {
            @Override
            public void onResponse(Call<KaryawanListResponse> call, Response<KaryawanListResponse> response) {
                if (response.isSuccessful() && response.body() != null && response.body().getData() != null) {
                    List<Karyawan> list = response.body().getData();
                    karyawanList.clear();
                    karyawanList.addAll(list);
                    adapter.notifyDataSetChanged();
                    tvRes.setText("Dimuat: " + list.size() + " data");
                } else {
                    tvRes.setText("Gagal, " + ApiClient.errorMessage(response));
                }
            }

            @Override
            public void onFailure(Call<KaryawanListResponse> call, Throwable t) {
                tvRes.setText("Gagal, " + t.getMessage());
            }
        });
    }

    private void createKaryawan() {
        int umur;
        try {
            umur = Integer.parseInt(getAndTrim(etUmur));
        } catch (NumberFormatException e) {
            tvRes.setText("Umur tidak valid");
            return;
        }
        Karyawan baru = new Karyawan(
                getAndTrim(etKode), getAndTrim(etNama), getAndTrim(etAlamat),
                getAndTrim(etTelp), getAndTrim(etPendidikan), umur);

        api.createKaryawan(baru).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                if (response.isSuccessful()) {
                    tvRes.setText("Berhasil menyimpan");
                    etKode.setText("");
                    etNama.setText("");
                    etTelp.setText("");
                    etUmur.setText("");
                    etPendidikan.setText("");
                    etAlamat.setText("");
                    fetchFromDb();
                } else {
                    tvRes.setText("Err tidak bisa save, " + response.code() + " : " + ApiClient.errorMessage(response));
                }
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                tvRes.setText("Gagal menyimpan, " + t.getMessage());
            }
        });
    }

    private void updateKaryawan(String kodeLama, Karyawan data) {
        api.updateKaryawan(kodeLama, data).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                if (response.isSuccessful()) {
                    tvRes.setText("Berhasil update");
                    fetchFromDb();
                } else {
                    tvRes.setText("Err tidak bisa update, " + response.code() + " : " + ApiClient.errorMessage(response));
                }
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                tvRes.setText("Update gagal, " + t.getMessage());
            }
        });
    }

    private void deleteKaryawan(String kode) {
        api.deleteKaryawan(kode).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                if (response.isSuccessful()) {
                    tvRes.setText("Berhasil menghapus");
                    fetchFromDb();
                } else {
                    tvRes.setText("Err tidak bisa hapus, " + response.code() + " : " + ApiClient.errorMessage(response));
                }
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                tvRes.setText("Gagal Hapus, " + t.getMessage());
            }
        });
    }

    public String getAndTrim(EditText et) {
        return et.getText().toString().trim();
    }
}
