package br.erick.poo;

import br.erick.poo.LeitorDadosCsv.EventoCsv;
import br.erick.poo.LeitorDadosCsv.IngressoCsv;
import br.erick.poo.LeitorDadosCsv.ModalidadeEventoCsv;
import br.erick.poo.LeitorDadosCsv.VendaCsv;

import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

public class GerenciadorEventos {
    private static GerenciadorEventos instance;

    private final List<Evento> eventos;
    private final List<ModalidadeEvento> modalidades;
    private final List<Venda> vendas;

    public GerenciadorEventos() {
        this.eventos = new ArrayList<>();
        this.modalidades = new ArrayList<>();
        this.vendas = new ArrayList<>();
    }

    public static GerenciadorEventos getInstance() {
        if (instance == null) {
            instance = new GerenciadorEventos();
        }
        return instance;
    }

    public void carregarDadosIniciais() {
        carregarDadosIniciais(Path.of("dados"));
    }

    public void carregarDadosIniciais(Path diretorioDados) {
        try {
            eventos.clear();
            modalidades.clear();
            vendas.clear();

            List<EventoCsv> eventosCsv = LeitorDadosCsv.lerEventos(diretorioDados.resolve("eventos.csv"));
            List<ModalidadeEventoCsv> modalidadesCsv = LeitorDadosCsv.lerModalidades(diretorioDados.resolve("modalidades_evento.csv"));
            List<VendaCsv> vendasCsv = LeitorDadosCsv.lerVendas(diretorioDados.resolve("vendas.csv"));
            List<IngressoCsv> ingressosCsv = LeitorDadosCsv.lerIngressos(diretorioDados.resolve("ingressos.csv"));

            Map<String, ModalidadeEventoCsv> mapaModCsv = modalidadesCsv.stream()
                    .collect(Collectors.toMap(
                            m -> m.eventoId().trim().toUpperCase(),
                            m -> m,
                            (m1, m2) -> {
                                throw new IllegalArgumentException("Configuração promocional duplicada para evento: " + m1.eventoId());
                            }
                    ));

            for (EventoCsv eCsv : eventosCsv) {
                Evento evento = new Evento(
                        eCsv.id(),
                        eCsv.titulo(),
                        eCsv.descricao(),
                        eCsv.data(),
                        eCsv.local(),
                        eCsv.capacidade(),
                        eCsv.precoBase(),
                        eCsv.horarioInicio()
                );

                ModalidadeEventoCsv mCsv = mapaModCsv.get(evento.getId());
                if (mCsv == null) {
                    throw new IllegalStateException("Evento " + evento.getId() + " não possui configuração em modalidades_evento.csv.");
                }

                ModalidadeEvento mod = new ModalidadeEvento(
                        evento.getId(),
                        mCsv.descontoPromocionalPercentual(),
                        mCsv.limitePromocional()
                );

                cadastrarEvento(evento, mod);
            }

            Map<String, List<IngressoCsv>> ingressosPorVenda = ingressosCsv.stream()
                    .collect(Collectors.groupingBy(i -> i.vendaId().trim().toUpperCase()));

            for (VendaCsv vCsv : vendasCsv) {
                Evento evento = buscarEventoPorId(vCsv.eventoId())
                        .orElseThrow(() -> new IllegalStateException("Evento não encontrado para venda " + vCsv.id()));

                ModalidadeEvento modEvento = buscarModalidadePorEventoId(evento.getId())
                        .orElseThrow(() -> new IllegalStateException("Modalidade não encontrada para evento " + evento.getId()));

                Venda venda = new Venda(vCsv.id(), evento, vCsv.comprador(), vCsv.dataHora());

                List<IngressoCsv> listaIngCsv = ingressosPorVenda.getOrDefault(venda.getId(), List.of());
                for (IngressoCsv iCsv : listaIngCsv) {
                    Modalidade modalidade = Modalidade.valueOf(iCsv.modalidade().trim().toUpperCase());
                    Ingresso ingresso = criarIngresso(
                            iCsv.id(),
                            evento,
                            modEvento,
                            modalidade,
                            iCsv.participanteNome(),
                            iCsv.participanteCpf(),
                            iCsv.justificativa()
                    );
                    venda.adicionarIngresso(ingresso);
                }

                registrarVendaInterna(venda, true);
            }

        } catch (IOException e) {
            throw new RuntimeException("Falha ao ler arquivos CSV de carga inicial: " + e.getMessage(), e);
        }
    }

