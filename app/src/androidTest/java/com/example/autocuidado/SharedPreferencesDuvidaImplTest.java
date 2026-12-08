package com.example.autocuidado;

import static org.junit.Assert.*;

import android.content.Context;

import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import com.example.autocuidado.data.local.sharedpreferences.SharedPreferencesDuvidaImpl;
import com.example.autocuidado.model.Duvida;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.List;

@RunWith(AndroidJUnit4.class)
public class SharedPreferencesDuvidaImplTest {
    private Context context;
    private SharedPreferencesDuvidaImpl repo;

    @Before
    public void setUp() {
        context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        // começa cada teste com o armazenamento limpo
        context.getSharedPreferences("duvidas_demo", Context.MODE_PRIVATE)
                .edit().clear().commit();
        repo = new SharedPreferencesDuvidaImpl(context);
    }

    private Duvida nova(String id, String descricao) {
        return new Duvida(id, "Alimentação", descricao, "2026-11-29T10:00:00", false);
    }

    @Test
    public void roteiroDoMD_criarEditarConversarExcluir() {
        repo.salvar(nova("1", "Posso tomar café?"));
        repo.salvar(nova("2", "Quais exercícios posso fazer?"));
        assertEquals(2, repo.listar().size());

        Duvida primeira = repo.listar().get(0);
        primeira.setDescricao("Posso tomar café com leite?");
        repo.atualizar(primeira);

        Duvida segunda = repo.listar().get(1);
        segunda.setConversada(true);
        repo.atualizar(segunda);

        // uma instância nova lê o que foi gravado (simula reabrir o repositório)
        List<Duvida> lida = new SharedPreferencesDuvidaImpl(context).listar();
        assertEquals("Posso tomar café com leite?", lida.get(0).getDescricao());
        assertFalse(lida.get(0).isConversada());
        assertTrue(lida.get(1).isConversada());
        assertEquals("Alimentação", lida.get(0).getCategoria());
        assertEquals("2026-11-29T10:00:00", lida.get(0).getDataCriacao());

        repo.excluir("1");
        List<Duvida> aposExcluir = new SharedPreferencesDuvidaImpl(context).listar();
        assertEquals(1, aposExcluir.size());
        assertEquals("2", aposExcluir.get(0).getId());
    }

    @Test
    public void atualizar_mantemAPosicaoNaLista() {
        repo.salvar(nova("1", "A"));
        repo.salvar(nova("2", "B"));
        repo.salvar(nova("3", "C"));

        Duvida meio = repo.listar().get(1);
        meio.setDescricao("B editada");
        repo.atualizar(meio);

        List<Duvida> lista = repo.listar();
        assertEquals("1", lista.get(0).getId());
        assertEquals("2", lista.get(1).getId());
        assertEquals("3", lista.get(2).getId());
        assertEquals("B editada", lista.get(1).getDescricao());
    }

    @Test
    public void salvar_gravaDescricaoSemEspacosNasPontas() {
        repo.salvar(nova("1", "   Posso viajar?   "));
        assertEquals("Posso viajar?", repo.listar().get(0).getDescricao());
    }

    @Test
    public void salvar_rejeitaDescricaoVaziaOuSoEspacos() {
        assertThrows(IllegalArgumentException.class, () -> repo.salvar(nova("1", "")));
        assertThrows(IllegalArgumentException.class, () -> repo.salvar(nova("1", "   ")));
        assertEquals(0, repo.listar().size());
    }

    @Test
    public void salvar_rejeitaIdDuplicado() {
        repo.salvar(nova("1", "Primeira"));
        assertThrows(IllegalArgumentException.class, () -> repo.salvar(nova("1", "Outra")));
        assertEquals(1, repo.listar().size());
    }

    @Test
    public void atualizar_rejeitaIdInexistenteEDescricaoVazia() {
        repo.salvar(nova("1", "Primeira"));
        assertThrows(IllegalArgumentException.class, () -> repo.atualizar(nova("99", "X")));
        assertThrows(IllegalArgumentException.class, () -> repo.atualizar(nova("1", "  ")));
        assertEquals("Primeira", repo.listar().get(0).getDescricao());
    }
}