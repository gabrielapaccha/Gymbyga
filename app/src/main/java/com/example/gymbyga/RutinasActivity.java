package com.example.gymbyga;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class RutinasActivity extends AppCompatActivity {

    private EditText etIdEjercicio, etPeso, etRepeticiones;
    private Button btnGuardarRegistro;
    private TextView tvHistorial;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_rutinas);

        etIdEjercicio = findViewById(R.id.etIdEjercicio);
        etPeso = findViewById(R.id.etPeso);
        etRepeticiones = findViewById(R.id.etRepeticiones);
        btnGuardarRegistro = findViewById(R.id.btnGuardarRegistro);
        tvHistorial = findViewById(R.id.tvHistorial);

        btnGuardarRegistro.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                guardarRegistro();
            }
        });

        cargarHistorial();
    }

    private void guardarRegistro() {
        AdminSQLiteOpenHelper admin = new AdminSQLiteOpenHelper(this);
        SQLiteDatabase db = admin.getWritableDatabase();

        String idEj = etIdEjercicio.getText().toString().trim();
        String peso = etPeso.getText().toString().trim();
        String reps = etRepeticiones.getText().toString().trim();

        if (!idEj.isEmpty() && !peso.isEmpty() && !reps.isEmpty()) {
            String fechaActual = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(new Date());

            ContentValues registro = new ContentValues();
            registro.put("fecha", fechaActual);
            registro.put("peso_kg", Double.parseDouble(peso));
            registro.put("repeticiones", Integer.parseInt(reps));
            registro.put("id_ejercicio", Integer.parseInt(idEj));
            registro.put("id_rutina", 1); // Rutina por defecto

            long res = db.insert("registros", null, registro);
            db.close();

            if (res != -1) {
                Toast.makeText(this, "¡Serie guardada correctamente!", Toast.LENGTH_SHORT).show();
                etPeso.setText("");
                etRepeticiones.setText("");
                cargarHistorial();
            } else {
                Toast.makeText(this, "Error al guardar el registro", Toast.LENGTH_SHORT).show();
            }
        } else {
            Toast.makeText(this, "Por favor, completa todos los campos", Toast.LENGTH_SHORT).show();
        }
    }

    private void cargarHistorial() {
        AdminSQLiteOpenHelper admin = new AdminSQLiteOpenHelper(this);
        SQLiteDatabase db = admin.getReadableDatabase();

        Cursor cursor = db.rawQuery("SELECT r.fecha, e.nombre_ejercicio, r.peso_kg, r.repeticiones " +
                "FROM registros r " +
                "JOIN ejercicios e ON r.id_ejercicio = e.id_ejercicio " +
                "ORDER BY r.id_registro DESC", null);

        StringBuilder sb = new StringBuilder("--- ÚLTIMAS SERIES ---\n\n");
        if (cursor.moveToFirst()) {
            do {
                sb.append(cursor.getString(0)).append(" - ")
                        .append(cursor.getString(1)).append(": ")
                        .append(cursor.getDouble(2)).append(" kg x ")
                        .append(cursor.getInt(3)).append(" reps\n");
            } while (cursor.moveToNext());
        } else {
            sb.append("Aún no hay registros guardados.");
        }

        tvHistorial.setText(sb.toString());
        cursor.close();
        db.close();
    }
}