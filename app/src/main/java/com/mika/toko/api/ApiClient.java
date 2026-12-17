package com.mika.toko.api;

import android.content.Context;

import org.json.JSONObject;

import okhttp3.Interceptor;
import okhttp3.OkHttpClient;
import okhttp3.Request;

import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class ApiClient {
    private static final String BASE_URL = "http://172.16.55.250:8000/api/v1/";
    private static ApiService service;

    public static ApiService get(Context context) {
        if (service == null) {
            final Context app = context.getApplicationContext();

            Interceptor authInterceptor = chain -> {
                String token = app.getSharedPreferences("auth", Context.MODE_PRIVATE)
                        .getString("token", "");
                Request.Builder builder = chain.request().newBuilder()
                        .header("Accept", "application/json");
                if (!token.isEmpty()) {
                    builder.header("Authorization", "Bearer " + token);
                }
                return chain.proceed(builder.build());
            };

            HttpLoggingInterceptor logging = new HttpLoggingInterceptor();
            logging.setLevel(HttpLoggingInterceptor.Level.BODY);

            OkHttpClient client = new OkHttpClient.Builder()
                    .addInterceptor(authInterceptor)
                    .addInterceptor(logging)
                    .build();

            Retrofit retrofit = new Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .client(client)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();

            service = retrofit.create(ApiService.class);
        }
        return service;
    }

    public static String errorMessage(Response<?> response) {
        try {
            if (response.errorBody() != null) {
                String raw = response.errorBody().string();
                String msg = new JSONObject(raw).optString("message", "");
                if (!msg.isEmpty()) return msg;
            }
        } catch (Exception ignored) { }
        return "Kode " + response.code();
    }
}
