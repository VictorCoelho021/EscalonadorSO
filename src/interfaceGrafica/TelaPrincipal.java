
package interfaceGrafica;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.util.List;
import modelo.Processo;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.Timer;

import modelo.Processo;
import simulacao.MotorSimulacao;

public class TelaPrincipal extends JFrame {

    private MotorSimulacao motor;

    private JLabel lblRelogio;
    private JLabel lblCPU1;
    private JLabel lblCPU2;

    private JTextArea areaExterna;
    private JTextArea areaProntos;
    private JTextArea areaConcluidos;

    private JButton btnIniciar;
    private JButton btnAvancar;

    private Timer timer;

    public TelaPrincipal() {

        motor = new MotorSimulacao(10);

        // Processos temporários para testar o simulador
        motor.adicionarProcesso(new Processo(1, 0, 8, 2));
        motor.adicionarProcesso(new Processo(2, 0, 5, 1));
        motor.adicionarProcesso(new Processo(3, 2, 6, 3));
        motor.adicionarProcesso(new Processo(4, 3, 4, 1));
        motor.adicionarProcesso(new Processo(5, 5, 7, 2));

        motor.finalizarGerador();

        setTitle("Simulador de Escalonamento de Processos");
        setSize(900, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        criarInterface();

        timer = new Timer(1000, e -> atualizarTela());
    }

    private void criarInterface() {

        setLayout(new BorderLayout());

        JPanel painelSuperior = new JPanel(new GridLayout(1, 3));

        lblRelogio = new JLabel("Relógio: 0");
        lblCPU1 = new JLabel("CPU 1: Livre");
        lblCPU2 = new JLabel("CPU 2: Livre");

        painelSuperior.add(lblRelogio);
        painelSuperior.add(lblCPU1);
        painelSuperior.add(lblCPU2);

        add(painelSuperior, BorderLayout.NORTH);

        JPanel painelFilas = new JPanel(new GridLayout(1, 3));

        areaExterna = new JTextArea();
        areaProntos = new JTextArea();
        areaConcluidos = new JTextArea();

        areaExterna.setEditable(false);
        areaProntos.setEditable(false);
        areaConcluidos.setEditable(false);

        painelFilas.add(criarPainel("Fila Externa", areaExterna));
        painelFilas.add(criarPainel("Fila de Prontos", areaProntos));
        painelFilas.add(criarPainel("Concluídos", areaConcluidos));

        add(painelFilas, BorderLayout.CENTER);

        JPanel painelBotoes = new JPanel();

        btnIniciar = new JButton("Iniciar");
        btnAvancar = new JButton("Avançar");

        btnIniciar.addActionListener(e -> iniciarSimulacao());

        btnAvancar.addActionListener(e -> avancarSimulacao());

        painelBotoes.add(btnIniciar);
        painelBotoes.add(btnAvancar);

        add(painelBotoes, BorderLayout.SOUTH);
    }

    private JPanel criarPainel(String titulo, JTextArea area) {

        JPanel painel = new JPanel(new BorderLayout());

        painel.add(new JLabel(titulo), BorderLayout.NORTH);
        painel.add(new JScrollPane(area), BorderLayout.CENTER);

        return painel;
    }

    private void iniciarSimulacao() {

        if (motor.simulacaoFinalizada() || timer.isRunning()) {
            return;
        }

        timer.start();
        btnIniciar.setEnabled(false);
    }

    private void avancarSimulacao() {

        if (!motor.simulacaoFinalizada()) {
            motor.avancarTempo();
            atualizarTela();
        }
    }

    private void atualizarTela() {

        motor.avancarTempo();

        lblRelogio.setText("Relógio: " + motor.getRelogio());

        if (motor.getNucleo1().estaLivre()) {
            lblCPU1.setText("CPU 1: Livre");
        } else {
            lblCPU1.setText("CPU 1: " +
                    motor.getNucleo1().getProcessoAtual().getId());
        }

        if (motor.getNucleo2().estaLivre()) {
            lblCPU2.setText("CPU 2: Livre");
        } else {
            lblCPU2.setText("CPU 2: " +
                    motor.getNucleo2().getProcessoAtual().getId());
        }

        areaExterna.setText(
                formatarLista(motor.getGerenciador().getFilaExterna()));

        areaProntos.setText(
                formatarLista(motor.getGerenciador().getFilaProntos()));

        areaConcluidos.setText(
                formatarLista(motor.getGerenciador().getProcessosConcluidos()));

        if (motor.simulacaoFinalizada()) {
            timer.stop();
            btnIniciar.setEnabled(true);
        }
    }

    private String formatarLista(List<Processo> processos) {

        StringBuilder texto = new StringBuilder();

        for (Processo processo : processos) {
            texto.append(processo).append("\n");
        }

        return texto.toString();
    }
}
