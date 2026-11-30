package simulacao;

import modelo.Processo;

public class Nucleo {
    private final int id;
    private Processo processoAtual;
    private final int tempoQuantum;
    private int quantumRestante;
    private int tempoOcupado;

    public Nucleo(int id, int tempoQuantum) {
        this.id = id;
        this.tempoQuantum = tempoQuantum;
        this.quantumRestante = tempoQuantum;
    }

    public boolean estaLivre() { return processoAtual == null; }

    public void atribuirProcesso(Processo processo, int tempoAtual) {
        if (processoAtual != null) throw new IllegalStateException("Núcleo já está ocupado.");
        processoAtual = processo;
        quantumRestante = tempoQuantum;
        if (processo != null) processo.registrarInicio(tempoAtual);
    }

    /** Executa uma unidade de tempo. Retorna o processo se concluiu ou esgotou o quantum. */
    public Processo executar(int tempoAtual) {
        if (processoAtual == null) return null;
        processoAtual.executar();
        quantumRestante--;
        tempoOcupado++;

        if (processoAtual.terminou()) {
            Processo finalizado = processoAtual;
            finalizado.registrarConclusao(tempoAtual + 1);
            liberar();
            return finalizado;
        }
        if (quantumRestante == 0) {
            Processo interrompido = processoAtual;
            liberar();
            return interrompido;
        }
        return null;
    }

    private void liberar() {
        processoAtual = null;
        quantumRestante = tempoQuantum;
    }

    public int getId() { return id; }
    public Processo getProcessoAtual() { return processoAtual; }
    public int getQuantumRestante() { return quantumRestante; }
    public int getTempoOcupado() { return tempoOcupado; }
    public int getTempoQuantum() { return tempoQuantum; }
}
