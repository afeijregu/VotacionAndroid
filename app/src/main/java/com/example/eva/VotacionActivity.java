package com.example.eva;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;

public class VotacionActivity extends AppCompatActivity {
    ConexionBD bd;
    final int MAX_VOTOS = 3;
    String[] codCandidatosVotados = new String[MAX_VOTOS];
    String NIF;
    Spinner listaCandidatos;
    ListView lvListaResultados;// v.1
    FrgBotonLimitado frgBotonLimitado; // v.2
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_votacion);
        listaCandidatos= findViewById(R.id.listaCandidatos);
        listaCandidatos.setPrompt(getString(R.string.elijaSuVoto));
        lvListaResultados=findViewById(R.id.lvListaResultados);
        NIF = getIntent().getStringExtra("NIF");
        if(NIF==null) throw new RuntimeException("Votación sin NIF");
        // TODO Volver a validar que NIF puede votar (existe y !haVotado) ?
        // Ya controlado en autentificación para dar allí el error, pero aquí podría ser necesario
        setTitle(getString(R.string.app_name)+ " - Votando "+NIF);
        bd=ConexionBD.getInstance(this);

        //region v.2 con FrgBotonLimitado
        frgBotonLimitado = (FrgBotonLimitado) getSupportFragmentManager().findFragmentById(R.id.frgBotonLimitado);
        frgBotonLimitado.setOnClickListener(
                new FrgBotonLimitado.OnClickListener() {
                    @Override public boolean onClick(int numClic,int maxClics) { return Vota(numClic); }
                    @Override public void ultimoClic() { FinDeLaVotacion(); }
                },
                MAX_VOTOS,
                getString(R.string.vota));
        //endregion
        ArrayList<Candidato> datosCandidatos=bd.getDatosCandidatos();
        datosCandidatos.add(0,new Candidato(-1,"","",0));
        listaCandidatos.setAdapter(new AdaptadorCandidatos(this,datosCandidatos ));
        poblarListaResultados();
    }
    private void poblarListaResultados() {
        lvListaResultados.setAdapter(new ArrayAdapter<>(this,android.R.layout.simple_list_item_1,bd.getCandidatosVotados()));
    }

    private boolean Vota (int numVoto) {
        Candidato candidato = (Candidato) listaCandidatos.getSelectedItem();
        if(candidato==null) return false;
        long codCandidato=candidato.getCodCandidato();
        // también se podría obtener así el código porque sobreescribimos getItemId de AdaptadorCandidato
        // long codCandidato = listaCandidatos.getSelectedItemId();
        if(codCandidato<0) return false;
        codCandidatosVotados[numVoto-1]=String.valueOf(codCandidato);
        // Eliminamos el view del spinner de ese candidato para que no se vuelva a votar
        ((AdaptadorCandidatos) listaCandidatos.getAdapter()).remove(candidato);
        // seleccionamos el primero (el vacío) para que no quede el anterior al que hemos votado
        listaCandidatos.setSelection(0);
        Toast.makeText(this,"Registrado voto " + numVoto+ " a " + candidato.toString(), Toast.LENGTH_SHORT).show();
        return true;
    }
    private void FinDeLaVotacion() {
        bd.actualizarDatosVotacion(NIF,codCandidatosVotados);
        poblarListaResultados();
    }
}