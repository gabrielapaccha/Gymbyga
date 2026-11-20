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

    // Declaración de variables para los componentes gráficos
    private EditText etNombreEjercicio, etIdGrupo;
    private Button btnGuardar, btnBuscar, btnIrARutinas;
    private TextView tvResultado;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Enlazamos las variables con las vistas del XML por su ID
        etNombreEjercicio = findViewById(R.id.etNombreEjercicio);
        etIdGrupo = findViewById(R.id.etIdGrupo);
        btnGuardar = findViewById(R.id.btnGuardar);
        btnBuscar = findViewById(R.id.btnBuscar);
        btnIrARutinas = findViewById(R.id.btnIrARutinas);
        tvResultado = findViewById(R.id.tvResultado);

        // Acción del botón Guardar
        btnGuardar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                guardarEjercicio();
            }
        });

        // Acción del botón Buscar
        btnBuscar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                buscarEjercicio();
            }
        });

        // Abrir la pantalla de registro de rutinas
        btnIrARutinas.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, RutinasActivity.class);
                startActivity(intent);
            }
        });
    }

    // Método para insertar un nuevo ejercicio en la base de datos
    private void guardarEjercicio() {
        AdminSQLiteOpenHelper admin = new AdminSQLiteOpenHelper(this);
        SQLiteDatabase db = admin.getWritableDatabase();

        String nombre = etNombreEjercicio.getText().toString().trim();
        String idGrupoStr = etIdGrupo.getText().toString().trim();

        if (!nombre.isEmpty() && !idGrupoStr.isEmpty()) {
            ContentValues registro = new ContentValues();
            registro.put("nombre_ejercicio", nombre);
            registro.put("id_grupo", Integer.parseInt(idGrupoStr));

            long resultado = db.insert("ejercicios", null, registro);
            db.close();

            if (resultado != -1) {
                Toast.makeText(this, "¡Ejercicio guardado con éxito!", Toast.LENGTH_SHORT).show();
                etNombreEjercicio.setText("");
                etIdGrupo.setText("");
            } else {
                Toast.makeText(this, "Error al guardar el ejercicio", Toast.LENGTH_SHORT).show();
            }
        } else {
            Toast.makeText(this, "Por favor, rellena todos los campos", Toast.LENGTH_SHORT).show();
        }
    }

    // Método para buscar ejercicios e indicar su grupo muscular
    private void buscarEjercicio() {
        AdminSQLiteOpenHelper admin = new AdminSQLiteOpenHelper(this);
        SQLiteDatabase db = admin.getReadableDatabase();

        String nombre = etNombreEjercicio.getText().toString().trim();

        if (!nombre.isEmpty()) {
            Cursor cursor = db.rawQuery("SELECT e.nombre_ejercicio, g.nombre_grupo " +
                    "FROM ejercicios e " +
                    "JOIN grupos_musculares g ON e.id_grupo = g.id_grupo " +
                    "WHERE e.nombre_ejercicio LIKE ?", new String[]{"%" + nombre + "%"});

            if (cursor.moveToFirst()) {
                String ej = cursor.getString(0);
                String grupo = cursor.getString(1);
                tvResultado.setText("Ejercicio: " + ej + "\nGrupo Muscular: " + grupo);
            } else {
                tvResultado.setText("No se encontró ningún ejercicio con ese nombre.");
            }
            cursor.close();
            db.close();
        } else {
            Toast.makeText(this, "Introduce el nombre del ejercicio a buscar", Toast.LENGTH_SHORT).show();
        }
    }
}