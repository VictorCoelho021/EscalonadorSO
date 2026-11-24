
package metricas;

import java.util.List;

import modelo.Processo;
import simulacao.Nucleo;

public class Metricas {

    private int totalGerados;
    private int totalAdmitidos;
    private int totalConcluidos;

    public Metricas() {
        totalGerados = 0;
        totalAdmitidos = 0;
        totalConcluidos = 0;
    }

    public void registrarGeracao() {
        totalGerados++;
    }

    public void registrarAdmissao() {
        totalAdmitidos++;
    }

    public void registrarConclusao() {
        totalConcluidos++;
    }

    public double calcularTempoMedioEspera(List<Processo> processos) {

        if (processos.isEmpty()) {
            return 0;
        }

        int soma = 0;

        for (Processo processo : processos) {
            soma += processo.getTempoEspera();
        }

        return (double) soma / processos.size();
    }

    public double calcularTempoMedioRetorno(List<Processo> processos) {

        if (processos.isEmpty()) {
            return 0;
        }

        int soma = 0;

        for (Processo processo : processos) {
            soma += processo.getTempoRetorno();
        }

        return (double) soma / processos.size();
    }

    public double calcularUtilizacao(Nucleo nucleo, int tempoTotal) {

        if (tempoTotal == 0) {
            return 0;
        }

        return (double) nucleo.getTempoOcupado() / tempoTotal * 100;
    }

    public int getTotalGerados() {
        return totalGerados;
    }

    public int getTotalAdmitidos() {
        return totalAdmitidos;
    }

    public int getTotalConcluidos() {
        return totalConcluidos;
    }

    public int calcularTotalAguardando() {
        return totalGerados - totalAdmitidos;
    }
}
