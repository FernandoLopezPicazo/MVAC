package com.example.mvactfg.database;

import android.content.ContentValues;
import com.example.mvactfg.util.MD5Util;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.example.mvactfg.model.Actividad;
import com.example.mvactfg.model.Mision;
import com.example.mvactfg.model.PuntoInteres;
import com.example.mvactfg.model.ResumenDiario;
import com.example.mvactfg.model.User;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME    = "mvac.db";
    private static final int    DATABASE_VERSION = 14;

    // USERS
    public static final String TABLE_USERS  = "usuarios"; // BCNF
    public static final String COL_ID       = "id";
    public static final String COL_USERNAME = "username";
    public static final String COL_PASSWORD = "password";
    public static final String COL_NOMBRE   = "nombre";
    public static final String COL_APELLIDO = "apellido";
    public static final String COL_EMAIL    = "email";
    public static final String COL_CIUDAD   = "ciudad";
    // Columnas legacy eliminadas — datos en tablas satélite BCNF:
    // peso/edad/altura → usuarios_fisico
    // level/xp/monedas → usuarios_progreso
    // recordatorio_* → usuarios_config

    private static final String CREATE_USERS =
        "CREATE TABLE IF NOT EXISTS " + TABLE_USERS + "(" +
        COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT," +
        COL_USERNAME + " TEXT UNIQUE NOT NULL," + COL_PASSWORD + " TEXT NOT NULL," +
        COL_NOMBRE + " TEXT," + COL_APELLIDO + " TEXT," +
        COL_EMAIL + " TEXT UNIQUE," + COL_CIUDAD + " TEXT)";

    // RESUMEN DIARIO
    public static final String TABLE_RESUMEN   = "resumen_diario_bcnf"; // BCNF
    public static final String COL_R_ID        = "id";
    public static final String COL_R_USER_ID   = "user_id";
    public static final String COL_R_FECHA     = "fecha";
    public static final String COL_R_PASOS     = "pasos";
    public static final String COL_R_DISTANCIA = "distancia_km";
    public static final String COL_R_DESNIVEL  = "desnivel_m";
    public static final String COL_R_VELOCIDAD = "velocidad_media";
    public static final String COL_R_CALORIAS  = "calorias";
    public static final String COL_R_TIEMPO    = "tiempo_segundos";

    private static final String CREATE_RESUMEN =
        "CREATE TABLE IF NOT EXISTS " + TABLE_RESUMEN + "(" +
        COL_R_USER_ID + " INTEGER NOT NULL," + COL_R_FECHA + " TEXT NOT NULL," +
        COL_R_PASOS + " INTEGER DEFAULT 0," + COL_R_DISTANCIA + " REAL DEFAULT 0," +
        COL_R_DESNIVEL + " REAL DEFAULT 0," + COL_R_VELOCIDAD + " REAL DEFAULT 0," +
        COL_R_CALORIAS + " REAL DEFAULT 0," + COL_R_TIEMPO + " INTEGER DEFAULT 0," +
        "PRIMARY KEY(" + COL_R_USER_ID + "," + COL_R_FECHA + ")," +
        "FOREIGN KEY(" + COL_R_USER_ID + ") REFERENCES " + TABLE_USERS + "(" + COL_ID + ") ON DELETE CASCADE)";

    //  ACTIVIDADES
    public static final String TABLE_ACTIVIDADES = "actividades_bcnf"; // BCNF
    public static final String COL_A_ID          = "id";
    public static final String COL_A_USER_ID     = "user_id";
    public static final String COL_A_NOMBRE      = "nombre";
    public static final String COL_A_FECHA       = "fecha";
    public static final String COL_A_PASOS       = "pasos";
    public static final String COL_A_DISTANCIA   = "distancia_km";
    public static final String COL_A_DESNIVEL    = "desnivel_m";
    public static final String COL_A_VELOCIDAD   = "velocidad_media";
    public static final String COL_A_CALORIAS    = "calorias";
    public static final String COL_A_TIEMPO      = "tiempo_segundos";
    public static final String COL_A_PUNTOS_GPS  = "puntos_gps";

    private static final String CREATE_ACTIVIDADES =
        "CREATE TABLE IF NOT EXISTS " + TABLE_ACTIVIDADES + "(" +
        COL_A_ID + " INTEGER PRIMARY KEY AUTOINCREMENT," +
        COL_A_USER_ID + " INTEGER NOT NULL," +
        COL_A_NOMBRE + " TEXT," +
        COL_A_FECHA + " TEXT NOT NULL," + COL_A_PASOS + " INTEGER DEFAULT 0," +
        COL_A_DISTANCIA + " REAL DEFAULT 0," + COL_A_DESNIVEL + " REAL DEFAULT 0," +
        COL_A_VELOCIDAD + " REAL DEFAULT 0," + COL_A_CALORIAS + " REAL DEFAULT 0," +
        COL_A_TIEMPO + " INTEGER DEFAULT 0," +
        COL_A_PUNTOS_GPS + " TEXT," +
        "FOREIGN KEY(" + COL_A_USER_ID + ") REFERENCES " + TABLE_USERS + "(" + COL_ID + ") ON DELETE CASCADE)";

    //  MISIONES
    public static final String TABLE_MISIONES   = "misiones_bcnf"; // BCNF
    public static final String COL_M_ID         = "id";
    public static final String COL_M_USER_ID    = "user_id";
    public static final String COL_M_TIPO       = "tipo";
    public static final String COL_M_TITULO     = "titulo";
    public static final String COL_M_DESC       = "descripcion";
    public static final String COL_M_FRECUENCIA = "frecuencia";
    public static final String COL_M_ESTADO     = "estado";
    public static final String COL_M_FECHA      = "fecha";
    public static final String COL_M_SEMANA     = "semana";
    public static final String COL_M_XP         = "xp_recompensa";
    public static final String COL_M_OBJETIVO   = "objetivo";
    public static final String COL_M_PROGRESO   = "progreso";
    public static final String COL_M_EXTRA      = "datos_extra";

    private static final String CREATE_MISIONES =
        "CREATE TABLE IF NOT EXISTS " + TABLE_MISIONES + "(" +
        COL_M_ID + " INTEGER PRIMARY KEY AUTOINCREMENT," +
        COL_M_USER_ID + " INTEGER NOT NULL," +
        COL_M_TIPO + " TEXT NOT NULL CHECK(" + COL_M_TIPO + " IN ('ASCENSO','RECORRIDO','CARDINAL','POI','PASOS','DESNIVEL','VELOCIDAD'))," +
        COL_M_TITULO + " TEXT," + COL_M_DESC + " TEXT," +
        COL_M_FRECUENCIA + " TEXT NOT NULL CHECK(" + COL_M_FRECUENCIA + " IN ('DIARIA','SEMANAL','ESPECIAL'))," +
        COL_M_ESTADO + " TEXT NOT NULL DEFAULT 'ACTIVA' CHECK(" + COL_M_ESTADO + " IN ('ACTIVA','COMPLETADA','CADUCADA'))," +
        COL_M_FECHA + " TEXT," + COL_M_SEMANA + " TEXT," +
        COL_M_XP + " INTEGER DEFAULT 500," +
        COL_M_OBJETIVO + " REAL DEFAULT 0," + COL_M_PROGRESO + " REAL DEFAULT 0," +
        COL_M_EXTRA + " TEXT DEFAULT '{}'," +
        "FOREIGN KEY(" + COL_M_USER_ID + ") REFERENCES " + TABLE_USERS + "(" + COL_ID + ") ON DELETE CASCADE)";
    // PUNTOS DE INTERÉS
    public static final String TABLE_POI      = "localizaciones"; // BCNF: tabla localizaciones
    public static final String COL_P_ID       = "id";
    public static final String COL_P_NOMBRE   = "nombre";
    public static final String COL_P_TIPO     = "tipo";
    public static final String COL_P_DESC     = "descripcion";
    public static final String COL_P_LAT      = "latitud";
    public static final String COL_P_LNG      = "longitud";

    private static final String CREATE_POI =
        "CREATE TABLE IF NOT EXISTS " + TABLE_POI + "(" +
        COL_P_ID + " INTEGER PRIMARY KEY AUTOINCREMENT," +
        COL_P_NOMBRE + " TEXT NOT NULL," +
        COL_P_TIPO + " TEXT NOT NULL CHECK(" + COL_P_TIPO + " IN ('ESTATUA','PLAZA','PARQUE','COLEGIO','MONUMENTO','OTRO'))," +
        COL_P_DESC + " TEXT," + COL_P_LAT + " REAL NOT NULL," + COL_P_LNG + " REAL NOT NULL," +
        "radio_m REAL DEFAULT 50," +
        "UNIQUE(" + COL_P_LAT + "," + COL_P_LNG + "))";





    //  usuarios_fisico
    public static final String TABLE_UF = "usuarios_fisico";
    private static final String CREATE_UF =
        "CREATE TABLE IF NOT EXISTS " + TABLE_UF + "(" +
        "user_id INTEGER PRIMARY KEY," +
        "peso REAL DEFAULT 0, altura INTEGER DEFAULT 0, edad INTEGER DEFAULT 0," +
        "FOREIGN KEY(user_id) REFERENCES " + TABLE_USERS + "(id) ON DELETE CASCADE)";

    //  usuarios_progreso
    public static final String TABLE_UP = "usuarios_progreso";
    private static final String CREATE_UP =
        "CREATE TABLE IF NOT EXISTS " + TABLE_UP + "(" +
        "user_id INTEGER PRIMARY KEY," +
        "level INTEGER DEFAULT 1, xp INTEGER DEFAULT 0, monedas INTEGER DEFAULT 0," +
        "FOREIGN KEY(user_id) REFERENCES " + TABLE_USERS + "(id) ON DELETE CASCADE)";

    //  usuarios_config
    public static final String TABLE_UC = "usuarios_config";
    private static final String CREATE_UC =
        "CREATE TABLE IF NOT EXISTS " + TABLE_UC + "(" +
        "user_id INTEGER PRIMARY KEY," +
        "recordatorio_activo INTEGER DEFAULT 0," +
        "recordatorio_hora INTEGER DEFAULT 18," +
        "recordatorio_min INTEGER DEFAULT 0," +
        "FOREIGN KEY(user_id) REFERENCES " + TABLE_USERS + "(id) ON DELETE CASCADE)";

    //  articulos_usuario (PK compuesta)
    public static final String TABLE_AU = "articulos_usuario";
    private static final String CREATE_AU =
        "CREATE TABLE IF NOT EXISTS " + TABLE_AU + "(" +
        "user_id INTEGER NOT NULL," +
        "articulo_id INTEGER NOT NULL," +
        "tipo TEXT NOT NULL CHECK(tipo IN ('MARCO','AVATAR'))," +
        "equipado INTEGER DEFAULT 0," +
        "fecha_obtencion TEXT," +
        "PRIMARY KEY (user_id, articulo_id, tipo)," +
        "FOREIGN KEY(user_id) REFERENCES " + TABLE_USERS + "(id) ON DELETE CASCADE)";

    //  puntos_gps (PK compuesta, sustituye al campo puntos_gps JSON) ───────
    public static final String TABLE_GPS = "puntos_gps";
    private static final String CREATE_GPS =
        "CREATE TABLE IF NOT EXISTS " + TABLE_GPS + "(" +
        "actividad_id INTEGER NOT NULL," +
        "timestamp INTEGER NOT NULL," +
        "latitud REAL NOT NULL, longitud REAL NOT NULL," +
        "altitud REAL DEFAULT 0," +
        "PRIMARY KEY (actividad_id, timestamp)," +
        "FOREIGN KEY(actividad_id) REFERENCES " + TABLE_ACTIVIDADES + "(id) ON DELETE CASCADE)";

    //  mis_ascenso
    public static final String TABLE_MA = "mis_ascenso";
    private static final String CREATE_MA =
        "CREATE TABLE IF NOT EXISTS " + TABLE_MA + "(" +
        "mision_id INTEGER PRIMARY KEY," +
        "metros_objetivo REAL NOT NULL," +
        "FOREIGN KEY(mision_id) REFERENCES " + TABLE_MISIONES + "(id) ON DELETE CASCADE)";

    //  mis_recorrido
    public static final String TABLE_MR = "mis_recorrido";
    private static final String CREATE_MR =
        "CREATE TABLE IF NOT EXISTS " + TABLE_MR + "(" +
        "mision_id INTEGER PRIMARY KEY," +
        "pasos_objetivo INTEGER NOT NULL," +
        "velocidad_min REAL DEFAULT 0," +
        "FOREIGN KEY(mision_id) REFERENCES " + TABLE_MISIONES + "(id) ON DELETE CASCADE)";

    //  mis_cardinal
    public static final String TABLE_MC = "mis_cardinal";
    private static final String CREATE_MC =
        "CREATE TABLE IF NOT EXISTS " + TABLE_MC + "(" +
        "mision_id INTEGER PRIMARY KEY," +
        "FOREIGN KEY(mision_id) REFERENCES " + TABLE_MISIONES + "(id) ON DELETE CASCADE)";

    //  mis_cardinal_tramos (PK compuesta, sustituye al JSON)
    public static final String TABLE_MCT = "mis_cardinal_tramos";
    private static final String CREATE_MCT =
        "CREATE TABLE IF NOT EXISTS " + TABLE_MCT + "(" +
        "cardinal_id INTEGER NOT NULL," +
        "orden INTEGER NOT NULL," +
        "direccion TEXT NOT NULL CHECK(direccion IN ('NORTE','SUR','ESTE','OESTE'))," +
        "pasos_objetivo INTEGER NOT NULL," +
        "PRIMARY KEY (cardinal_id, orden)," +
        "FOREIGN KEY(cardinal_id) REFERENCES " + TABLE_MC + "(mision_id) ON DELETE CASCADE)";

    //  mis_poi
    public static final String TABLE_MP = "mis_poi";
    private static final String CREATE_MP =
        "CREATE TABLE IF NOT EXISTS " + TABLE_MP + "(" +
        "mision_id INTEGER PRIMARY KEY," +
        "localizacion_id INTEGER NOT NULL," +
        "FOREIGN KEY(mision_id) REFERENCES " + TABLE_MISIONES + "(id) ON DELETE CASCADE," +
        "FOREIGN KEY(localizacion_id) REFERENCES " + TABLE_POI + "(id))";


    // Singleton
    private static DatabaseHelper instance;
    public static synchronized DatabaseHelper getInstance(Context ctx) {
        if (instance == null) instance = new DatabaseHelper(ctx.getApplicationContext());
        return instance;
    }
    private DatabaseHelper(Context ctx) { super(ctx, DATABASE_NAME, null, DATABASE_VERSION); }

    @Override public void onCreate(SQLiteDatabase db) {
        // Habilitar FKs con ON DELETE CASCADE
        db.execSQL("PRAGMA foreign_keys = ON");

        // Esquema clásico (compatibilidad con código existente)
        db.execSQL(CREATE_USERS);
        db.execSQL(CREATE_RESUMEN);
        db.execSQL(CREATE_ACTIVIDADES);
        db.execSQL(CREATE_MISIONES);
        db.execSQL(CREATE_POI);

        // Tablas satélite de usuarios (BCNF v12)
        db.execSQL(CREATE_UF);
        db.execSQL(CREATE_UP);
        db.execSQL(CREATE_UC);
        db.execSQL(CREATE_AU);
        // Tabla GPS normalizada (sustituye al campo puntos_gps JSON)
        db.execSQL(CREATE_GPS);
        // Tablas hijas TPT de misiones
        db.execSQL(CREATE_MA);
        db.execSQL(CREATE_MR);
        db.execSQL(CREATE_MC);
        db.execSQL(CREATE_MCT);
        db.execSQL(CREATE_MP);

        insertarPOIsLasVentas(db);
        insertarLocalizacionesBCNF(db);
        crearVistaUsuarios(db);
        crearUsuarioAdmin(db);
    }

    @Override public void onOpen(SQLiteDatabase db) {
        super.onOpen(db);
        if (!db.isReadOnly()) {
            db.execSQL("PRAGMA foreign_keys = ON");
            crearVistaUsuarios(db); // Recrear vista siempre — coste mínimo, máxima robustez
        }
    }


    //ACTUALIZACIONES QUE SE HAN IDO HACIENDO HASTA LA VERSION FINAL
    @Override public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 2) {
            try { db.execSQL("ALTER TABLE " + TABLE_USERS + " ADD COLUMN " + "peso" + " REAL DEFAULT 0"); } catch (Exception e) {}
            try { db.execSQL(CREATE_RESUMEN); } catch (Exception e) {}
        }
        if (oldVersion < 3) {
            try { db.execSQL("ALTER TABLE " + TABLE_USERS + " ADD COLUMN " + "edad" + " INTEGER DEFAULT 0"); } catch (Exception e) {}
        }
        if (oldVersion < 4) {
            try { db.execSQL(CREATE_ACTIVIDADES); } catch (Exception e) {}
        }
        if (oldVersion < 5) {
            try { db.execSQL("ALTER TABLE " + TABLE_USERS + " ADD COLUMN " + "altura" + " INTEGER DEFAULT 0"); } catch (Exception e) {}
        }
        if (oldVersion < 6) {
            try { db.execSQL(CREATE_MISIONES); } catch (Exception e) {}
            try {
                db.execSQL(CREATE_POI);
                insertarPOIsLasVentas(db);
            } catch (Exception e) {}
        }
        if (oldVersion < 11) {
            // Usar el metodo centralizado que maneja tablas BCNF correctamente
            crearUsuarioAdmin(db);
        }
        if (oldVersion < 10) {
            try { db.execSQL("ALTER TABLE " + TABLE_USERS + " ADD COLUMN " + "recordatorio_activo" + " INTEGER DEFAULT 0"); } catch (Exception e) {}
            try { db.execSQL("ALTER TABLE " + TABLE_USERS + " ADD COLUMN " + "recordatorio_hora" + " INTEGER DEFAULT 18"); } catch (Exception e) {}
            try { db.execSQL("ALTER TABLE " + TABLE_USERS + " ADD COLUMN " + "recordatorio_min" + " INTEGER DEFAULT 0"); } catch (Exception e) {}
        }
        if (oldVersion < 9) {
            try {
                ContentValues v = new ContentValues();
                v.put(COL_P_NOMBRE, "Colegio Santa Ana y San Rafael");
                v.put(COL_P_TIPO, "ESTATUA");
                v.put(COL_P_DESC, "Centro educativo marianista situado en Madrid. El Colegio Santa Ana y San Rafael es un referente de la educación concertada en la capital, con una larga tradición formativa basada en los valores marianistas de comunidad, servicio y excelencia académica. Sus instalaciones acogen a alumnos desde infantil hasta bachillerato.");
                v.put(COL_P_LAT, 40.421586);
                v.put(COL_P_LNG, -3.667451);
                db.insert(TABLE_POI, null, v);
            } catch (Exception e) {}
        }
        if (oldVersion < 8) {
            try { db.execSQL("ALTER TABLE " + TABLE_USERS + " ADD COLUMN " + "monedas" + " INTEGER DEFAULT 0"); } catch (Exception e) {}
        }
        if (oldVersion < 7) {
            // Añadir nuevo POI: Parque Infantil Calle Mallorca
            try {
                ContentValues v = new ContentValues();
                v.put(COL_P_NOMBRE, "Parque Infantil Calle Mallorca");
                v.put(COL_P_TIPO, "PARQUE");
                v.put(COL_P_DESC, "Parque infantil situado junto a la Calle Mallorca 40 de Las Ventas de Retamosa. Zona de juegos para niños con equipamiento recreativo y área verde para el disfrute de familias y vecinos del barrio.");
                v.put(COL_P_LAT, 40.146525);
                v.put(COL_P_LNG, -4.108641);
                db.insert(TABLE_POI, null, v);
            } catch (Exception e) {}
        }

        if (oldVersion < 12) {
            try {
                db.execSQL(CREATE_UF);  db.execSQL(CREATE_UP);  db.execSQL(CREATE_UC);
                db.execSQL(CREATE_AU);  db.execSQL(CREATE_GPS);
                db.execSQL(CREATE_MA);  db.execSQL(CREATE_MR);  db.execSQL(CREATE_MC);
                db.execSQL(CREATE_MCT); db.execSQL(CREATE_MP);
                crearVistaUsuarios(db);
            } catch (Exception e) {
                android.util.Log.e("DatabaseHelper", "Error v12: " + e.getMessage());
            }
        }
        if (oldVersion < 13) {
            try { crearVistaUsuarios(db); } catch (Exception e) {}
            try { crearUsuarioAdmin(db);  } catch (Exception e) {}
        }
    }

    // ── Migración de puntos GPS (JSON → tabla normalizada) ────────────────
    private void migrarPuntosGPS(SQLiteDatabase db) {
        Cursor c = db.query(TABLE_ACTIVIDADES,
            new String[]{COL_A_ID, COL_A_PUNTOS_GPS}, null, null, null, null, null);
        if (c == null) return;
        while (c.moveToNext()) {
            int actId = c.getInt(0);
            String json = c.getString(1);
            if (json == null || json.isEmpty() || json.equals("[]")) continue;
            try {
                org.json.JSONArray arr = new org.json.JSONArray(json);
                for (int i = 0; i < arr.length(); i++) {
                    org.json.JSONObject p = arr.getJSONObject(i);
                    ContentValues v = new ContentValues();
                    v.put("actividad_id", actId);
                    // timestamp: si no existe en el JSON, usar el índice como clave secuencial
                    v.put("timestamp", p.optLong("timestamp", i));
                    v.put("latitud",   p.optDouble("lat", p.optDouble("latitud", 0)));
                    v.put("longitud",  p.optDouble("lng", p.optDouble("longitud", 0)));
                    v.put("altitud",   p.optDouble("alt", p.optDouble("altitud", 0)));
                    db.insertWithOnConflict(TABLE_GPS, null, v, SQLiteDatabase.CONFLICT_IGNORE);
                }
            } catch (Exception e) {
                android.util.Log.w("DatabaseHelper", "JSON inválido en actividad " + actId);
            }
        }
        c.close();
    }

    private void migrarMisiones(SQLiteDatabase db) {
        Cursor c = db.query(TABLE_MISIONES, null, null, null, null, null, null);
        if (c == null) return;
        while (c.moveToNext()) {
            String tipo = c.getString(c.getColumnIndexOrThrow(COL_M_TIPO));
            if (tipo == null) continue;
            String tipoBCNF = normalizarTipoMision(tipo);
            if (tipoBCNF == null) continue;

            // Insertar en misiones_bcnf
            ContentValues v = new ContentValues();
            v.put("id",             c.getInt(c.getColumnIndexOrThrow(COL_M_ID)));
            v.put("user_id",        c.getInt(c.getColumnIndexOrThrow(COL_M_USER_ID)));
            v.put("tipo",           tipoBCNF);
            v.put("frecuencia",     c.getString(c.getColumnIndexOrThrow(COL_M_FRECUENCIA)));
            v.put("estado",         c.getString(c.getColumnIndexOrThrow(COL_M_ESTADO)));
            v.put("fecha",          c.getString(c.getColumnIndexOrThrow(COL_M_FECHA)));
            v.put("semana",         c.getString(c.getColumnIndexOrThrow(COL_M_SEMANA)));
            v.put("xp_recompensa",  c.getInt(c.getColumnIndexOrThrow(COL_M_XP)));
            v.put("progreso",       c.getDouble(c.getColumnIndexOrThrow(COL_M_PROGRESO)));
            long mid = db.insertWithOnConflict(TABLE_MISIONES, null, v, SQLiteDatabase.CONFLICT_REPLACE);
            if (mid == -1) continue;

            // Insertar en tabla hija según tipo
            double obj = c.getDouble(c.getColumnIndexOrThrow(COL_M_OBJETIVO));
            String extra = c.getString(c.getColumnIndexOrThrow(COL_M_EXTRA));

            ContentValues vh = new ContentValues();
            vh.put("mision_id", mid);
            switch (tipoBCNF) {
                case "ASCENSO":
                    vh.put("metros_objetivo", obj);
                    db.insertWithOnConflict(TABLE_MA, null, vh, SQLiteDatabase.CONFLICT_REPLACE);
                    break;
                case "RECORRIDO":
                    vh.put("pasos_objetivo", (int) obj);
                    vh.put("velocidad_min", 0);
                    db.insertWithOnConflict(TABLE_MR, null, vh, SQLiteDatabase.CONFLICT_REPLACE);
                    break;
                case "CARDINAL":
                    db.insertWithOnConflict(TABLE_MC, null, vh, SQLiteDatabase.CONFLICT_REPLACE);
                    migrarTramosCardinal(db, mid, extra);
                    break;
                case "POI":
                    vh.put("localizacion_id", 1);  // por defecto, se actualiza luego si hay datos
                    db.insertWithOnConflict(TABLE_MP, null, vh, SQLiteDatabase.CONFLICT_REPLACE);
                    break;
            }
        }
        c.close();
    }

    private void migrarTramosCardinal(SQLiteDatabase db, long misionId, String extraJson) {
        if (extraJson == null || extraJson.isEmpty()) return;
        try {
            org.json.JSONObject obj = new org.json.JSONObject(extraJson);
            org.json.JSONArray tramos = obj.optJSONArray("tramos");
            if (tramos == null) return;
            for (int i = 0; i < tramos.length(); i++) {
                org.json.JSONObject t = tramos.getJSONObject(i);
                ContentValues v = new ContentValues();
                v.put("cardinal_id", misionId);
                v.put("orden",       i + 1);
                v.put("direccion",   t.optString("direccion", "NORTE").toUpperCase());
                v.put("pasos_objetivo", t.optInt("pasos", 1000));
                db.insertWithOnConflict(TABLE_MCT, null, v, SQLiteDatabase.CONFLICT_IGNORE);
            }
        } catch (Exception e) {
            android.util.Log.w("DatabaseHelper", "JSON cardinal inválido");
        }
    }

    private String normalizarTipoMision(String tipo) {
        if (tipo == null) return null;
        String t = tipo.toUpperCase();
        if (t.contains("ASC") || t.contains("DESNIV")) return "ASCENSO";
        if (t.contains("CARD") || t.contains("DIRECC")) return "CARDINAL";
        if (t.contains("POI") || t.contains("LOCAL"))  return "POI";
        if (t.contains("VELO") || t.contains("PASO") || t.contains("RECORR") || t.contains("DIST")) return "RECORRIDO";
        return "RECORRIDO"; // fallback
    }

    // Migración POIs → localizaciones
    private void migrarLocalizaciones(SQLiteDatabase db) {
        Cursor c = db.query(TABLE_POI, null, null, null, null, null, null);
        if (c == null) return;
        while (c.moveToNext()) {
            ContentValues v = new ContentValues();
            v.put("id",          c.getInt(c.getColumnIndexOrThrow(COL_P_ID)));
            v.put("nombre",      c.getString(c.getColumnIndexOrThrow(COL_P_NOMBRE)));
            String tipoOld = c.getString(c.getColumnIndexOrThrow(COL_P_TIPO));
            v.put("tipo",        normalizarTipoLoc(tipoOld));
            v.put("descripcion", c.getString(c.getColumnIndexOrThrow(COL_P_DESC)));
            v.put("latitud",     c.getDouble(c.getColumnIndexOrThrow(COL_P_LAT)));
            v.put("longitud",    c.getDouble(c.getColumnIndexOrThrow(COL_P_LNG)));
            v.put("radio_m",     50);
            db.insertWithOnConflict(TABLE_POI, null, v, SQLiteDatabase.CONFLICT_IGNORE);
        }
        c.close();
    }

    private String normalizarTipoLoc(String tipo) {
        if (tipo == null) return "OTRO";
        String t = tipo.toUpperCase();
        if (t.equals("ESTATUA") || t.equals("PLAZA") || t.equals("PARQUE")
            || t.equals("COLEGIO") || t.equals("MONUMENTO")) return t;
        return "OTRO";
    }

    private void insertarLocalizacionesBCNF(SQLiteDatabase db) {
        // Solo se llama en instalaciones limpias; la migración copia desde puntos_interes
    }

    //Metodo para insertar los puntos GPS
    private void insertarPOIsLasVentas(SQLiteDatabase db) {
        Object[][] pois = {
            // { nombre, tipo, descripcion, latitud, longitud }
            {"Plaza Mayor de Las Ventas", "PLAZA",
             "Plaza principal del municipio de Las Ventas de Retamosa, centro de la vida social del pueblo. En ella se celebran las fiestas patronales y mercados locales.",
             39.9523, -4.2187},
            {"Iglesia de San Juan Bautista", "ESTATUA",
             "Iglesia parroquial de Las Ventas de Retamosa, de origen medieval con reformas posteriores. Su torre campanario es uno de los elementos más emblemáticos del municipio.",
             39.9519, -4.2191},
            {"Parque Municipal de Las Ventas", "PARQUE",
             "Parque verde principal del municipio, lugar de paseo y esparcimiento para los vecinos. Cuenta con zonas infantiles y áreas de descanso entre arbolado.",
             39.9528, -4.2179},
            {"Ermita de la Virgen del Prado", "ESTATUA",
             "Ermita dedicada a la Virgen del Prado, patrona del municipio. Lugar de peregrinación y celebración religiosa especialmente durante las fiestas patronales.",
             39.9511, -4.2203},
            {"Parque de la Dehesa", "PARQUE",
             "Zona de dehesa natural en los alrededores del municipio. Espacio protegido con encinas centenarias típicas del paisaje toledano, ideal para senderismo.",
             39.9545, -4.2165},
            {"Plaza del Ayuntamiento", "PLAZA",
             "Plaza donde se ubica el Ayuntamiento de Las Ventas de Retamosa. Espacio representativo de la vida municipal con el edificio consistorial como referencia.",
             39.9517, -4.2185},
            {"Monumento a los Caídos", "ESTATUA",
             "Monumento conmemorativo situado en Las Ventas de Retamosa en recuerdo de los vecinos fallecidos. Forma parte del patrimonio histórico local.",
             39.9521, -4.2195},
            {"Parque Infantil del Norte", "PARQUE",
             "Zona de juegos infantil situada en la parte norte del municipio. Espacio de ocio familiar con instalaciones recreativas y zona verde ajardinada.",
             39.9535, -4.2180},
            {"Colegio Santa Ana y San Rafael", "ESTATUA",
             "Centro educativo marianista situado en Madrid. El Colegio Santa Ana y San Rafael es un referente de la educación concertada en la capital, con una larga tradición formativa basada en los valores marianistas de comunidad, servicio y excelencia académica. Sus instalaciones acogen a alumnos desde infantil hasta bachillerato.",
             40.421586, -3.667451},
            {"Parque Infantil Calle Mallorca", "PARQUE",
             "Parque infantil situado junto a la Calle Mallorca 40 de Las Ventas de Retamosa. Zona de juegos para niños con equipamiento recreativo y área verde para el disfrute de familias y vecinos del barrio.",
             40.146525, -4.108641}
        };

        for (Object[] poi : pois) {
            ContentValues v = new ContentValues();
            v.put(COL_P_NOMBRE, (String) poi[0]);
            v.put(COL_P_TIPO,   (String) poi[1]);
            v.put(COL_P_DESC,   (String) poi[2]);
            v.put(COL_P_LAT,    (Double) poi[3]);
            v.put(COL_P_LNG,    (Double) poi[4]);
            db.insert(TABLE_POI, null, v);
        }
    }


    // USUARIOS

    public boolean registerUser(User u) {
        SQLiteDatabase db = getWritableDatabase();
        // 1) Insertar en usuarios (solo datos personales — BCNF)
        ContentValues v = new ContentValues();
        v.put(COL_USERNAME, u.getUsername()); v.put(COL_PASSWORD, MD5Util.md5(u.getPassword()));
        v.put(COL_NOMBRE, u.getNombre());     v.put(COL_APELLIDO, u.getApellido());
        v.put(COL_EMAIL, u.getEmail());       v.put(COL_CIUDAD, u.getCiudad());
        long id = db.insert(TABLE_USERS, null, v);
        if (id == -1) { db.close(); return false; }

        // 2) Insertar en tablas satélite BCNF
        ContentValues vf = new ContentValues();
        vf.put("user_id", id); vf.put("peso", u.getPeso());
        vf.put("altura", u.getAltura()); vf.put("edad", u.getEdad());
        db.insertWithOnConflict(TABLE_UF, null, vf, SQLiteDatabase.CONFLICT_REPLACE);

        ContentValues vp = new ContentValues();
        vp.put("user_id", id); vp.put("level", 1);
        vp.put("xp", 0); vp.put("monedas", 0);
        db.insertWithOnConflict(TABLE_UP, null, vp, SQLiteDatabase.CONFLICT_REPLACE);

        ContentValues vc = new ContentValues();
        vc.put("user_id", id);
        db.insertWithOnConflict(TABLE_UC, null, vc, SQLiteDatabase.CONFLICT_REPLACE);

        db.close();
        return true;
    }

    public User loginUser(String usernameOrEmail, String password) {
        SQLiteDatabase db = getReadableDatabase();
        // Leer de la vista completa para tener level/xp/monedas/recordatorio
        Cursor c = db.query("usuarios_completo", null,
            "(" + COL_USERNAME + "=? OR " + COL_EMAIL + "=?)",
            new String[]{usernameOrEmail, usernameOrEmail}, null, null, null);
        User u = null;
        if (c != null && c.moveToFirst()) {
            User candidato = fromCursorUser(c);
            c.close();
            // Verificar contraseña con MD5 (soporta migración de texto plano)
            if (MD5Util.verificar(password, candidato.getPassword())) {
                u = candidato;
                // Si estaba en texto plano, migrar a MD5 ahora
                if (!candidato.getPassword().matches("[a-f0-9]{32}")) {
                    ContentValues mv = new ContentValues();
                    mv.put(COL_PASSWORD, MD5Util.md5(password));
                    db.update(TABLE_USERS, mv, COL_ID + "=?",
                        new String[]{String.valueOf(candidato.getId())});
                }
            }
        } else if (c != null) { c.close(); }
        db.close(); return u;
    }

    public User getUserById(int id) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.query("usuarios_completo", null, COL_ID + "=?",
            new String[]{String.valueOf(id)}, null, null, null);
        User u = null;
        if (c != null && c.moveToFirst()) { u = fromCursorUser(c); c.close(); }
        db.close(); return u;
    }

    public boolean usernameExists(String u) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.query(TABLE_USERS, new String[]{COL_ID}, COL_USERNAME + "=?",
            new String[]{u}, null, null, null);
        boolean e = c != null && c.getCount() > 0; if (c != null) c.close(); db.close(); return e;
    }

    public boolean emailExists(String email) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.query(TABLE_USERS, new String[]{COL_ID}, COL_EMAIL + "=?",
            new String[]{email}, null, null, null);
        boolean e = c != null && c.getCount() > 0; if (c != null) c.close(); db.close(); return e;
    }

    public void actualizarPerfil(int userId, String nombre, String apellido,
                                  String ciudad, double peso, int edad, int altura) {
        SQLiteDatabase db = getWritableDatabase();
        // Datos personales → usuarios (BCNF)
        ContentValues v = new ContentValues();
        v.put(COL_NOMBRE, nombre); v.put(COL_APELLIDO, apellido); v.put(COL_CIUDAD, ciudad);
        db.update(TABLE_USERS, v, COL_ID + "=?", new String[]{String.valueOf(userId)});
        // Datos físicos → usuarios_fisico (BCNF)
        ContentValues vf = new ContentValues();
        vf.put("user_id", userId); vf.put("peso", peso);
        vf.put("edad", edad);      vf.put("altura", altura);
        db.insertWithOnConflict(TABLE_UF, null, vf, SQLiteDatabase.CONFLICT_REPLACE);
        db.close();
    }

    public void guardarConfigRecordatorio(int userId, boolean activo, int hora, int min) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues v = new ContentValues();
        v.put("user_id", userId);
        v.put("recordatorio_activo", activo ? 1 : 0);
        v.put("recordatorio_hora", hora);
        v.put("recordatorio_min", min);
        db.insertWithOnConflict(TABLE_UC, null, v, SQLiteDatabase.CONFLICT_REPLACE);
        db.close();
    }

    public int[] getConfigRecordatorio(int userId) {
        // Devuelve [activo(0/1), hora, min] — desde usuarios_config (BCNF)
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.query(TABLE_UC,
            new String[]{"recordatorio_activo", "recordatorio_hora", "recordatorio_min"},
            "user_id=?", new String[]{String.valueOf(userId)}, null, null, null);
        int[] result = {0, 18, 0};
        if (c != null && c.moveToFirst()) {
            result[0] = c.getInt(0);
            result[1] = c.getInt(1);
            result[2] = c.getInt(2);
            c.close();
        }
        db.close();
        return result;
    }

    public void sumarMonedas(int userId, int monedas) {
        SQLiteDatabase db = getWritableDatabase();
        // Primero asegurar que existe la fila en usuarios_progreso
        db.execSQL("INSERT OR IGNORE INTO " + TABLE_UP + "(user_id, level, xp, monedas) VALUES(?,1,0,0)",
            new Object[]{userId});
        db.execSQL("UPDATE " + TABLE_UP + " SET monedas = monedas + ? WHERE user_id = ?",
            new Object[]{monedas, userId});
        db.close();
    }

    public boolean gastarMonedas(int userId, int precio) {
        SQLiteDatabase db = getWritableDatabase();
        Cursor c = db.query(TABLE_UP, new String[]{"monedas"},
            "user_id=?", new String[]{String.valueOf(userId)}, null, null, null);
        int actual = 0;
        if (c != null && c.moveToFirst()) { actual = c.getInt(0); c.close(); }
        if (actual < precio) { db.close(); return false; }
        db.execSQL("UPDATE " + TABLE_UP + " SET monedas = monedas - ? WHERE user_id = ?",
            new Object[]{precio, userId});
        db.close();
        return true;
    }

    public void updateUserProgress(int userId, int level, int xp) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues v = new ContentValues();
        v.put("user_id", userId); v.put("level", level); v.put("xp", xp);
        db.insertWithOnConflict(TABLE_UP, null, v, SQLiteDatabase.CONFLICT_REPLACE);
        db.close();
    }

    private User fromCursorUser(Cursor c) {
        // Nombres de columna en texto — provienen de usuarios_completo
        int altIdx = c.getColumnIndex("altura");
        return new User(
            c.getInt(c.getColumnIndexOrThrow(COL_ID)),
            c.getString(c.getColumnIndexOrThrow(COL_USERNAME)),
            c.getString(c.getColumnIndexOrThrow(COL_PASSWORD)),
            c.getString(c.getColumnIndexOrThrow(COL_NOMBRE)),
            c.getString(c.getColumnIndexOrThrow(COL_APELLIDO)),
            c.getString(c.getColumnIndexOrThrow(COL_EMAIL)),
            c.getString(c.getColumnIndexOrThrow(COL_CIUDAD)),
            c.getDouble(c.getColumnIndexOrThrow("peso")),
            c.getInt(c.getColumnIndexOrThrow("edad")),
            altIdx >= 0 ? c.getInt(altIdx) : 0,
            c.getInt(c.getColumnIndexOrThrow("level")),
            c.getInt(c.getColumnIndexOrThrow("experience_points")),
            c.getColumnIndex("monedas") >= 0 ? c.getInt(c.getColumnIndex("monedas")) : 0);
    }


    // RESUMEN DIARIO

    public void acumularResumenDiario(int userId, String fecha, int pasos,
                                       double distanciaKm, double desnivel,
                                       double calorias, int tiempoSegundos,
                                       double velocidadMedia) {
        SQLiteDatabase db = getWritableDatabase();
        Cursor c = db.query(TABLE_RESUMEN, null,
            COL_R_USER_ID + "=? AND " + COL_R_FECHA + "=?",
            new String[]{String.valueOf(userId), fecha}, null, null, null);
        ContentValues v = new ContentValues();
        v.put(COL_R_USER_ID, userId); v.put(COL_R_FECHA, fecha);
        if (c != null && c.moveToFirst()) {
            int    pA  = c.getInt(c.getColumnIndexOrThrow(COL_R_PASOS));
            double dA  = c.getDouble(c.getColumnIndexOrThrow(COL_R_DISTANCIA));
            double dnA = c.getDouble(c.getColumnIndexOrThrow(COL_R_DESNIVEL));
            double cA  = c.getDouble(c.getColumnIndexOrThrow(COL_R_CALORIAS));
            int    tA  = c.getInt(c.getColumnIndexOrThrow(COL_R_TIEMPO));
            double vA  = c.getDouble(c.getColumnIndexOrThrow(COL_R_VELOCIDAD));
            c.close();
            int tT = tA + tiempoSegundos;
            double vP = tT > 0 ? (vA * tA + velocidadMedia * tiempoSegundos) / tT : velocidadMedia;
            v.put(COL_R_PASOS, pA + pasos);   v.put(COL_R_DISTANCIA, dA + distanciaKm);
            v.put(COL_R_DESNIVEL, dnA + desnivel); v.put(COL_R_CALORIAS, cA + calorias);
            v.put(COL_R_TIEMPO, tT);           v.put(COL_R_VELOCIDAD, vP);
            db.update(TABLE_RESUMEN, v, COL_R_USER_ID + "=? AND " + COL_R_FECHA + "=?",
                new String[]{String.valueOf(userId), fecha});
        } else {
            if (c != null) c.close();
            v.put(COL_R_PASOS, pasos);        v.put(COL_R_DISTANCIA, distanciaKm);
            v.put(COL_R_DESNIVEL, desnivel);  v.put(COL_R_CALORIAS, calorias);
            v.put(COL_R_TIEMPO, tiempoSegundos); v.put(COL_R_VELOCIDAD, velocidadMedia);
            db.insert(TABLE_RESUMEN, null, v);
        }
        db.close();
    }

    public ResumenDiario getResumenHoy(int userId, String fechaHoy) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.query(TABLE_RESUMEN, null,
            COL_R_USER_ID + "=? AND " + COL_R_FECHA + "=?",
            new String[]{String.valueOf(userId), fechaHoy}, null, null, null);
        ResumenDiario r = null;
        if (c != null && c.moveToFirst()) {
            r = new ResumenDiario(
                c.getInt(c.getColumnIndexOrThrow(COL_R_USER_ID)),
                c.getString(c.getColumnIndexOrThrow(COL_R_FECHA)),
                c.getInt(c.getColumnIndexOrThrow(COL_R_PASOS)),
                c.getDouble(c.getColumnIndexOrThrow(COL_R_DISTANCIA)),
                c.getDouble(c.getColumnIndexOrThrow(COL_R_DESNIVEL)),
                c.getDouble(c.getColumnIndexOrThrow(COL_R_VELOCIDAD)),
                c.getDouble(c.getColumnIndexOrThrow(COL_R_CALORIAS)),
                c.getInt(c.getColumnIndexOrThrow(COL_R_TIEMPO)));
            c.close();
        }
        db.close(); return r;
    }

    // ACTIVIDADES

    public int contarActividadesFecha(int userId, String fecha) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.query(TABLE_ACTIVIDADES, new String[]{"COUNT(*)"},
            COL_A_USER_ID + "=? AND " + COL_A_FECHA + "=?",
            new String[]{String.valueOf(userId), fecha}, null, null, null);
        int count = 0;
        if (c != null && c.moveToFirst()) { count = c.getInt(0); c.close(); }
        db.close(); return count;
    }

    public void guardarActividad(Actividad a) {
        SQLiteDatabase db = getWritableDatabase();
        // Insertar actividad en actividades_bcnf (sin JSON de GPS)
        ContentValues v = new ContentValues();
        v.put(COL_A_USER_ID, a.getUserId());   v.put(COL_A_NOMBRE, a.getNombre());
        v.put(COL_A_FECHA, a.getFecha());       v.put(COL_A_PASOS, a.getPasos());
        v.put(COL_A_DISTANCIA, a.getDistanciaKm()); v.put(COL_A_DESNIVEL, a.getDesnivel());
        v.put(COL_A_VELOCIDAD, a.getVelocidadMedia()); v.put(COL_A_CALORIAS, a.getCalorias());
        v.put(COL_A_TIEMPO, a.getTiempoSegundos());
        // Mantener JSON por compatibilidad con DetalleActividadActivity
        v.put(COL_A_PUNTOS_GPS, a.getPuntosGps());
        long actividadId = db.insert(TABLE_ACTIVIDADES, null, v);

        // Insertar puntos GPS normalizados en tabla puntos_gps (BCNF)
        if (actividadId > 0 && a.getPuntosGps() != null && !a.getPuntosGps().isEmpty()) {
            try {
                org.json.JSONArray arr = new org.json.JSONArray(a.getPuntosGps());
                for (int i = 0; i < arr.length(); i++) {
                    org.json.JSONObject p = arr.getJSONObject(i);
                    ContentValues gv = new ContentValues();
                    gv.put("actividad_id", actividadId);
                    gv.put("timestamp", p.optLong("timestamp", System.currentTimeMillis() + i));
                    gv.put("latitud",  p.optDouble("lat",  p.optDouble("latitud",  0)));
                    gv.put("longitud", p.optDouble("lng",  p.optDouble("longitud", 0)));
                    gv.put("altitud",  p.optDouble("alt",  p.optDouble("altitud",  0)));
                    db.insertWithOnConflict(TABLE_GPS, null, gv, SQLiteDatabase.CONFLICT_IGNORE);
                }
            } catch (Exception e) {
                android.util.Log.w("DatabaseHelper", "Error guardando puntos_gps: " + e.getMessage());
            }
        }
        db.close();
    }

    public List<Actividad> getHistorialActividades(int userId) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.query(TABLE_ACTIVIDADES, null, COL_A_USER_ID + "=?",
            new String[]{String.valueOf(userId)}, null, null, COL_A_ID + " DESC");
        List<Actividad> lista = new ArrayList<>();
        if (c != null) { while (c.moveToNext()) lista.add(actividadFromCursor(c)); c.close(); }
        db.close(); return lista;
    }

    public List<Actividad> getActividadesRecientes(int userId, int limite) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.query(TABLE_ACTIVIDADES, null, COL_A_USER_ID + "=?",
            new String[]{String.valueOf(userId)}, null, null, COL_A_ID + " DESC",
            String.valueOf(limite));
        List<Actividad> lista = new ArrayList<>();
        if (c != null) { while (c.moveToNext()) lista.add(actividadFromCursor(c)); c.close(); }
        db.close(); return lista;
    }

    public Actividad getActividadById(int id) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.query(TABLE_ACTIVIDADES, null, COL_A_ID + "=?",
            new String[]{String.valueOf(id)}, null, null, null);
        Actividad a = null;
        if (c != null && c.moveToFirst()) { a = actividadFromCursor(c); c.close(); }
        db.close(); return a;
    }

    private Actividad actividadFromCursor(Cursor c) {
        return new Actividad(
            c.getInt(c.getColumnIndexOrThrow(COL_A_ID)),
            c.getInt(c.getColumnIndexOrThrow(COL_A_USER_ID)),
            c.getString(c.getColumnIndexOrThrow(COL_A_NOMBRE)),
            c.getString(c.getColumnIndexOrThrow(COL_A_FECHA)),
            c.getInt(c.getColumnIndexOrThrow(COL_A_PASOS)),
            c.getDouble(c.getColumnIndexOrThrow(COL_A_DISTANCIA)),
            c.getDouble(c.getColumnIndexOrThrow(COL_A_DESNIVEL)),
            c.getDouble(c.getColumnIndexOrThrow(COL_A_VELOCIDAD)),
            c.getDouble(c.getColumnIndexOrThrow(COL_A_CALORIAS)),
            c.getInt(c.getColumnIndexOrThrow(COL_A_TIEMPO)),
            c.getString(c.getColumnIndexOrThrow(COL_A_PUNTOS_GPS)));
    }


    // MISIONES

    public void insertarMision(Mision m) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues v = new ContentValues();
        v.put(COL_M_USER_ID, m.getUserId()); v.put(COL_M_TIPO, m.getTipo());
        v.put(COL_M_TITULO, m.getTitulo());  v.put(COL_M_DESC, m.getDescripcion());
        v.put(COL_M_FRECUENCIA, m.getFrecuencia()); v.put(COL_M_ESTADO, m.getEstado());
        v.put(COL_M_FECHA, m.getFecha());    v.put(COL_M_SEMANA, m.getSemana());
        v.put(COL_M_XP, m.getXpRecompensa()); v.put(COL_M_OBJETIVO, m.getObjetivo());
        v.put(COL_M_PROGRESO, m.getProgresoActual()); v.put(COL_M_EXTRA, m.getDatosExtra());
        long misionId = db.insert(TABLE_MISIONES, null, v);

        // Insertar en tabla hija según tipo (TPT - Table Per Type) BCNF
        if (misionId > 0) {
            try {
                ContentValues vh = new ContentValues();
                vh.put("mision_id", misionId);
                String tipo = m.getTipo();
                if ("PASOS".equals(tipo) || "VELOCIDAD".equals(tipo)) {
                    vh.put("pasos_objetivo", (int) m.getObjetivo());
                    if ("VELOCIDAD".equals(tipo)) vh.put("velocidad_min", 3.0);
                    db.insertWithOnConflict(TABLE_MR, null, vh, SQLiteDatabase.CONFLICT_IGNORE);
                } else if ("DESNIVEL".equals(tipo)) {
                    vh.put("metros_objetivo", m.getObjetivo());
                    db.insertWithOnConflict(TABLE_MA, null, vh, SQLiteDatabase.CONFLICT_IGNORE);
                } else if ("CARDINAL".equals(tipo)) {
                    db.insertWithOnConflict(TABLE_MC, null, vh, SQLiteDatabase.CONFLICT_IGNORE);
                    // Insertar tramos del JSON en mis_cardinal_tramos
                    if (m.getDatosExtra() != null && !m.getDatosExtra().isEmpty()) {
                        try {
                            org.json.JSONObject extra = new org.json.JSONObject(m.getDatosExtra());
                            org.json.JSONArray tramos = extra.optJSONArray("tramos");
                            if (tramos != null) {
                                for (int i = 0; i < tramos.length(); i++) {
                                    org.json.JSONObject t = tramos.getJSONObject(i);
                                    ContentValues vt = new ContentValues();
                                    vt.put("cardinal_id", misionId);
                                    vt.put("orden", i + 1);
                                    vt.put("direccion", t.optString("direccion","NORTE").toUpperCase());
                                    vt.put("pasos_objetivo", t.optInt("pasos", 1000));
                                    db.insertWithOnConflict(TABLE_MCT, null, vt, SQLiteDatabase.CONFLICT_IGNORE);
                                }
                            }
                        } catch (Exception e) {
                            android.util.Log.w("DatabaseHelper", "Error tramos cardinal: " + e.getMessage());
                        }
                    }
                } else if ("POI".equals(tipo)) {
                    // Obtener id de la localización por tipo si hay datos extra
                    int locId = 1;
                    if (m.getDatosExtra() != null) {
                        try {
                            org.json.JSONObject ex = new org.json.JSONObject(m.getDatosExtra());
                            locId = ex.optInt("poi_id", 1);
                        } catch (Exception ignored) {}
                    }
                    vh.put("localizacion_id", locId);
                    db.insertWithOnConflict(TABLE_MP, null, vh, SQLiteDatabase.CONFLICT_IGNORE);
                }
            } catch (Exception e) {
                android.util.Log.w("DatabaseHelper", "Error tabla hija misión: " + e.getMessage());
            }
        }
        db.close();
    }

    /** Misiones activas del día actual del usuario */
    public List<Mision> getMisionesHoy(int userId, String fecha, String semana) {
        SQLiteDatabase db = getReadableDatabase();
        // Diarias de hoy + semanales de esta semana — excluir CADUCADAS
        Cursor c = db.query(TABLE_MISIONES, null,
            COL_M_USER_ID + "=? AND " + COL_M_ESTADO + "!='CADUCADA' AND (" +
            "(" + COL_M_FRECUENCIA + "='DIARIA' AND " + COL_M_FECHA + "=?) OR " +
            "(" + COL_M_FRECUENCIA + "='SEMANAL' AND " + COL_M_SEMANA + "=?) OR " +
            "(" + COL_M_FRECUENCIA + "='ESPECIAL' AND " + COL_M_ESTADO + "='ACTIVA'))",
            new String[]{String.valueOf(userId), fecha, semana}, null, null, COL_M_ID + " ASC");
        List<Mision> lista = new ArrayList<>();
        if (c != null) { while (c.moveToNext()) lista.add(misionFromCursor(c)); c.close(); }
        db.close(); return lista;
    }

    /** Cuántas misiones diarias existen ya para hoy */
    public int contarMisionesDiariasHoy(int userId, String fecha) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.query(TABLE_MISIONES, new String[]{"COUNT(*)"},
            COL_M_USER_ID + "=? AND " + COL_M_FRECUENCIA + "='DIARIA' AND " + COL_M_FECHA + "=?",
            new String[]{String.valueOf(userId), fecha}, null, null, null);
        int count = 0;
        if (c != null && c.moveToFirst()) { count = c.getInt(0); c.close(); }
        db.close(); return count;
    }

    /** Cuántas misiones semanales existen ya para esta semana */
    public int contarMisionesSemanalesHoy(int userId, String semana) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.query(TABLE_MISIONES, new String[]{"COUNT(*)"},
            COL_M_USER_ID + "=? AND " + COL_M_FRECUENCIA + "='SEMANAL' AND " + COL_M_SEMANA + "=?",
            new String[]{String.valueOf(userId), semana}, null, null, null);
        int count = 0;
        if (c != null && c.moveToFirst()) { count = c.getInt(0); c.close(); }
        db.close(); return count;
    }

    /** Actualiza progreso, estado Y datos extra (para misión cardinal con progreso por tramo) */
    public void actualizarProgresoMisionConExtra(int misionId, double progreso,
                                                  String estado, String datosExtra) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues v = new ContentValues();
        v.put(COL_M_PROGRESO, progreso);
        v.put(COL_M_ESTADO, estado);
        v.put(COL_M_EXTRA, datosExtra);
        db.update(TABLE_MISIONES, v, COL_M_ID + "=?", new String[]{String.valueOf(misionId)});
        db.close();
    }

    /**
     * Marca como CADUCADA todas las misiones diarias ACTIVAS de fechas anteriores a hoy.
     * Se llama al generar las nuevas misiones del día.
     */
    public void caducarMisionesDiariasAnteriores(int userId, String fechaHoy) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues v = new ContentValues();
        v.put(COL_M_ESTADO, "CADUCADA");
        db.update(TABLE_MISIONES, v,
            COL_M_USER_ID + "=? AND " + COL_M_FRECUENCIA + "='DIARIA' AND " +
            COL_M_ESTADO + "='ACTIVA' AND " + COL_M_FECHA + "!=?",
            new String[]{String.valueOf(userId), fechaHoy});
        db.close();
    }

    public void actualizarProgresoMision(int misionId, double progreso, String estado) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues v = new ContentValues();
        v.put(COL_M_PROGRESO, progreso); v.put(COL_M_ESTADO, estado);
        db.update(TABLE_MISIONES, v, COL_M_ID + "=?", new String[]{String.valueOf(misionId)});
        db.close();
    }

    private Mision misionFromCursor(Cursor c) {
        return new Mision(
            c.getInt(c.getColumnIndexOrThrow(COL_M_ID)),
            c.getInt(c.getColumnIndexOrThrow(COL_M_USER_ID)),
            c.getString(c.getColumnIndexOrThrow(COL_M_TIPO)),
            c.getString(c.getColumnIndexOrThrow(COL_M_TITULO)),
            c.getString(c.getColumnIndexOrThrow(COL_M_DESC)),
            c.getString(c.getColumnIndexOrThrow(COL_M_FRECUENCIA)),
            c.getString(c.getColumnIndexOrThrow(COL_M_ESTADO)),
            c.getString(c.getColumnIndexOrThrow(COL_M_FECHA)),
            c.getString(c.getColumnIndexOrThrow(COL_M_SEMANA)),
            c.getInt(c.getColumnIndexOrThrow(COL_M_XP)),
            c.getDouble(c.getColumnIndexOrThrow(COL_M_OBJETIVO)),
            c.getDouble(c.getColumnIndexOrThrow(COL_M_PROGRESO)),
            c.getString(c.getColumnIndexOrThrow(COL_M_EXTRA)));
    }


    // ESTADÍSTICAS TOTALES (para pantalla de perfil)


    public static class EstadisticasTotales {
        public long   pasosTotal;
        public double distanciaKmTotal;
        public double desnivelTotal;
        public double caloriasTotal;
        public int    tiempoSegundosTotal;
        public int    actividadesTotal;
    }

    public EstadisticasTotales getEstadisticasTotales(int userId) {
        SQLiteDatabase db = getReadableDatabase();
        EstadisticasTotales e = new EstadisticasTotales();

        Cursor c = db.rawQuery(
            "SELECT SUM(" + COL_A_PASOS + "), SUM(" + COL_A_DISTANCIA + "), " +
            "SUM(" + COL_A_DESNIVEL + "), SUM(" + COL_A_CALORIAS + "), " +
            "SUM(" + COL_A_TIEMPO + "), COUNT(*) FROM " + TABLE_ACTIVIDADES +
            " WHERE " + COL_A_USER_ID + "=?",
            new String[]{String.valueOf(userId)});

        if (c != null && c.moveToFirst()) {
            e.pasosTotal          = c.getLong(0);
            e.distanciaKmTotal    = c.getDouble(1);
            e.desnivelTotal       = c.getDouble(2);
            e.caloriasTotal       = c.getDouble(3);
            e.tiempoSegundosTotal = c.getInt(4);
            e.actividadesTotal    = c.getInt(5);
            c.close();
        }
        db.close();
        return e;
    }

    public int contarMisionesCompletadasPorFrecuencia(int userId, String frecuencia) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.query(TABLE_MISIONES, new String[]{"COUNT(*)"},
            COL_M_USER_ID + "=? AND " + COL_M_FRECUENCIA + "=? AND " + COL_M_ESTADO + "=?",
            new String[]{String.valueOf(userId), frecuencia, Mision.ESTADO_COMPLETADA},
            null, null, null);
        int count = 0;
        if (c != null && c.moveToFirst()) { count = c.getInt(0); c.close(); }
        db.close();
        return count;
    }


    // PUNTOS DE INTERÉS
    public List<PuntoInteres> getTodosPOI() {
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.query(TABLE_POI, null, null, null, null, null, COL_P_ID + " ASC");
        List<PuntoInteres> lista = new ArrayList<>();
        if (c != null) {
            while (c.moveToNext()) lista.add(poiFromCursor(c));
            c.close();
        }
        db.close(); return lista;
    }

    public PuntoInteres getPOIById(int id) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.query(TABLE_POI, null, COL_P_ID + "=?",
            new String[]{String.valueOf(id)}, null, null, null);
        PuntoInteres p = null;
        if (c != null && c.moveToFirst()) { p = poiFromCursor(c); c.close(); }
        db.close(); return p;
    }

    public List<PuntoInteres> getPOIsPorTipo(String tipo) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.query(TABLE_POI, null, COL_P_TIPO + "=?",
            new String[]{tipo}, null, null, null);
        List<PuntoInteres> lista = new ArrayList<>();
        if (c != null) { while (c.moveToNext()) lista.add(poiFromCursor(c)); c.close(); }
        db.close(); return lista;
    }

    private PuntoInteres poiFromCursor(Cursor c) {
        return new PuntoInteres(
            c.getInt(c.getColumnIndexOrThrow(COL_P_ID)),
            c.getString(c.getColumnIndexOrThrow(COL_P_NOMBRE)),
            c.getString(c.getColumnIndexOrThrow(COL_P_TIPO)),
            c.getString(c.getColumnIndexOrThrow(COL_P_DESC)),
            c.getDouble(c.getColumnIndexOrThrow(COL_P_LAT)),
            c.getDouble(c.getColumnIndexOrThrow(COL_P_LNG)));
    }

    // API BCNF — métodos de acceso al esquema normalizado

    /** Devuelve el nivel, XP y monedas de un usuario desde usuarios_progreso */
    public int[] getProgresoBCNF(int userId) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.query(TABLE_UP, null, "user_id=?",
            new String[]{String.valueOf(userId)}, null, null, null);
        int[] res = {1, 0, 0};
        if (c != null && c.moveToFirst()) {
            res[0] = c.getInt(c.getColumnIndexOrThrow("level"));
            res[1] = c.getInt(c.getColumnIndexOrThrow("xp"));
            res[2] = c.getInt(c.getColumnIndexOrThrow("monedas"));
            c.close();
        }
        return res;
    }

    /** Actualiza el progreso en usuarios_progreso (espejo de users) */
    public void actualizarProgresoBCNF(int userId, int level, int xp, int monedas) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues v = new ContentValues();
        v.put("user_id", userId);
        v.put("level", level);
        v.put("xp", xp);
        v.put("monedas", monedas);
        db.insertWithOnConflict(TABLE_UP, null, v, SQLiteDatabase.CONFLICT_REPLACE);
    }

    /** Devuelve datos físicos (peso, altura, edad) desde usuarios_fisico */
    public double[] getDatosFisicosBCNF(int userId) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.query(TABLE_UF, null, "user_id=?",
            new String[]{String.valueOf(userId)}, null, null, null);
        double[] res = {0, 0, 0};
        if (c != null && c.moveToFirst()) {
            res[0] = c.getDouble(c.getColumnIndexOrThrow("peso"));
            res[1] = c.getInt(c.getColumnIndexOrThrow("altura"));
            res[2] = c.getInt(c.getColumnIndexOrThrow("edad"));
            c.close();
        }
        return res;
    }

    public void actualizarDatosFisicosBCNF(int userId, double peso, int altura, int edad) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues v = new ContentValues();
        v.put("user_id", userId);
        v.put("peso", peso); v.put("altura", altura); v.put("edad", edad);
        db.insertWithOnConflict(TABLE_UF, null, v, SQLiteDatabase.CONFLICT_REPLACE);
    }

    /** Devuelve config de recordatorio desde usuarios_config */
    public int[] getConfigRecordatorioBCNF(int userId) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.query(TABLE_UC, null, "user_id=?",
            new String[]{String.valueOf(userId)}, null, null, null);
        int[] res = {0, 18, 0};
        if (c != null && c.moveToFirst()) {
            res[0] = c.getInt(c.getColumnIndexOrThrow("recordatorio_activo"));
            res[1] = c.getInt(c.getColumnIndexOrThrow("recordatorio_hora"));
            res[2] = c.getInt(c.getColumnIndexOrThrow("recordatorio_min"));
            c.close();
        }
        return res;
    }

    public void actualizarConfigRecordatorioBCNF(int userId, boolean activo, int hora, int min) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues v = new ContentValues();
        v.put("user_id", userId);
        v.put("recordatorio_activo", activo ? 1 : 0);
        v.put("recordatorio_hora", hora);
        v.put("recordatorio_min", min);
        db.insertWithOnConflict(TABLE_UC, null, v, SQLiteDatabase.CONFLICT_REPLACE);
    }

    /** Guarda un punto GPS en la tabla normalizada */
    public void guardarPuntoGPS(long actividadId, long timestamp,
                                double lat, double lng, double altitud) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues v = new ContentValues();
        v.put("actividad_id", actividadId);
        v.put("timestamp", timestamp);
        v.put("latitud", lat);
        v.put("longitud", lng);
        v.put("altitud", altitud);
        db.insertWithOnConflict(TABLE_GPS, null, v, SQLiteDatabase.CONFLICT_IGNORE);
    }

    /** Devuelve todos los puntos GPS ordenados por timestamp */
    public android.database.Cursor getPuntosGPS(long actividadId) {
        SQLiteDatabase db = getReadableDatabase();
        return db.query(TABLE_GPS, null, "actividad_id=?",
            new String[]{String.valueOf(actividadId)}, null, null, "timestamp ASC");
    }

    /** Devuelve si un usuario tiene comprado/desbloqueado un artículo */
    public boolean tieneArticulo(int userId, int articuloId, String tipo) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.query(TABLE_AU, new String[]{"user_id"},
            "user_id=? AND articulo_id=? AND tipo=?",
            new String[]{String.valueOf(userId), String.valueOf(articuloId), tipo},
            null, null, null);
        boolean tiene = c != null && c.getCount() > 0;
        if (c != null) c.close();
        return tiene;
    }

    public void comprarArticulo(int userId, int articuloId, String tipo) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues v = new ContentValues();
        v.put("user_id", userId);
        v.put("articulo_id", articuloId);
        v.put("tipo", tipo);
        v.put("equipado", 0);
        v.put("fecha_obtencion",
            new java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault()).format(new java.util.Date()));
        db.insertWithOnConflict(TABLE_AU, null, v, SQLiteDatabase.CONFLICT_IGNORE);
    }


    /**
     * Crea una vista "usuarios_vista" que une usuarios + usuarios_progreso + usuarios_config.
     * Permite que el código existente que lee level/xp/monedas/recordatorio siga funcionando
     * sin cambiar todas las queries — simplemente leen de la vista en lugar de la tabla.
     * La tabla TABLE_USERS apunta a "usuarios" (BCNF), pero las queries complejas
     * que necesitan level/xp/monedas usan esta vista.
     */
    private void crearVistaUsuarios(SQLiteDatabase db) {
        try {
            db.execSQL("DROP VIEW IF EXISTS usuarios_completo");
            db.execSQL(
                "CREATE VIEW usuarios_completo AS " +
                "SELECT u.id, u.username, u.password, u.nombre, u.apellido, " +
                "u.email, u.ciudad, " +
                "COALESCE(uf.peso,0) AS peso, COALESCE(uf.altura,0) AS altura, " +
                "COALESCE(uf.edad,0) AS edad, " +
                "COALESCE(up.level,1) AS level, " +
                "COALESCE(up.xp,0) AS experience_points, " +
                "COALESCE(up.monedas,0) AS monedas, " +
                "COALESCE(uc.recordatorio_activo,0) AS recordatorio_activo, " +
                "COALESCE(uc.recordatorio_hora,18) AS recordatorio_hora, " +
                "COALESCE(uc.recordatorio_min,0) AS recordatorio_min " +
                "FROM usuarios u " +
                "LEFT JOIN usuarios_fisico uf ON u.id = uf.user_id " +
                "LEFT JOIN usuarios_progreso up ON u.id = up.user_id " +
                "LEFT JOIN usuarios_config uc ON u.id = uc.user_id"
            );
        } catch (Exception e) {
            android.util.Log.w("DatabaseHelper", "Vista usuarios_completo: " + e.getMessage());
        }
    }


    /** Crea el usuario admin si no existe — se llama en onCreate y onUpgrade */
    private void crearUsuarioAdmin(SQLiteDatabase db) {
        try {
            Cursor c = db.query(TABLE_USERS, new String[]{COL_ID},
                COL_USERNAME + "=?", new String[]{"admin"}, null, null, null);
            boolean existe = (c != null && c.getCount() > 0);
            if (c != null) c.close();
            if (existe) return;

            // Insertar en usuarios (BCNF)
            ContentValues v = new ContentValues();
            v.put(COL_USERNAME, "admin");
            v.put(COL_PASSWORD, "21232f297a57a5a743894a0e4a801fc3"); // MD5 "admin"
            v.put(COL_NOMBRE,   "Administrador");
            v.put(COL_APELLIDO, "");
            v.put(COL_EMAIL,    "admin@mvac.app");
            v.put(COL_CIUDAD,   "");
            long adminId = db.insert(TABLE_USERS, null, v);

            // Insertar en tablas satélite
            if (adminId > 0) {
                ContentValues vp = new ContentValues();
                vp.put("user_id", adminId); vp.put("level", 99);
                vp.put("xp", 999999);       vp.put("monedas", 9999);
                db.insertWithOnConflict(TABLE_UP, null, vp, SQLiteDatabase.CONFLICT_REPLACE);

                ContentValues vf = new ContentValues();
                vf.put("user_id", adminId);
                db.insertWithOnConflict(TABLE_UF, null, vf, SQLiteDatabase.CONFLICT_REPLACE);

                ContentValues vc = new ContentValues();
                vc.put("user_id", adminId);
                db.insertWithOnConflict(TABLE_UC, null, vc, SQLiteDatabase.CONFLICT_REPLACE);
            }
        } catch (Exception e) {
            android.util.Log.e("DatabaseHelper", "Error creando admin: " + e.getMessage());
        }
    }

}