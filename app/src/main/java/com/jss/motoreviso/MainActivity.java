package com.jss.motoreviso;

import android.content.Intent;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.provider.OpenableColumns;
import android.util.Log;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.jss.motoreviso.login.BancoHelperLogin;
import com.jss.motoreviso.login.LoginActivity;
import com.jss.motoreviso.usr_custom.DBHelper;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class MainActivity extends AppCompatActivity {

    private static final int REQUEST_CODE_IMAGENS = 100;
    private ImageView bannerImageView;
    private ImageButton btnSelecionarImagens;
    private List<Uri> listaImagens = new ArrayList<>();
    private int imagemAtual = 0;
    private Handler handler = new Handler();
    private Runnable trocaImagemRunnable;
    ArrayList<String> caminhos;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        bannerImageView = findViewById(R.id.bannerImageView);
        btnSelecionarImagens = findViewById(R.id.btnSelecionarImagens);

        btnSelecionarImagens.setOnClickListener(v -> abrirGaleria());

        String usuario = getIntent().getStringExtra("usuario");

        DBHelper dbHelper = new DBHelper(this);
        List<String> caminhos = dbHelper.obterCaminhosImagensPorUsuario(usuario, this);

        listaImagens.clear();
        for (String path : caminhos) {
            File file = new File(path);
            if (file.exists()) {
                listaImagens.add(Uri.fromFile(file));
            }
        }

        trocaImagemRunnable = new Runnable() {
            @Override
            public void run() {
                if (!listaImagens.isEmpty()) {
                    bannerImageView.setImageURI(listaImagens.get(imagemAtual));
                    imagemAtual = (imagemAtual + 1) % listaImagens.size();
                    handler.postDelayed(this, 3000);
                }
            }
        };

        handler.post(trocaImagemRunnable);
    }

    private void abrirGaleria() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.setType("image/*");
        intent.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        startActivityForResult(Intent.createChooser(intent, "Selecione as imagens"), REQUEST_CODE_IMAGENS);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == REQUEST_CODE_IMAGENS && resultCode == RESULT_OK && data != null) {
            List<String> caminhosSelecionados = new ArrayList<>();
            List<String> idUser = new ArrayList<>();

            if (data.getClipData() != null) {
                // Múltiplas imagens selecionadas
                int count = data.getClipData().getItemCount();
                for (int i = 0; i < count && i < 3; i++) { // Limita a 3 imagens
                    Uri imageUri = data.getClipData().getItemAt(i).getUri();
                    String caminho = getPathFromUri(imageUri);
                    if (caminho != null) {
                        caminhosSelecionados.add(caminho);
                    }
                }
            } else if (data.getData() != null) {
                // Apenas uma imagem selecionada
                Uri imageUri = data.getData();
                String caminho = getPathFromUri(imageUri);
                if (caminho != null) {
                    caminhosSelecionados.add(caminho);
                }
            }

            // Salvar no banco
//            int idUser = getIntent().getIntExtra("userId", -1);
            String usuario = getIntent().getStringExtra("usuario");
            if (usuario != null) {
                Log.i("TAG", "onActivityResult: Usuario encontrado = " + usuario);
            } else {
                Log.i("TAG", "onActivityResult: Usuario nao encontrado");
            }


//            String usuario = edtUsuario.getText().toString(); // ou use o usuário logado
            BancoHelperLogin db = new BancoHelperLogin(this);
            int userId = db.getUserId(usuario);

            DBHelper dbHelper = new DBHelper(this);
            dbHelper.saveUserImages(String.valueOf(userId), caminhosSelecionados);

            Toast.makeText(this, "Imagens salvas com sucesso!", Toast.LENGTH_SHORT).show();
        }
    }

    private String getPathFromUri(Uri uri) {
        String filePath = null;
        try (Cursor cursor = getContentResolver().query(uri, null, null, null, null)) {
            if (cursor != null && cursor.moveToFirst()) {
                int index = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                if (index >= 0) {
                    String fileName = cursor.getString(index);
                    File file = new File(getFilesDir(), fileName);

                    try (InputStream inputStream = getContentResolver().openInputStream(uri);
                         FileOutputStream outputStream = new FileOutputStream(file)) {

                        byte[] buffer = new byte[1024];
                        int read;
                        while ((read = inputStream.read(buffer)) != -1) {
                            outputStream.write(buffer, 0, read);
                        }
                        filePath = file.getAbsolutePath();
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return filePath;
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        handler.removeCallbacks(trocaImagemRunnable);
    }


}