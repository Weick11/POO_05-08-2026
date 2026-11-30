package br.erick.poo;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.component.textfield.NumberField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.component.timepicker.TimePicker;
import com.vaadin.flow.router.Route;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Route("")
public class PrincipalView extends VerticalLayout {

    private final GerenciadorEventos gerenciador = GerenciadorEventos.getInstance();
    private final List<Ingresso> ingressosRascunho = new ArrayList<>();

    private final Grid<Evento> gridEventos = new Grid<>(Evento.class, false);
    private final Grid<Venda> gridVendas = new Grid<>(Venda.class, false);
    private final Grid<Ingresso> gridIngressosVenda = new Grid<>(Ingresso.class, false);
    private final Grid<Ingresso> gridRascunho = new Grid<>(Ingresso.class, false);

    private final ComboBox<Evento> eventoCombo = new ComboBox<>("Evento");
    private final ComboBox<Evento> filtroEventoVendasCombo = new ComboBox<>("Filtrar Vendas por Evento");
    private final Paragraph resumoModalidades = new Paragraph();
    private final Paragraph resumoEventoSelecionado = new Paragraph();

    public PrincipalView() {
        setSpacing(true);
        setPadding(true);

        if (gerenciador.listarTodosEventos().isEmpty()) {
            gerenciador.carregarDadosIniciais();
        }

        add(new H2("Sistema de Gestão de Eventos e Ingressos"));

        configurarGridEventos();
        configurarGridVendas();
        configurarGridIngressosVenda();

        add(new H3("Eventos, Disponibilidade e Ocupação"));
        add(gridEventos);
        add(resumoModalidades);

        add(criarSecaoCadastroEvento());
        add(criarSecaoNovaVenda());
        add(criarSecaoConsultaVendas());

        atualizarTudo();
    }

    private void configurarGridEventos() {
        gridEventos.addColumn(Evento::getId).setHeader("ID").setAutoWidth(true);
        gridEventos.addColumn(Evento::getTitulo).setHeader("Evento").setAutoWidth(true);
        gridEventos.addColumn(Evento::getData).setHeader("Data").setAutoWidth(true);
        gridEventos.addColumn(Evento::getHorarioInicio).setHeader("Hora").setAutoWidth(true);
        gridEventos.addColumn(Evento::getLocal).setHeader("Local").setAutoWidth(true);
        gridEventos.addColumn(Evento::getCapacidade).setHeader("Capacidade").setAutoWidth(true);
        gridEventos.addColumn(e -> gerenciador.consultarDisponibilidade(e.getId()))
                .setHeader("Disponíveis").setAutoWidth(true);
        gridEventos.addColumn(e -> gerenciador.consultarDisponibilidadePromocional(e.getId()))
                .setHeader("Promo Restantes").setAutoWidth(true);
        gridEventos.addColumn(e -> gerenciador.contarEntradaAntecipadaPorEvento(e.getId()))
                .setHeader("Entrada Antecipada").setAutoWidth(true);
        gridEventos.addColumn(e -> String.format(Locale.US, "%.1f%%", gerenciador.calcularPercentualOcupacao(e.getId())))
                .setHeader("Ocupação").setAutoWidth(true);
        gridEventos.addColumn(e -> gerenciador.obterModalidadeMaisVendida(e.getId())
                .map(Enum::name).orElse("Nenhuma"))
                .setHeader("Mod. Mais Vendida").setAutoWidth(true);
        gridEventos.addColumn(e -> String.format(Locale.US, "R$ %.2f", gerenciador.calcularArrecadacaoTotal(e.getId())))
                .setHeader("Arrecadado").setAutoWidth(true);
    }

