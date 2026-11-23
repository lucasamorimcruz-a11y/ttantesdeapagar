package negocio;

import dados.*;
import dados.enums.*;
import exceptions.*;
import persistencia.*;

import java.sql.SQLException;
import java.text.Normalizer;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.stream.Collectors;

public class Sistema {

    private static final double ALIQUOTA_IMPOSTOS = 0.12;
    private static final String BASE = "Base da transportadora";

    private ArrayList<Cliente> clientes = new ArrayList<>();
    private ArrayList<Veiculo> veiculos = new ArrayList<>();
    private ArrayList<Motorista> motoristas = new ArrayList<>();
    private ArrayList<Pedido> pedidos = new ArrayList<>();
    private ArrayList<Rota> rotas = new ArrayList<>();
    private ArrayList<ConhecimentoTransporte> conhecimentos = new ArrayList<>();
    private TabelaPreco tabelaPadrao;
    private String erro = "";

    private final ClienteDAO clienteDAO = ClienteDAO.getInstance();
    private final MotoristaDAO motoristaDAO = MotoristaDAO.getInstance();
    private final VeiculoDAO veiculoDAO = VeiculoDAO.getInstance();
    private final ManutencaoDAO manutencaoDAO = ManutencaoDAO.getInstance();
    private final TabelaPrecoDAO tabelaPrecoDAO = TabelaPrecoDAO.getInstance();
    private final PedidoDAO pedidoDAO = PedidoDAO.getInstance();
    private final ItemDAO itemDAO = ItemDAO.getInstance();
    private final EventoDAO eventoDAO = EventoDAO.getInstance();
    private final EntregaDAO entregaDAO = EntregaDAO.getInstance();
    private final FalhaNaEntregaDAO falhaNaEntregaDAO = FalhaNaEntregaDAO.getInstance();
    private final ConhecimentoDAO conhecimentoDAO = ConhecimentoDAO.getInstance();
    private final RotaDAO rotaDAO = RotaDAO.getInstance();
    private final PedidoNaRotaDAO pedidoNaRotaDAO = PedidoNaRotaDAO.getInstance();
    private final DespesaDAO despesaDAO = DespesaDAO.getInstance();

    private interface Operacao {
        void executar() throws Exception;
    }

    public Sistema() throws SelectException, InsertException {
        try {
            Conexao.criarTabelas();
        } catch (SQLException e) {
            throw new SelectException("Erro ao criar as tabelas do banco de dados.", e);
        }
        tabelaPadrao = tabelaPrecoDAO.selectPadrao();
        if (tabelaPadrao == null) {
            tabelaPadrao = new TabelaPreco(2.0, 1.0, 50.0, 0.10,
                    Map.of(TipoDeServico.ECONOMICO, 1.0, TipoDeServico.EXPRESSO, 1.5, TipoDeServico.AGENDADO, 1.2),
                    Map.of(Regiao.LOCAL, 1.0, Regiao.ESTADUAL, 1.3, Regiao.INTERESTADUAL, 1.8, Regiao.OUTRO, 2.0));
            tabelaPrecoDAO.insert(tabelaPadrao, true);
        }
        carregar();
    }

    // ---------- infraestrutura ----------

    private void carregar() throws SelectException {
        clientes = clienteDAO.selectAll();
        veiculos = veiculoDAO.selectAll();
        motoristas = motoristaDAO.selectAll();
        pedidos = pedidoDAO.selectAll(clientes);
        conhecimentos = conhecimentoDAO.selectAll(pedidos);
        rotas = rotaDAO.selectAll(veiculos, motoristas, pedidos);
    }

    // Executa a operação numa transação; em caso de falha desfaz e recarrega os dados do banco.
    private boolean transacao(Operacao operacao) {
        return transacaoRetornando(() -> {
            operacao.executar();
            return true;
        }) != null;
    }

