package com.hangulwrite.app;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.appcompat.app.AppCompatDelegate;

import com.google.android.material.bottomnavigation.BottomNavigationView;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Ambil progres cloud saat aplikasi dibuka; materi tetap dapat dipakai offline.
        new ProgresManager(this).sinkronkanCloud();

        BottomNavigationView bottomNav = findViewById(R.id.bottom_nav);

        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            Fragment fragment = null;

            if (id == R.id.nav_beranda) {
                fragment = new BerandaFragment();
            } else if (id == R.id.nav_materi) {
                fragment = new MateriFragment();
            } else if (id == R.id.nav_latihan) {
                fragment = new LatihanFragment();
            } else if (id == R.id.nav_progres) {
                fragment = new ProgresFragment();
            }

            if (fragment == null) {
                return false;
            }

            // Bersihkan riwayat layar (misalnya layar Angka Korea) saat pindah tab
            getSupportFragmentManager()
                    .popBackStack(null, FragmentManager.POP_BACK_STACK_INCLUSIVE);

            getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.fragment_container, fragment)
                    .commit();
            return true;
        });

        // Mengetuk tab yang sedang aktif: kembali ke layar utama tab itu
        bottomNav.setOnItemReselectedListener(item ->
                getSupportFragmentManager()
                        .popBackStack(null, FragmentManager.POP_BACK_STACK_INCLUSIVE));

        getOnBackPressedDispatcher().addCallback(this,
                new androidx.activity.OnBackPressedCallback(true) {
                    @Override
                    public void handleOnBackPressed() {
                        if (getSupportFragmentManager().getBackStackEntryCount() > 0) {
                            getSupportFragmentManager().popBackStack();
                        } else if (bottomNav.getSelectedItemId() != R.id.nav_beranda) {
                            bottomNav.setSelectedItemId(R.id.nav_beranda);
                        } else {
                            setEnabled(false);
                            getOnBackPressedDispatcher().onBackPressed();
                        }
                    }
                });

        if (savedInstanceState == null) {
            bottomNav.setSelectedItemId(R.id.nav_beranda);
        }
    }
}