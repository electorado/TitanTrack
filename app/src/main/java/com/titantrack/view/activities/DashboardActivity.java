package com.titantrack.view.activities;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.titantrack.R;
import com.titantrack.view.fragments.HistoryFragment;
import com.titantrack.view.fragments.ProfileFragment;
import com.titantrack.view.fragments.RoutinesFragment;
import com.titantrack.view.fragments.WorkoutFragment;

public class DashboardActivity extends AppCompatActivity {

    private BottomNavigationView bottomNavigationView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        // Vinculación del componente inferior
        bottomNavigationView = findViewById(R.id.bottom_navigation);

        //Configuración del listener para navegación
        bottomNavigationView.setOnItemSelectedListener(item -> {
            Fragment selectedFragment = null;
            int itemId = item.getItemId();

            // Manejo de la navegación
            if (itemId == R.id.nav_routines) {
                selectedFragment = new RoutinesFragment();
            } else if (itemId == R.id.nav_workout) {
                selectedFragment = new WorkoutFragment();
            } else if (itemId == R.id.nav_history) {
                selectedFragment = new HistoryFragment();
            } else if (itemId == R.id.nav_profile) {
                selectedFragment = new ProfileFragment();
            }

            if (selectedFragment != null) {
                replaceFragment(selectedFragment);
                return true;
            }
            return false;
        });

        // Carga inicial solo si no hay estado previo guardado
        if (savedInstanceState == null) {
            bottomNavigationView.setSelectedItemId(R.id.nav_routines);
        }
    }

    private void replaceFragment(Fragment fragment) {
        FragmentManager fragmentManager = getSupportFragmentManager();
        fragmentManager.beginTransaction()
                .replace(R.id.nav_host_fragment, fragment)
                .commit();
    }
}