    private <T> T transacaoRetornando(Callable<T> operacao) {
        try {
            Conexao.iniciarTransacao();
            T resultado = operacao.call();
            Conexao.confirmar();
            return resultado;
        } catch (Exception e) {
            Conexao.desfazer();
            e.printStackTrace();
            erro = e.getMessage();
            try {
                carregar();
            } catch (SelectException ex) {
                ex.printStackTrace();
            }
            return null;
        }
    }

    private boolean invalido(String mensagem) {
        erro = mensagem;
        return false;
    }

    private <T> T recusar(String mensagem) {
        erro = mensagem;
        return null;
    }

    public String getErro() {
        return erro;
    }

    // ---------- cadastros ----------

    public boolean cadastrarCliente(Cliente cliente) {
        if (cliente == null || cliente.getPessoa() == null) {
            return invalido("Cliente inválido.");
        }
        Pessoa pessoa = cliente.getPessoa();
        if (vazio(pessoa.getNome())) {
            return invalido("O cliente precisa ter nome.");
        }
        String bruto = pessoa.getDocumento();
        if (vazio(bruto)) {
            return invalido("O cliente precisa ter CPF ou CNPJ.");
        }
        boolean juridica = pessoa instanceof PessoaJuridica;
        int digitos = juridica ? 14 : 11;
        String documento = apenasDigitos(bruto);
        if (!bruto.matches("[\\d.\\-/\\s]+") || documento.length() != digitos) {
            return invalido((juridica ? "CNPJ" : "CPF") + " inválido: informe " + digitos + " dígitos.");
        }
        if (buscarCliente(documento) != null) {
            return invalido("Já existe um cliente com este documento.");
        }
        String email = pessoa.getEmail();
        if (!vazio(email) && !email.trim().matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+")) {
            return invalido("E-mail inválido.");
        }
        if (cliente.getLimiteDeCredito() < 0) {
            return invalido("O limite de crédito não pode ser negativo.");
        }
        if (cliente.getTipoCliente() == TipoCliente.CONTRATADO && cliente.getTabelaDePreco() == null) {
            return invalido("Cliente contratado precisa de tabela de preços.");
        }
        if (!transacao(() -> clienteDAO.insert(cliente))) {
            return false;
        }
        clientes.add(cliente);
        return true;
    }

    public boolean cadastrarMotorista(Motorista motorista) {
        if (motorista == null) {
            return invalido("Motorista inválido.");
        }
        if (vazio(apenasDigitos(motorista.getCPF()))) {
            return invalido("O motorista precisa ter CPF.");
        }
        if (buscarMotorista(motorista.getCPF()) != null) {
            return invalido("Já existe um motorista com este CPF.");
        }
        if (motorista.getCnhValidade() == null) {
            return invalido("O motorista precisa ter CNH com data de validade.");
        }
        if (!motorista.cnhValidaEm(LocalDate.now())) {
            return invalido("CNH vencida.");
        }
        if (!transacao(() -> motoristaDAO.insert(motorista))) {
            return false;
        }
        motoristas.add(motorista);
        return true;
    }

    public boolean cadastrarVeiculo(Veiculo veiculo) {
        if (veiculo == null || vazio(veiculo.getPlaca())) {
            return invalido("Veículo inválido: placa obrigatória.");
        }
        if (buscarVeiculo(veiculo.getPlaca()) != null) {
            return invalido("Já existe um veículo com esta placa.");
        }
        if (veiculo.getCapacidadeEmMetroCubicos() <= 0) {
            return invalido("A capacidade em m³ deve ser maior que zero.");
        }
        if (!transacao(() -> veiculoDAO.insert(veiculo))) {
            return false;
        }
        veiculos.add(veiculo);
        return true;
    }

    public boolean atualizarTabelaPadrao(TabelaPreco tabela) {
        if (!transacao(() -> tabelaPrecoDAO.updatePadrao(tabela))) {
            return false;
        }
        tabelaPadrao = tabela;
        return true;
    }

    // ---------- consultas ----------

    public Cliente buscarCliente(String documento) {
        String alvo = apenasDigitos(documento);
        return alvo.isEmpty() ? null : clientes.stream()
                .filter(c -> alvo.equals(apenasDigitos(c.getPessoa().getDocumento()))).findFirst().orElse(null);
    }

