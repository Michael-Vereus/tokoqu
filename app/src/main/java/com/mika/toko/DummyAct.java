package com.mika.toko;x

import android.os.Bundle;
import android.util.Log;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.mika.toko.api.ApiClient;
import com.mika.toko.api.ApiService;
import com.mika.toko.api.KaryawanListResponse;
import com.mika.toko.api.ProductListResponse;
import com.mika.toko.karyawan.Karyawan;
import com.mika.toko.product.Product;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class DummyAct extends AppCompatActivity {
    private TextView dummyTv;
    private ApiService api;
    private final List<Karyawan> karyawanList = new ArrayList<>();


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_dummy);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        dummyTv = findViewById(R.id.dummyTv);
        api = ApiClient.get(this);
        api.getProducts().enqueue(new Callback<ProductListResponse>() {
            @Override
            public void onResponse(Call<ProductListResponse> call, Response<ProductListResponse> response) {
                if (response.isSuccessful() && response.body() != null && response.body().getData() != null) {
                    dummyTv.setText(response.body().toString());
                    List<Product> list = response.body().getData();
                    StringBuilder sb = new StringBuilder();
                    for (Product p : list) {
                        sb.append(p.getKode()).append(" - ")
                                .append(p.getName()).append(" | ")
                                .append(p.getCategory()).append(" | Rp ")
                                .append((long) p.getHarga()).append(" | stok: ")
                                .append(p.getStock())
                                .append("\n");
                    }
//                    dummyTv.setText(sb.toString());
                    String json = new com.google.gson.GsonBuilder().setPrettyPrinting().create()
                            .toJson(response.body());
                    dummyTv.setText(json);
                    Log.d("TEST", sb.toString());
                } else {
                    dummyTv.setText("Gagal, " + ApiClient.errorMessage(response));
                }
            }

            @Override
            public void onFailure(Call<ProductListResponse> call, Throwable t) {
                dummyTv.setText("Gagal, " + t.getMessage());
            }
        });
    }
}