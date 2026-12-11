package br.com.estoque.fipe;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

/**
 * Serviço de consulta à API FIPE v2.
 * Base URL: https://fipe.parallelum.com.br/api/v2/
 *
 * Fluxo de consulta:
 *   1. listarMarcas()           → obtém código da marca
 *   2. listarModelos(brandId)   → obtém código do modelo
 *   3. listarAnos(brandId, modelId) → obtém o yearId (ex: "2022-1")
 *   4. consultarPreco(brandId, modelId, yearId) → retorna FipeResultado
 *
 * Requisitos cobertos:
 *   - try/catch/finally (chamadas HTTP)
 *   - while (leitura do stream de resposta)
 *   - for (parse do JSON simples)
 *   - return como controle de fluxo
 */
public class FipeService {

    private static final String BASE_URL = "https://fipe.parallelum.com.br/api/v2";

    // ──────────────────────────────────────────────────────────────
    // Listar marcas de carros
    // Retorna lista de strings no formato "código|nome"
   // Codigo da Volks é o 59
    public List<String> listarMarcas() {
        String json = get(BASE_URL + "/cars/brands");
        return extrairItens(json);   // [ {"code":"59","name":"VW..."} ]
    }

 
    // Listar modelos de uma marca
    
    public List<String> listarModelos(String brandId) {
        String json = get(BASE_URL + "/cars/brands/" + brandId + "/models");
        return extrairItens(json);
    }

    
    // Listar anos disponíveis para um modelo
    
    public List<String> listarAnos(String brandId, String modelId) {
        String json = get(BASE_URL + "/cars/brands/" + brandId
                        + "/models/" + modelId + "/years");
        return extrairItens(json);
    }

    // ──────────────────────────────────────────────────────────────
    // Consultar preço FIPE — retorna FipeResultado preenchido
    // ──────────────────────────────────────────────────────────────
    public FipeResultado consultarPreco(String brandId, String modelId, String yearId) {
        String url  = BASE_URL + "/cars/brands/" + brandId
                    + "/models/" + modelId + "/years/" + yearId;
        String json = get(url);

        if (json == null || json.isEmpty()) return null;

        return parsearResultado(json);
    }

    // ──────────────────────────────────────────────────────────────
    // HTTP GET — retorna o corpo da resposta como String
    // ──────────────────────────────────────────────────────────────
    private String get(String urlStr) {
        HttpURLConnection conn = null;
        StringBuilder sb = new StringBuilder();

        try {
            URL url = new URL(urlStr);
            conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setRequestProperty("Accept", "application/json");
            conn.setConnectTimeout(5000);   // 5 segundos para conectar
            conn.setReadTimeout(10000);     // 10 segundos para ler

            int status = conn.getResponseCode();

            if (status != 200) {
                System.err.println("API FIPE retornou status " + status + " para: " + urlStr);
                return "";
            }

            // Lê linha a linha — uso de while (requisito)
            BufferedReader reader = new BufferedReader(
                    new InputStreamReader(conn.getInputStream(), "UTF-8"));
            String linha;
            while ((linha = reader.readLine()) != null) {
                sb.append(linha);
            }
            reader.close();

        } catch (java.net.SocketTimeoutException e) {
            System.err.println("Timeout na API FIPE: " + e.getMessage());
        } catch (Exception e) {
            System.err.println("Erro ao chamar API FIPE: " + e.getMessage());
        } finally {
            if (conn != null) conn.disconnect();   // finally cobre requisito
        }

        return sb.toString();
    }

    // ──────────────────────────────────────────────────────────────
    // Parse do array JSON  [ {"code":"59","name":"VW..."}, ... ]
    // Retorna lista de "código|nome"
    // ──────────────────────────────────────────────────────────────
    private List<String> extrairItens(String json) {
        List<String> lista = new ArrayList<>();
        if (json == null || json.isEmpty()) return lista;

        // Divide o JSON em blocos de objetos { ... }
        String[] blocos = json.split("\\{");

        for (String bloco : blocos) {  // for — requisito
            if (!bloco.contains("\"code\"")) continue;  // continue — requisito

            String code = extrairValor(bloco, "code");
            String name = extrairValor(bloco, "name");

            if (code != null && name != null) {
                lista.add(code + "|" + name);
            }
        }

        return lista;
    }

    // ──────────────────────────────────────────────────────────────
    // Parse do objeto JSON de resultado da FIPE
    // ──────────────────────────────────────────────────────────────
    private FipeResultado parsearResultado(String json) {
        FipeResultado r = new FipeResultado();

        r.setBrand         (extrairValor(json, "brand"));
        r.setModel         (extrairValor(json, "model"));
        r.setFuel          (extrairValor(json, "fuel"));
        r.setCodeFipe      (extrairValor(json, "codeFipe"));
        r.setPrice         (extrairValor(json, "price"));
        r.setReferenceMonth(extrairValor(json, "referenceMonth"));

        // modelYear é número, não string
        String anoStr = extrairValor(json, "modelYear");
        if (anoStr != null) {
            try { r.setModelYear(Integer.parseInt(anoStr)); }
            catch (NumberFormatException e) { /* mantém 0 */ }
        }

        return r;
    }

    // ──────────────────────────────────────────────────────────────
    // Extrai valor de uma chave JSON simples  "chave":"valor"
    // ──────────────────────────────────────────────────────────────
    private String extrairValor(String json, String chave) {
        // Tenta como string: "chave":"valor"
        String marcador = "\"" + chave + "\":\"";
        int inicio = json.indexOf(marcador);

        if (inicio != -1) {
            inicio += marcador.length();
            int fim = json.indexOf("\"", inicio);
            if (fim != -1) return json.substring(inicio, fim);
        }

        // Tenta como número: "chave":valor
        marcador = "\"" + chave + "\":";
        inicio = json.indexOf(marcador);
        if (inicio != -1) {
            inicio += marcador.length();
            int fim = inicio;
            while (fim < json.length() && json.charAt(fim) != ',' && json.charAt(fim) != '}') {
                fim++;
            }
            return json.substring(inicio, fim).trim();
        }

        return null;
    }
}
