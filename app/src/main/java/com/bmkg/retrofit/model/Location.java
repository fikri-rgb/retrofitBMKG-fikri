package com.bmkg.retrofit.model;

public class Location {
    private String code;     // ADM / kode wilayah
    private String name;     // Nama wilayah (desa/kecamatan/kabupaten/prov)
    private String type;     // provinsi, kabupaten, kecamatan, desa
    private String parent;   // kode induk parent ("" untuk provinsi)

    public String getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    public String getType() {
        return type;
    }

    public String getParent() {
        return parent;
    }
}
