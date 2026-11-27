package com.example.login1;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;

public class RegisterActivity extends AppCompatActivity {

    private TextInputEditText emailRegisterEditText, passwordRegisterEditText, confirmPasswordEditText;
    private MaterialButton registerButton;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        emailRegisterEditText = findViewById(R.id.emailRegisterEditText);
        passwordRegisterEditText = findViewById(R.id.passwordRegisterEditText);
        confirmPasswordEditText = findViewById(R.id.confirmPasswordEditText);
        registerButton = findViewById(R.id.registerButton);

        mAuth = FirebaseAuth.getInstance();

        registerButton.setOnClickListener(v -> registrarUsuario());
    }

    private void registrarUsuario() {
        String email = String.valueOf(emailRegisterEditText.getText()).trim();
        String password = String.valueOf(passwordRegisterEditText.getText()).trim();
        String confirmPassword = String.valueOf(confirmPasswordEditText.getText()).trim();

        if (TextUtils.isEmpty(email)) {
            emailRegisterEditText.setError("Ingresa tu correo");
            emailRegisterEditText.requestFocus();
            return;
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            emailRegisterEditText.setError("Correo no válido");
            emailRegisterEditText.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(password)) {
            passwordRegisterEditText.setError("Ingresa tu contraseña");
            passwordRegisterEditText.requestFocus();
            return;
        }

        if (password.length() < 6) {
            passwordRegisterEditText.setError("Mínimo 6 caracteres");
            passwordRegisterEditText.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(confirmPassword)) {
            confirmPasswordEditText.setError("Confirma tu contraseña");
            confirmPasswordEditText.requestFocus();
            return;
        }

        if (!password.equals(confirmPassword)) {
            confirmPasswordEditText.setError("Las contraseñas no coinciden");
            confirmPasswordEditText.requestFocus();
            return;
        }

        registerButton.setEnabled(false);

        mAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {
                    registerButton.setEnabled(true);

                    if (task.isSuccessful()) {
                        Toast.makeText(this, "Usuario registrado correctamente", Toast.LENGTH_SHORT).show();
                        finish();
                    } else {
                        Toast.makeText(this,
                                "Error: " + task.getException().getMessage(),
                                Toast.LENGTH_LONG).show();
                    }
                });
    }
}
