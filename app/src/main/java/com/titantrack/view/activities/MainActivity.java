package com.titantrack.view.activities;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import com.titantrack.R;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Punto de entrada temporal para auditar la interfaz estática
        setContentView(R.layout.activity_forgot_password);
    }
}