    private void configurarGridVendas() {
        gridVendas.addColumn(Venda::getId).setHeader("ID Venda").setAutoWidth(true);
        gridVendas.addColumn(v -> v.getEvento().getId() + " - " + v.getEvento().getTitulo())
                .setHeader("Evento").setAutoWidth(true);
        gridVendas.addColumn(Venda::getComprador).setHeader("Comprador").setAutoWidth(true);
        gridVendas.addColumn(Venda::getDataHora).setHeader("Data/Hora").setAutoWidth(true);
        gridVendas.addColumn(v -> v.getIngressos().size()).setHeader("Ingressos").setAutoWidth(true);
        gridVendas.addColumn(v -> String.format(Locale.US, "R$ %.2f", v.calcularValorTotal()))
                .setHeader("Total").setAutoWidth(true);

        gridVendas.asSingleSelect().addValueChangeListener(event -> {
            Venda selecionada = event.getValue();
            if (selecionada == null) {
                gridIngressosVenda.setItems(List.of());
            } else {
                gridIngressosVenda.setItems(gerenciador.listarIngressosDaVenda(selecionada.getId()));
            }
        });
    }

    private void configurarGridIngressosVenda() {
        gridIngressosVenda.addColumn(Ingresso::getId).setHeader("ID Ingresso").setAutoWidth(true);
        gridIngressosVenda.addColumn(Ingresso::getModalidade).setHeader("Modalidade").setAutoWidth(true);
        gridIngressosVenda.addColumn(Ingresso::getParticipanteNome).setHeader("Participante").setAutoWidth(true);
        gridIngressosVenda.addColumn(Ingresso::getParticipanteCpf).setHeader("CPF").setAutoWidth(true);
        gridIngressosVenda.addColumn(i -> i.permiteEntradaAntecipada() ? "Sim" : "Não")
                .setHeader("Antecipada").setAutoWidth(true);
        gridIngressosVenda.addColumn(i -> String.format(Locale.US, "R$ %.2f", i.calcularPreco()))
                .setHeader("Valor").setAutoWidth(true);
    }

    private VerticalLayout criarSecaoCadastroEvento() {
        VerticalLayout box = new VerticalLayout();
        box.setPadding(false);
        box.add(new H3("Cadastrar Novo Evento"));

        TextField idField = new TextField("ID (ex: E006)");
        TextField tituloField = new TextField("Título");
        TextField descField = new TextField("Descrição");
        DatePicker dataPicker = new DatePicker("Data");
        TimePicker horaPicker = new TimePicker("Horário Início");
        TextField localField = new TextField("Local");
        IntegerField capField = new IntegerField("Capacidade");
        NumberField precoField = new NumberField("Preço Base");
        IntegerField descPromoField = new IntegerField("Desconto Promo (%)");
        IntegerField limitePromoField = new IntegerField("Limite Promo");

        Button salvarEventoBtn = new Button("Salvar Evento", click -> {
            try {
                String id = idField.getValue() == null ? "" : idField.getValue().trim().toUpperCase();
                String titulo = tituloField.getValue() == null ? "" : tituloField.getValue().trim();
                String desc = descField.getValue() == null ? "" : descField.getValue().trim();
                LocalDate data = dataPicker.getValue();
                LocalTime hora = horaPicker.getValue();
                String local = localField.getValue() == null ? "" : localField.getValue().trim();
                int cap = capField.getValue() == null ? 0 : capField.getValue();
                double preco = precoField.getValue() == null ? 0.0 : precoField.getValue();
                int descPromo = descPromoField.getValue() == null ? 0 : descPromoField.getValue();
                int limPromo = limitePromoField.getValue() == null ? 0 : limitePromoField.getValue();

                Evento evento = new Evento(id, titulo, desc, data, local, cap, preco, hora);
                ModalidadeEvento mod = new ModalidadeEvento(id, descPromo, limPromo);
                gerenciador.cadastrarEvento(evento, mod);

                idField.clear();
                tituloField.clear();
                descField.clear();
                dataPicker.clear();
                horaPicker.clear();
                localField.clear();
                capField.clear();
                precoField.clear();
                descPromoField.clear();
                limitePromoField.clear();

                notificarSucesso("Evento " + id + " cadastrado com sucesso.");
                atualizarTudo();
            } catch (Exception ex) {
                notificarErro(ex.getMessage());
            }
        });

        HorizontalLayout linha1 = new HorizontalLayout(idField, tituloField, descField, dataPicker, horaPicker);
        HorizontalLayout linha2 = new HorizontalLayout(localField, capField, precoField, descPromoField, limitePromoField, salvarEventoBtn);
        box.add(linha1, linha2);
        return box;
    }

