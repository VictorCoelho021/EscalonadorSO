package metricas;

import java.util.List;
import modelo.Processo;
import simulacao.Nucleo;

public class Metricas {
    private int totalGerados;
    private int totalAdmitidos;
    private int totalConcluidos;

    public void registrarGeracao() { totalGerados++; }
    public void registrarAdmissao() { totalAdmitidos++; }
    public void registrarConclusao() { totalConcluidos++; }

    public double calcularTempoMedioEspera(List<Processo> processos) {
        if (processos == null || processos.isEmpty()) return 0;
        long soma = 0;
        for (Processo p : processos) soma += p.getTempoEspera();
        return (double) soma / processos.size();
    }

    public double calcularTempoMedioRetorno(List<Processo> processos) {
        if (processos == null || processos.isEmpty()) return 0;
        long soma = 0;
        for (Processo p : processos) soma += p.getTempoRetorno();
        return (double) soma / processos.size();
    }

    public double calcularUtilizacao(Nucleo nucleo, int tempoTotal) {
        if (tempoTotal <= 0) return 0;
        return (double) nucleo.getTempoOcupado() / tempoTotal * 100.0;
    }

    public int getTotalGerados() { return totalGerados; }
    public int getTotalAdmitidos() { return totalAdmitidos; }
    public int getTotalConcluidos() { return totalConcluidos; }
    public int calcularTotalAguardando() { return Math.max(0, totalGerados - totalAdmitidos); }
}
