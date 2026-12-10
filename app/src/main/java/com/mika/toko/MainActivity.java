package com.mika.toko;

import android.os.Build;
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

import com.google.android.material.snackbar.Snackbar;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.FormBody;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class MainActivity extends AppCompatActivity {
    EditText etKode, etNama, etAlamat, etTelp, etUmur, etPendidikan;
    RecyclerView rvKaryawans;
    private final String url = "http://172.16.55.250:8000/api/v1";
    Button creatBtn, btnTest;
    TextView tvRes, conTv;
    private KaryawanAdapter adapter;
    OkHttpClient client = new OkHttpClient();
    private final List<Karyawan> karyawanList = new ArrayList<>();
    private WebSocketManager socketManager;
    private boolean screenactive = false;

    @Override
    protected void onStart() {
        super.onStart();
        screenactive = true;
        socketManager.connect();
    }

    @Override
    protected void onStop() {
        screenactive = false;
        socketManager.disconnect();
        super.onStop();
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        etKode = findViewById(R.id.etKode);
        etNama = findViewById(R.id.etNama);
        etAlamat = findViewById(R.id.etAlamat);
        etTelp = findViewById(R.id.etTelp);
        etUmur = findViewById(R.id.etUmur);
        etPendidikan = findViewById(R.id.etPendidikan);
        rvKaryawans = findViewById(R.id.rvItem);
        tvRes = findViewById(R.id.tvRes);
        conTv = findViewById(R.id.koneksiTv);
//        btnTest = findViewById(R.id.btnTes);
        creatBtn = findViewById(R.id.creatBtn);
        adapter = new KaryawanAdapter(karyawanList, new KaryawanAdapter.ClickHandler() {
            @Override
            public boolean OnLongClik(KaryawanAdapter.ViewHolder holder, Karyawan karyawan) {
                new AlertDialog.Builder(holder.itemView.getContext())
                        .setTitle("Hapus Produk")
                        .setMessage("Yakin ingin menghapus \"" + karyawan.getNama() + "\"?")
                        .setPositiveButton("Hapus", (d, which) -> {
                            Request request = new Request.Builder().url(url + "/karyawans/" + karyawan.getKode()).delete().build();
                            client.newCall(request).enqueue(new Callback() {
                                @Override
                                public void onFailure(Call call, IOException e) {
                                    runOnUiThread(() -> {
                                        tvRes.setText("Gagal Hapus, " + e.getMessage());
                                    });
                                }

                                @Override
                                public void onResponse(Call call, Response response) throws IOException {
                                    runOnUiThread(() -> {
                                        if (response.isSuccessful()){
                                            tvRes.setText("Berhasil menghapus ");
                                            fetchFromDb();
                                        } else {
                                            tvRes.setText("Err tidak bisa hapus, " + response.code() + " : " + response.body());
                                        };
                                    });
                                }
                            });
                        })
                        .setNegativeButton("Batal", (d, which) -> d.dismiss())
                        .show();
                return true;
            }

            @Override
            public void OnClick(KaryawanAdapter.ViewHolder holder, Karyawan karyawan) {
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
                            String nama       = etEditNama.getText().toString().trim();
                            String alamat     = etEditAlamat.getText().toString().trim();
                            String telp       = etEditTelp.getText().toString().trim();
                            String umurStr    = etEditUmur.getText().toString().trim();
                            String pendidikan = etEditPendidikan.getText().toString().trim();

                            if (nama.isEmpty() || alamat.isEmpty() || telp.isEmpty()
                                    || umurStr.isEmpty() || pendidikan.isEmpty()) {
                                Toast.makeText(holder.itemView.getContext(), "Semua field wajib diisi", Toast.LENGTH_SHORT).show();
                                return;
                            }
                            int umur;
                            try {
                                umur = Integer.parseInt(umurStr);
                            } catch (NumberFormatException ex) {
                                Toast.makeText(holder.itemView.getContext(), "Umur tidak valid", Toast.LENGTH_SHORT).show();
                                return;
                            }
                            if (umur <= 0) {
                                Toast.makeText(holder.itemView.getContext(), "Umur harus lebih dari 0", Toast.LENGTH_SHORT).show();
                                return;
                            }

                            HashMap<String, String> inputs = new HashMap<>();
                            inputs.put("kode", etEditKode.getText().toString().trim());
                            inputs.put("name", etEditNama.getText().toString().trim());
                            inputs.put("alamat", etEditAlamat.getText().toString().trim());
                            inputs.put("telp", etEditTelp.getText().toString().trim());
                            inputs.put("pendidikan", etEditPendidikan.getText().toString().trim());
                            String umurString = etEditUmur.getText().toString().trim();

                            try {
                                JSONObject jSON = new JSONObject(inputs);
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                    jSON.put("umur", umurString);
                                }

                                MediaType mediaType = MediaType.get("application/json; charset=utf-8");

                                RequestBody body = RequestBody.create(
                                        mediaType,
                                        jSON.toString()
                                );
                                Request request = new Request.Builder().url(url + "/karyawans/" + karyawan.getKode()).put(body).build();
                                client.newCall(request).enqueue(new Callback() {
                                    @Override
                                    public void onFailure(Call call, IOException e) {
                                        tvRes.setText("Update gagal, " + e.getMessage());
                                    }

                                    @Override
                                    public void onResponse(Call call, Response response) throws IOException {
                                        runOnUiThread(() -> {
                                            if (response.isSuccessful()){
                                                tvRes.setText("Berhasil update");
                                                fetchFromDb();
                                            } else {
                                                tvRes.setText("Err tidak bisa update, " + response.code() + " : " + response.body());
                                            };
                                        });
                                    }
                                });
                            } catch (JSONException | NumberFormatException e) {
                                tvRes.setText("Input error : " + e.getMessage());
                            }
//                            updateKaryawan(holder.itemView, karyawan.getKode(), nama, alamat, telp, pendidikan, umur);
                            dialog.dismiss();
                        }));
                dialog.show();
            }
        });
        rvKaryawans.setLayoutManager(new LinearLayoutManager(this));
        rvKaryawans.setAdapter(adapter);

        fetchFromDb();
        creatBtn.setOnClickListener(v -> {
            HashMap<String, String> inputs = new HashMap<>();
            inputs.put("kode", getAndTrim(etKode));
            inputs.put("name", getAndTrim(etNama));
            inputs.put("alamat", getAndTrim(etAlamat));
            inputs.put("telp", getAndTrim(etTelp));
            inputs.put("pendidikan", getAndTrim(etTelp));
            inputs.put("umur", getAndTrim(etUmur));

            FormBody.Builder builder = new FormBody.Builder();
            inputs.forEach(builder::add);
            FormBody body = builder.build();
            Request request = new Request.Builder().url(url + "/karyawans").post(body).build();
            client.newCall(request).enqueue(new Callback() {
                @Override
                public void onFailure(Call call, IOException e) {
                    runOnUiThread(() -> {
                        tvRes.setText("Gagal menyimpan, " + e.getMessage());
                    });
                }

                @Override
                public void onResponse(Call call, Response response) throws IOException {
                    runOnUiThread(() -> {
                        if (response.isSuccessful()){
                            tvRes.setText("Berhasil menyimpan");
                            etKode.setText("");
                            etNama.setText("");
                            etTelp.setText("");
                            etUmur.setText("");
                            etPendidikan.setText("");
                            etAlamat.setText("");
                            fetchFromDb();
                        } else {
                            tvRes.setText("Err tidak bisa save, " + response.code() + " : " + response.body());
                        };
                    });
                }
            });
        });


        socketManager = new WebSocketManager("172.16.55.250", "0klwbsury7wusyipmzg5", () -> runOnUiThread(() -> {
            if (screenactive) fetchFromDb();
        }), status -> {runOnUiThread(() -> {
            if (screenactive) conTv.setText(status);
        });});
    }
    public void fetchFromDb() {
        tvRes.setText("Mengambil data . . .");

        Request req = new Request.Builder()
                .url(url + "/karyawans")   // your list endpoint
                .build();

        client.newCall(req).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                runOnUiThread(() -> tvRes.setText("Gagal, " + e.getMessage()));
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                String body = response.body().string();
                try {
                    // Use ONE of these, depending on what the API returns:
//                    JSONArray arr = new JSONArray(body);                  // [ {...}, {...} ]
                    JSONArray arr = new JSONObject(body).getJSONArray("data");  // {"data":[...]}

                    List<Karyawan> list = new ArrayList<>();
                    for (int i = 0; i < arr.length(); i++) {
                        JSONObject o = arr.getJSONObject(i);
                        list.add(new Karyawan(
                                o.optString("kode"),
                                o.optString("name"),
                                o.optString("alamat"),
                                o.optString("telp"),
                                o.optString("pendidikan"),
                                o.optInt("umur")          // match your constructor order
                        ));
                    }

                    runOnUiThread(() -> {
                        karyawanList.clear();
                        karyawanList.addAll(list);           // same list object the adapter uses
                        adapter.notifyDataSetChanged();
                        tvRes.setText("Dimuat: " + list.size() + " data");
                    });
                } catch (JSONException e) {
                    runOnUiThread(() -> tvRes.setText("JSON error: " + e.getMessage()));
                }
            }
        });
    }
    public String getAndTrim(EditText et){
        return et.getText().toString().trim();
    }
}
