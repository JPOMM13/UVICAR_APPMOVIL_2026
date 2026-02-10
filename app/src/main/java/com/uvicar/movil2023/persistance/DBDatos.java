package com.uvicar.movil2023.persistance;
import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

/**
 * Created by John Paul Manchego Medina on 13/07/2016.
 */
public class DBDatos extends SQLiteOpenHelper {
    public final static String NOMBRE_BASE="DIGAS";
    public	static final int DB_VERSION = 1;
    final  static String USUARIO = "CREATE TABLE "+SesionHelper.TABLE_NAME +" (" +
            SesionHelper.ID_USUARIO+" INTEGER PRIMARY KEY, " +
            SesionHelper.NOMBRE_USUARIO+" TEXT NOT NULL, " +
            SesionHelper.CONTASENHA_USUARIO+" TEXT NOT NULL, " +
            SesionHelper.FLAG_SESSION+" TEXT NOT NULL)";

    final  static String UBICACIONES = "CREATE TABLE "+UbicacionHelper.TABLE_NAME +" (" +
            UbicacionHelper.ID_UBICACION+" INTEGER PRIMARY KEY, " +
            UbicacionHelper.MENSAJE+" TEXT NOT NULL)";

    public DBDatos(Context contexto, String nombre, SQLiteDatabase.CursorFactory factory, int version) {
        super(contexto, nombre, factory, version);
    }
    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(UBICACIONES);
        db.execSQL(USUARIO);
    }
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // TODO Auto-generated method stub
        db.execSQL("DROP TABLE IF EXISTS "+SesionHelper.TABLE_NAME);
        db.execSQL(USUARIO);
    }
}