    public Motorista buscarMotorista(String cpf) {
        String alvo = apenasDigitos(cpf);
        return alvo.isEmpty() ? null : motoristas.stream()
                .filter(m -> alvo.equals(apenasDigitos(m.getCPF()))).findFirst().orElse(null);
    }

    public Veiculo buscarVeiculo(String placa) {
        return placa == null ? null : veiculos.stream()
                .filter(v -> v.getPlaca() != null && v.getPlaca().trim().equalsIgnoreCase(placa.trim())).findFirst().orElse(null);
    }

    public Pedido buscarPedido(int numero) {
        return pedidos.stream().filter(p -> p.getNumero() == numero).findFirst().orElse(null);
    }

    public ConhecimentoTransporte buscarConhecimento(Pedido pedido) {
        return conhecimentos.stream().filter(c -> c.getPedido() == pedido).findFirst().orElse(null);
    }

    public ArrayList<Cliente> pesquisarClientes(String termo) {
        String texto = termo == null ? "" : termo.trim();
        if (texto.isEmpty()) {
            return new ArrayList<>(clientes);
        }
        String buscaTexto = semAcento(texto);
        String buscaDigitos = apenasDigitos(texto);
        return clientes.stream().filter(c -> {
            Pessoa pessoa = c.getPessoa();
            if (semAcento(pessoa.getNome()).contains(buscaTexto)) {
                return true;
            }
            if (pessoa instanceof PessoaJuridica && semAcento(((PessoaJuridica) pessoa).getRazaoSocial()).contains(buscaTexto)) {
                return true;
            }
            return !buscaDigitos.isEmpty() && apenasDigitos(pessoa.getDocumento()).contains(buscaDigitos);
        }).collect(Collectors.toCollection(ArrayList::new));
    }

    public ArrayList<Pedido> pedidosComStatus(StatusPedido status) {
        return pedidos.stream().filter(p -> p.getStatusPedido() == status).collect(Collectors.toCollection(ArrayList::new));
    }

    public ArrayList<Veiculo> veiculosComManutencaoPendente() {
        return veiculos.stream()
                .filter(v -> v.getDataProximaManuntencao() != null && !v.getDataProximaManuntencao().isAfter(LocalDate.now()))
                .collect(Collectors.toCollection(ArrayList::new));
    }

    public ArrayList<Veiculo> veiculosDisponiveis(TipoDeVeiculo tipo) {
        return veiculos.stream()
                .filter(v -> v.getStatusVeiculo() == StatusVeiculo.DISPONIVEL && v.getTipoDeVeiculo() == tipo)
                .collect(Collectors.toCollection(ArrayList::new));
    }

    public ArrayList<Motorista> motoristasHabilitados(TipoDeVeiculo tipo) {
        return motoristas.stream()
                .filter(m -> m.getSituacao() == Situacao.ATIVO && m.getTipoDeVeiculosDisponiveis().contains(tipo)
                        && m.cnhValidaEm(LocalDate.now()))
                .collect(Collectors.toCollection(ArrayList::new));
    }

    public ArrayList<EventoDeRastreamento> rastrear(int numeroDoPedido) {
        Pedido pedido = buscarPedido(numeroDoPedido);
        if (pedido == null) {
            return recusar("Pedido não encontrado.");
        }
        ArrayList<EventoDeRastreamento> eventos = new ArrayList<>(pedido.getEventos());
        eventos.sort(Comparator.comparing(EventoDeRastreamento::getData).thenComparing(EventoDeRastreamento::getHora));
        return eventos;
    }

    // ---------- pedidos e coleta ----------

