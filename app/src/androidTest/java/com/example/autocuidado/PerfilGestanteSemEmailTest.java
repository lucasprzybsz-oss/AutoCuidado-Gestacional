package com.example.autocuidado;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import com.example.autocuidado.data.local.sharedpreferences.SharedPreferencesPerfilGestante;
import com.example.autocuidado.data.mapper.PerfilGestanteJsonService;
import com.example.autocuidado.model.Gestante;
import com.example.autocuidado.model.PerfilGestante;

import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.time.LocalDate;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@RunWith(AndroidJUnit4.class)
public class PerfilGestanteSemEmailTest {
    private static final LocalDate DUM = LocalDate.of(2026, 6, 8);

    @Test
    public void mantemLeituraDeDocumentosLegadosAninhadosEPlanos() throws Exception {
        Map<String, Object> legado = camposLegados();

        Gestante aninhada = PerfilGestanteJsonService.gestanteDeFirestore(
                Collections.singletonMap("gestante", legado));
        assertEquals("Ana", aninhada.getNome());
        assertEquals(DUM, aninhada.getDataUltimaMenstruacao());

        legado.put("nomeCompleto", legado.remove("nome"));
        Gestante plana = PerfilGestanteJsonService.gestanteDeFirestore(legado);
        assertEquals("Ana", plana.getNome());
        assertEquals(DUM, plana.getDataUltimaMenstruacao());
        assertFalse(PerfilGestanteJsonService.gestanteParaFirestore(plana).containsKey("email"));
    }

    @Test
    public void leCacheAntigoERegravaPerfilSemEmailPreservandoAsListas() throws Exception {
        Context contexto = InstrumentationRegistry.getInstrumentation().getTargetContext();
        SharedPreferences preferences = contexto.getSharedPreferences("gestante_local", Context.MODE_PRIVATE);
        String uid = UUID.randomUUID().toString();
        String chave = "perfil_" + uid;
        JSONObject legado = new JSONObject()
                .put("gestante", new JSONObject(camposLegados()))
                .put("pesos", new JSONArray().put(new JSONObject().put("data", DUM.toString()).put("pesoKg", 61)))
                .put("duvidas", new JSONArray().put(new JSONObject().put("id", "d1")
                        .put("descricao", "Dúvida de teste").put("conversada", false)));
        SharedPreferencesPerfilGestante cache = new SharedPreferencesPerfilGestante(contexto);

        try {
            assertTrue(preferences.edit().putString(chave, legado.toString()).commit());

            PerfilGestante perfil = cache.carregar(uid);
            assertNotNull(perfil);
            assertEquals("Ana", perfil.getGestante().getNome());
            assertEquals(1, perfil.getPesos().size());
            assertEquals(1, perfil.getDuvidas().size());
            cache.salvar(uid, perfil);

            JSONObject atualizado = new JSONObject(preferences.getString(chave, ""));
            assertFalse(atualizado.getJSONObject("gestante").has("email"));
            assertEquals(1, atualizado.getJSONArray("pesos").length());
            assertEquals(1, atualizado.getJSONArray("duvidas").length());
        } finally {
            preferences.edit().remove(chave).commit();
        }
    }

    private Map<String, Object> camposLegados() {
        Map<String, Object> campos = new HashMap<>();
        campos.put("nome", "Ana");
        campos.put("dataUltimaMenstruacao", DUM.toString());
        campos.put("altura", 1.70);
        campos.put("pesoPreGestacional", 60.0);
        campos.put("email", "legado@example.invalid");
        return campos;
    }
}
