package modelo;

public class Processo {
    private final int id;
    private final int tempoChegada;
    private final int tempoExecucao;
    private int tempoRestante;
    private final int prioridade;
    private int tempoInicio = -1;
    private int tempoConclusao = -1;

    public Processo(int id, int tempoChegada, int tempoExecucao, int prioridade) {
        if (tempoExecucao <= 0) throw new IllegalArgumentException("Tempo de execução deve ser positivo.");
        this.id = id;
        this.tempoChegada = tempoChegada;
        this.tempoExecucao = tempoExecucao;
        this.tempoRestante = tempoExecucao;
        this.prioridade = prioridade;
    }

    public int getId() { return id; }
    public int getTempoChegada() { return tempoChegada; }
    public int getTempoExecucao() { return tempoExecucao; }
    public int getTempoRestante() { return tempoRestante; }
    public int getPrioridade() { return prioridade; }
    public int getTempoInicio() { return tempoInicio; }
    public int getTempoConclusao() { return tempoConclusao; }

    public void executar() {
        if (tempoRestante > 0) tempoRestante--;
    }

    public void registrarInicio(int instante) {
        if (tempoInicio == -1) tempoInicio = instante;
    }

    public void registrarConclusao(int instante) { tempoConclusao = instante; }

    public int getTempoEspera() {
        return tempoConclusao < 0 ? 0 : tempoConclusao - tempoChegada - tempoExecucao;
    }

    public int getTempoRetorno() {
        return tempoConclusao < 0 ? 0 : tempoConclusao - tempoChegada;
    }

    public boolean terminou() { return tempoRestante == 0; }

    @Override
    public String toString() {
        return "P" + id + " | Prioridade: " + prioridade
                + " | Restante: " + tempoRestante
                + " | Chegada: " + tempoChegada;
    }
}