    public Pedido criarPedido(Cliente cliente, Endereco coleta, String contatoColeta, LocalDate dataColeta, Periodo periodo, String descricao, double valorDeclarado, Endereco entrega, String contatoDestino, TipoDeServico tipo, FormaDePagamento formaDePagamento) {
        if (cliente == null || !clientes.contains(cliente)) {
            return recusar("Cliente não cadastrado.");
        }
        if (coleta == null || entrega == null) {
            return recusar("Informe os endereços de coleta e de entrega.");
        }
        if (periodo == null || tipo == null || formaDePagamento == null) {
            return recusar("Período, tipo de serviço e forma de pagamento são obrigatórios.");
        }
        if (dataColeta == null || dataColeta.isBefore(LocalDate.now())) {
            return recusar("A data de coleta não pode estar no passado.");
        }
        if (valorDeclarado < 0) {
            return recusar("Valor declarado inválido.");
        }
        LocalDate prazo = dataColeta.plusDays(tipo == TipoDeServico.EXPRESSO ? 1 : tipo == TipoDeServico.AGENDADO ? 3 : 5);
        Pedido pedido = transacaoRetornando(() -> {
            Pedido novo = new Pedido(Conexao.proximoValor("numero_pedido"), LocalDate.now(), cliente, coleta, contatoColeta,
                    dataColeta, periodo, descricao, valorDeclarado, entrega, contatoDestino, prazo, tipo, formaDePagamento);
            pedidoDAO.insert(novo);
            return novo;
        });
        if (pedido != null) {
            pedidos.add(pedido);
        }
        return pedido;
    }

    public boolean adicionarItem(Pedido pedido, Item item) {
        if (!pedidoCadastrado(pedido)) {
            return false;
        }
        if (item == null || item.getPeso() <= 0 || item.getDimensao() <= 0) {
            return invalido("Item inválido: peso e dimensões (m³) devem ser maiores que zero.");
        }
        if (pedido.getStatusPedido() != StatusPedido.PENDENTE) {
            return invalido("Só é possível adicionar itens a pedidos pendentes.");
        }
        return transacao(() -> {
            pedido.adicionarItem(item);
            itemDAO.insert(pedido, item);
            pedidoDAO.update(pedido);
        });
    }

    public double calcularFrete(Pedido pedido, double distanciaKm, Regiao regiao) {
        if (!pedidoCadastrado(pedido)) {
            return -1;
        }
        String problema = null;
        if (pedido.getStatusPedido() != StatusPedido.PENDENTE) {
            problema = "O frete só pode ser calculado para pedidos pendentes.";
        } else if (distanciaKm <= 0 || regiao == null) {
            problema = "Informe uma distância maior que zero e a região de destino.";
        } else if (pedido.getPesoTotal() <= 0) {
            problema = "Adicione itens ao pedido antes de calcular o frete.";
        }
        Cliente cliente = pedido.getCliente();
        boolean contratado = cliente.getTipoCliente() == TipoCliente.CONTRATADO;
        TabelaPreco tabela = contratado && cliente.getTabelaDePreco() != null ? cliente.getTabelaDePreco() : tabelaPadrao;
        if (problema == null && tabela.getFatorPorTipoDeServico().get(pedido.getTipoDeServico()) == null) {
            problema = "Tipo de serviço não cadastrado.";
        } else if (problema == null && tabela.getFatorPorRegiao().get(regiao) == null) {
            problema = "Tipo de região não cadastrado.";
        }
        if (problema != null) {
            erro = problema;
            return -1;
        }
        double valor = tabela.calcularFrete(pedido.getPesoTotal(), distanciaKm, pedido.getTipoDeServico(), regiao, contratado);
        return transacao(() -> {
            pedido.setValorFrete(valor);
            pedidoDAO.update(pedido);
        }) ? valor : -1;
    }

    public boolean cancelarPedido(Pedido pedido) {
        if (!pedidoCadastrado(pedido)) {
            return false;
        }
        if (pedido.getStatusPedido() != StatusPedido.PENDENTE) {
            return invalido("Só é possível cancelar pedidos pendentes.");
        }
        return transacao(() -> {
            pedido.setStatusPedido(StatusPedido.CANCELADO);
            pedidoDAO.update(pedido);
        });
    }

