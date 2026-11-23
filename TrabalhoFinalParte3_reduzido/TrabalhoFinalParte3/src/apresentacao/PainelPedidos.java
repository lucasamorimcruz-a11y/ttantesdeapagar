package apresentacao;

import dados.Cliente;
import dados.Endereco;
import dados.Item;
import dados.Pedido;
import dados.enums.*;
import negocio.Sistema;

import javax.swing.*;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDate;
import java.util.ArrayList;

public class PainelPedidos extends JPanel implements ActionListener {

    private Sistema sistema;

    private JComboBox<Cliente> comboCliente = new JComboBox<>();
    private PainelEndereco painelColeta = new PainelEndereco("Endereço de coleta");
    private PainelEndereco painelEntrega = new PainelEndereco("Endereço de entrega");
    private JTextField campoContatoColeta = new JTextField(10);
    private JTextField campoDataColeta = new JTextField(10);
    private JComboBox<Periodo> comboPeriodo = new JComboBox<>(Periodo.values());
    private JTextField campoDescricao = new JTextField(10);
    private JTextField campoValorDeclarado = new JTextField(10);
    private JTextField campoContatoDestino = new JTextField(10);
    private JComboBox<TipoDeServico> comboServico = new JComboBox<>(TipoDeServico.values());
    private JComboBox<FormaDePagamento> comboPagamento = new JComboBox<>(FormaDePagamento.values());
    private JButton botaoCriar = new JButton("Criar pedido");

    private JTextField campoEmbalagem = new JTextField(10);
    private JTextField campoPesoItem = new JTextField(10);
    private JTextField campoDimensoes = new JTextField(10);
    private JTextField campoDescricaoItem = new JTextField(10);
    private JButton botaoAdicionarItem = new JButton("Adicionar item");

    private JTextField campoDistancia = new JTextField(10);
    private JComboBox<Regiao> comboRegiao = new JComboBox<>(Regiao.values());
    private JButton botaoCalcularFrete = new JButton("Calcular frete");
    private JLabel rotuloFrete = new JLabel("Frete: -");
    private JButton botaoCancelar = new JButton("Cancelar pedido selecionado");

    private ModeloTabela<Pedido> modeloTabela = ModeloTabela.pedidos();
    private JTable tabela = new JTable(modeloTabela);
    private ModeloTabela<Item> modeloItens = new ModeloTabela<>(
            new String[]{"Embalagem", "Peso (kg)", "Dimensão", "Descrição"},
            i -> new Object[]{i.getTipoDeEmbalagem(), i.getPeso(), i.getDimensao(), Conversor.textoOuTraco(i.getDescricao())});
    private JTable tabelaItens = new JTable(modeloItens);

