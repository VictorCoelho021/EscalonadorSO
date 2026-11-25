
package simulacao;

import escalonador.Escalonador;
import gerenciador.GerenciadorProcessos;
import geradorProcessos.GeradorProcessos;
import modelo.Processo;

public class MotorSimulacao {

    private static final int QUANTUM = 4;
    private static final int DURACAO_GERACAO = 100;

    private GerenciadorProcessos gerenciador;
    private Escalonador escalonador;
    private GeradorProcessos gerador;

    private Nucleo nucleo1;
    private Nucleo nucleo2;

    private int relogio;
    private boolean geradorFinalizado;

    public MotorSimulacao(int limiteAdmissao) {

        gerenciador = new GerenciadorProcessos(limiteAdmissao);
        escalonador = new Escalonador();

        gerador = new GeradorProcessos(
            DURACAO_GERACAO,
            2, 12,
            1, 5,
            "moderate",
            20261107
        );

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

    private void gerarProcessos() {

        if (geradorFinalizado) {
            return;
        }

        for (GeradorProcessos.Process processoGerado :
                gerador.generateAt(relogio)) {

            int id = Integer.parseInt(
                processoGerado.id.substring(1)
            );

            Processo processo = new Processo(
                id,
                processoGerado.arrivalTime,
                processoGerado.executionTime,
                processoGerado.priority
            );

            gerenciador.adicionarProcesso(processo);
        }

        if (relogio >= DURACAO_GERACAO - 1) {
            geradorFinalizado = true;
        }
    }

    public void avancarTempo() {

        gerarProcessos();

        gerenciador.admitirProcessos(relogio);

        distribuirProcessos();

        executarNucleo(nucleo1);
        executarNucleo(nucleo2);

        relogio++;
    }

    private void distribuirProcessos() {

        if (nucleo1.estaLivre()) {

            Processo processo =
                escalonador.selecionarProcesso(
                    gerenciador.getFilaProntos()
                );

            if (processo != null) {
                nucleo1.atribuirProcesso(processo, relogio);
            }
        }

        if (nucleo2.estaLivre()) {

            Processo processo =
                escalonador.selecionarProcesso(
                    gerenciador.getFilaProntos()
                );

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
