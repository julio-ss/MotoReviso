package com.jss.motoreviso.usr_custom;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;

import com.jss.motoreviso.MainActivity;
import com.jss.motoreviso.R;
import com.jss.motoreviso.login.BancoHelperLogin;

public class PersonalizacaoFragment extends Fragment {

    private DBHelper dbHelper;
    private BancoHelperLogin loginHelper;
    private String usuario;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_personalizacao, container, false);

        dbHelper = new DBHelper(getContext());
        loginHelper = new BancoHelperLogin(getContext());

        usuario = getActivity().getIntent().getStringExtra("usuario");
        int userId = loginHelper.getUserId(usuario);

        // Referência dos campos
        EditText edtMarca = view.findViewById(R.id.edtMarca);
        EditText edtModelo = view.findViewById(R.id.edtModelo);
        EditText edtAnoModelo = view.findViewById(R.id.edtAnoModelo);
        EditText edtCategoria = view.findViewById(R.id.edtCategoria);
        EditText edtMotor = view.findViewById(R.id.edtMotor);
        EditText edtCilindrada = view.findViewById(R.id.edtCilindrada);
        EditText edtPotenciaMaxima = view.findViewById(R.id.edtPotenciaMaxima);
        EditText edtTorqueMaximo = view.findViewById(R.id.edtTorqueMaximo);
        EditText edtTransmissao = view.findViewById(R.id.edtTransmissao);
        EditText edtPartida = view.findViewById(R.id.edtPartida);
        EditText edtCombustivel = view.findViewById(R.id.edtCombustivel);
        EditText edtCapacidadeTanque = view.findViewById(R.id.edtCapacidadeTanque);
        EditText edtPeso = view.findViewById(R.id.edtPeso);
        EditText edtAlturaAssento = view.findViewById(R.id.edtAlturaAssento);
        EditText edtSuspensaoDianteira = view.findViewById(R.id.edtSuspensaoDianteira);
        EditText edtSuspensaoTraseira = view.findViewById(R.id.edtSuspensaoTraseira);
        EditText edtFreios = view.findViewById(R.id.edtFreios);
        EditText edtPneus = view.findViewById(R.id.edtPneus);
        EditText edtPainel = view.findViewById(R.id.edtPainel);
        EditText edtConsumoMedio = view.findViewById(R.id.edtConsumoMedio);
        Button btnSalvar = view.findViewById(R.id.btnSalvar);

        // Preencher campos se já houver dados
        UsuarioPersonalizacao dados = dbHelper.getUsuarioPersonalizacao(userId);
        if (dados != null) {
            edtMarca.setText(dados.getMarca());
            edtModelo.setText(dados.getModelo());
            edtAnoModelo.setText(dados.getAnoModelo());
            edtCategoria.setText(dados.getCategoria());
            edtMotor.setText(dados.getMotor());
            edtCilindrada.setText(dados.getCilindrada());
            edtPotenciaMaxima.setText(dados.getPotenciaMaxima());
            edtTorqueMaximo.setText(dados.getTorqueMaximo());
            edtTransmissao.setText(dados.getTransmissao());
            edtPartida.setText(dados.getPartida());
            edtCombustivel.setText(dados.getCombustivel());
            edtCapacidadeTanque.setText(dados.getCapacidadeTanque());
            edtPeso.setText(dados.getPeso());
            edtAlturaAssento.setText(dados.getAlturaAssento());
            edtSuspensaoDianteira.setText(dados.getSuspensaoDianteira());
            edtSuspensaoTraseira.setText(dados.getSuspensaoTraseira());
            edtFreios.setText(dados.getFreios());
            edtPneus.setText(dados.getPneus());
            edtPainel.setText(dados.getPainel());
            edtConsumoMedio.setText(dados.getConsumoMedio());
        }

        btnSalvar.setOnClickListener(v -> {
            UsuarioPersonalizacao up = new UsuarioPersonalizacao();
            up.setUserId(userId);
            up.setMarca(edtMarca.getText().toString());
            up.setModelo(edtModelo.getText().toString());
            up.setAnoModelo(edtAnoModelo.getText().toString());
            up.setCategoria(edtCategoria.getText().toString());
            up.setMotor(edtMotor.getText().toString());
            up.setCilindrada(edtCilindrada.getText().toString());
            up.setPotenciaMaxima(edtPotenciaMaxima.getText().toString());
            up.setTorqueMaximo(edtTorqueMaximo.getText().toString());
            up.setTransmissao(edtTransmissao.getText().toString());
            up.setPartida(edtPartida.getText().toString());
            up.setCombustivel(edtCombustivel.getText().toString());
            up.setCapacidadeTanque(edtCapacidadeTanque.getText().toString());
            up.setPeso(edtPeso.getText().toString());
            up.setAlturaAssento(edtAlturaAssento.getText().toString());
            up.setSuspensaoDianteira(edtSuspensaoDianteira.getText().toString());
            up.setSuspensaoTraseira(edtSuspensaoTraseira.getText().toString());
            up.setFreios(edtFreios.getText().toString());
            up.setPneus(edtPneus.getText().toString());
            up.setPainel(edtPainel.getText().toString());
            up.setConsumoMedio(edtConsumoMedio.getText().toString());

            dbHelper.salvarUsuarioPersonalizacao(up);
            Toast.makeText(getContext(), "Dados salvos com sucesso!", Toast.LENGTH_SHORT).show();

            FragmentTransaction transaction = requireActivity()
                    .getSupportFragmentManager()
                    .beginTransaction();

            transaction.replace(R.id.frameLayout, new VisualizarPersonalizacaoFragment());
            transaction.commit();
        });

        return view;
    }
}
