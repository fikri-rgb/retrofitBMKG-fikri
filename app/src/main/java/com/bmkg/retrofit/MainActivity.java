package com.bmkg.retrofit;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.Intent;
import android.os.Bundle;

import com.bmkg.retrofit.model.Location;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.io.InputStream;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    RecyclerView rvLokasi;

    // ====== VARIABEL PENTING UNTUK HIERARKI ======
    List<Location> allLocations;      // seluruh data lokasi.json
    List<Location> currentList;       // list yang sedang ditampilkan
    String currentParent = "";        // parent level saat ini ("" = level provinsi)

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        rvLokasi = findViewById(R.id.rvLokasi);
        rvLokasi.setLayoutManager(new LinearLayoutManager(this));

        // 1. Load seluruh lokasi
        allLocations = loadLocations();

        // 2. Tampilkan level pertama (Provinsi)
        showChildrenOfParent("");
    }

    // ====================================================
    // FUNGSI UTAMA UNTUK DRILL-DOWN HIERARKI
    // ====================================================
    private void showChildrenOfParent(String parentCode) {


        currentParent = parentCode;
        currentList = new ArrayList<>();

        for (Location loc : allLocations) {

            // Level provinsi (parent == "")
            if (parentCode.equals("")) {
                if (loc.getParent() == null || loc.getParent().isEmpty()) {
                    currentList.add(loc);
                }
            }
            // Level kab/kec/desa berdasarkan parent
            else {
                if (parentCode.equals(loc.getParent())) {
                    currentList.add(loc);
                }
            }
        }

        // Adapter untuk menampilkan list
        LocationAdapter adapter = new LocationAdapter(currentList, loc -> {

            // Jika type = desa → langsung buka WeatherActivity
            if ("desa".equals(loc.getType())) {

                Intent intent = new Intent(MainActivity.this, WeatherActivity.class);
                intent.putExtra("kode_wilayah", loc.getCode());  // ADM4
                startActivity(intent);

            } else {
                // Jika bukan desa → turun level ke bawah
                showChildrenOfParent(loc.getCode());
            }

        });

        rvLokasi.setAdapter(adapter);
    }

    // ====================================================
    // LOAD DATA lokasi.json
    // ====================================================
    private List<Location> loadLocations() {
        List<Location> list = new ArrayList<>();

        try {
            InputStream is = getAssets().open("lokasi.json");
            int size = is.available();
            byte[] buffer = new byte[size];
            is.read(buffer);
            is.close();

            String json = new String(buffer, "UTF-8");

            Gson gson = new Gson();
            Type listType = new TypeToken<List<Location>>() {}.getType();
            list = gson.fromJson(json, listType);

        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }

    // ====================================================
    // BACK BUTTON → KEMBALI KE LEVEL ATAS
    // ====================================================
    @Override
    public void onBackPressed() {

        // Jika masih di level provinsi → keluar aplikasi
        if (currentParent.equals("")) {
            super.onBackPressed();
            return;
        }

        // Mencari parent dari currentParent
        String parentOfParent = "";

        for (Location loc : allLocations) {
            if (loc.getCode().equals(currentParent)) {
                parentOfParent = loc.getParent();
                break;
            }
        }

        showChildrenOfParent(parentOfParent);
    }
}