    private VerticalLayout criarSecaoNovaVenda() {
        VerticalLayout box = new VerticalLayout();
        box.setPadding(false);
        box.add(new H3("Registrar Nova Venda (Múltiplas Modalidades)"));

        TextField vendaIdField = new TextField("ID Venda (ex: V015)");
        eventoCombo.setItemLabelGenerator(e -> e.getId() + " - " + e.getTitulo());
        TextField compradorField = new TextField("Comprador");

        TextField ingressoIdField = new TextField("ID Ingresso");
        ComboBox<Modalidade> modalidadeCombo = new ComboBox<>("Modalidade");
        modalidadeCombo.setItems(Modalidade.values());
        TextField nomePartField = new TextField("Nome Participante");
        TextField cpfPartField = new TextField("CPF Participante");
        TextField justField = new TextField("Justificativa (Meia Entrada)");

        gridRascunho.addColumn(Ingresso::getId).setHeader("ID").setAutoWidth(true);
        gridRascunho.addColumn(Ingresso::getModalidade).setHeader("Modalidade").setAutoWidth(true);
        gridRascunho.addColumn(Ingresso::getParticipanteNome).setHeader("Participante").setAutoWidth(true);
        gridRascunho.addColumn(Ingresso::getParticipanteCpf).setHeader("CPF").setAutoWidth(true);
        gridRascunho.addColumn(i -> String.format(Locale.US, "R$ %.2f", i.calcularPreco()))
                .setHeader("Preço").setAutoWidth(true);

        Button addIngressoBtn = new Button("Adicionar Ingresso ao Rascunho", click -> {
            try {
                Evento ev = eventoCombo.getValue();
                if (ev == null) {
                    throw new IllegalArgumentException("Selecione um evento antes de adicionar ingressos.");
                }
                ModalidadeEvento mod = gerenciador.buscarModalidadePorEventoId(ev.getId())
                        .orElseThrow(() -> new IllegalStateException("Configuração promocional não encontrada."));

                String ingId = ingressoIdField.getValue() == null ? "" : ingressoIdField.getValue().trim();
                String nome = nomePartField.getValue() == null ? "" : nomePartField.getValue().trim();
                String cpf = cpfPartField.getValue() == null ? "" : cpfPartField.getValue().trim();
                String just = justField.getValue() == null ? "" : justField.getValue().trim();

                Ingresso ing = gerenciador.criarIngresso(
                        ingId, ev, mod, modalidadeCombo.getValue(), nome, cpf, just
                );
                ingressosRascunho.add(ing);
                gridRascunho.setItems(ingressosRascunho);

                ingressoIdField.clear();
                nomePartField.clear();
                cpfPartField.clear();
                justField.clear();
            } catch (Exception ex) {
                notificarErro(ex.getMessage());
            }
        });

        Button limparRascunhoBtn = new Button("Limpar Rascunho", click -> {
            ingressosRascunho.clear();
            gridRascunho.setItems(ingressosRascunho);
        });

        Button confirmarVendaBtn = new Button("Confirmar Venda", click -> {
            try {
                Evento ev = eventoCombo.getValue();
                if (ev == null) {
                    throw new IllegalArgumentException("Selecione um evento para confirmar a venda.");
                }
                String vId = vendaIdField.getValue() == null ? "" : vendaIdField.getValue().trim();
                String comp = compradorField.getValue() == null ? "" : compradorField.getValue().trim();

                Venda venda = new Venda(vId, ev, comp, LocalDateTime.now());
                for (Ingresso ing : ingressosRascunho) {
                    venda.adicionarIngresso(ing);
                }
                gerenciador.registrarVenda(venda);

                ingressosRascunho.clear();
                gridRascunho.setItems(ingressosRascunho);
                vendaIdField.clear();
                compradorField.clear();

                notificarSucesso("Venda " + venda.getId() + " registrada com sucesso.");
                atualizarTudo();
            } catch (Exception ex) {
                notificarErro("Venda bloqueada (sem registro parcial): " + ex.getMessage());
            }
        });

        HorizontalLayout cabecalhoVenda = new HorizontalLayout(vendaIdField, eventoCombo, compradorField);
        HorizontalLayout formIngresso = new HorizontalLayout(ingressoIdField, modalidadeCombo, nomePartField, cpfPartField, justField);
        HorizontalLayout botoesVenda = new HorizontalLayout(addIngressoBtn, limparRascunhoBtn, confirmarVendaBtn);

        eventoCombo.addValueChangeListener(e -> {
            ingressosRascunho.clear();
            gridRascunho.setItems(ingressosRascunho);
        });

        box.add(cabecalhoVenda, formIngresso, botoesVenda, gridRascunho);
        return box;
    }

