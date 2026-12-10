package com.mika.toko;

public class APIConnection {
    private final String BASE_URL = "http://10.206.6.92:8000/api";
    private String SUFFIX ;
    public APIConnection(String SUFFIX){
        this.SUFFIX = SUFFIX;
    }
    
}
