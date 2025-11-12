package com.jss.motoreviso.login;

import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.Switch;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.jss.motoreviso.MainActivity;
import com.jss.motoreviso.R;
import com.jss.motoreviso.usr_custom.DBHelper;

import java.util.ArrayList;
import java.util.Map;

public class LoginActivity extends AppCompatActivity {

    EditText edtUsuario, edtSenha;
    Button btnLogin, btnIrCadastro;
    Switch swMostrarSenha;
    boolean senhaFoiEditada = false;
    BancoHelperLogin db;
    int userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        swMostrarSenha = findViewById(R.id.swMostrarSenha);
        edtUsuario = findViewById(R.id.edtUsuario);
        edtSenha = findViewById(R.id.edtSenha);
        edtSenha.setText("senha");
        edtSenha.setInputType(InputType.TYPE_CLASS_TEXT);
        btnLogin = findViewById(R.id.btnLogin);
        btnIrCadastro = findViewById(R.id.btnIrCadastro);
        db = new BancoHelperLogin(this);

        edtSenha.setOnFocusChangeListener(new View.OnFocusChangeListener() {
            @Override
            public void onFocusChange(View v, boolean hasFocus) {
                if (hasFocus && !senhaFoiEditada) {
                    edtSenha.setText("");
                    edtSenha.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
                    senhaFoiEditada = true;
                }
            }
        });

        swMostrarSenha.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(@NonNull CompoundButton buttonView, boolean isChecked) {
                int cursosPosition = edtSenha.getSelectionStart();

                if (isChecked) {
                    edtSenha.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD);
                } else {
                    edtSenha.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
                }
                edtSenha.setSelection(cursosPosition);
            }
        });

        btnLogin.setOnClickListener(v -> {
            userLogin();
        });

        btnIrCadastro.setOnClickListener(v -> {
            startActivity(new Intent(this, CadastroActivity.class));
        });
    }

    private void userLogin() {
        String usuario = edtUsuario.getText().toString();
        String senha = edtSenha.getText().toString();

        if (db.verificarLogin(usuario, senha)) {
            Toast.makeText(this, "Login bem-sucedido!", Toast.LENGTH_SHORT).show();

            // Obtem o ID do usuário
            userId = db.getUserId(usuario);

            // Recupera os caminhos das imagens
            DBHelper dbHelper = new DBHelper(this);
            Map<String, String> customization = dbHelper.getUserCustomization(String.valueOf(userId));
            Log.i("dbHelper", "dir img: " + customization.toString());
            Log.i("dbHelper", "size img: " + customization.size());

            // Prepara os caminhos para enviar via Intent
            ArrayList<String> listaCaminhos = new ArrayList<>();
            for (int i = 0; i <= 3; i++) {
                String path = customization.get("image_path_" + i);
                if (path != null && !path.isEmpty()) {
                    listaCaminhos.add(path);
                }
            }

            // Envia os caminhos para a MainActivity
            Intent actMain = new Intent(LoginActivity.this, MainActivity.class);
            actMain.putStringArrayListExtra("listaImagens", listaCaminhos);
            actMain.putExtra("userId", userId);
            actMain.putExtra("usuario", usuario);
            startActivity(actMain);
            finish();
        } else {
            Toast.makeText(this, "Usuário ou senha inválidos.", Toast.LENGTH_SHORT).show();
        }
    }

}