    public ConhecimentoTransporte registrarColeta(Pedido pedido, String local, String notaFiscal, String destinatario, boolean seguroContratado, double valorSeguro) {
        if (!pedidoCadastrado(pedido)) {
            return null;
        }
        if (pedido.getStatusPedido() != StatusPedido.PENDENTE) {
            return recusar("A coleta só pode ser registrada para pedidos pendentes.");
        }
        if (pedido.getValorFrete() <= 0) {
            return recusar("Calcule o frete do pedido antes de registrar a coleta.");
        }
        if (vazio(local) || vazio(notaFiscal)) {
            return recusar("Informe o local da coleta e a nota fiscal.");
        }
        if (vazio(destinatario)) {
            return recusar("Informe o nome do destinatário.");
        }
        if (seguroContratado && valorSeguro <= 0) {
            return recusar("Informe o valor do seguro (maior que zero).");
        }
        double frete = pedido.getValorFrete();
        ConhecimentoTransporte conhecimento = transacaoRetornando(() -> {
            ConhecimentoTransporte novo = new ConhecimentoTransporte(Conexao.proximoValor("numero_conhecimento"),
                    LocalDate.now(), pedido.getCliente().getPessoa().getNome(), destinatario.trim(),
                    pedido.getDescricaoDaCarga(), (float) frete, (float) (frete * ALIQUOTA_IMPOSTOS),
                    seguroContratado, (float) (seguroContratado ? valorSeguro : 0), notaFiscal, pedido);
            conhecimentoDAO.insert(novo);
            aplicarEvento(pedido, TipoDeEvento.COLETA_REALIZADA, local, "Coleta realizada. Nota fiscal " + notaFiscal, null);
            return novo;
        });
        if (conhecimento != null) {
            conhecimentos.add(conhecimento);
        }
        return conhecimento;
    }

    // ---------- rotas ----------

    public Rota criarRota(LocalDate data, Veiculo veiculo, Motorista motorista) {
        if (data == null || data.isBefore(LocalDate.now())) {
            return recusar("A data da rota não pode estar no passado.");
        }
        if (veiculo == null || !veiculos.contains(veiculo)) {
            return recusar("Veículo não cadastrado.");
        }
        if (motorista == null || !motoristas.contains(motorista)) {
            return recusar("Motorista não cadastrado.");
        }
        if (veiculo.getStatusVeiculo() != StatusVeiculo.DISPONIVEL) {
            return recusar("O veículo não está disponível.");
        }
        if (motorista.getSituacao() != Situacao.ATIVO) {
            return recusar("O motorista não está ativo.");
        }
        if (!motorista.podeDirigir(veiculo)) {
            return recusar("O motorista não está habilitado para este tipo de veículo.");
        }
        if (!motorista.cnhValidaEm(data)) {
            return recusar("A CNH do motorista estará vencida na data da rota.");
        }
        boolean conflito = rotas.stream().anyMatch(r -> r.getData().equals(data) && r.getStatus() != StatusRota.CONCLUIDA
                && (r.getVeiculoAlocado() == veiculo || r.getMotoristaResponsavel() == motorista));
        if (conflito) {
            return recusar("Veículo ou motorista já alocado em outra rota nesta data.");
        }
        Rota rota = transacaoRetornando(() -> {
            Rota nova = new Rota(Conexao.proximoValor("numero_rota"), data, veiculo, motorista);
            rotaDAO.insert(nova);
            return nova;
        });
        if (rota != null) {
            rotas.add(rota);
        }
        return rota;
    }

