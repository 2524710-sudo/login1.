package com.example.login1;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.widget.CheckBox;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class LoginActivity extends AppCompatActivity {

    private TextInputEditText emailEditText, passwordEditText;
    private CheckBox rememberCheckBox;
    private TextView forgotPasswordText, registerText;
    private MaterialButton loginButton, googleButton;

    private SharedPreferences preferences;
    private static final String PREF_NAME = "auth_prefs";
    private static final String KEY_REMEMBER = "remember";
    private static final String KEY_EMAIL = "email";

    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        emailEditText = findViewById(R.id.emailEditText);
        passwordEditText = findViewById(R.id.passwordEditText);
        rememberCheckBox = findViewById(R.id.rememberCheckBox);
        forgotPasswordText = findViewById(R.id.forgotPasswordText);
        registerText = findViewById(R.id.registerText);
        loginButton = findViewById(R.id.loginButton);
        googleButton = findViewById(R.id.googleButton);

        preferences = getSharedPreferences(PREF_NAME, MODE_PRIVATE);
        mAuth = FirebaseAuth.getInstance();

        revisarSesionFirebase();

        loginButton.setOnClickListener(v -> iniciarSesion());

        registerText.setOnClickListener(v -> {
            Intent intent = new Intent(LoginActivity.this, RegisterActivity.class);
            startActivity(intent);
        });

        forgotPasswordText.setOnClickListener(v -> recuperarContrasena());

        googleButton.setOnClickListener(v -> {
            Toast.makeText(this, "Google Sign-In lo conectaremos después", Toast.LENGTH_SHORT).show();
        });
    }

    private void revisarSesionFirebase() {
        FirebaseUser user = mAuth.getCurrentUser();
        if (user != null) {
            Intent intent = new Intent(LoginActivity.this, HomeActivity.class);
            intent.putExtra("email", user.getEmail());
            startActivity(intent);
            finish();
        }
    }

    private void iniciarSesion() {
        String email = String.valueOf(emailEditText.getText()).trim();
        String password = String.valueOf(passwordEditText.getText()).trim();

        if (TextUtils.isEmpty(email)) {
            emailEditText.setError("Ingresa tu correo");
            emailEditText.requestFocus();
            return;
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            emailEditText.setError("Correo no válido");
            emailEditText.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(password)) {
            passwordEditText.setError("Ingresa tu contraseña");
            passwordEditText.requestFocus();
            return;
        }

        mAuth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {

                        if (rememberCheckBox.isChecked()) {
                            preferences.edit()
                                    .putBoolean(KEY_REMEMBER, true)
                                    .putString(KEY_EMAIL, email)
                                    .apply();
                        } else {
                            preferences.edit().clear().apply();
                        }

                        Toast.makeText(LoginActivity.this, "Inicio de sesión correcto", Toast.LENGTH_SHORT).show();

                        Intent intent = new Intent(LoginActivity.this, HomeActivity.class);
                        intent.putExtra("email", email);
                        startActivity(intent);
                        finish();

                    } else {
                        Toast.makeText(LoginActivity.this,
                                "Error: " + task.getException().getMessage(),
                                Toast.LENGTH_LONG).show();
                    }
                });
    }

    private void recuperarContrasena() {
        String email = String.valueOf(emailEditText.getText()).trim();

        if (TextUtils.isEmpty(email)) {
            emailEditText.setError("Escribe tu correo para recuperar contraseña");
            emailEditText.requestFocus();
            return;
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            emailEditText.setError("Correo no válido");
            emailEditText.requestFocus();
            return;
        }

        mAuth.sendPasswordResetEmail(email)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        Toast.makeText(this, "Correo de recuperación enviado", Toast.LENGTH_LONG).show();
                    } else {
                        Toast.makeText(this,
                                "Error: " + task.getException().getMessage(),
                                Toast.LENGTH_LONG).show();
                    }
                });
    }
}

