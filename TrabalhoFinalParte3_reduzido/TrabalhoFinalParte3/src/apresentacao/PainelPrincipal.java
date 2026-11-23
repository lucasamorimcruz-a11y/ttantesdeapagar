package apresentacao;

import negocio.Sistema;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class PainelPrincipal extends JTabbedPane {
    private final List<Runnable> atualizadores = new ArrayList<>();

    public PainelPrincipal(Sistema sistema) {
        PainelClientes clientes = new PainelClientes(sistema);
        PainelMotoristas motoristas = new PainelMotoristas(sistema);
        PainelVeiculos veiculos = new PainelVeiculos(sistema);
        PainelTabelaPadrao tabelaPadrao = new PainelTabelaPadrao(sistema);
        PainelPedidos pedidos = new PainelPedidos(sistema);
        PainelColeta coleta = new PainelColeta(sistema);
        PainelRotas rotas = new PainelRotas(sistema);
        PainelEntregas entregas = new PainelEntregas(sistema);
        PainelRastreamento rastreamento = new PainelRastreamento(sistema);

        adicionarAba("Clientes", clientes, clientes::atualizar);
        adicionarAba("Motoristas", motoristas, motoristas::atualizar);
        adicionarAba("Veículos", veiculos, veiculos::atualizar);
        adicionarAba("Tabela de preços", tabelaPadrao, tabelaPadrao::atualizar);
        adicionarAba("Pedidos", pedidos, pedidos::atualizar);
        adicionarAba("Coleta", coleta, coleta::atualizar);
        adicionarAba("Rotas", rotas, rotas::atualizar);
        adicionarAba("Entregas", entregas, entregas::atualizar);
        adicionarAba("Rastreamento", rastreamento, rastreamento::atualizar);

        addChangeListener(e -> atualizadores.forEach(Runnable::run));
    }

    private void adicionarAba(String titulo, JComponent painel, Runnable atualizador) {
        addTab(titulo, new JScrollPane(new AbaRolavel(painel)));
        atualizadores.add(atualizador);
    }

    private static class AbaRolavel extends JPanel implements Scrollable {

        AbaRolavel(JComponent conteudo) {
            super(new BorderLayout());
            add(conteudo, BorderLayout.CENTER);
        }

        @Override
        public Dimension getPreferredScrollableViewportSize() {
            return getPreferredSize();
        }

        @Override
        public int getScrollableUnitIncrement(Rectangle area, int orientacao, int direcao) {
            return 16;
        }

        @Override
        public int getScrollableBlockIncrement(Rectangle area, int orientacao, int direcao) {
            if (orientacao == SwingConstants.VERTICAL) {
                return area.height;
            }
            return area.width;
        }

        @Override
        public boolean getScrollableTracksViewportWidth() {
            return true;
        }

        @Override
        public boolean getScrollableTracksViewportHeight() {
            if (getParent() instanceof JViewport) {
                JViewport viewport = (JViewport) getParent();
                return viewport.getHeight() > getPreferredSize().height;
            }
            return false;
        }
    }
}