    public boolean adicionarPedidoARota(Rota rota, Pedido pedido, LocalDateTime horarioPrevisto) {
        if (!rotaCadastrada(rota) || !pedidoCadastrado(pedido)) {
            return false;
        }
        if (horarioPrevisto == null) {
            return invalido("Informe o horário previsto de entrega.");
        }
        if (rota.getStatus() != StatusRota.PLANEJADA) {
            return invalido("Só é possível adicionar pedidos a rotas planejadas.");
        }
        if (pedido.getStatusPedido() != StatusPedido.COLETADO) {
            return invalido("Apenas pedidos já coletados entram em rotas de entrega.");
        }
        if (buscarParada(pedido) != null) {
            return invalido("O pedido já está em uma rota.");
        }
        double peso = pedido.getPesoTotal();
        double volume = pedido.getVolumeTotal();
        for (PedidoNaRota parada : rota.getPedidos()) {
            peso += parada.getPedido().getPesoTotal();
            volume += parada.getPedido().getVolumeTotal();
        }
        if (peso > rota.getVeiculoAlocado().getCapacidadeEmQuilos()) {
            return invalido("O peso total excede a capacidade do veículo.");
        }
        if (volume > rota.getVeiculoAlocado().getCapacidadeEmMetroCubicos() + 1e-6) {
            return invalido("O volume total excede a capacidade (m³) do veículo.");
        }
        return transacao(() -> pedidoNaRotaDAO.insert(rota, rota.adicionarPedido(pedido, horarioPrevisto)));
    }

    public boolean iniciarRota(Rota rota, double kmInicial) {
        if (!rotaCadastrada(rota)) {
            return false;
        }
        if (rota.getStatus() != StatusRota.PLANEJADA) {
            return invalido("Só é possível iniciar rotas planejadas.");
        }
        if (rota.getPedidos().isEmpty()) {
            return invalido("A rota não tem pedidos.");
        }
        Veiculo veiculo = rota.getVeiculoAlocado();
        if (veiculo.getStatusVeiculo() != StatusVeiculo.DISPONIVEL) {
            return invalido("O veículo não está disponível.");
        }
        if (kmInicial < veiculo.getQuilometragemAtual()) {
            return invalido("A quilometragem inicial não pode ser menor que a atual do veículo.");
        }
        return transacao(() -> {
            rota.setQuilometragemInicial(kmInicial);
            rota.setStatus(StatusRota.EM_ANDAMENTO);
            veiculo.setStatusVeiculo(StatusVeiculo.EM_ROTA);
            rotaDAO.update(rota);
            veiculoDAO.update(veiculo);
            for (PedidoNaRota parada : rota.getPedidos()) {
                aplicarEvento(parada.getPedido(), TipoDeEvento.SAIU_PARA_ENTREGA, BASE, "Saiu para entrega na rota " + rota.getNumero(), null);
            }
        });
    }

    public boolean concluirRota(Rota rota, double kmFinal) {
        if (!rotaCadastrada(rota)) {
            return false;
        }
        if (rota.getStatus() != StatusRota.EM_ANDAMENTO) {
            return invalido("Só é possível concluir rotas em andamento.");
        }
        if (kmFinal < rota.getQuilometragemInicial()) {
            return invalido("A quilometragem final não pode ser menor que a inicial.");
        }
        Veiculo veiculo = rota.getVeiculoAlocado();
        return transacao(() -> {
            rota.setQuilometragemFinal(kmFinal);
            rota.setStatus(StatusRota.CONCLUIDA);
            veiculo.setQuilometragemAtual(kmFinal);
            veiculo.setStatusVeiculo(StatusVeiculo.DISPONIVEL);
            rotaDAO.update(rota);
            veiculoDAO.update(veiculo);
        });
    }

    public boolean registrarDespesa(Rota rota, LocalDate data, TipoDeDespesa tipo, double valor, String comprovante) {
        if (!rotaCadastrada(rota)) {
            return false;
        }
        if (data == null || tipo == null) {
            return invalido("Informe a data e o tipo da despesa.");
        }
        if (valor <= 0) {
            return invalido("O valor da despesa deve ser maior que zero.");
        }
        if (rota.getStatus() == StatusRota.PLANEJADA) {
            return invalido("A rota ainda não foi iniciada.");
        }
        Despesa despesa = new Despesa(data, tipo, valor, comprovante);
        return transacao(() -> {
            rota.adicionarDespesa(despesa);
            despesaDAO.insert(rota, despesa);
        });
    }

