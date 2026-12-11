package br.com.estoque.main;

import br.com.estoque.controller.CarroController;
import br.com.estoque.controller.ClienteController;
import br.com.estoque.controller.FipeController;
import br.com.estoque.controller.VendaController;
import br.com.estoque.util.Conexao;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.Scanner;


public class App {

    public static void main(String[] args) {

        System.out.println("╔════════════════════════════════════╗");
        System.out.println("║       AUTOSTOCK - CARROS           ║");
        System.out.println("╚════════════════════════════════════╝");
        System.out.print("Verificando conexão com o banco... ");

        try {
            Connection conn = Conexao.getConexao();
            conn.close();
            System.out.println("Conectado!");
        } catch (SQLException e) {
            System.out.println("\nFalha na conexão: " + e.getMessage());
            System.exit(1);
        }

        Scanner scanner = new Scanner(System.in);
        int opcao = -1;

        while (opcao != 0) {

            System.out.println("\n╔═══════════════════════════════════╗");
            System.out.println("║   AUTOSTOCK  -  VEÍCULOS          ║");
            System.out.println("╠═══════════════════════════════════╣");
            System.out.println("║  1. Gestão de Carros              ║");
            System.out.println("║  2. Gestão de Clientes            ║");
            System.out.println("║  3. Gestão de Vendas              ║");
            System.out.println("║  4. Consultar Tabela FIPE         ║");
            System.out.println("║  0. Sair                          ║");
            System.out.println("╚═══════════════════════════════════╝");
            System.out.print("Escolha uma opção: ");

            try {
                opcao = Integer.parseInt(scanner.nextLine().trim());

                switch (opcao) {
                    case 1:  CarroController.menuCarros();    break;
                    case 2:  ClienteController.menuClientes(); break;
                    case 3:  VendaController.menuVendas();    break;
                    case 4:  FipeController.menuFipe();       break;  // NOVO
                    case 0:  System.out.println("Sistema encerrado. Até logo!"); break;
                    default: System.out.println("Opção inválida.");
                }

            } catch (NumberFormatException e) {
                System.out.println("Digite apenas números.");
            }
        }

        scanner.close();
    }
}
