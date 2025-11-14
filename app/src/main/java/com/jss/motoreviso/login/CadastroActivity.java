package com.jss.motoreviso.login;

import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.widget.Button;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.Switch;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.jss.motoreviso.MainActivity;
import com.jss.motoreviso.R;


public class CadastroActivity extends AppCompatActivity {

    EditText edtUsuario, edtSenha, edtConfirmSenha;
    Button btnCadastrar;
    Switch swMostrarSenha;
    boolean senhaFoiEditada = false;
    boolean senhaConfirmFoiEditada = false;
    BancoHelperLogin db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cadastro);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        swMostrarSenha = findViewById(R.id.swMostrarSenhaCad);
        edtUsuario = findViewById(R.id.edtCadUsuario);
        edtSenha = findViewById(R.id.edtCadSenha);
        edtSenha.setText("senha");
        edtSenha.setInputType(InputType.TYPE_CLASS_TEXT);
        edtConfirmSenha = findViewById(R.id.edtConfirmSenha);
        edtConfirmSenha.setText("confirme a senha");
        edtConfirmSenha.setInputType(InputType.TYPE_CLASS_TEXT);
        btnCadastrar = findViewById(R.id.btnCadCadastro);
        db = new BancoHelperLogin(this);

        edtSenha.setOnFocusChangeListener(new View.OnFocusChangeListener() {
            @Override
            public void onFocusChange(View v, boolean hasFocus) {
                if (hasFocus && !senhaFoiEditada){
                    edtSenha.setText("");
                    edtSenha.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
                    senhaFoiEditada = true;
                }
            }
        });

        edtConfirmSenha.setOnFocusChangeListener(new View.OnFocusChangeListener() {
            @Override
            public void onFocusChange(View v, boolean hasFocus) {
                if (hasFocus && !senhaConfirmFoiEditada){
                    edtConfirmSenha.setText("");
                    edtConfirmSenha.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
                    senhaConfirmFoiEditada = true;
                }
            }
        });

        swMostrarSenha.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(@NonNull CompoundButton buttonView, boolean isChecked) {
                int cursosPosition = edtSenha.getSelectionStart();
                int cursosPositionConfirm = edtConfirmSenha.getSelectionStart();

                if (isChecked){
                    edtSenha.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD);
                    edtConfirmSenha.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD);
                }else{
                    edtSenha.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
                    edtConfirmSenha.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);

                }
                edtSenha.setSelection(cursosPosition);
                edtConfirmSenha.setSelection(cursosPositionConfirm);
            }
        });

        btnCadastrar.setOnClickListener(v -> {
            criarUsuario();
        });
    }

    private void criarUsuario(){
        String usuario = edtUsuario.getText().toString();
        String senha = edtSenha.getText().toString();
        String confirmacaoSenha = edtConfirmSenha.getText().toString();


        if (!usuario.isEmpty() && !senha.isEmpty() && !confirmacaoSenha.isEmpty()){
            if(db.cadastrarUsuario(usuario, senha, confirmacaoSenha)){
                Toast.makeText(this, "Cadastro realizado com sucesso!", Toast.LENGTH_SHORT).show();
                finish();

                Intent actMain = new Intent(CadastroActivity.this, MainActivity.class);
                actMain.putExtra("usuario", usuario);
                startActivity(actMain);
            }
            else {
                Toast.makeText(this, "Erro ao cadastrar. Usuário pode já existir.", Toast.LENGTH_SHORT).show();
            }
        }else{
            Toast.makeText(this, "É necessário preencher todos os campos.", Toast.LENGTH_SHORT).show();
        }
    }
}

