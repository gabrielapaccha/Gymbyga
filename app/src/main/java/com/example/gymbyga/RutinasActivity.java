package com.example.gymbyga;

import android.content.ContentValues;
import android.content.DialogInterface;
import android.database.Cursor;
import android.database.sqlite.SQLiteConstraintException;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.text.InputType;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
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
    private Button btnNuevaRutina, btnEditarRutina, btnBorrarRutina;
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
        btnNuevaRutina = findViewById(R.id.btnNuevaRutina);
        btnEditarRutina = findViewById(R.id.btnEditarRutina);
        btnBorrarRutina = findViewById(R.id.btnBorrarRutina);
        tvMarcaMaxima = findViewById(R.id.tvMarcaMaxima);
        rvHistorial = findViewById(R.id.rvHistorial);

        listaRutinas = new ArrayList<>();
        listaEjercicios = new ArrayList<>();
        listaRegistros = new ArrayList<>();

        // Configuro el RecyclerView con su adaptador y el evento de pulsación larga
        rvHistorial.setLayoutManager(new LinearLayoutManager(this));
        adapterHistorial = new RegistroAdapter(listaRegistros, new RegistroAdapter.OnRegistroLongClick() {
            @Override
            public void alMantenerPulsado(Registro reg) {
                editarRegistro(reg);
            }
        });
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

        btnNuevaRutina.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                nuevaRutina();
            }
        });

        btnEditarRutina.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                renombrarRutina();
            }
        });

        btnBorrarRutina.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                borrarRutina();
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

    // Abro un cuadro de diálogo para añadir una rutina nueva
    private void nuevaRutina() {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(50, 20, 50, 0);

        final EditText etNombre = new EditText(this);
        etNombre.setHint("Nombre (Ej. Pierna fuerza)");
        layout.addView(etNombre);

        final EditText etDesc = new EditText(this);
        etDesc.setHint("Descripción (opcional)");
        layout.addView(etDesc);

        AlertDialog.Builder alerta = new AlertDialog.Builder(this);
        alerta.setTitle("Nueva Rutina");
        alerta.setView(layout);
        alerta.setPositiveButton("Guardar", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                String nombre = etNombre.getText().toString().trim();
                String desc = etDesc.getText().toString().trim();
                if (!nombre.isEmpty()) {
                    AdminSQLiteOpenHelper admin = new AdminSQLiteOpenHelper(RutinasActivity.this);
                    SQLiteDatabase db = admin.getWritableDatabase();

                    ContentValues v = new ContentValues();
                    v.put("nombre_rutina", nombre);
                    v.put("descripcion", desc.isEmpty() ? "Sin descripción" : desc);

                    long res = db.insert("rutinas", null, v);
                    db.close();

                    if (res != -1) {
                        Log.d("Gymbyga", "Rutina creada: " + nombre);
                        Toast.makeText(RutinasActivity.this, "Rutina añadida", Toast.LENGTH_SHORT).show();
                        cargarRutinasEnSpinner();
                    } else {
                        Log.e("Gymbyga", "Error al crear la rutina (posible duplicado): " + nombre);
                        Toast.makeText(RutinasActivity.this, "Ya existe una rutina con ese nombre", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(RutinasActivity.this, "Escribe el nombre de la rutina", Toast.LENGTH_SHORT).show();
                }
            }
        });
        alerta.setNegativeButton("Cancelar", null);
        alerta.show();
    }

    // Cambio el nombre y descripción de la rutina seleccionada
    private void renombrarRutina() {
        if (listaRutinas.isEmpty()) {
            Toast.makeText(this, "No hay rutinas para editar", Toast.LENGTH_SHORT).show();
            return;
        }

        final Rutina rutinaActual = (Rutina) spRutina.getSelectedItem();

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(50, 20, 50, 0);

        final EditText etNombre = new EditText(this);
        etNombre.setText(rutinaActual.getNombreRutina());
        layout.addView(etNombre);

        final EditText etDesc = new EditText(this);
        etDesc.setText(rutinaActual.getDescripcion());
        layout.addView(etDesc);

        AlertDialog.Builder alerta = new AlertDialog.Builder(this);
        alerta.setTitle("Modificar Rutina");
        alerta.setView(layout);
        alerta.setPositiveButton("Actualizar", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                String nombreNuevo = etNombre.getText().toString().trim();
                String descNueva = etDesc.getText().toString().trim();
                if (!nombreNuevo.isEmpty()) {
                    AdminSQLiteOpenHelper admin = new AdminSQLiteOpenHelper(RutinasActivity.this);
                    SQLiteDatabase db = admin.getWritableDatabase();

                    ContentValues v = new ContentValues();
                    v.put("nombre_rutina", nombreNuevo);
                    v.put("descripcion", descNueva);

                    try {
                        int filas = db.update("rutinas", v, "id_rutina = ?", new String[]{String.valueOf(rutinaActual.getIdRutina())});
                        if (filas > 0) {
                            Log.d("Gymbyga", "Rutina actualizada: " + nombreNuevo);
                            Toast.makeText(RutinasActivity.this, "Rutina actualizada", Toast.LENGTH_SHORT).show();
                            cargarRutinasEnSpinner();
                            cargarHistorial();
                        }
                    } catch (SQLiteConstraintException e) {
                        Log.e("Gymbyga", "Nombre de rutina duplicado al actualizar: " + nombreNuevo);
                        Toast.makeText(RutinasActivity.this, "Ya existe una rutina con ese nombre", Toast.LENGTH_SHORT).show();
                    } finally {
                        db.close();
                    }
                } else {
                    Toast.makeText(RutinasActivity.this, "Escribe un nombre", Toast.LENGTH_SHORT).show();
                }
            }
        });
        alerta.setNegativeButton("Cancelar", null);
        alerta.show();
    }

    // Borro la rutina seleccionada (ON DELETE CASCADE borra sus series asociadas)
    private void borrarRutina() {
        if (listaRutinas.isEmpty()) {
            Toast.makeText(this, "No hay rutinas para borrar", Toast.LENGTH_SHORT).show();
            return;
        }

        final Rutina rutinaActual = (Rutina) spRutina.getSelectedItem();

        AlertDialog.Builder alerta = new AlertDialog.Builder(this);
        alerta.setTitle("Borrar Rutina");
        alerta.setMessage("¿Seguro que quieres borrar '" + rutinaActual.getNombreRutina() + "' y sus series asociadas?");
        alerta.setPositiveButton("Sí, borrar", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                AdminSQLiteOpenHelper admin = new AdminSQLiteOpenHelper(RutinasActivity.this);
                SQLiteDatabase db = admin.getWritableDatabase();

                int filas = db.delete("rutinas", "id_rutina = ?", new String[]{String.valueOf(rutinaActual.getIdRutina())});
                db.close();

                if (filas > 0) {
                    Log.d("Gymbyga", "Rutina eliminada: " + rutinaActual.getNombreRutina());
                    Toast.makeText(RutinasActivity.this, "Rutina eliminada", Toast.LENGTH_SHORT).show();
                    cargarRutinasEnSpinner();
                    cargarHistorial();
                }
            }
        });
        alerta.setNegativeButton("Cancelar", null);
        alerta.show();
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
        if (listaEjercicios.isEmpty()) {
            Toast.makeText(this, "Primero crea algún ejercicio en la pantalla anterior", Toast.LENGTH_SHORT).show();
            return;
        }
        if (listaRutinas.isEmpty()) {
            Toast.makeText(this, "Primero crea alguna rutina", Toast.LENGTH_SHORT).show();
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

    // Abro un diálogo para editar el peso y las repeticiones al mantener pulsada una serie
    private void editarRegistro(final Registro reg) {
        final EditText etPesoEdit = new EditText(this);
        final EditText etRepsEdit = new EditText(this);
        etPesoEdit.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        etRepsEdit.setInputType(InputType.TYPE_CLASS_NUMBER);
        etPesoEdit.setText(String.valueOf(reg.getPesoKg()));
        etRepsEdit.setText(String.valueOf(reg.getRepeticiones()));

        LinearLayout capa = new LinearLayout(this);
        capa.setOrientation(LinearLayout.VERTICAL);
        capa.setPadding(50, 20, 50, 0);
        capa.addView(etPesoEdit);
        capa.addView(etRepsEdit);

        AlertDialog.Builder alerta = new AlertDialog.Builder(this);
        alerta.setTitle("Editar serie");
        alerta.setView(capa);
        alerta.setPositiveButton("Actualizar", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                String pesoTxt = etPesoEdit.getText().toString().trim();
                String repsTxt = etRepsEdit.getText().toString().trim();

                double nuevoPeso;
                int nuevasReps;
                try {
                    nuevoPeso = Double.parseDouble(pesoTxt.replace(',', '.'));
                    nuevasReps = Integer.parseInt(repsTxt);
                } catch (NumberFormatException e) {
                    Log.e("Gymbyga", "Error de formato al editar serie");
                    Toast.makeText(RutinasActivity.this, "Introduce valores válidos", Toast.LENGTH_SHORT).show();
                    return;
                }

                if (nuevoPeso <= 0 || nuevasReps <= 0) {
                    Toast.makeText(RutinasActivity.this, "Deben ser mayores que 0", Toast.LENGTH_SHORT).show();
                    return;
                }

                AdminSQLiteOpenHelper admin = new AdminSQLiteOpenHelper(RutinasActivity.this);
                SQLiteDatabase db = admin.getWritableDatabase();

                ContentValues valores = new ContentValues();
                valores.put("peso_kg", nuevoPeso);
                valores.put("repeticiones", nuevasReps);

                int filas = db.update("registros", valores, "id_registro = ?", new String[]{String.valueOf(reg.getIdRegistro())});
                db.close();

                if (filas > 0) {
                    Log.d("Gymbyga", "Serie actualizada, id=" + reg.getIdRegistro());
                    Toast.makeText(RutinasActivity.this, "Serie actualizada", Toast.LENGTH_SHORT).show();
                    cargarHistorial();
                }
            }
        });
        alerta.setNegativeButton("Cancelar", null);
        alerta.show();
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

    // Filtro el historial por el ejercicio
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

        // Cargo las series solo de este ejercicio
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