    public Ingresso criarIngresso(String id, Evento evento, ModalidadeEvento mod,
                                  Modalidade modalidade, String nome, String cpf, String justificativa) {
        if (modalidade == null) {
            throw new IllegalArgumentException("A modalidade do ingresso é obrigatória.");
        }
        return switch (modalidade) {
            case INTEIRA -> new Inteira(id, evento, mod, nome, cpf);
            case MEIA_ENTRADA -> new MeiaEntrada(id, evento, mod, nome, cpf, justificativa);
            case VIP -> new VIP(id, evento, mod, nome, cpf);
            case PROMOCIONAL -> new Promocional(id, evento, mod, nome, cpf);
        };
    }

    public void cadastrarEvento(Evento evento, ModalidadeEvento modalidadeEvento) {
        if (evento == null || modalidadeEvento == null) {
            throw new IllegalArgumentException("Evento e configuração promocional são obrigatórios.");
        }
        if (!evento.getId().equals(modalidadeEvento.getEventoId())) {
            throw new IllegalArgumentException("O ID do evento na configuração promocional diverge do evento.");
        }
        if (modalidadeEvento.getLimitePromocional() > evento.getCapacidade()) {
            throw new IllegalArgumentException("O limite promocional não pode ultrapassar a capacidade total do evento.");
        }

        boolean idJaExiste = eventos.stream()
                .anyMatch(e -> e.getId().equalsIgnoreCase(evento.getId()));
        if (idJaExiste) {
            throw new IllegalArgumentException("Já existe um evento cadastrado com o ID: " + evento.getId());
        }

        eventos.add(evento);
        modalidades.add(modalidadeEvento);
    }

    public Optional<Evento> buscarEventoPorId(String eventoId) {
        if (eventoId == null) {
            return Optional.empty();
        }
        return eventos.stream()
                .filter(e -> e.getId().equalsIgnoreCase(eventoId.trim()))
                .findFirst();
    }

    public Optional<ModalidadeEvento> buscarModalidadePorEventoId(String eventoId) {
        if (eventoId == null) {
            return Optional.empty();
        }
        return modalidades.stream()
                .filter(m -> m.getEventoId().equalsIgnoreCase(eventoId.trim()))
                .findFirst();
    }

    public List<Evento> listarTodosEventos() {
        return Collections.unmodifiableList(eventos);
    }

    public List<Venda> listarTodasVendas() {
        return Collections.unmodifiableList(vendas);
    }

    public Optional<Venda> buscarVendaPorId(String vendaId) {
        if (vendaId == null) {
            return Optional.empty();
        }
        return vendas.stream()
                .filter(v -> v.getId().equalsIgnoreCase(vendaId.trim()))
                .findFirst();
    }

    public List<Ingresso> listarIngressosDaVenda(String vendaId) {
        return buscarVendaPorId(vendaId)
                .map(Venda::getIngressos)
                .orElse(List.of());
    }

    public void registrarVenda(Venda venda) {
        registrarVendaInterna(venda, false);
    }

