package com.example.gymbyga;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class LoginActivity extends AppCompatActivity {

    private EditText etContrasena;
    private Button btnAcceder;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        etContrasena = findViewById(R.id.etContrasena);
        btnAcceder = findViewById(R.id.btnAcceder);

        btnAcceder.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String password = etContrasena.getText().toString().trim();
                /* comparar password con "1234" usando equals */
                if (password.equals("1234")) {
                    Toast.makeText(LoginActivity.this, "¡Acceso correcto!", Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent(LoginActivity.this, MainActivity.class);
                    startActivity(intent);
                    finish();
                } else {
                    /* mensaje para contraseña incorrecta */
                    Toast.makeText(LoginActivity.this,"Incorrecta", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }
}