    public PainelPedidos(Sistema sistema) {
        super(new BorderLayout(5, 5));
        this.sistema = sistema;
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JPanel dadosPedido = new JPanel(new GridLayout(0, 2, 5, 5));
        dadosPedido.setBorder(BorderFactory.createTitledBorder(BorderFactory.createEtchedBorder(), "Novo pedido de coleta"));
        Conversor.adicionar(dadosPedido, "Cliente:", comboCliente);
        Conversor.adicionar(dadosPedido, "Contato no local:", campoContatoColeta);
        Conversor.adicionar(dadosPedido, "Data da coleta:", campoDataColeta);
        Conversor.adicionar(dadosPedido, "Período:", comboPeriodo);
        Conversor.adicionar(dadosPedido, "Descrição da carga:", campoDescricao);
        Conversor.adicionar(dadosPedido, "Valor declarado (R$):", campoValorDeclarado);
        Conversor.adicionar(dadosPedido, "Contato no destino:", campoContatoDestino);
        Conversor.adicionar(dadosPedido, "Tipo de serviço:", comboServico);
        Conversor.adicionar(dadosPedido, "Forma de pagamento:", comboPagamento);

        JPanel formulario = new JPanel(new GridLayout(1, 3, 5, 5));
        formulario.add(Conversor.topo(dadosPedido));
        formulario.add(painelColeta);
        formulario.add(painelEntrega);

        JPanel botaoNovo = new JPanel();
        botaoNovo.add(botaoCriar);

        JPanel norte = new JPanel(new BorderLayout(5, 5));
        norte.add(formulario, BorderLayout.CENTER);
        norte.add(botaoNovo, BorderLayout.SOUTH);
        Conversor.configurar(tabela);
        JScrollPane rolagemPedidos = new JScrollPane(tabela);
        rolagemPedidos.setBorder(BorderFactory.createTitledBorder(BorderFactory.createEtchedBorder(), "Pedidos"));
        Conversor.configurar(tabelaItens);
        JScrollPane rolagemItens = new JScrollPane(tabelaItens);
        rolagemItens.setBorder(BorderFactory.createTitledBorder(BorderFactory.createEtchedBorder(), "Itens do pedido selecionado"));

        JPanel centro = new JPanel(new GridLayout(1, 2, 5, 5));
        centro.add(rolagemPedidos);
        centro.add(rolagemItens);

        JPanel item = new JPanel(new GridLayout(0, 2, 5, 5));
        item.setBorder(BorderFactory.createTitledBorder(BorderFactory.createEtchedBorder(), "Adicionar item ao pedido selecionado"));
        Conversor.adicionar(item, "Tipo de embalagem:", campoEmbalagem);
        Conversor.adicionar(item, "Peso (kg):", campoPesoItem);
        Conversor.adicionar(item, "Dimensões (m³):", campoDimensoes);
        Conversor.adicionar(item, "Descrição:", campoDescricaoItem);
        Conversor.adicionar(item, "", botaoAdicionarItem);

        JPanel frete = new JPanel(new GridLayout(0, 2, 5, 5));
        frete.setBorder(BorderFactory.createTitledBorder(BorderFactory.createEtchedBorder(), "Frete do pedido selecionado"));
        Conversor.adicionar(frete, "Distância (km):", campoDistancia);
        Conversor.adicionar(frete, "Região de destino:", comboRegiao);
        Conversor.adicionar(frete, "", botaoCalcularFrete);
        Conversor.adicionar(frete, "", rotuloFrete);

        JPanel cancelamento = new JPanel(new GridLayout(0, 1, 5, 5));
        cancelamento.setBorder(BorderFactory.createTitledBorder(BorderFactory.createEtchedBorder(), "Cancelamento"));
        cancelamento.add(new JLabel("Só pedidos pendentes podem ser cancelados."));
        cancelamento.add(botaoCancelar);

        JPanel sul = new JPanel(new GridLayout(1, 3, 5, 5));
        sul.add(Conversor.topo(item));
        sul.add(Conversor.topo(frete));
        sul.add(Conversor.topo(cancelamento));

        add(norte, BorderLayout.NORTH);
        add(centro, BorderLayout.CENTER);
        add(sul, BorderLayout.SOUTH);

        botaoCriar.addActionListener(this);
        botaoAdicionarItem.addActionListener(this);
        botaoCalcularFrete.addActionListener(this);
        botaoCancelar.addActionListener(this);
        tabela.getSelectionModel().addListSelectionListener(new ListSelectionListener() {
            @Override
            public void valueChanged(ListSelectionEvent e) {
                if (!e.getValueIsAdjusting()) {
                    atualizarItens();
                }
            }
        });

        atualizar();
    }

    public void atualizar() {
        Cliente clienteSelecionado = (Cliente) comboCliente.getSelectedItem();
        comboCliente.removeAllItems();
        for (Cliente cliente : sistema.getClientes()) {
            comboCliente.addItem(cliente);
        }
        if (clienteSelecionado != null) {
            comboCliente.setSelectedItem(clienteSelecionado);
        }

        modeloTabela.atualizar(tabela, new ArrayList<>(sistema.getPedidos()));
        atualizarItens();
    }

    private void atualizarItens() {
        Pedido pedido = pedidoSelecionado();
        if (pedido == null) {
            modeloItens.setItens(new ArrayList<>());
            rotuloFrete.setText("Frete: -");
        } else {
            modeloItens.setItens(new ArrayList<>(pedido.getItens()));
            rotuloFrete.setText("Frete: " + Conversor.moeda(pedido.getValorFrete()));
        }
    }

    private Pedido pedidoSelecionado() {
        return modeloTabela.selecionado(tabela);
    }

