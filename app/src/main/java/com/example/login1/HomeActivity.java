package com.example.login1;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class HomeActivity extends AppCompatActivity {

    private TextView welcomeText;
    private Button logoutButton;

    private SharedPreferences preferences;
    private FirebaseAuth auth;

    private static final String PREF_NAME = "auth_prefs";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        // Inicializar componentes
        welcomeText = findViewById(R.id.welcomeText);
        logoutButton = findViewById(R.id.logoutButton);

        // Inicializar Firebase
        auth = FirebaseAuth.getInstance();

        // Inicializar SharedPreferences
        preferences = getSharedPreferences(PREF_NAME, MODE_PRIVATE);

        // Obtener usuario actual
        FirebaseUser user = auth.getCurrentUser();

        // Mostrar mensaje de bienvenida
        if (user != null) {
            String email = user.getEmail();

            if (email != null) {
                welcomeText.setText("Bienvenido: " + email);
            } else {
                welcomeText.setText("Bienvenido");
            }
        } else {
            // Si no hay usuario, regresar al Login
            regresarLogin();
        }

        // Acción del botón cerrar sesión
        logoutButton.setOnClickListener(v -> {

            // Cerrar sesión en Firebase
            auth.signOut();

            // Limpiar preferencias
            preferences.edit().clear().apply();

            // Regresar al Login
            regresarLogin();
        });
    }

    private void regresarLogin() {

        Intent intent = new Intent(HomeActivity.this, LoginActivity.class);

        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK |
                Intent.FLAG_ACTIVITY_CLEAR_TASK);

        startActivity(intent);
        finish();
    }
}