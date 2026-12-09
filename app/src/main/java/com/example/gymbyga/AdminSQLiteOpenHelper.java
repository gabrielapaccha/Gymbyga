package com.example.gymbyga;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;
import androidx.annotation.Nullable;

public class AdminSQLiteOpenHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "gymbyga.db";
    private static final int DATABASE_VERSION = 7;

    public AdminSQLiteOpenHelper(@Nullable Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    // Activo las claves foráneas para respetar las relaciones entre tablas
    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        db.setForeignKeyConstraintsEnabled(true);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE grupos_musculares (" +
                "id_grupo INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "nombre_grupo TEXT NOT NULL UNIQUE COLLATE NOCASE)");

        db.execSQL("CREATE TABLE ejercicios (" +
                "id_ejercicio INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "nombre_ejercicio TEXT NOT NULL UNIQUE COLLATE NOCASE, " +
                "id_grupo INTEGER NOT NULL, " +
                "FOREIGN KEY (id_grupo) REFERENCES grupos_musculares(id_grupo) ON DELETE CASCADE)");

        db.execSQL("CREATE TABLE rutinas (" +
                "id_rutina INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "nombre_rutina TEXT NOT NULL UNIQUE COLLATE NOCASE, " +
                "descripcion TEXT)");

        db.execSQL("CREATE TABLE registros (" +
                "id_registro INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "fecha TEXT NOT NULL, " +
                "peso_kg REAL NOT NULL CHECK(peso_kg >= 0), " +
                "repeticiones INTEGER NOT NULL CHECK(repeticiones > 0), " +
                "id_ejercicio INTEGER NOT NULL, " +
                "id_rutina INTEGER NOT NULL, " +
                "FOREIGN KEY (id_ejercicio) REFERENCES ejercicios(id_ejercicio) ON DELETE CASCADE, " +
                "FOREIGN KEY (id_rutina) REFERENCES rutinas(id_rutina) ON DELETE CASCADE)");

        db.execSQL("INSERT INTO grupos_musculares (nombre_grupo) VALUES ('Pecho')");
        db.execSQL("INSERT INTO grupos_musculares (nombre_grupo) VALUES ('Espalda')");
        db.execSQL("INSERT INTO grupos_musculares (nombre_grupo) VALUES ('Pierna')");
        db.execSQL("INSERT INTO grupos_musculares (nombre_grupo) VALUES ('Brazos')");
        db.execSQL("INSERT INTO grupos_musculares (nombre_grupo) VALUES ('Hombros')");

        db.execSQL("INSERT INTO rutinas (nombre_rutina, descripcion) VALUES ('Full Body', 'Cuerpo completo')");
        db.execSQL("INSERT INTO rutinas (nombre_rutina, descripcion) VALUES ('Torso / Pierna', 'Dividida en dos días')");
        db.execSQL("INSERT INTO rutinas (nombre_rutina, descripcion) VALUES ('Empuje / Tirón', 'Push Pull Legs')");

        Log.d("Gymbyga", "Base de datos creada con tablas y datos iniciales");
    }
    // Si cambia la versión, borro las tablas y las vuelvo a crear
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        Log.d("Gymbyga", "Actualizando BD de version " + oldVersion + " a " + newVersion);
        db.execSQL("DROP TABLE IF EXISTS registros");
        db.execSQL("DROP TABLE IF EXISTS rutinas");
        db.execSQL("DROP TABLE IF EXISTS ejercicios");
        db.execSQL("DROP TABLE IF EXISTS grupos_musculares");
        onCreate(db);
    }
}