    private VerticalLayout criarSecaoConsultaVendas() {
        VerticalLayout box = new VerticalLayout();
        box.setPadding(false);
        box.add(new H3("Vendas Registradas e Detalhes dos Ingressos"));

        filtroEventoVendasCombo.setItemLabelGenerator(e -> e.getId() + " - " + e.getTitulo());
        filtroEventoVendasCombo.setClearButtonVisible(true);
        filtroEventoVendasCombo.addValueChangeListener(e -> atualizarVendasFiltradas());

        box.add(filtroEventoVendasCombo, resumoEventoSelecionado, gridVendas,
                new H3("Ingressos da Venda Selecionada"), gridIngressosVenda);
        return box;
    }

    private void atualizarVendasFiltradas() {
        Evento selecionado = filtroEventoVendasCombo.getValue();
        if (selecionado == null) {
            gridVendas.setItems(gerenciador.listarTodasVendas());
            resumoEventoSelecionado.setText("Exibindo todas as vendas cadastradas.");
        } else {
            List<Venda> vendasDoEvento = gerenciador.listarVendasPorEvento(selecionado.getId());
            gridVendas.setItems(vendasDoEvento);
            long antecipados = gerenciador.contarEntradaAntecipadaPorEvento(selecionado.getId());
            double arrecadado = gerenciador.calcularArrecadacaoTotal(selecionado.getId());
            resumoEventoSelecionado.setText(String.format(
                    Locale.US,
                    "Evento %s: %d venda(s) | Entrada antecipada: %d | Arrecadação total: R$ %.2f",
                    selecionado.getId(), vendasDoEvento.size(), antecipados, arrecadado
            ));
        }
        gridIngressosVenda.setItems(List.of());
    }

    private void atualizarTudo() {
        List<Evento> todosEventos = gerenciador.listarTodosEventos();
        gridEventos.setItems(todosEventos);

        Optional<Evento> eventoAtualCombo = Optional.ofNullable(eventoCombo.getValue());
        eventoCombo.setItems(todosEventos);
        eventoAtualCombo.flatMap(ev -> gerenciador.buscarEventoPorId(ev.getId())).ifPresent(eventoCombo::setValue);

        Optional<Evento> eventoAtualFiltro = Optional.ofNullable(filtroEventoVendasCombo.getValue());
        filtroEventoVendasCombo.setItems(todosEventos);
        eventoAtualFiltro.flatMap(ev -> gerenciador.buscarEventoPorId(ev.getId())).ifPresent(filtroEventoVendasCombo::setValue);

        atualizarVendasFiltradas();

        Map<Modalidade, Double> porModalidade = gerenciador.consultarArrecadacaoPorModalidade();
        String textoModalidades = porModalidade.entrySet().stream()
                .map(entry -> entry.getKey() + ": R$ " + String.format(Locale.US, "%.2f", entry.getValue()))
                .collect(Collectors.joining(" | "));
        resumoModalidades.setText("Arrecadação por modalidade: " + textoModalidades);
    }

    private void notificarSucesso(String msg) {
        Notification n = Notification.show(msg, 4000, Notification.Position.TOP_END);
        n.addThemeVariants(NotificationVariant.LUMO_SUCCESS);
    }

    private void notificarErro(String msg) {
        Notification n = Notification.show(msg, 5000, Notification.Position.TOP_END);
        n.addThemeVariants(NotificationVariant.LUMO_ERROR);
    }
}
