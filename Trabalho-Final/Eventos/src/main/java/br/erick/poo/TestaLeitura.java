package br.erick.poo;

import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import br.erick.poo.LeitorDadosCsv.EventoCsv;
import br.erick.poo.LeitorDadosCsv.IngressoCsv;
import br.erick.poo.LeitorDadosCsv.ModalidadeEventoCsv;
import br.erick.poo.LeitorDadosCsv.VendaCsv;

@SpringBootApplication
public class TestaLeitura {

    public static void main(String[] args) {
        System.out.println("Iniciando a leitura dos arquivos CSV...");

        try {
            Path caminhoEventos = Path.of("dados/eventos.csv");
            Path caminhoModalidades = Path.of("dados/modalidades_evento.csv");
            Path caminhoVendas = Path.of("dados/vendas.csv");
            Path caminhoIngressos = Path.of("dados/ingressos.csv");

            List<EventoCsv> eventosCsv = LeitorDadosCsv.lerEventos(caminhoEventos);
            List<ModalidadeEventoCsv> modalidadesCsv = LeitorDadosCsv.lerModalidades(caminhoModalidades);
            List<VendaCsv> vendasCsv = LeitorDadosCsv.lerVendas(caminhoVendas);
            List<IngressoCsv> ingressosCsv = LeitorDadosCsv.lerIngressos(caminhoIngressos);

            System.out.println("\nEventos encontrados: " + eventosCsv.size());
            System.out.println("Modalidades de evento encontradas: " + modalidadesCsv.size());
            System.out.println("Vendas registradas: " + vendasCsv.size());
            System.out.println("Ingressos emitidos: " + ingressosCsv.size());

            GerenciadorEventos gerenciador = GerenciadorEventos.getInstance();
            gerenciador.carregarDadosIniciais(Path.of("dados"));

            System.out.println("\nEventos cadastrados no GerenciadorEventos:");
            for (Evento evento : gerenciador.listarTodosEventos()) {
                System.out.println(evento);
            }

            System.out.println("\n5 primeiras vendas cadastradas no GerenciadorEventos:");
            int cont = 0;
            for (Venda venda : gerenciador.listarTodasVendas()) {
                System.out.println(venda);
                cont++;
                if (cont >= 5) break;
            }

            System.out.println("\nTeste de venda inválida em evento passado:");
            try {
                Evento eventoPassado = gerenciador.buscarEventoPorId("E004").orElseThrow();
                ModalidadeEvento modE004 = gerenciador.buscarModalidadePorEventoId("E004").orElseThrow();

                Venda vendaInvalida = new Venda("V999", eventoPassado, "Teste Bloqueio", LocalDateTime.now());
                vendaInvalida.adicionarIngresso(new Inteira("I9999", eventoPassado, modE004, "João", "12345678901"));

                gerenciador.registrarVenda(vendaInvalida);
            } catch (Exception ex) {
                System.out.println("Venda bloqueada: " + ex.getMessage());
            }

            SpringApplication.run(TestaLeitura.class, args);

        } catch (IOException e) {
            System.err.println("Ocorreu um erro de I/O ao ler os arquivos CSV: " + e.getMessage());
            e.printStackTrace();
        } catch (IllegalArgumentException e) {
            System.err.println("Erro na estrutura dos dados: " + e.getMessage());
        }
    }
}
