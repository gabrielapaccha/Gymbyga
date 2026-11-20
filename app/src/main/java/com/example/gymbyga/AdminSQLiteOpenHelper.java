package com.example.gymbyga;



import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import androidx.annotation.Nullable;

    public class AdminSQLiteOpenHelper extends SQLiteOpenHelper {

        // Nombre de la base de datos y versión
        private static final String DATABASE_NAME = "gymbyga.db";
        private static final int DATABASE_VERSION = 1;

        public AdminSQLiteOpenHelper(@Nullable Context context) {
            super(context, DATABASE_NAME, null, DATABASE_VERSION);
        }

        @Override
        public void onCreate(SQLiteDatabase db) {
            // 1. Tabla grupos_musculares
            db.execSQL("CREATE TABLE grupos_musculares (" +
                    "id_grupo INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "nombre_grupo TEXT NOT NULL)");

            // 2. Tabla ejercicios (con FK a grupos_musculares)
            db.execSQL("CREATE TABLE ejercicios (" +
                    "id_ejercicio INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "nombre_ejercicio TEXT NOT NULL, " +
                    "id_grupo INTEGER, " +
                    "FOREIGN KEY (id_grupo) REFERENCES grupos_musculares(id_grupo))");

            // 3. Tabla rutinas
            db.execSQL("CREATE TABLE rutinas (" +
                    "id_rutina INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "nombre_rutina TEXT NOT NULL, " +
                    "descripcion TEXT)");

            // 4. Tabla registros (con FK a ejercicios y rutinas)
            db.execSQL("CREATE TABLE registros (" +
                    "id_registro INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "fecha TEXT NOT NULL, " +
                    "peso_kg REAL NOT NULL, " +
                    "repeticiones INTEGER NOT NULL, " +
                    "id_ejercicio INTEGER, " +
                    "id_rutina INTEGER, " +
                    "FOREIGN KEY (id_ejercicio) REFERENCES ejercicios(id_ejercicio), " +
                    "FOREIGN KEY (id_rutina) REFERENCES rutinas(id_rutina))");

            // Insertamos algunos grupos musculares por defecto para empezar a probar
            db.execSQL("INSERT INTO grupos_musculares (nombre_grupo) VALUES ('Pecho')");
            db.execSQL("INSERT INTO grupos_musculares (nombre_grupo) VALUES ('Espalda')");
            db.execSQL("INSERT INTO grupos_musculares (nombre_grupo) VALUES ('Pierna')");
            db.execSQL("INSERT INTO grupos_musculares (nombre_grupo) VALUES ('Brazos')");
            db.execSQL("INSERT INTO grupos_musculares (nombre_grupo) VALUES ('Hombros')");
        }

        @Override
        public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
            db.execSQL("DROP TABLE IF EXISTS registros");
            db.execSQL("DROP TABLE IF EXISTS rutinas");
            db.execSQL("DROP TABLE IF EXISTS ejercicios");
            db.execSQL("DROP TABLE IF EXISTS grupos_musculares");
            onCreate(db);
        }
    }
