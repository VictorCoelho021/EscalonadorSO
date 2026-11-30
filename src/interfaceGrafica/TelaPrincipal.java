package interfaceGrafica;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.Timer;

import modelo.Processo;
import simulacao.MotorSimulacao;

public class TelaPrincipal extends JFrame {
    private MotorSimulacao motor;

    private JLabel lblRelogio, lblCPU1, lblCPU2, lblMetricas;
    private JTextArea areaExterna, areaProntos, areaConcluidos, areaLinhaCPU1, areaLinhaCPU2;
    private JButton btnIniciar, btnAvancar;
    private JComboBox<String> comboPerfil;
    private JTextField campoSemente, campoLimite;
    private Timer timer;

    public TelaPrincipal() {
        setTitle("Simulador de Escalonamento de Processos");
        setSize(1150, 850);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        criarInterface();
        motor = criarMotor();
        timer = new Timer(500, e -> avancarUmInstante());
        atualizarTela();
    }

    private void criarInterface() {
        setLayout(new BorderLayout(8, 8));

        JPanel configuracao = new JPanel(new GridLayout(2, 4, 6, 4));
        configuracao.setBorder(BorderFactory.createTitledBorder("Configuração da simulação"));
        comboPerfil = new JComboBox<>(new String[] {"light", "moderate", "heavy", "burst"});
        comboPerfil.setSelectedItem("moderate");
        campoSemente = new JTextField("20261107");
        campoLimite = new JTextField("3");
        btnIniciar = new JButton("Iniciar / Reiniciar");
        btnAvancar = new JButton("Avançar 1 unidade");
        configuracao.add(new JLabel("Perfil de demanda"));
        configuracao.add(new JLabel("Semente aleatória"));
        configuracao.add(new JLabel("Limite de admitidos"));
        configuracao.add(new JLabel("Ações"));
        configuracao.add(comboPerfil);
        configuracao.add(campoSemente);
        configuracao.add(campoLimite);
        JPanel botoes = new JPanel();
        botoes.add(btnIniciar);
        botoes.add(btnAvancar);
        configuracao.add(botoes);
        add(configuracao, BorderLayout.NORTH);

        JPanel centro = new JPanel(new BorderLayout(5, 5));
        JPanel estado = new JPanel(new GridLayout(1, 3));
        lblRelogio = new JLabel("Relógio: 0");
        lblCPU1 = new JLabel("CPU 1: Livre");
        lblCPU2 = new JLabel("CPU 2: Livre");
        estado.add(lblRelogio);
        estado.add(lblCPU1);
        estado.add(lblCPU2);
        centro.add(estado, BorderLayout.NORTH);

        JPanel filas = new JPanel(new GridLayout(1, 3, 5, 5));
        areaExterna = novaArea();
        areaProntos = novaArea();
        areaConcluidos = novaArea();
        filas.add(criarPainel("Fila externa de admissão", areaExterna));
        filas.add(criarPainel("Fila interna de prontos", areaProntos));
        filas.add(criarPainel("Processos finalizados", areaConcluidos));

        JPanel linhaTempo = new JPanel(new GridLayout(1, 2, 5, 5));
        areaLinhaCPU1 = novaArea();
        areaLinhaCPU2 = novaArea();
        linhaTempo.add(criarPainel("Linha do tempo — CPU 1", areaLinhaCPU1));
        linhaTempo.add(criarPainel("Linha do tempo — CPU 2", areaLinhaCPU2));

        JPanel inferior = new JPanel(new BorderLayout(5, 5));
        lblMetricas = new JLabel();
        lblMetricas.setBorder(BorderFactory.createTitledBorder("Indicadores de desempenho"));
        inferior.add(lblMetricas, BorderLayout.NORTH);
        inferior.add(linhaTempo, BorderLayout.CENTER);

        centro.add(filas, BorderLayout.CENTER);
        centro.add(inferior, BorderLayout.SOUTH);
        add(centro, BorderLayout.CENTER);

        btnIniciar.addActionListener(e -> iniciarSimulacao());
        btnAvancar.addActionListener(e -> avancarUmInstante());
    }

