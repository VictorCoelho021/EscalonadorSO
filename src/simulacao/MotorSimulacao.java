package simulacao;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import escalonador.Escalonador;
import gerenciador.GerenciadorProcessos;
import geradorProcessos.GeradorProcessos;
import metricas.Metricas;
import modelo.Processo;

public class MotorSimulacao {
    public static final int QUANTUM = 4;
    public static final int DURACAO_GERACAO_PADRAO = 100;

    private final GerenciadorProcessos gerenciador;
    private final Escalonador escalonador;
    private final GeradorProcessos gerador;
    private final Metricas metricas = new Metricas();
    private final Nucleo nucleo1;
    private final Nucleo nucleo2;
    private final List<String> linhaTempoCPU1 = new ArrayList<>();
    private final List<String> linhaTempoCPU2 = new ArrayList<>();

    private final int duracaoGeracao;
    private int relogio;
    private boolean geradorFinalizado;

    public MotorSimulacao(int limiteAdmissao) {
        this(limiteAdmissao, "moderate", 20261107L, DURACAO_GERACAO_PADRAO);
    }

    public MotorSimulacao(int limiteAdmissao, String perfil, long semente, int duracaoGeracao) {
        gerenciador = new GerenciadorProcessos(limiteAdmissao);
        escalonador = new Escalonador();
        this.duracaoGeracao = duracaoGeracao;
        gerador = new GeradorProcessos(duracaoGeracao, 2, 12, 1, 5, perfil, semente);
        nucleo1 = new Nucleo(1, QUANTUM);
        nucleo2 = new Nucleo(2, QUANTUM);
    }

    private void gerarProcessos() {
        if (geradorFinalizado) return;

        for (GeradorProcessos.Process gerado : gerador.generateAt(relogio)) {
            int id = Integer.parseInt(gerado.id.substring(1));
            Processo processo = new Processo(id, gerado.arrivalTime,
                    gerado.executionTime, gerado.priority);
            gerenciador.adicionarProcesso(processo);
            metricas.registrarGeracao();
        }

        if (relogio >= duracaoGeracao - 1) {
            // O gerador deixa de produzir após a duração configurada.
            geradorFinalizado = true;
        }
    }

    public void avancarTempo() {
        if (simulacaoFinalizada()) return;

        gerarProcessos();
        int admitidosAntes = gerenciador.getTotalAdmitidos();
        gerenciador.admitirProcessos(relogio);
        int novasAdmissoes = gerenciador.getTotalAdmitidos() - admitidosAntes;
        for (int i = 0; i < novasAdmissoes; i++) metricas.registrarAdmissao();

        distribuirProcessos();

        String cpu1 = nucleo1.estaLivre() ? "—" : "P" + nucleo1.getProcessoAtual().getId();
        String cpu2 = nucleo2.estaLivre() ? "—" : "P" + nucleo2.getProcessoAtual().getId();
        linhaTempoCPU1.add(cpu1);
        linhaTempoCPU2.add(cpu2);

        executarNucleo(nucleo1);
        executarNucleo(nucleo2);
        relogio++;
    }

    private void distribuirProcessos() {
        if (nucleo1.estaLivre()) {
            Processo p = escalonador.selecionarProcesso(gerenciador.getFilaProntos());
            if (p != null) nucleo1.atribuirProcesso(p, relogio);
        }
        if (nucleo2.estaLivre()) {
            Processo p = escalonador.selecionarProcesso(gerenciador.getFilaProntos());
            if (p != null) nucleo2.atribuirProcesso(p, relogio);
        }
    }

    private void executarNucleo(Nucleo nucleo) {
        Processo devolvido = nucleo.executar(relogio);
        if (devolvido == null) return;
        if (devolvido.terminou()) {
            gerenciador.concluirProcesso(devolvido);
            metricas.registrarConclusao();
        } else {
            gerenciador.getFilaProntos().add(devolvido);
        }
    }

    public boolean simulacaoFinalizada() {
        return geradorFinalizado
                && gerenciador.getTotalNaFilaExterna() == 0
                && gerenciador.getTotalProntos() == 0
                && nucleo1.estaLivre() && nucleo2.estaLivre();
    }

    public int getRelogio() { return relogio; }
    public GerenciadorProcessos getGerenciador() { return gerenciador; }
    public Nucleo getNucleo1() { return nucleo1; }
    public Nucleo getNucleo2() { return nucleo2; }
    public Metricas getMetricas() { return metricas; }
    public boolean isGeradorFinalizado() { return geradorFinalizado; }
    public int getTempoTotalFinalizacao() { return simulacaoFinalizada() ? relogio : 0; }
    public List<String> getLinhaTempoCPU1() { return Collections.unmodifiableList(linhaTempoCPU1); }
    public List<String> getLinhaTempoCPU2() { return Collections.unmodifiableList(linhaTempoCPU2); }
}
