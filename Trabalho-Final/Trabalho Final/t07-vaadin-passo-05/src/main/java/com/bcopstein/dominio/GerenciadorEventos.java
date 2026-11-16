package poo.erick.br;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class GerenciadorEventos {
    private static GerenciadorEventos instance = null;

    private List<Venda> vendas = new ArrayList<>();
    private List<Evento> eventos = new ArrayList<>();
    private List<Ingresso> ingressos = new ArrayList<>();
    private List<ModalidadeEvento> modalidades = new ArrayList<>();

    public static GerenciadorEventos getInstance() {
      if (instance == null) {
          instance = new GerenciadorEventos();
      }
      return instance;
    }

    private GerenciadorEventos() {
      this.vendas = new ArrayList<>();
      this.eventos = new ArrayList<>();
    }

    // ---------- Eventos ----------


    public boolean cadastrarEvento(Evento evento) {
        // se já existe id --> erro
        if(eventos.contains(evento))
            return false;
        eventos.add(evento);
        return true;
    }

    public Evento buscarEvento(String id) {
        Optional<Evento> evento = eventos.stream()
                .filter(e -> e.getId().equals(id))
                .findFirst();
        return evento.orElse(null);
    }

    public List<Evento> getEventos() {
        return eventos;
    }

    // ---------- Vendas ----------

    public void cadastrarVenda(Venda venda) {
        vendas.add(venda);
    }

    public List<Venda> getVendas() {
        return vendas;
    }


    // --------- Ingressos ----------

    public int contarIngressosPromocionais() {
        return ingressos.stream()
            .
    }filter(i -> i instanceof Promocional)
            .count();
}