    // ---------- rastreamento e entrega ----------

    public boolean registrarEvento(Pedido pedido, TipoDeEvento tipo, String local, String descricao, String foto) {
        if (!pedidoCadastrado(pedido)) {
            return false;
        }
        if (tipo == null || vazio(local)) {
            return invalido("Informe o tipo do evento e a localização.");
        }
        if (finalizado(pedido)) {
            return invalido("O pedido já foi finalizado.");
        }
        return transacao(() -> aplicarEvento(pedido, tipo, local, descricao, foto));
    }

    public boolean registrarEntrega(Pedido pedido, String nome, String documento, String parentesco, String assinatura) {
        if (!pedidoCadastrado(pedido)) {
            return false;
        }
        if (pedido.getStatusPedido() != StatusPedido.EM_TRANSITO) {
            return invalido("Só é possível entregar pedidos em trânsito.");
        }
        if (vazio(nome) || vazio(documento)) {
            return invalido("Informe o nome e o documento de quem recebeu.");
        }
        if (vazio(assinatura)) {
            return invalido("Informe a assinatura ou a foto do comprovante.");
        }
        LocalDateTime agora = LocalDateTime.now();
        Entrega entrega = new Entrega(nome, documento, parentesco, agora.toLocalDate(), agora.toLocalTime(), assinatura);
        return transacao(() -> {
            pedido.setEntrega(entrega);
            entregaDAO.insert(pedido, entrega);
            Rota rota = buscarRotaDoPedido(pedido);
            PedidoNaRota parada = buscarParada(pedido);
            if (parada != null) {
                parada.setHorarioRealDeEntrega(agora);
                pedidoNaRotaDAO.update(rota, parada);
            }
            Endereco destino = pedido.getEnderecoDeEntrega();
            String local = destino == null ? "Endereço de entrega"
                    : destino.getRua() + ", " + destino.getNumeroDoLocal() + " - " + destino.getCidade() + "/" + destino.getEstado();
            aplicarEvento(pedido, TipoDeEvento.ENTREGUE, local, "Entregue a " + nome, assinatura);
        });
    }

    public boolean registrarFalhaNaEntrega(Pedido pedido, String motivo, boolean novaTentativa) {
        if (!pedidoCadastrado(pedido)) {
            return false;
        }
        if (pedido.getStatusPedido() != StatusPedido.EM_TRANSITO) {
            return invalido("Só é possível registrar falha em pedidos em trânsito.");
        }
        if (vazio(motivo)) {
            return invalido("Informe o motivo da falha.");
        }
        FalhaNaEntrega falha = new FalhaNaEntrega(motivo, novaTentativa);
        return transacao(() -> {
            pedido.adicionarFalha(falha);
            falhaNaEntregaDAO.insert(pedido, falha);
            if (!novaTentativa) {
                pedido.setStatusPedido(StatusPedido.CANCELADO);
            }
            pedidoDAO.update(pedido);
        });
    }


    public boolean enviarParaManutencao(Veiculo veiculo) {
        if (veiculo == null || !veiculos.contains(veiculo)) {
            return invalido("Veículo não cadastrado.");
        }
        if (veiculo.getStatusVeiculo() == StatusVeiculo.EM_ROTA) {
            return invalido("O veículo está em rota.");
        }
        if (veiculo.getStatusVeiculo() == StatusVeiculo.EM_MANUTENCAO) {
            return invalido("O veículo já está em manutenção.");
        }
        return transacao(() -> {
            veiculo.setStatusVeiculo(StatusVeiculo.EM_MANUTENCAO);
            veiculoDAO.update(veiculo);
        });
    }

