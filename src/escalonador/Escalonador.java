package escalonador;

import java.util.Comparator;
import java.util.List;
import modelo.Processo;

/**
 * Estratégia: menor número de prioridade primeiro (1 é a maior prioridade);
 * em empate, menor tempo restante; depois chegada mais antiga; por fim menor ID.
 * O escalonador é não preemptivo durante o quantum: a cada término de quantum
 * o processo volta à fila de prontos e a seleção é refeita.
 */
public class Escalonador {
    public void ordenarProcessos(List<Processo> processos) {
        processos.sort(Comparator.comparingInt(Processo::getPrioridade)
                .thenComparingInt(Processo::getTempoRestante)
                .thenComparingInt(Processo::getTempoChegada)
                .thenComparingInt(Processo::getId));
    }

    public Processo selecionarProcesso(List<Processo> processos) {
        if (processos == null || processos.isEmpty()) return null;
        ordenarProcessos(processos);
        return processos.remove(0);
    }
}
