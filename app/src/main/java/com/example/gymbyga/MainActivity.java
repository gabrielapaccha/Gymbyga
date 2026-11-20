package com.example.gymbyga;

import android.content.ContentValues;
import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private EditText etNombreEjercicio, etIdGrupo;
    private Button btnGuardar, btnBuscar, btnModificar, btnBorrarEjercicio, btnIrARutinas, btnVolverLogin;
    private TextView tvResultado;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        etNombreEjercicio = findViewById(R.id.etNombreEjercicio);
        etIdGrupo = findViewById(R.id.etIdGrupo);
        btnGuardar = findViewById(R.id.btnGuardar);
        btnBuscar = findViewById(R.id.btnBuscar);
        btnModificar = findViewById(R.id.btnModificar);
        btnBorrarEjercicio = findViewById(R.id.btnBorrarEjercicio);
        btnIrARutinas = findViewById(R.id.btnIrARutinas);
        btnVolverLogin = findViewById(R.id.btnVolverLogin);
        tvResultado = findViewById(R.id.tvResultado);

        btnVolverLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, LoginActivity.class);
                startActivity(intent);
                finish();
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

    private void guardarEjercicio() {
        String nombre = etNombreEjercicio.getText().toString().trim();
        String idGrupoStr = etIdGrupo.getText().toString().trim();

        if (!nombre.isEmpty() && !idGrupoStr.isEmpty()) {
            Ejercicio nuevoEjercicio = new Ejercicio(0, nombre, Integer.parseInt(idGrupoStr));

            AdminSQLiteOpenHelper admin = new AdminSQLiteOpenHelper(this);
            SQLiteDatabase db = admin.getWritableDatabase();

            ContentValues registro = new ContentValues();
            registro.put("nombre_ejercicio", nuevoEjercicio.getNombreEjercicio());
            registro.put("id_grupo", nuevoEjercicio.getIdGrupo());

            long resultado = db.insert("ejercicios", null, registro);
            db.close();

            if (resultado != -1) {
                Toast.makeText(this, "Ejercicio guardado (ID: " + resultado + ")", Toast.LENGTH_SHORT).show();
                etNombreEjercicio.setText("");
                etIdGrupo.setText("");
            } else {
                Toast.makeText(this, "Error al guardar", Toast.LENGTH_SHORT).show();
            }
        } else {
            Toast.makeText(this, "Rellena todos los campos", Toast.LENGTH_SHORT).show();
        }
    }

    private void buscarEjercicio() {
        String nombre = etNombreEjercicio.getText().toString().trim();

        if (!nombre.isEmpty()) {
            AdminSQLiteOpenHelper admin = new AdminSQLiteOpenHelper(this);
            SQLiteDatabase db = admin.getReadableDatabase();

            Cursor cursor = db.rawQuery("SELECT e.id_ejercicio, e.nombre_ejercicio, g.nombre_grupo " +
                    "FROM ejercicios e " +
                    "JOIN grupos_musculares g ON e.id_grupo = g.id_grupo " +
                    "WHERE e.nombre_ejercicio LIKE ?", new String[]{"%" + nombre + "%"});

            if (cursor.moveToFirst()) {
                int id = cursor.getInt(0);
                String ej = cursor.getString(1);
                String grupo = cursor.getString(2);
                tvResultado.setText("ID: " + id + "\nEjercicio: " + ej + "\nGrupo Muscular: " + grupo);
            } else {
                tvResultado.setText("No se encontró ningún ejercicio.");
            }
            cursor.close();
            db.close();
        } else {
            Toast.makeText(this, "Introduce el nombre a buscar", Toast.LENGTH_SHORT).show();
        }
    }

    private void modificarEjercicio() {
        String nombre = etNombreEjercicio.getText().toString().trim();
        String idGrupoStr = etIdGrupo.getText().toString().trim();

        if (!nombre.isEmpty() && !idGrupoStr.isEmpty()) {
            AdminSQLiteOpenHelper admin = new AdminSQLiteOpenHelper(this);
            SQLiteDatabase db = admin.getWritableDatabase();

            ContentValues valores = new ContentValues();
            valores.put("id_grupo", Integer.parseInt(idGrupoStr));

            int filas = db.update("ejercicios", valores, "nombre_ejercicio = ?", new String[]{nombre});
            db.close();

            if (filas > 0) {
                Toast.makeText(this, "Grupo muscular actualizado", Toast.LENGTH_SHORT).show();
                tvResultado.setText("Ejercicio actualizado: " + nombre + " (Nuevo grupo: " + idGrupoStr + ")");
            } else {
                Toast.makeText(this, "No se encontró el ejercicio", Toast.LENGTH_SHORT).show();
            }
        } else {
            Toast.makeText(this, "Escribe el nombre y el nuevo ID de grupo", Toast.LENGTH_SHORT).show();
        }
    }

    private void borrarEjercicio() {
        String nombre = etNombreEjercicio.getText().toString().trim();

        if (!nombre.isEmpty()) {
            AdminSQLiteOpenHelper admin = new AdminSQLiteOpenHelper(this);
            SQLiteDatabase db = admin.getWritableDatabase();

            int cantidad = db.delete("ejercicios", "nombre_ejercicio = ?", new String[]{nombre});
            db.close();

            if (cantidad > 0) {
                Toast.makeText(this, "Ejercicio eliminado", Toast.LENGTH_SHORT).show();
                etNombreEjercicio.setText("");
                etIdGrupo.setText("");
                tvResultado.setText("Ejercicio eliminado.");
            } else {
                Toast.makeText(this, "No existe ese ejercicio", Toast.LENGTH_SHORT).show();
            }
        } else {
            Toast.makeText(this, "Escribe el nombre del ejercicio a borrar", Toast.LENGTH_SHORT).show();
        }
    }
}