    private void criarPedido() {
        Cliente cliente = (Cliente) comboCliente.getSelectedItem();
        if (cliente == null) {
            Conversor.erro(this, "Cadastre e selecione um cliente.");
            return;
        }

        Conversor.limparErro();
        Endereco coleta = painelColeta.getEndereco();
        Endereco entrega = painelEntrega.getEndereco();
        String contatoColeta = Conversor.texto(campoContatoColeta, "Contato no local");
        LocalDate dataColeta = Conversor.data(campoDataColeta, "Data da coleta");
        String descricao = Conversor.texto(campoDescricao, "Descrição da carga");
        double valorDeclarado = Conversor.decimal(campoValorDeclarado, "Valor declarado");
        String contatoDestino = Conversor.texto(campoContatoDestino, "Contato no destino");
        if (Conversor.temErro()) {
            Conversor.erro(this, Conversor.getErro());
            return;
        }

        Pedido pedido = sistema.criarPedido(cliente, coleta, contatoColeta, dataColeta,
                (Periodo) comboPeriodo.getSelectedItem(), descricao, valorDeclarado, entrega, contatoDestino,
                (TipoDeServico) comboServico.getSelectedItem(),
                (FormaDePagamento) comboPagamento.getSelectedItem());
        if (pedido == null) {
            Conversor.erro(this, sistema.getErro());
            return;
        }
        Conversor.info(this, "Pedido nº " + pedido.getNumero() + " criado. Agora adicione os itens e calcule o frete.");
        limpar();
        atualizar();
        modeloTabela.selecionar(tabela, pedido);
    }

    private void adicionarItem() {
        Pedido pedido = pedidoSelecionado();
        if (pedido == null) {
            Conversor.erro(this, "Selecione um pedido na tabela.");
            return;
        }

        Conversor.limparErro();
        String embalagem = Conversor.texto(campoEmbalagem, "Tipo de embalagem");
        float peso = (float) Conversor.decimal(campoPesoItem, "Peso");
        float dimensoes = (float) Conversor.decimal(campoDimensoes, "Dimensões");
        String descricaoItem = Conversor.opcional(campoDescricaoItem);
        if (Conversor.temErro()) {
            Conversor.erro(this, Conversor.getErro());
            return;
        }

        Item item = new Item(embalagem, peso, dimensoes, descricaoItem);
        if (!sistema.adicionarItem(pedido, item)) {
            Conversor.erro(this, sistema.getErro());
            return;
        }
        campoEmbalagem.setText("");
        campoPesoItem.setText("");
        campoDimensoes.setText("");
        campoDescricaoItem.setText("");
        atualizar();
        modeloTabela.selecionar(tabela, pedido);
        atualizarItens();
    }

    private void calcularFrete() {
        Pedido pedido = pedidoSelecionado();
        if (pedido == null) {
            Conversor.erro(this, "Selecione um pedido na tabela.");
            return;
        }

        Conversor.limparErro();
        double distancia = Conversor.decimal(campoDistancia, "Distância");
        if (Conversor.temErro()) {
            Conversor.erro(this, Conversor.getErro());
            return;
        }

        double valor = sistema.calcularFrete(pedido, distancia, (Regiao) comboRegiao.getSelectedItem());
        if (valor < 0) {
            Conversor.erro(this, sistema.getErro());
            return;
        }
        atualizar();
        modeloTabela.selecionar(tabela, pedido);
        rotuloFrete.setText("Frete: " + Conversor.moeda(valor));
    }

    private void cancelarPedido() {
        Pedido pedido = pedidoSelecionado();
        if (pedido == null) {
            Conversor.erro(this, "Selecione um pedido na tabela.");
            return;
        }
        if (pedido.getStatusPedido() != StatusPedido.PENDENTE) {
            Conversor.erro(this, "Só é possível cancelar pedidos pendentes.");
            return;
        }
        if (Conversor.confirmar(this, "Cancelar o pedido nº " + pedido.getNumero() + "?")) {
            if (!sistema.cancelarPedido(pedido)) {
                Conversor.erro(this, sistema.getErro());
                return;
            }
            atualizar();
        }
    }

    private void limpar() {
        campoContatoColeta.setText("");
        campoDataColeta.setText("");
        campoDescricao.setText("");
        campoValorDeclarado.setText("");
        campoContatoDestino.setText("");
        painelColeta.limpar();
        painelEntrega.limpar();
        comboPeriodo.setSelectedIndex(0);
        comboServico.setSelectedIndex(0);
        comboPagamento.setSelectedIndex(0);
    }

    @Override
    public void actionPerformed(ActionEvent evento) {
        Object fonte = evento.getSource();
        if (fonte == botaoCriar) {
            criarPedido();
        } else if (fonte == botaoAdicionarItem) {
            adicionarItem();
        } else if (fonte == botaoCalcularFrete) {
            calcularFrete();
        } else if (fonte == botaoCancelar) {
            cancelarPedido();
        }
    }
}
