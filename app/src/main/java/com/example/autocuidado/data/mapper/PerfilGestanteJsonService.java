package com.example.autocuidado.data.mapper;

import com.example.autocuidado.model.Duvida;
import com.example.autocuidado.model.Gestante;
import com.example.autocuidado.model.PerfilGestante;
import com.example.autocuidado.model.RegistroPeso;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class PerfilGestanteJsonService {
    private PerfilGestanteJsonService() {
    }

    public static JSONObject paraJson(PerfilGestante perfil) {
        return new JSONObject(perfilParaMapa(perfil));
    }

    public static PerfilGestante deArquivoJson(File arquivo) throws IOException, JSONException {
        byte[] conteudo = Files.readAllBytes(arquivo.toPath());
        return deJson(new String(conteudo, StandardCharsets.UTF_8));
    }

    public static PerfilGestante deJson(String json) throws JSONException {
        return deJson(new JSONObject(json));
    }

    public static PerfilGestante deJson(JSONObject json) throws JSONException {
        Gestante gestante = gestanteDeJson(json.getJSONObject("gestante"));

        List<RegistroPeso> pesos = new ArrayList<>();
        JSONArray registrosPeso = json.getJSONArray("pesos");
        for (int i = 0; i < registrosPeso.length(); i++) {
            JSONObject peso = registrosPeso.getJSONObject(i);
            pesos.add(new RegistroPeso(
                    LocalDate.parse(peso.getString("data")),
                    peso.getDouble("pesoKg")));
        }

        List<Duvida> duvidas = new ArrayList<>();
        JSONArray registrosDuvida = json.getJSONArray("duvidas");
        for (int i = 0; i < registrosDuvida.length(); i++) {
            JSONObject duvida = registrosDuvida.getJSONObject(i);
            duvidas.add(duvidaDeJson(duvida));
        }

        return new PerfilGestante(gestante, pesos, duvidas);
    }

    public static Gestante gestanteDeFirestore(Map<String, Object> documento) throws JSONException {
        JSONObject dados = new JSONObject(documento);
        JSONObject gestante = dados.optJSONObject("gestante");
        if (gestante != null) {
            return gestanteDeJson(gestante);
        }

        // Documentos anteriores guardavam os campos na raiz.
        if (!dados.isNull("nomeCompleto")) {
            dados.put("nome", dados.getString("nomeCompleto"));
        }
        return gestanteDeJson(dados);
    }

    public static Gestante gestanteDeJson(JSONObject dados) throws JSONException {
        return new Gestante(
                lerData(dados, "dataUltimaMenstruacao"),
                dados.getDouble("pesoPreGestacional"),
                dados.getDouble("altura"),
                dados.isNull("dataNascimento") ? null : lerData(dados, "dataNascimento"),
                lerTextoOpcional(dados, "nome"),
                lerTextoOpcional(dados, "email"));
    }

    private static LocalDate lerData(JSONObject dados, String chave) throws JSONException {
        JSONObject campos = dados.optJSONObject(chave);
        if (campos != null) {
            return LocalDate.of(campos.getInt("year"), campos.getInt("monthValue"),
                    campos.getInt("dayOfMonth"));
        }
        return LocalDate.parse(dados.getString(chave));
    }

    private static String lerTextoOpcional(JSONObject json, String chave) throws JSONException {
        return json.isNull(chave) ? null : json.getString(chave);
    }

    public static Duvida duvidaDeJson(JSONObject json) throws JSONException {
        return new Duvida(
                lerTextoOpcional(json, "id"),
                lerTextoOpcional(json, "categoria"),
                lerTextoOpcional(json, "descricao"),
                lerTextoOpcional(json, "dataCriacao"),
                json.getBoolean("conversada"));
    }

    public static Map<String, Object> duvidaParaFirestore(Duvida registro) {
        Map<String, Object> duvida = new LinkedHashMap<>();
        duvida.put("id", registro.getId());
        duvida.put("categoria", registro.getCategoria());
        duvida.put("descricao", registro.getDescricao());
        duvida.put("dataCriacao", registro.getDataCriacao());
        duvida.put("conversada", registro.isConversada());
        return duvida;
    }

    public static Map<String, Object> gestanteParaFirestore(Gestante gestante) {
        Map<String, Object> dadosGestante = new LinkedHashMap<>();
        dadosGestante.put("nome", gestante.getNome());
        if (gestante.getEmail() != null) {
            dadosGestante.put("email", gestante.getEmail());
        }
        dadosGestante.put("dataNascimento", gestante.getDataNascimento() == null
                ? null : gestante.getDataNascimento().toString());
        dadosGestante.put("dataUltimaMenstruacao", gestante.getDataUltimaMenstruacao().toString());
        dadosGestante.put("pesoPreGestacional", gestante.getPesoPreGestacional());
        dadosGestante.put("altura", gestante.getAltura());

        return dadosGestante;
    }

    public static Map<String, Object> pesoParaFirestore(RegistroPeso registro) {
        Map<String, Object> peso = new LinkedHashMap<>();
        peso.put("data", registro.getData().toString());
        peso.put("pesoKg", registro.getPesoKg());
        return peso;
    }

    private static Map<String, Object> perfilParaMapa(PerfilGestante perfil) {
        List<Map<String, Object>> pesos = new ArrayList<>();
        for (RegistroPeso registro : perfil.getPesos()) {
            pesos.add(pesoParaFirestore(registro));
        }

        List<Map<String, Object>> duvidas = new ArrayList<>();
        for (Duvida registro : perfil.getDuvidas()) {
            duvidas.add(duvidaParaFirestore(registro));
        }

        Map<String, Object> dados = new LinkedHashMap<>();
        dados.put("gestante", gestanteParaFirestore(perfil.getGestante()));
        dados.put("pesos", pesos);
        dados.put("duvidas", duvidas);
        return dados;
    }
}
