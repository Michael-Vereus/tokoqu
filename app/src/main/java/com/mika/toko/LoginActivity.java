package com.mika.toko;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.mika.toko.api.ApiClient;
import com.mika.toko.api.ApiService;
import com.mika.toko.api.LoginRequest;
import com.mika.toko.api.LoginResponse;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LoginActivity extends AppCompatActivity {
    TextView testTv;
    EditText emailEt, passwordEt;
    Button loginBtn, registerBtn;
    private SharedPreferences prefs;
    private ApiService api;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_login);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        prefs = getSharedPreferences("auth", MODE_PRIVATE);
        api = ApiClient.get(this);

        emailEt = findViewById(R.id.emailEt);
        passwordEt = findViewById(R.id.passwordEt);
        loginBtn = findViewById(R.id.loginBtn);
        registerBtn = findViewById(R.id.registerBtn);
        testTv = findViewById(R.id.testTv);

        loginBtn.setOnClickListener(v -> {
            String email = emailEt.getText().toString().trim();
            String passwd = passwordEt.getText().toString();
            if (email.isEmpty() || passwd.isEmpty()) {
                testTv.setText("Email dan Password tidak boleh kosong !");
                return;
            }
            doLogin(email, passwd);
        });
    }

    private void doLogin(String email, String passwd) {
        loginBtn.setEnabled(false);
        api.login(new LoginRequest(email, passwd)).enqueue(new Callback<LoginResponse>() {
            @Override
            public void onResponse(Call<LoginResponse> call, Response<LoginResponse> response) {
                loginBtn.setEnabled(true);
                if (response.isSuccessful() && response.body() != null
                        && response.body().getToken() != null) {
                    prefs.edit().putString("token", response.body().getToken()).apply();
                    startActivity(new Intent(LoginActivity.this, DummyAct.class));
                    finish();
                } else {
                    testTv.setText("Failed to login " + ApiClient.errorMessage(response));
                }
            }

            @Override
            public void onFailure(Call<LoginResponse> call, Throwable t) {
                loginBtn.setEnabled(true);
                testTv.setText("Failed to greet : " + t.getMessage());
            }
        });
    }
}
