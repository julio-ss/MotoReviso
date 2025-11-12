package com.jss.motoreviso.usr_custom;

import android.annotation.SuppressLint;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.jss.motoreviso.login.BancoHelperLogin;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DBHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "AppDatabase.db";
    private static final int DATABASE_VERSION = 1;

    public DBHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createTable = "CREATE TABLE user_customization (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "user_id INTEGER UNIQUE, " + // agora é INTEGER
                "image_path_1 TEXT, image_path_2 TEXT, image_path_3 TEXT, " +
                "marca TEXT, modelo TEXT, ano_modelo TEXT, categoria TEXT, motor TEXT, " +
                "cilindrada TEXT, potencia_maxima TEXT, torque_maximo TEXT, transmissao TEXT, " +
                "partida TEXT, combustivel TEXT, capacidade_tanque TEXT, peso TEXT, " +
                "altura_assento TEXT, suspensao_dianteira TEXT, suspensao_traseira TEXT, " +
                "freios TEXT, pneus TEXT, painel TEXT, consumo_medio TEXT, " +
                "FOREIGN KEY(user_id) REFERENCES usuarios(id))";
        db.execSQL(createTable);
    }

    public void salvarCaminhosImagensPorUsuario(String nomeUsuario, List<String> caminhos, Context context) {
        BancoHelperLogin loginHelper = new BancoHelperLogin(context);
        int userId = loginHelper.getUserId(nomeUsuario);

        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("user_id", userId);

        for (int i = 0; i < caminhos.size() && i < 3; i++) {
            values.put("image_path_" + (i + 1), caminhos.get(i));
        }

        // Tenta atualizar, se não existir, insere
        int rows = db.update("user_customization", values, "user_id = ?", new String[]{String.valueOf(userId)});
        if (rows == 0) {
            db.insert("user_customization", null, values);
        }

        db.close();
    }

    public List<String> obterCaminhosImagensPorUsuario(String nomeUsuario, Context context) {
        BancoHelperLogin loginHelper = new BancoHelperLogin(context);
        int userId = loginHelper.getUserId(nomeUsuario);

        List<String> caminhos = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.query("user_customization",
                new String[]{"image_path_1", "image_path_2", "image_path_3"},
                "user_id = ?",
                new String[]{String.valueOf(userId)},
                null, null, null);

        if (cursor.moveToFirst()) {
            for (int i = 1; i <= 3; i++) {
                String path = cursor.getString(cursor.getColumnIndex("image_path_" + i));
                if (path != null && !path.isEmpty()) {
                    caminhos.add(path);
                }
            }
        }

        cursor.close();
        db.close();
        return caminhos;
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS user_customization");
        onCreate(db);
    }

    public void saveUserCustomization(String userId, List<String> imagePaths, Map<String, String> vehicleInfo) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();

        values.put("user_id", userId);
        for (int i = 0; i < imagePaths.size(); i++) {
            values.put("image_path_" + (i + 1), imagePaths.get(i));
        }

        // Adiciona os dados do veículo
        for (Map.Entry<String, String> entry : vehicleInfo.entrySet()) {
            values.put(entry.getKey(), entry.getValue());
        }

        // Tenta atualizar, se não existir, insere
        int rows = db.update("user_customization", values, "user_id = ?", new String[]{userId});
        if (rows == 0) {
            db.insert("user_customization", null, values);
        }

        db.close();
    }

    @SuppressLint("Range")
    public Map<String, String> getUserCustomization(String userId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Map<String, String> customization = new HashMap<>();

        Cursor cursor = db.query("user_customization", null, "user_id = ?", new String[]{userId}, null, null, null);

        if (cursor.moveToFirst()) {
            String[] columns = cursor.getColumnNames();
            for (String column : columns) {
                customization.put(column, cursor.getString(cursor.getColumnIndex(column)));
            }
        }

        cursor.close();
        db.close();
        return customization;
    }

    public void saveUserImages(String userId, List<String> imagePaths) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();

        values.put("user_id", Integer.parseInt(userId));

        // Limpa os campos anteriores
        values.put("image_path_1", (Boolean) null);
        values.put("image_path_2", (Boolean) null);
        values.put("image_path_3", (Boolean) null);

        // Preenche os novos caminhos
        for (int i = 0; i < imagePaths.size() && i < 3; i++) {
            values.put("image_path_" + (i + 1), imagePaths.get(i));
        }

        // Tenta atualizar, se não existir, insere
        int rows = db.update("user_customization", values, "user_id = ?", new String[]{userId});
        if (rows == 0) {
            db.insert("user_customization", null, values);
        }

        db.close();
    }
}