    private JTextArea novaArea() {
        JTextArea area = new JTextArea();
        area.setEditable(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        return area;
    }

    private JPanel criarPainel(String titulo, JTextArea area) {
        JPanel painel = new JPanel(new BorderLayout());
        painel.setBorder(BorderFactory.createTitledBorder(titulo));
        painel.add(new JScrollPane(area), BorderLayout.CENTER);
        return painel;
    }

    private MotorSimulacao criarMotor() {
        try {
            int limite = Integer.parseInt(campoLimite.getText().trim());
            long semente = Long.parseLong(campoSemente.getText().trim());
            if (limite < 1) throw new NumberFormatException();
            String perfil = (String) comboPerfil.getSelectedItem();
            return new MotorSimulacao(limite, perfil, semente,
                    MotorSimulacao.DURACAO_GERACAO_PADRAO);
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Informe limite e semente válidos.");
        }
    }

    private void iniciarSimulacao() {
        if (timer.isRunning()) timer.stop();
        try {
            motor = criarMotor();
            atualizarTela();
            timer.start();
        } catch (IllegalArgumentException ex) {
            javax.swing.JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Configuração inválida", javax.swing.JOptionPane.ERROR_MESSAGE);
        }
    }

    private void avancarUmInstante() {
        if (!motor.simulacaoFinalizada()) motor.avancarTempo();
        atualizarTela();
        if (motor.simulacaoFinalizada() && timer.isRunning()) timer.stop();
    }

    private void atualizarTela() {
        lblRelogio.setText("Relógio: " + motor.getRelogio());
        lblCPU1.setText(formatarCPU("CPU 1", motor.getNucleo1()));
        lblCPU2.setText(formatarCPU("CPU 2", motor.getNucleo2()));

        areaExterna.setText(formatarLista(motor.getGerenciador().getFilaExterna()));
        areaProntos.setText(formatarLista(motor.getGerenciador().getFilaProntos()));
        areaConcluidos.setText(formatarLista(motor.getGerenciador().getProcessosConcluidos()));
        areaLinhaCPU1.setText(formatarLinhaTempo(motor.getLinhaTempoCPU1()));
        areaLinhaCPU2.setText(formatarLinhaTempo(motor.getLinhaTempoCPU2()));

        atualizarMetricas();
    }

    private String formatarCPU(String nome, simulacao.Nucleo nucleo) {
        Processo p = nucleo.getProcessoAtual();
        return p == null ? nome + ": Livre"
                : nome + ": P" + p.getId() + " | restante: " + p.getTempoRestante()
                + " | quantum: " + nucleo.getQuantumRestante();
    }

    private String formatarLista(List<Processo> processos) {
        if (processos.isEmpty()) return "(vazia)";
        StringBuilder texto = new StringBuilder();
        for (Processo processo : processos) texto.append(processo).append("\n");
        return texto.toString();
    }

    private String formatarLinhaTempo(List<String> linha) {
        if (linha.isEmpty()) return "Aguardando execução...";
        StringBuilder texto = new StringBuilder();
        for (int i = 0; i < linha.size(); i++) {
            texto.append(i).append(": ").append(linha.get(i)).append("    ");
            if ((i + 1) % 8 == 0) texto.append("\n");
        }
        return texto.toString();
    }

    private void atualizarMetricas() {
        metricas.Metricas m = motor.getMetricas();
        List<Processo> concluidos = motor.getGerenciador().getProcessosConcluidos();
        String texto = String.format(
                "<html>Gerados: %d &nbsp; Admitidos (total): %d &nbsp; Concluídos: %d"
                + " &nbsp; Aguardando admissão: %d<br>"
                + "Espera média: %.2f &nbsp; Retorno médio: %.2f"
                + " &nbsp; Utilização CPU 1: %.2f%% &nbsp; CPU 2: %.2f%%<br>"
                + "Tempo total para finalizar: %s</html>",
                m.getTotalGerados(), m.getTotalAdmitidos(), m.getTotalConcluidos(),
                motor.getGerenciador().getTotalNaFilaExterna(),
                m.calcularTempoMedioEspera(concluidos),
                m.calcularTempoMedioRetorno(concluidos),
                m.calcularUtilizacao(motor.getNucleo1(), motor.getRelogio()),
                m.calcularUtilizacao(motor.getNucleo2(), motor.getRelogio()),
                motor.simulacaoFinalizada() ? motor.getTempoTotalFinalizacao() + " unidades"
                        : "simulação em andamento");
        lblMetricas.setText(texto);
    }
}