    private void registrarVendaInterna(Venda venda, boolean ignorarEventoPassado) {
        if (venda == null) {
            throw new IllegalArgumentException("A venda não pode ser nula.");
        }

        Evento evento = buscarEventoPorId(venda.getEvento().getId())
                .orElseThrow(() -> new IllegalArgumentException("Evento não cadastrado: " + venda.getEvento().getId()));

        ModalidadeEvento modEvento = buscarModalidadePorEventoId(evento.getId())
                .orElseThrow(() -> new IllegalStateException("Configuração promocional ausente para: " + evento.getId()));

        if (!ignorarEventoPassado && evento.isPassado()) {
            throw new IllegalStateException("Não é permitido registrar vendas para eventos já realizados (" + evento.getTitulo() + ").");
        }

        List<Ingresso> novosIngressos = venda.getIngressos();
        if (novosIngressos.isEmpty()) {
            throw new IllegalArgumentException("A venda deve possuir pelo menos um ingresso.");
        }

        boolean vendaDuplicada = vendas.stream()
                .anyMatch(v -> v.getId().equalsIgnoreCase(venda.getId()));
        if (vendaDuplicada) {
            throw new IllegalArgumentException("Já existe uma venda registrada com o ID: " + venda.getId());
        }

        Set<String> idsIngressosExistentes = vendas.stream()
                .flatMap(v -> v.getIngressos().stream())
                .map(Ingresso::getId)
                .collect(Collectors.toSet());

        Set<String> idsNaVendaAtual = new HashSet<>();
        Set<String> cpfsNaVendaAtual = new HashSet<>();

        for (Ingresso ing : novosIngressos) {
            if (!ing.getEvento().equals(evento)) {
                throw new IllegalArgumentException("Ingresso " + ing.getId() + " não corresponde ao evento da venda.");
            }
            if (idsIngressosExistentes.contains(ing.getId()) || !idsNaVendaAtual.add(ing.getId())) {
                throw new IllegalArgumentException("Identificador de ingresso duplicado: " + ing.getId());
            }
            if (!cpfsNaVendaAtual.add(ing.getParticipanteCpf())) {
                throw new IllegalArgumentException("CPF duplicado na mesma venda: " + ing.getParticipanteCpf());
            }
        }

        int disponivelGeral = consultarDisponibilidade(evento.getId());
        if (novosIngressos.size() > disponivelGeral) {
            throw new IllegalStateException(String.format(
                    "Capacidade excedida para '%s'. Solicitados: %d | Disponíveis: %d.",
                    evento.getTitulo(), novosIngressos.size(), disponivelGeral));
        }

        long qtdNovosPromocionais = novosIngressos.stream()
                .filter(i -> i.getModalidade() == Modalidade.PROMOCIONAL)
                .count();

        if (qtdNovosPromocionais > 0) {
            int disponivelPromocional = consultarDisponibilidadePromocional(evento.getId());
            if (qtdNovosPromocionais > disponivelPromocional) {
                throw new IllegalStateException(String.format(
                        "Cota promocional excedida para '%s'. Solicitados: %d | Restantes: %d (Limite: %d).",
                        evento.getTitulo(), qtdNovosPromocionais,
                        disponivelPromocional, modEvento.getLimitePromocional()));
            }
        }

        vendas.add(venda);
    }

    public int consultarDisponibilidade(String eventoId) {
        Evento evento = buscarEventoPorId(eventoId)
                .orElseThrow(() -> new IllegalArgumentException("Evento não encontrado: " + eventoId));

        int vendidos = consultarQuantidadeIngressosVendidos(evento.getId());
        return evento.getCapacidade() - vendidos;
    }

    public int consultarDisponibilidadePromocional(String eventoId) {
        ModalidadeEvento mod = buscarModalidadePorEventoId(eventoId)
                .orElseThrow(() -> new IllegalArgumentException("Modalidade não encontrada para evento: " + eventoId));

        long promocionaisVendidos = vendas.stream()
                .filter(v -> v.getEvento().getId().equalsIgnoreCase(eventoId.trim()))
                .flatMap(v -> v.getIngressos().stream())
                .filter(i -> i.getModalidade() == Modalidade.PROMOCIONAL)
                .count();

        return mod.getLimitePromocional() - (int) promocionaisVendidos;
    }

    public List<Evento> listarEventosFuturos() {
        return eventos.stream()
                .filter(e -> !e.isPassado())
                .sorted(Comparator.comparing(Evento::getData)
                        .thenComparing(Evento::getHorarioInicio))
                .toList();
    }

    public List<Evento> listarEventosPassados() {
        return eventos.stream()
                .filter(Evento::isPassado)
                .sorted(Comparator.comparing(Evento::getData).reversed()
                        .thenComparing(Evento::getHorarioInicio).reversed())
                .toList();
    }

