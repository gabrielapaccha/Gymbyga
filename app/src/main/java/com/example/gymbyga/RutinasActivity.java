package com.example.gymbyga;

import android.content.ContentValues;
import android.content.DialogInterface;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

public class RutinasActivity extends AppCompatActivity {

    private Spinner spRutina, spEjercicio;
    private EditText etPeso, etRepeticiones;
    private Button btnGuardarRegistro, btnBorrarSeries, btnVolverMain;
    private TextView tvMarcaMaxima;
    private RecyclerView rvHistorial;
    private RegistroAdapter adapterHistorial;

    private ArrayList<Rutina> listaRutinas;
    private ArrayList<Ejercicio> listaEjercicios;
    private ArrayList<Registro> listaRegistros;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_rutinas);

        spRutina = findViewById(R.id.spRutina);
        spEjercicio = findViewById(R.id.spEjercicio);
        etPeso = findViewById(R.id.etPeso);
        etRepeticiones = findViewById(R.id.etRepeticiones);
        btnGuardarRegistro = findViewById(R.id.btnGuardarRegistro);
        btnBorrarSeries = findViewById(R.id.btnBorrarSeries);
        btnVolverMain = findViewById(R.id.btnVolverMain);
        tvMarcaMaxima = findViewById(R.id.tvMarcaMaxima);
        rvHistorial = findViewById(R.id.rvHistorial);

        listaRutinas = new ArrayList<>();
        listaEjercicios = new ArrayList<>();
        listaRegistros = new ArrayList<>();

        // Configuro el RecyclerView con su adaptador
        rvHistorial.setLayoutManager(new LinearLayoutManager(this));
        adapterHistorial = new RegistroAdapter(listaRegistros);
        rvHistorial.setAdapter(adapterHistorial);

        cargarRutinasEnSpinner();
        cargarEjerciciosEnSpinner();

        // Actualizo el historial cada vez que cambio de ejercicio en el desplegable
        spEjercicio.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                cargarHistorial();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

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

        btnBorrarSeries.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                confirmarBorrado();
            }
        });

        cargarHistorial();
    }

    // Cargo las rutinas de la bd en su spinner
    private void cargarRutinasEnSpinner() {
        listaRutinas.clear();
        AdminSQLiteOpenHelper admin = new AdminSQLiteOpenHelper(this);
        SQLiteDatabase db = admin.getReadableDatabase();

        Cursor cursor = db.rawQuery("SELECT id_rutina, nombre_rutina, descripcion FROM rutinas", null);
        if (cursor.moveToFirst()) {
            do {
                Rutina rut = new Rutina(cursor.getInt(0), cursor.getString(1), cursor.getString(2));
                listaRutinas.add(rut);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();

        ArrayAdapter<Rutina> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, listaRutinas);
        spRutina.setAdapter(adapter);
    }

    // Cargo los ejercicios de la bd en el spinner para elegir por nombre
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
        if (listaEjercicios.isEmpty() || listaRutinas.isEmpty()) {
            Toast.makeText(this, "Primero crea algún ejercicio en la pantalla anterior", Toast.LENGTH_SHORT).show();
            return;
        }

        String peso = etPeso.getText().toString().trim();
        String reps = etRepeticiones.getText().toString().trim();

        if (!peso.isEmpty() && !reps.isEmpty()) {
            double pesoNum;
            int repsNum;

            // Controlo que no pete si meten coma en vez de punto o un formato raro
            try {
                pesoNum = Double.parseDouble(peso.replace(',', '.'));
                repsNum = Integer.parseInt(reps);
            } catch (NumberFormatException e) {
                Log.e("Gymbyga", "Formato numérico no válido al guardar serie");
                Toast.makeText(this, "Introduce un peso y repeticiones válidos", Toast.LENGTH_SHORT).show();
                return;
            }

            // Evito que guarden 0 o números negativos
            if (pesoNum <= 0 || repsNum <= 0) {
                Log.e("Gymbyga", "Intento de guardar peso o repeticiones <= 0");
                Toast.makeText(this, "El peso y las repeticiones deben ser mayores que 0", Toast.LENGTH_SHORT).show();
                return;
            }

            Rutina rutinaSeleccionada = (Rutina) spRutina.getSelectedItem();
            Ejercicio ejercicioSeleccionado = (Ejercicio) spEjercicio.getSelectedItem();
            String fechaActual = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(new Date());

            Registro nuevoRegistro = new Registro(
                    0,
                    fechaActual,
                    pesoNum,
                    repsNum,
                    ejercicioSeleccionado.getIdEjercicio(),
                    rutinaSeleccionada.getIdRutina()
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
                Log.d("Gymbyga", "Serie guardada, id=" + res);
                Toast.makeText(this, "Serie guardada", Toast.LENGTH_SHORT).show();
                etPeso.setText("");
                etRepeticiones.setText("");
                cargarHistorial();
            } else {
                Log.e("Gymbyga", "Error al guardar la serie en SQLite");
                Toast.makeText(this, "Error al guardar", Toast.LENGTH_SHORT).show();
            }
        } else {
            Toast.makeText(this, "Completa el peso y las repeticiones", Toast.LENGTH_SHORT).show();
        }
    }

    // Pregunto antes de borrar para no hacerlo sin querer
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
            Log.d("Gymbyga", "Series borradas: " + filasBorradas);
            Toast.makeText(this, "Series borradas: " + filasBorradas, Toast.LENGTH_SHORT).show();
            cargarHistorial();
        } else {
            Toast.makeText(this, "No hay series para borrar", Toast.LENGTH_SHORT).show();
        }
    }

    // Filtro el historial por el ejercicio elegido en el spinner y actualizo el RecyclerView
    private void cargarHistorial() {
        listaRegistros.clear();

        if (listaEjercicios.isEmpty()) {
            tvMarcaMaxima.setText("Crea primero algún ejercicio para ver tu progreso.");
            adapterHistorial.notifyDataSetChanged();
            return;
        }

        Ejercicio ejercicioSeleccionado = (Ejercicio) spEjercicio.getSelectedItem();
        String idEjStr = String.valueOf(ejercicioSeleccionado.getIdEjercicio());

        AdminSQLiteOpenHelper admin = new AdminSQLiteOpenHelper(this);
        SQLiteDatabase db = admin.getReadableDatabase();

        // Saco el peso máximo levantado en este ejercicio
        double marcaMaxima = 0;
        Cursor cursorMax = db.rawQuery("SELECT MAX(peso_kg) FROM registros WHERE id_ejercicio = ?", new String[]{idEjStr});
        if (cursorMax.moveToFirst() && !cursorMax.isNull(0)) {
            marcaMaxima = cursorMax.getDouble(0);
        }
        cursorMax.close();

        tvMarcaMaxima.setText("Marca máxima (" + ejercicioSeleccionado.getNombreEjercicio() + "): " + marcaMaxima + " kg");

        // Cargo las series solo de este ejercicio ordenadas en el tiempo
        Cursor cursor = db.rawQuery("SELECT r.id_registro, r.fecha, r.peso_kg, r.repeticiones, r.id_ejercicio, r.id_rutina, ru.nombre_rutina " +
                "FROM registros r " +
                "JOIN rutinas ru ON r.id_rutina = ru.id_rutina " +
                "WHERE r.id_ejercicio = ? " +
                "ORDER BY r.id_registro ASC", new String[]{idEjStr});

        if (cursor.moveToFirst()) {
            do {
                Registro reg = new Registro(
                        cursor.getInt(0),
                        cursor.getString(1),
                        cursor.getDouble(2),
                        cursor.getInt(3),
                        cursor.getInt(4),
                        cursor.getInt(5)
                );
                reg.setNombreRutina(cursor.getString(6));
                listaRegistros.add(reg);
            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();

        adapterHistorial.notifyDataSetChanged();
    }
}