package br.com.estoque.controller;

import br.com.estoque.fipe.FipeResultado;
import br.com.estoque.fipe.FipeService;

import java.util.List;
import java.util.Scanner;


public class FipeController {

    private static final FipeService fipeService = new FipeService();
    private static final Scanner     scanner     = CarroController.getScanner();

    // ── Menu FIPE ───────────────────────────────────────────────────
    public static void menuFipe() {
        String opcao = "";

        while (!opcao.equals("0")) {

            System.out.println("\n╔═══════════════════════════════╗");
            System.out.println("║    CONSULTA TABELA FIPE       ║");
            System.out.println("╠═══════════════════════════════╣");
            System.out.println("║ 1. Consultar preço FIPE       ║");
            System.out.println("║ 0. Voltar                     ║");
            System.out.println("╚═══════════════════════════════╝");
            System.out.print("Opção: ");

            opcao = scanner.nextLine().trim();

            switch (opcao) {
                case "1": consultarPrecoPasso();  break;
                case "0": System.out.println("Voltando..."); break;
                default:  System.out.println("Opção inválida.");
            }
        }
    }

    // ── Fluxo de consulta passo a passo ────────────────────────────
    private static void consultarPrecoPasso() {

        System.out.println("\nConectando à API FIPE...");

        // ── Passo 1: Escolher marca ─────────────────────────────────
        List<String> marcas = fipeService.listarMarcas();

        if (marcas.isEmpty()) {
            System.out.println("Não foi possível obter marcas. Verifique sua internet.");
            return;
        }

        System.out.println("\n── Marcas disponíveis ──");

        // for com índice para exibir numeração
        for (int i = 0; i < marcas.size() && i < 30; i++) {  // limita a 30 para não poluir
            String[] partes = marcas.get(i).split("\\|");
            System.out.printf("  [%s] %s%n", partes[0], partes[1]);
        }
        System.out.println("  ... (digite o código diretamente)");

        System.out.print("\nCódigo da marca: ");
        String brandId = scanner.nextLine().trim();

        if (brandId.isEmpty()) {
            System.out.println("Código inválido.");
            return;
        }

        // ── Passo 2: Escolher modelo ────────────────────────────────
        System.out.println("\nBuscando modelos...");
        List<String> modelos = fipeService.listarModelos(brandId);

        if (modelos.isEmpty()) {
            System.out.println("Nenhum modelo encontrado para esta marca.");
            return;
        }

        System.out.println("\n── Modelos disponíveis ──");

        // Filtro opcional por nome
        System.out.print("Filtrar por nome (Enter para listar todos): ");
        String filtro = scanner.nextLine().trim().toLowerCase();

        int exibidos = 0;
        for (String m : modelos) {
            String[] partes = m.split("\\|");
            if (partes.length < 2) continue;  // continue — pula itens malformados

            // if/else if — aplica filtro se informado
            if (filtro.isEmpty() || partes[1].toLowerCase().contains(filtro)) {
                System.out.printf("  [%s] %s%n", partes[0], partes[1]);
                exibidos++;
            }

            if (exibidos >= 20) {  // limita exibição
                System.out.println("  ... refine o filtro para ver mais.");
                break;
            }
        }

        System.out.print("\nCódigo do modelo: ");
        String modelId = scanner.nextLine().trim();

        if (modelId.isEmpty()) {
            System.out.println("Código inválido.");
            return;
        }

        // ── Passo 3: Escolher ano ───────────────────────────────────
        System.out.println("\nBuscando anos disponíveis...");
        List<String> anos = fipeService.listarAnos(brandId, modelId);

        if (anos.isEmpty()) {
            System.out.println("Nenhum ano encontrado.");
            return;
        }

        System.out.println("\n── Anos disponíveis ──");
        for (String a : anos) {
            String[] partes = a.split("\\|");
            if (partes.length >= 2) {
                System.out.printf("  [%s] %s%n", partes[0], partes[1]);
            }
        }

        System.out.print("\nCódigo do ano (ex: 2022-1): ");
        String yearId = scanner.nextLine().trim();

        if (yearId.isEmpty()) {
            System.out.println("Código inválido.");
            return;
        }

        // ── Passo 4: Consultar preço ────────────────────────────────
        System.out.println("\nConsultando preço FIPE...");
        FipeResultado resultado = fipeService.consultarPreco(brandId, modelId, yearId);

        if (resultado == null) {
            System.out.println("Não foi possível obter o preço. Verifique os códigos.");
            return;
        }

        // Exibir resultado formatado
        System.out.println("\n╔═══════════════════════════════════════════╗");
        System.out.println("║          RESULTADO TABELA FIPE            ║");
        System.out.println("╠═══════════════════════════════════════════╣");
        System.out.printf( "║ Marca        : %-27s║%n", resultado.getBrand());
        System.out.printf( "║ Modelo       : %-27s║%n", abreviar(resultado.getModel(), 27));
        System.out.printf( "║ Ano          : %-27d║%n", resultado.getModelYear());
        System.out.printf( "║ Combustível  : %-27s║%n", resultado.getFuel());
        System.out.printf( "║ Código FIPE  : %-27s║%n", resultado.getCodeFipe());
        System.out.printf( "║ Preço FIPE   : %-27s║%n", resultado.getPrice());
        System.out.printf( "║ Referência   : %-27s║%n", resultado.getReferenceMonth());
        System.out.println("╚═══════════════════════════════════════════╝");

        // Pergunta se quer usar esse preço ao cadastrar
        System.out.print("\nDeseja usar R$ " + resultado.getPrice() + " como preço ao cadastrar? (s/n): ");
        String usar = scanner.nextLine().trim();

        if (usar.equalsIgnoreCase("s")) {
            System.out.println("Preço copiado: " + resultado.getPrecoNumerico());
            System.out.println("Use este valor quando o sistema pedir o preço do carro.");
        }
    }

    /** Retorna o preço numérico de uma consulta (para uso externo) */
    public static double consultarPrecoRapido(String brandId, String modelId, String yearId) {
        FipeResultado r = fipeService.consultarPreco(brandId, modelId, yearId);
        return (r != null) ? r.getPrecoNumerico() : 0.0;
    }

    // ── Helper: abrevia string para caber no display ────────────────
    private static String abreviar(String s, int max) {
        if (s == null) return "";
        return s.length() <= max ? s : s.substring(0, max - 3) + "...";
    }
}
