package com.example.eva;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.database.sqlite.SQLiteStatement;
import android.graphics.Color;

import java.util.ArrayList;

public class ConexionBD {
        private static final String NOMBRE_BD = "elecciones.db";
        private static final int VERSION_BD = 1;
        private static SQLiteDatabase bd = null;
        private static ConexionBD conexionBD = null;
        private ConexionBD(SQLiteDatabase bd) {
            this.bd = bd;
        }
        public static ConexionBD getInstance(Context contexto) {
            if (conexionBD == null)
                conexionBD = new ConexionBD(new AsistenteBD(contexto).getReadableDatabase());
            return conexionBD;
        }
        // Métodos específicos de acceso a datos de la aplicación
        public boolean puedeVotar(String nif, String password) {
            String hashPassword = Utiles.generateHash(password);
            Cursor fila = bd.query("usuarios", new String[]{"haVotado"}, "nif=? AND password=?", new String[]{nif, hashPassword}, "", "", "");
            if (fila.moveToFirst())
                return fila.getColumnIndex("haVotado") == 0;
            return false;
        }
        public void dejarloVotarDeNuevo(String NIF) {
            // este método existe únicamente con el único objetivo de facilitar tareas de depuración
            // se utiliza para saltarse la pantalla de autentificación (AutentificacionActivity)
            bd.execSQL("UPDATE usuarios SET haVotado=0 WHERE NIF=?",new String[]{NIF});
        }
        public ArrayList<Candidato> getDatosCandidatos() {
            ArrayList<Candidato> listaCandidatos = new ArrayList<Candidato>();
            String sql = "SELECT codCandidato, candidatos.nombre AS nombre," +
                    "partidos.nombre AS partido, color " +
                    "FROM candidatos JOIN partidos ON candidatos.codPartido=partidos.codPartido " +
                    "ORDER BY candidatos.nombre";
            Cursor filas = bd.rawQuery(sql, null);
            int colIndexCodCandidato = filas.getColumnIndex("codCandidato");
            int colIndexNombre = filas.getColumnIndex("nombre");
            int colIndexPartido = filas.getColumnIndex("partido");
            int colIndexColor = filas.getColumnIndex("color");
            while (filas.moveToNext()) {
                int codCandidato = filas.getInt(colIndexCodCandidato);
                String nombre = filas.getString(colIndexNombre);
                String partido = filas.getString(colIndexPartido);
                int color = filas.getInt(colIndexColor);
                listaCandidatos.add(new Candidato(codCandidato, nombre, partido, color));
            }
            return listaCandidatos;
        }
        public void actualizarDatosVotacion(String NIF, String[] codCandidatosVotados) {
            bd.beginTransaction();
            // Actualizamos los votos a los candidatos
            String csvCodCandidatos=Utiles.implode(",",codCandidatosVotados);
            bd.execSQL("UPDATE candidatos SET votos=votos+1 WHERE codCandidato IN("+csvCodCandidatos+")");
            // Actualizamos al usuario porque ya ha votado
            bd.execSQL("UPDATE usuarios SET haVotado=1 WHERE NIF=?",new Object[] {NIF});
            bd.setTransactionSuccessful();
            bd.endTransaction();
        }

        public ArrayList<String> getCandidatosVotados() {
            //TODO se usa para los resultados, mejorar devolviendo array de candidatos, no de strings...
            String sql = "SELECT nombre, votos FROM candidatos WHERE votos>0 ORDER BY votos DESC";
            ArrayList<String> candidatos=new ArrayList<>();
            Cursor filas = bd.rawQuery(sql,null);
            while(filas.moveToNext())
                candidatos.add(filas.getString(0) + " " + filas.getInt(1) + " votos");
            filas.close();
            return candidatos;
        }
        private static class AsistenteBD extends SQLiteOpenHelper {
            SQLiteStatement sqlInsertPartido, sqlInsertCandidato;
            public AsistenteBD(Context context) {
                super(context, NOMBRE_BD, null, VERSION_BD);
            }
            @Override
            public void onCreate(SQLiteDatabase db) {
                db.execSQL("CREATE TABLE usuarios (NIF TEXT PRIMARY KEY, password TEXT, haVotado INTEGER)");
                db.execSQL("CREATE TABLE partidos (codPartido INTEGER PRIMARY KEY AUTOINCREMENT, nombre TEXT, color INTEGER)");
                db.execSQL("CREATE TABLE candidatos (codCandidato INTEGER PRIMARY KEY AUTOINCREMENT, codPartido INTEGER, nombre TEXT, votos INTEGER DEFAULT 0)");
                // INSERTAR USUARIOS
                db.execSQL("INSERT INTO usuarios VALUES('12345678Z','"+Utiles.generateHash("abc123.")+"',0)");
                db.execSQL("INSERT INTO usuarios VALUES('87654321X','"+Utiles.generateHash("sesamo")+"',0)");
                // INSERTAR PARTIDOS Y CANDIDATOS
                sqlInsertPartido = db.compileStatement("INSERT INTO partidos (nombre,color) VALUES (?,?)");
                sqlInsertCandidato = db.compileStatement("INSERT INTO candidatos (codPartido, nombre) VALUES (?,?)");
                insertaDatosPartido("PP", Color.BLUE, new String[]{"Mariano Rajoy", "Soraya Sánchez", "Dolores Cospedal", "Cristina Cifuentes"});
                insertaDatosPartido("PSOE", Color.RED, new String[]{"Pedro Sánchez", "Antonio Hernando", "Susana Díez"});
                insertaDatosPartido("Podemos", Color.rgb(128,0,128), new String[]{"Pablo Iglesias", "Íñigo Errejón", "Pablo Echenique"});
                insertaDatosPartido("Ciudadanos", Color.rgb(255,165,0), new String[]{"Albert Rivera", "Fernando de Páramo"});
            }
            private void insertaDatosPartido(String nombrePartido, int color, String[] listaCandidatos) {
                sqlInsertPartido.bindString(1, nombrePartido);
                sqlInsertPartido.bindLong(2, color);
                long codPartido=sqlInsertPartido.executeInsert();
                sqlInsertCandidato.bindLong(1, codPartido);
                for(String nombreCandidato:listaCandidatos) {
                    sqlInsertCandidato.bindString(2, nombreCandidato);
                    sqlInsertCandidato.execute();
                }
            }
            @Override
            public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
                // Gestionar la actualización del esquema y de los datos de la BD en el cambio de versión de la app
            }
        }
    }

