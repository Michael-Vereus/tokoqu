package com.mika.toko.api;

import com.mika.toko.karyawan.Karyawan;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;

// Kontrak endpoint. Base URL = http://172.16.55.250:8000/api/v1/ (lihat ApiClient)
public interface ApiService {

    @POST("login")
    Call<LoginResponse> login(@Body LoginRequest request);

    @GET("karyawans")
    Call<KaryawanListResponse> getKaryawans();

    @POST("karyawans")
    Call<Void> createKaryawan(@Body Karyawan karyawan);

    @PUT("karyawans/{kode}")
    Call<Void> updateKaryawan(@Path("kode") String kode, @Body Karyawan karyawan);

    @DELETE("karyawans/{kode}")
    Call<Void> deleteKaryawan(@Path("kode") String kode);
    @GET("products")
    Call<ProductListResponse> getProducts();
}
