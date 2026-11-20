package com.example.gymbyga;

import android.content.ContentValues;
import android.content.DialogInterface;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

public class RutinasActivity extends AppCompatActivity {

    private EditText etIdEjercicio, etPeso, etRepeticiones;
    private Button btnGuardarRegistro, btnBorrarRutina, btnVolverMain;
    private TextView tvHistorial;
    private ArrayList<Registro> listaRegistros;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_rutinas);

        etIdEjercicio = findViewById(R.id.etIdEjercicio);
        etPeso = findViewById(R.id.etPeso);
        etRepeticiones = findViewById(R.id.etRepeticiones);
        btnGuardarRegistro = findViewById(R.id.btnGuardarRegistro);
        btnBorrarRutina = findViewById(R.id.btnBorrarRutina);
        btnVolverMain = findViewById(R.id.btnVolverMain);
        tvHistorial = findViewById(R.id.tvHistorial);

        listaRegistros = new ArrayList<>();

        btnVolverMain.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        btnGuardarRegistro.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                guardarRegistro();
            }
        });

        btnBorrarRutina.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                confirmarBorrado();
            }
        });

        cargarHistorial();
    }

    private void guardarRegistro() {
        String idEj = etIdEjercicio.getText().toString().trim();
        String peso = etPeso.getText().toString().trim();
        String reps = etRepeticiones.getText().toString().trim();

        if (!idEj.isEmpty() && !peso.isEmpty() && !reps.isEmpty()) {
            String fechaActual = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(new Date());

            Registro nuevoRegistro = new Registro(
                    0,
                    fechaActual,
                    Double.parseDouble(peso),
                    Integer.parseInt(reps),
                    Integer.parseInt(idEj),
                    1
            );

            AdminSQLiteOpenHelper admin = new AdminSQLiteOpenHelper(this);
            SQLiteDatabase db = admin.getWritableDatabase();

            ContentValues registro = new ContentValues();
            registro.put("fecha", nuevoRegistro.getFecha());
            registro.put("peso_kg", nuevoRegistro.getPesoKg());
            registro.put("repeticiones", nuevoRegistro.getRepeticiones());
            registro.put("id_ejercicio", nuevoRegistro.getIdEjercicio());
            registro.put("id_rutina", nuevoRegistro.getIdRutina());

            long res = db.insert("registros", null, registro);
            db.close();

            if (res != -1) {
                Toast.makeText(this, "Serie guardada", Toast.LENGTH_SHORT).show();
                etPeso.setText("");
                etRepeticiones.setText("");
                cargarHistorial();
            } else {
                Toast.makeText(this, "Error al guardar", Toast.LENGTH_SHORT).show();
            }
        } else {
            Toast.makeText(this, "Completa todos los campos", Toast.LENGTH_SHORT).show();
        }
    }

    private void confirmarBorrado() {
        final String idEj = etIdEjercicio.getText().toString().trim();
        String mensaje;

        if (idEj.isEmpty()) {
            mensaje = "¿Quieres borrar todas las series de la rutina?";
        } else {
            mensaje = "¿Quieres borrar las series del ejercicio con ID " + idEj + "?";
        }

        AlertDialog.Builder alerta = new AlertDialog.Builder(this);
        alerta.setTitle("Borrar rutina");
        alerta.setMessage(mensaje);
        alerta.setPositiveButton("Sí", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                borrarRegistros(idEj);
            }
        });
        alerta.setNegativeButton("Cancelar", null);
        alerta.show();
    }

    private void borrarRegistros(String idEj) {
        AdminSQLiteOpenHelper admin = new AdminSQLiteOpenHelper(this);
        SQLiteDatabase db = admin.getWritableDatabase();

        int filasBorradas;
        if (idEj.isEmpty()) {
            filasBorradas = db.delete("registros", null, null);
        } else {
            filasBorradas = db.delete("registros", "id_ejercicio = ?", new String[]{idEj});
        }
        db.close();

        if (filasBorradas > 0) {
            Toast.makeText(this, "Series borradas: " + filasBorradas, Toast.LENGTH_SHORT).show();
            etIdEjercicio.setText("");
            etPeso.setText("");
            etRepeticiones.setText("");
            cargarHistorial();
        } else {
            Toast.makeText(this, "No hay series para borrar", Toast.LENGTH_SHORT).show();
        }
    }

    private void cargarHistorial() {
        listaRegistros.clear();
        AdminSQLiteOpenHelper admin = new AdminSQLiteOpenHelper(this);
        SQLiteDatabase db = admin.getReadableDatabase();

        Cursor cursor = db.rawQuery("SELECT r.id_registro, r.fecha, e.nombre_ejercicio, r.peso_kg, r.repeticiones, e.id_ejercicio, r.id_rutina " +
                "FROM registros r " +
                "JOIN ejercicios e ON r.id_ejercicio = e.id_ejercicio " +
                "ORDER BY r.id_registro DESC", null);

        String textoHistorial = "--- ÚLTIMAS SERIES ---\n\n";
        if (cursor.moveToFirst()) {
            do {
                Registro reg = new Registro(
                        cursor.getInt(0),
                        cursor.getString(1),
                        cursor.getDouble(3),
                        cursor.getInt(4),
                        cursor.getInt(5),
                        cursor.getInt(6)
                );
                listaRegistros.add(reg);

                textoHistorial += "[ID Ej: " + reg.getIdEjercicio() + "] "
                        + reg.getFecha() + " - "
                        + cursor.getString(2) + ": "
                        + reg.getPesoKg() + " kg x "
                        + reg.getRepeticiones() + " reps\n";
            } while (cursor.moveToNext());
        } else {
            textoHistorial += "Aún no hay registros guardados.";
        }

        tvHistorial.setText(textoHistorial);
        cursor.close();
        db.close();
    }
}