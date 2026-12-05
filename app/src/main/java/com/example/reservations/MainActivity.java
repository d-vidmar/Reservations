package com.example.reservations;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageButton;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        ImageButton btnPc = findViewById(R.id.imageButton);
        ImageButton btnPhone = findViewById(R.id.imageButton2);
        ImageButton btnPrinter = findViewById(R.id.imageButton3);

        btnPc.setOnClickListener(v -> openReservation("Računalnik"));
        btnPhone.setOnClickListener(v -> openReservation("Telefon"));
        btnPrinter.setOnClickListener(v -> openReservation("Tiskalnik"));
    }

    private void openReservation(String deviceName) {
        Intent intent = new Intent(MainActivity.this, Reservations.class);
        intent.putExtra("device_name", deviceName);
        startActivity(intent);
    }
}
