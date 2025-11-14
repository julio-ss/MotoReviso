package com.jss.motoreviso.login;

import android.annotation.SuppressLint;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

public class BancoHelperLogin extends SQLiteOpenHelper {

    private static final String NOME_BANCO = "usuarios.db";
    private static final int VERSAO = 1;

    public BancoHelperLogin(Context context) {
        super(context, NOME_BANCO, null, VERSAO);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String sql = "CREATE TABLE usuarios (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "usuario TEXT UNIQUE, " +
                "senha TEXT)";
        db.execSQL(sql);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS usuarios");
        onCreate(db);
    }

    // Método para cadastrar usuário
    public boolean cadastrarUsuario(String usuario, String senha, String confirmacaoSenha) {
        // Verifica se as senhas são iguais
        if (!senha.equals(confirmacaoSenha)) {
            return false; // Senhas diferentes, não cadastrar
        }

        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues valores = new ContentValues();
        valores.put("usuario", usuario);
        valores.put("senha", senha);

        long resultado = db.insert("usuarios", null, valores);
        db.close();

        return resultado != -1;
    }


    // Método para verificar login
    public boolean verificarLogin(String usuario, String senha) {
        SQLiteDatabase db = this.getReadableDatabase();
        String sql = "SELECT * FROM usuarios WHERE usuario = ? AND senha = ?";
        Cursor cursor = db.rawQuery(sql, new String[]{usuario, senha});

        boolean existe = cursor.getCount() > 0;
        cursor.close();
        db.close();
        return existe;
    }

    public int getUserId(String usuario) {
        if (usuario == null || usuario.isEmpty()) {
            Log.e("BancoHelperLogin", "getUserId: usuário nulo ou vazio");
            return -1;
        }

        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT id FROM usuarios WHERE usuario = ?", new String[]{usuario});

        int userId = -1;
        if (cursor.moveToFirst()) {
            userId = cursor.getInt(cursor.getColumnIndex("id"));
        }

        cursor.close();
        db.close();
        return userId;
    }
}