    public boolean registrarManutencao(Veiculo veiculo, TipoDeManutencao tipo, String servico, String pecas, String oficina, double valor, LocalDate proximaManutencao) {
        if (veiculo == null || !veiculos.contains(veiculo)) {
            return invalido("Veículo não cadastrado.");
        }
        if (tipo == null || vazio(servico) || vazio(oficina)) {
            return invalido("Informe o tipo, a descrição do serviço e a oficina.");
        }
        if (valor < 0) {
            return invalido("Valor inválido.");
        }
        if (veiculo.getStatusVeiculo() == StatusVeiculo.EM_ROTA) {
            return invalido("O veículo está em rota.");
        }
        Manutencao manutencao = new Manutencao(LocalDate.now(), tipo, veiculo.getQuilometragemAtual(),
                servico, pecas, oficina, valor, proximaManutencao);
        return transacao(() -> {
            veiculo.getManutencoes().add(manutencao);
            if (proximaManutencao != null) {
                veiculo.setDataProximaManuntencao(proximaManutencao);
            }
            if (veiculo.getStatusVeiculo() == StatusVeiculo.EM_MANUTENCAO) {
                veiculo.setStatusVeiculo(StatusVeiculo.DISPONIVEL);
            }
            manutencaoDAO.insert(veiculo, manutencao);
            veiculoDAO.update(veiculo);
        });
    }


    public ArrayList<Cliente> getClientes() {
        return clientes;
    }

    public ArrayList<Veiculo> getVeiculos() {
        return veiculos;
    }

    public ArrayList<Motorista> getMotoristas() {
        return motoristas;
    }

    public ArrayList<Pedido> getPedidos() {
        return pedidos;
    }

    public ArrayList<Rota> getRotas() {
        return rotas;
    }

    public TabelaPreco getTabelaPadrao() {
        return tabelaPadrao;
    }

    // ---------- auxiliares ----------

    private void aplicarEvento(Pedido pedido, TipoDeEvento tipo, String local, String descricao, String foto) throws InsertException, UpdateException {
        if (finalizado(pedido)) {
            return;
        }
        EventoDeRastreamento evento = new EventoDeRastreamento(LocalDate.now(), LocalTime.now(), tipo, local, descricao, foto);
        pedido.adicionarEvento(evento);
        StatusPedido novo = pedido.getStatusPedido();
        switch (tipo) {
            case COLETA_REALIZADA:
                novo = StatusPedido.COLETADO;
                break;
            case CARGA_EM_TRANSITO:
            case SAIU_PARA_ENTREGA:
                novo = StatusPedido.EM_TRANSITO;
                break;
            case ENTREGUE:
                novo = StatusPedido.ENTREGUE;
                break;
            default:
                break;
        }
        if (novo.ordinal() > pedido.getStatusPedido().ordinal()) {
            pedido.setStatusPedido(novo);
        }
        eventoDAO.insert(pedido, evento);
        pedidoDAO.update(pedido);
    }

    private boolean finalizado(Pedido pedido) {
        return pedido.getStatusPedido() == StatusPedido.CANCELADO || pedido.getStatusPedido() == StatusPedido.ENTREGUE;
    }

    private Rota buscarRotaDoPedido(Pedido pedido) {
        return rotas.stream().filter(r -> r.getPedidos().stream().anyMatch(p -> p.getPedido() == pedido)).findFirst().orElse(null);
    }

    private PedidoNaRota buscarParada(Pedido pedido) {
        Rota rota = buscarRotaDoPedido(pedido);
        return rota == null ? null : rota.getPedidos().stream().filter(p -> p.getPedido() == pedido).findFirst().orElse(null);
    }

    private boolean pedidoCadastrado(Pedido pedido) {
        return (pedido != null && pedidos.contains(pedido)) || invalido("Pedido não cadastrado.");
    }

    private boolean rotaCadastrada(Rota rota) {
        return (rota != null && rotas.contains(rota)) || invalido("Rota não cadastrada.");
    }

    private boolean vazio(String texto) {
        return texto == null || texto.trim().isEmpty();
    }

    private String apenasDigitos(String texto) {
        return texto == null ? "" : texto.replaceAll("\\D", "");
    }

    private String semAcento(String texto) {
        return texto == null ? "" : Normalizer.normalize(texto, Normalizer.Form.NFD).replaceAll("\\p{M}", "").toLowerCase();
    }
}