    public double calcularArrecadacaoTotal(String eventoId) {
        Evento evento = buscarEventoPorId(eventoId)
                .orElseThrow(() -> new IllegalArgumentException("Evento não encontrado: " + eventoId));

        return vendas.stream()
                .filter(v -> v.getEvento().equals(evento))
                .mapToDouble(Venda::calcularValorTotal)
                .sum();
    }

    public List<Evento> filtrarEventos(LocalDate dataInicio, LocalDate dataFim, String local) {
        return eventos.stream()
                .filter(e -> dataInicio == null || !e.getData().isBefore(dataInicio))
                .filter(e -> dataFim == null || !e.getData().isAfter(dataFim))
                .filter(e -> local == null || local.isBlank()
                        || e.getLocal().toLowerCase().contains(local.trim().toLowerCase()))
                .sorted(Comparator.comparing(Evento::getData))
                .toList();
    }

    public int consultarQuantidadeIngressosVendidos(String eventoId) {
        return vendas.stream()
                .filter(v -> v.getEvento().getId().equalsIgnoreCase(eventoId.trim()))
                .mapToInt(v -> v.getIngressos().size())
                .sum();
    }

    public Map<Evento, Integer> consultarIngressosVendidosPorEvento() {
        return eventos.stream()
                .collect(Collectors.toMap(
                        evento -> evento,
                        evento -> consultarQuantidadeIngressosVendidos(evento.getId()),
                        (a, b) -> a,
                        LinkedHashMap::new
                ));
    }

    public Map<Evento, Double> consultarArrecadacaoPorEvento() {
        return eventos.stream()
                .collect(Collectors.toMap(
                        evento -> evento,
                        evento -> calcularArrecadacaoTotal(evento.getId()),
                        (a, b) -> a,
                        LinkedHashMap::new
                ));
    }

    //Exemplo 2 de Polimorfismo e Stream
    public Map<Modalidade, Double> consultarArrecadacaoPorModalidade() {
        return vendas.stream()
                .flatMap(v -> v.getIngressos().stream())
                .collect(Collectors.groupingBy(
                        Ingresso::getModalidade,
                        Collectors.summingDouble(Ingresso::calcularPreco)
                ));
    }

    public List<Evento> obterRankingEventosPorVendas() {
        return eventos.stream()
                .sorted(Comparator.comparingInt((Evento e) -> consultarQuantidadeIngressosVendidos(e.getId()))
                        .reversed()
                        .thenComparing(Evento::getTitulo))
                .toList();
    }

    public double calcularPercentualOcupacao(String eventoId) {
        Evento evento = buscarEventoPorId(eventoId)
                .orElseThrow(() -> new IllegalArgumentException("Evento não encontrado: " + eventoId));

        int vendidos = consultarQuantidadeIngressosVendidos(evento.getId());
        return (vendidos * 100.0) / evento.getCapacidade();
    }

    public Optional<Modalidade> obterModalidadeMaisVendida(String eventoId) {
        return vendas.stream()
                .filter(v -> v.getEvento().getId().equalsIgnoreCase(eventoId.trim()))
                .flatMap(v -> v.getIngressos().stream())
                .collect(Collectors.groupingBy(Ingresso::getModalidade, Collectors.counting()))
                .entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey);
    }

    public long contarEntradaAntecipadaPorEvento(String eventoId) {
        return vendas.stream()
                .filter(v -> v.getEvento().getId().equalsIgnoreCase(eventoId.trim()))
                .flatMap(v -> v.getIngressos().stream())
                .filter(Ingresso::permiteEntradaAntecipada)
                .count();
    }

    public Map<Evento, Long> consultarEntradaAntecipadaTodosEventos() {
        return eventos.stream()
                .collect(Collectors.toMap(
                        evento -> evento,
                        evento -> contarEntradaAntecipadaPorEvento(evento.getId()),
                        (a, b) -> a,
                        LinkedHashMap::new
                ));
    }

    public List<Venda> listarVendasPorEvento(String eventoId) {
        return vendas.stream()
                .filter(v -> v.getEvento().getId().equalsIgnoreCase(eventoId.trim()))
                .sorted(Comparator.comparing(Venda::getDataHora))
                .toList();
    }
}
