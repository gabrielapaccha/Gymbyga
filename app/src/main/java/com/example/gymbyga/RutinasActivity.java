package com.example.gymbyga;

import android.content.ContentValues;
import android.content.DialogInterface;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

public class RutinasActivity extends AppCompatActivity {

    private Spinner spEjercicio;
    private EditText etPeso, etRepeticiones;
    private Button btnGuardarRegistro, btnBorrarRutina, btnVolverMain;
    private TextView tvHistorial;
    private ArrayList<Ejercicio> listaEjercicios;
    private ArrayList<Registro> listaRegistros;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_rutinas);

        spEjercicio = findViewById(R.id.spEjercicio);
        etPeso = findViewById(R.id.etPeso);
        etRepeticiones = findViewById(R.id.etRepeticiones);
        btnGuardarRegistro = findViewById(R.id.btnGuardarRegistro);
        btnBorrarRutina = findViewById(R.id.btnBorrarRutina);
        btnVolverMain = findViewById(R.id.btnVolverMain);
        tvHistorial = findViewById(R.id.tvHistorial);

        listaEjercicios = new ArrayList<>();
        listaRegistros = new ArrayList<>();

        cargarEjerciciosEnSpinner();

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

    private void cargarEjerciciosEnSpinner() {
        listaEjercicios.clear();
        AdminSQLiteOpenHelper admin = new AdminSQLiteOpenHelper(this);
        SQLiteDatabase db = admin.getReadableDatabase();

        Cursor cursor = db.rawQuery("SELECT id_ejercicio, nombre_ejercicio, id_grupo FROM ejercicios", null);
        if (cursor.moveToFirst()) {
            do {
                Ejercicio ej = new Ejercicio(cursor.getInt(0), cursor.getString(1), cursor.getInt(2));
                listaEjercicios.add(ej);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();

        ArrayAdapter<Ejercicio> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, listaEjercicios);
        spEjercicio.setAdapter(adapter);
    }

    private void guardarRegistro() {
        if (listaEjercicios.isEmpty()) {
            Toast.makeText(this, "Primero crea algún ejercicio en la pantalla anterior", Toast.LENGTH_SHORT).show();
            return;
        }

        String peso = etPeso.getText().toString().trim();
        String reps = etRepeticiones.getText().toString().trim();

        if (!peso.isEmpty() && !reps.isEmpty()) {
            Ejercicio ejercicioSeleccionado = (Ejercicio) spEjercicio.getSelectedItem();
            String fechaActual = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(new Date());

            Registro nuevoRegistro = new Registro(
                    0,
                    fechaActual,
                    Double.parseDouble(peso),
                    Integer.parseInt(reps),
                    ejercicioSeleccionado.getIdEjercicio(),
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
            Toast.makeText(this, "Completa el peso y las repeticiones", Toast.LENGTH_SHORT).show();
        }
    }

    private void confirmarBorrado() {
        if (listaEjercicios.isEmpty()) {
            Toast.makeText(this, "No hay ejercicios registrados", Toast.LENGTH_SHORT).show();
            return;
        }

        final Ejercicio ejercicioSeleccionado = (Ejercicio) spEjercicio.getSelectedItem();

        AlertDialog.Builder alerta = new AlertDialog.Builder(this);
        alerta.setTitle("Borrar series");
        alerta.setMessage("¿Qué quieres borrar?");
        alerta.setPositiveButton("Solo de " + ejercicioSeleccionado.getNombreEjercicio(), new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                borrarRegistros(ejercicioSeleccionado.getIdEjercicio());
            }
        });
        alerta.setNeutralButton("Borrar TODAS", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                borrarRegistros(-1);
            }
        });
        alerta.setNegativeButton("Cancelar", null);
        alerta.show();
    }

    private void borrarRegistros(int idEjercicio) {
        AdminSQLiteOpenHelper admin = new AdminSQLiteOpenHelper(this);
        SQLiteDatabase db = admin.getWritableDatabase();

        int filasBorradas;
        if (idEjercicio == -1) {
            filasBorradas = db.delete("registros", null, null);
        } else {
            filasBorradas = db.delete("registros", "id_ejercicio = ?", new String[]{String.valueOf(idEjercicio)});
        }
        db.close();

        if (filasBorradas > 0) {
            Toast.makeText(this, "Series borradas: " + filasBorradas, Toast.LENGTH_SHORT).show();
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

                textoHistorial += reg.getFecha() + " - "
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