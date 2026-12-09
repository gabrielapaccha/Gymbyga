package com.example.gymbyga;

import android.content.ContentValues;
import android.content.DialogInterface;
import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteConstraintException;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    private EditText etNombreEjercicio;
    private Spinner spGrupoMuscular;
    private Button btnGuardar, btnBuscar, btnModificar, btnBorrarEjercicio, btnIrARutinas, btnVolverLogin;
    private Button btnNuevoGrupo, btnEditarGrupo, btnBorrarGrupo;
    private TextView tvResultado;

    // Guardo los nombres y los ids por separado para saber luego qué id toca según lo que elija en el spinner
    private ArrayList<String> listaNombresGrupos;
    private ArrayList<Integer> listaIdsGrupos;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        etNombreEjercicio = findViewById(R.id.etNombreEjercicio);
        spGrupoMuscular = findViewById(R.id.spGrupoMuscular);
        btnGuardar = findViewById(R.id.btnGuardar);
        btnBuscar = findViewById(R.id.btnBuscar);
        btnModificar = findViewById(R.id.btnModificar);
        btnBorrarEjercicio = findViewById(R.id.btnBorrarEjercicio);
        btnIrARutinas = findViewById(R.id.btnIrARutinas);
        btnVolverLogin = findViewById(R.id.btnVolverLogin);
        btnNuevoGrupo = findViewById(R.id.btnNuevoGrupo);
        btnEditarGrupo = findViewById(R.id.btnEditarGrupo);
        btnBorrarGrupo = findViewById(R.id.btnBorrarGrupo);
        tvResultado = findViewById(R.id.tvResultado);

        cargarGruposMusculares();

        btnVolverLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, LoginActivity.class);
                startActivity(intent);
                finish(); // cierro esta pantalla para no volver atrás sin contraseña
            }
        });

        btnNuevoGrupo.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                nuevoGrupo();
            }
        });

        btnEditarGrupo.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                renombrarGrupo();
            }
        });

        btnBorrarGrupo.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                borrarGrupo();
            }
        });

        btnGuardar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                guardarEjercicio();
            }
        });

        btnBuscar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                buscarEjercicio();
            }
        });

        btnModificar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                modificarEjercicio();
            }
        });

        btnBorrarEjercicio.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                borrarEjercicio();
            }
        });

        btnIrARutinas.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, RutinasActivity.class);
                startActivity(intent);
            }
        });
    }

    // Cargo los grupos de la bd en el desplegable
    private void cargarGruposMusculares() {
        listaNombresGrupos = new ArrayList<>();
        listaIdsGrupos = new ArrayList<>();

        AdminSQLiteOpenHelper admin = new AdminSQLiteOpenHelper(this);
        SQLiteDatabase db = admin.getReadableDatabase();

        Cursor cursor = db.rawQuery("SELECT id_grupo, nombre_grupo FROM grupos_musculares", null);
        if (cursor.moveToFirst()) {
            do {
                listaIdsGrupos.add(cursor.getInt(0));
                listaNombresGrupos.add(cursor.getString(1));
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, listaNombresGrupos);
        spGrupoMuscular.setAdapter(adapter);
    }

    // Abro un cuadro de diálogo para añadir un grupo muscular nuevo
    private void nuevoGrupo() {
        final EditText etNuevo = new EditText(this);
        etNuevo.setHint("Ej. Abdomen, Cardio...");

        AlertDialog.Builder alerta = new AlertDialog.Builder(this);
        alerta.setTitle("Nuevo Grupo Muscular");
        alerta.setView(etNuevo);
        alerta.setPositiveButton("Guardar", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                String nombreNuevo = etNuevo.getText().toString().trim();
                if (!nombreNuevo.isEmpty()) {
                    AdminSQLiteOpenHelper admin = new AdminSQLiteOpenHelper(MainActivity.this);
                    SQLiteDatabase db = admin.getWritableDatabase();

                    ContentValues v = new ContentValues();
                    v.put("nombre_grupo", nombreNuevo);

                    long res = db.insert("grupos_musculares", null, v);
                    db.close();

                    if (res != -1) {
                        Log.d("Gymbyga", "Grupo muscular creado: " + nombreNuevo);
                        Toast.makeText(MainActivity.this, "Grupo añadido: " + nombreNuevo, Toast.LENGTH_SHORT).show();
                        cargarGruposMusculares();
                    } else {
                        Log.e("Gymbyga", "Grupo duplicado: " + nombreNuevo);
                        Toast.makeText(MainActivity.this, "Ese grupo ya existe", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(MainActivity.this, "Escribe un nombre", Toast.LENGTH_SHORT).show();
                }
            }
        });
        alerta.setNegativeButton("Cancelar", null);
        alerta.show();
    }

    // Cambio el nombre del grupo muscular seleccionado en el spinner
    private void renombrarGrupo() {
        if (listaIdsGrupos.isEmpty()) {
            Toast.makeText(this, "No hay grupos para renombrar", Toast.LENGTH_SHORT).show();
            return;
        }

        final int posicion = spGrupoMuscular.getSelectedItemPosition();
        final int idGrupo = listaIdsGrupos.get(posicion);
        final String nombreActual = listaNombresGrupos.get(posicion);

        final EditText etEditar = new EditText(this);
        etEditar.setText(nombreActual);

        AlertDialog.Builder alerta = new AlertDialog.Builder(this);
        alerta.setTitle("Renombrar Grupo");
        alerta.setView(etEditar);
        alerta.setPositiveButton("Actualizar", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                String nombreNuevo = etEditar.getText().toString().trim();
                if (!nombreNuevo.isEmpty()) {
                    AdminSQLiteOpenHelper admin = new AdminSQLiteOpenHelper(MainActivity.this);
                    SQLiteDatabase db = admin.getWritableDatabase();

                    ContentValues v = new ContentValues();
                    v.put("nombre_grupo", nombreNuevo);

                    try {
                        int filas = db.update("grupos_musculares", v, "id_grupo = ?", new String[]{String.valueOf(idGrupo)});
                        if (filas > 0) {
                            Log.d("Gymbyga", "Grupo renombrado: " + nombreActual + " -> " + nombreNuevo);
                            Toast.makeText(MainActivity.this, "Grupo actualizado", Toast.LENGTH_SHORT).show();
                            cargarGruposMusculares();
                        }
                    } catch (SQLiteConstraintException e) {
                        Log.e("Gymbyga", "Error al renombrar, nombre duplicado: " + nombreNuevo);
                        Toast.makeText(MainActivity.this, "Ya existe un grupo con ese nombre", Toast.LENGTH_SHORT).show();
                    } finally {
                        db.close();
                    }
                } else {
                    Toast.makeText(MainActivity.this, "Escribe un nombre", Toast.LENGTH_SHORT).show();
                }
            }
        });
        alerta.setNegativeButton("Cancelar", null);
        alerta.show();
    }

    // Borro el grupo muscular seleccionado tras pedir confirmación
    private void borrarGrupo() {
        if (listaIdsGrupos.isEmpty()) {
            Toast.makeText(this, "No hay grupos para borrar", Toast.LENGTH_SHORT).show();
            return;
        }

        final int posicion = spGrupoMuscular.getSelectedItemPosition();
        final int idGrupo = listaIdsGrupos.get(posicion);
        final String nombreGrupo = listaNombresGrupos.get(posicion);

        AlertDialog.Builder alerta = new AlertDialog.Builder(this);
        alerta.setTitle("Borrar Grupo Muscular");
        alerta.setMessage("¿Seguro que quieres borrar '" + nombreGrupo + "' y sus ejercicios asociados?");
        alerta.setPositiveButton("Sí, borrar", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                AdminSQLiteOpenHelper admin = new AdminSQLiteOpenHelper(MainActivity.this);
                SQLiteDatabase db = admin.getWritableDatabase();

                int filas = db.delete("grupos_musculares", "id_grupo = ?", new String[]{String.valueOf(idGrupo)});
                db.close();

                if (filas > 0) {
                    Log.d("Gymbyga", "Grupo muscular eliminado: " + nombreGrupo);
                    Toast.makeText(MainActivity.this, "Grupo eliminado", Toast.LENGTH_SHORT).show();
                    cargarGruposMusculares();
                }
            }
        });
        alerta.setNegativeButton("Cancelar", null);
        alerta.show();
    }

    private void guardarEjercicio() {
        String nombre = etNombreEjercicio.getText().toString().trim();

        if (listaIdsGrupos.isEmpty()) {
            Toast.makeText(this, "Primero crea un grupo muscular", Toast.LENGTH_SHORT).show();
            return;
        }
        if (!nombre.isEmpty()) {
            // Cojo el id real según la posición del spinner
            int posicion = spGrupoMuscular.getSelectedItemPosition();
            int idGrupoSeleccionado = listaIdsGrupos.get(posicion);

            Ejercicio nuevoEjercicio = new Ejercicio(0, nombre, idGrupoSeleccionado);

            AdminSQLiteOpenHelper admin = new AdminSQLiteOpenHelper(this);
            SQLiteDatabase db = admin.getWritableDatabase();

            ContentValues registro = new ContentValues();
            registro.put("nombre_ejercicio", nuevoEjercicio.getNombreEjercicio());
            registro.put("id_grupo", nuevoEjercicio.getIdGrupo());

            long resultado = db.insert("ejercicios", null, registro);
            db.close();

            if (resultado != -1) {
                Log.d("Gymbyga", "Ejercicio guardado: " + nombre + " (id=" + resultado + ")");
                Toast.makeText(this, "Ejercicio guardado: " + nombre, Toast.LENGTH_SHORT).show();
                etNombreEjercicio.setText("");
            } else {
                Log.e("Gymbyga", "No se pudo guardar (posible duplicado): " + nombre);
                Toast.makeText(this, "Ese ejercicio ya existe", Toast.LENGTH_SHORT).show();
            }
        } else {
            Toast.makeText(this, "Escribe el nombre del ejercicio", Toast.LENGTH_SHORT).show();
        }
    }
    private void buscarEjercicio() {
        String nombre = etNombreEjercicio.getText().toString().trim();

        if (!nombre.isEmpty()) {
            AdminSQLiteOpenHelper admin = new AdminSQLiteOpenHelper(this);
            SQLiteDatabase db = admin.getReadableDatabase();

            // Hago join para sacar el nombre del grupo y no solo el número
            Cursor cursor = db.rawQuery("SELECT e.nombre_ejercicio, g.nombre_grupo " +
                    "FROM ejercicios e " +
                    "JOIN grupos_musculares g ON e.id_grupo = g.id_grupo " +
                    "WHERE e.nombre_ejercicio LIKE ?", new String[]{"%" + nombre + "%"});

            if (cursor.moveToFirst()) {
                String ej = cursor.getString(0);
                String grupo = cursor.getString(1);
                Log.d("Gymbyga", "Ejercicio encontrado: " + ej + " (" + grupo + ")");
                tvResultado.setText("Ejercicio: " + ej + "\nGrupo Muscular: " + grupo);
            } else {
                Log.d("Gymbyga", "Búsqueda sin resultados para: " + nombre);
                tvResultado.setText("No se encontró ningún ejercicio.");
            }
            cursor.close();
            db.close();
        } else {
            Toast.makeText(this, "Introduce el nombre a buscar", Toast.LENGTH_SHORT).show();
        }
    }

    // Cambio el grupo muscular del ejercicio que escriba
    private void modificarEjercicio() {
        String nombre = etNombreEjercicio.getText().toString().trim();

        if (!nombre.isEmpty() && !listaIdsGrupos.isEmpty()) {
            int posicion = spGrupoMuscular.getSelectedItemPosition();
            int idGrupoSeleccionado = listaIdsGrupos.get(posicion);
            String nombreGrupo = listaNombresGrupos.get(posicion);

            AdminSQLiteOpenHelper admin = new AdminSQLiteOpenHelper(this);
            SQLiteDatabase db = admin.getWritableDatabase();

            ContentValues valores = new ContentValues();
            valores.put("id_grupo", idGrupoSeleccionado);

            int filas = db.update("ejercicios", valores, "nombre_ejercicio = ? COLLATE NOCASE", new String[]{nombre});
            db.close();

            if (filas > 0) {
                Log.d("Gymbyga", "Ejercicio modificado: " + nombre + " -> " + nombreGrupo);
                Toast.makeText(this, "Grupo muscular actualizado", Toast.LENGTH_SHORT).show();
                tvResultado.setText("Actualizado: " + nombre + " -> " + nombreGrupo);
            } else {
                Log.e("Gymbyga", "Error al modificar, no existe: " + nombre);
                Toast.makeText(this, "No se encontró el ejercicio", Toast.LENGTH_SHORT).show();
            }
        } else {
            Toast.makeText(this, "Escribe el nombre del ejercicio a modificar", Toast.LENGTH_SHORT).show();
        }
    }

    // Borro por nombre (SQLite borra sus series solo gracias al ON DELETE CASCADE)
    private void borrarEjercicio() {
        String nombre = etNombreEjercicio.getText().toString().trim();

        if (!nombre.isEmpty()) {
            AdminSQLiteOpenHelper admin = new AdminSQLiteOpenHelper(this);
            SQLiteDatabase db = admin.getWritableDatabase();

            int cantidad = db.delete("ejercicios", "nombre_ejercicio = ? COLLATE NOCASE", new String[]{nombre});
            db.close();

            if (cantidad > 0) {
                Log.d("Gymbyga", "Ejercicio eliminado: " + nombre);
                Toast.makeText(this, "Ejercicio eliminado", Toast.LENGTH_SHORT).show();
                etNombreEjercicio.setText("");
                tvResultado.setText("Ejercicio eliminado.");
            } else {
                Log.e("Gymbyga", "Error al borrar, no existe: " + nombre);
                Toast.makeText(this, "No existe ese ejercicio", Toast.LENGTH_SHORT).show();
            }
        } else {
            Toast.makeText(this, "Escribe el nombre del ejercicio a borrar", Toast.LENGTH_SHORT).show();
        }
    }
}