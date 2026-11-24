
package simulacao;

import java.util.ArrayList;
import java.util.List;

import escalonador.Escalonador;
import gerenciador.GerenciadorProcessos;
import modelo.Processo;

public class MotorSimulacao {

    private static final int QUANTUM = 4;

    private GerenciadorProcessos gerenciador;
    private Escalonador escalonador;

    private Nucleo nucleo1;
    private Nucleo nucleo2;
   
    private int relogio;
    private boolean geradorFinalizado;

    public MotorSimulacao(int limiteAdmissao) {

        gerenciador = new GerenciadorProcessos(limiteAdmissao);
        escalonador = new Escalonador();

        nucleo1 = new Nucleo(1, QUANTUM);
        nucleo2 = new Nucleo(2, QUANTUM);

        relogio = 0;
        geradorFinalizado = false;
    }

    public void adicionarProcesso(Processo processo) {
        gerenciador.adicionarProcesso(processo);
    }

    public void finalizarGerador() {
        geradorFinalizado = true;
    }

    public void avancarTempo() {

        // Admite os processos que já chegaram.
        gerenciador.admitirProcessos(relogio);

        // Distribui processos disponíveis entre os núcleos.
        distribuirProcessos();

        // Executa os dois núcleos.
        executarNucleo(nucleo1);
        executarNucleo(nucleo2);

        // Avança o relógio da simulação.
        relogio++;

        // Admite novos processos no próximo instante.
        gerenciador.admitirProcessos(relogio);
    }

    private void distribuirProcessos() {

        List<Processo> prontos = gerenciador.getFilaProntos();

        if (nucleo1.estaLivre()) {
            Processo processo = escalonador.selecionarProcesso(prontos);

            if (processo != null) {
                nucleo1.atribuirProcesso(processo, relogio);
            }
        }

        if (nucleo2.estaLivre()) {
            Processo processo = escalonador.selecionarProcesso(prontos);

            if (processo != null) {
                nucleo2.atribuirProcesso(processo, relogio);
            }
        }
    }

    private void executarNucleo(Nucleo nucleo) {

        Processo processo = nucleo.executar(relogio);

        if (processo == null) {
            return;
        }

        if (processo.terminou()) {
            gerenciador.concluirProcesso(processo);
        } else {
            gerenciador.getFilaProntos().add(processo);
        }
    }

    public boolean simulacaoFinalizada() {

        return geradorFinalizado
                && gerenciador.getTotalNaFilaExterna() == 0
                && gerenciador.getTotalProntos() == 0
                && nucleo1.estaLivre()
                && nucleo2.estaLivre();
    }

    public int getRelogio() {
        return relogio;
    }

    public GerenciadorProcessos getGerenciador() {
        return gerenciador;
    }

    public Nucleo getNucleo1() {
        return nucleo1;
    }

    public Nucleo getNucleo2() {
        return nucleo2;
    }

    public boolean isGeradorFinalizado() {
        return geradorFinalizado;
    }
}
