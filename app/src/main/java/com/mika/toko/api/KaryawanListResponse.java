package com.mika.toko.api;

import com.mika.toko.karyawan.Karyawan;

import java.util.List;

// Bentuk JSON dari GET /karyawans -> {"data":[ {...}, {...} ]}
public class KaryawanListResponse {
    private List<Karyawan> data;

    public List<Karyawan> getData() { return data; }
}
