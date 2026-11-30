package gerenciador;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import modelo.Processo;

public class GerenciadorProcessos {
    private final List<Processo> filaExterna = new ArrayList<>();
    private final List<Processo> filaProntos = new ArrayList<>();
    private final List<Processo> processosConcluidos = new ArrayList<>();
    private final int limiteAdmissao;
    private int admitidosAtivos;
    private int totalAdmitidosHistorico;

    public GerenciadorProcessos(int limiteAdmissao) {
        if (limiteAdmissao < 1) throw new IllegalArgumentException("O limite deve ser maior que zero.");
        this.limiteAdmissao = limiteAdmissao;
    }

    public void adicionarProcesso(Processo processo) {
        if (processo != null) filaExterna.add(processo);
    }

    public void admitirProcessos(int tempoAtual) {
        while (!filaExterna.isEmpty() && admitidosAtivos < limiteAdmissao) {
            Processo processo = filaExterna.get(0);
            if (processo.getTempoChegada() > tempoAtual) break;
            filaExterna.remove(0);
            filaProntos.add(processo);
            admitidosAtivos++;
            totalAdmitidosHistorico++;
        }
    }

    public void liberarVaga() {
        if (admitidosAtivos > 0) admitidosAtivos--;
    }

    public void concluirProcesso(Processo processo) {
        if (processo != null) {
            processosConcluidos.add(processo);
            liberarVaga();
        }
    }

    public List<Processo> getFilaExterna() { return Collections.unmodifiableList(filaExterna); }
    public List<Processo> getFilaProntos() { return filaProntos; }
    public List<Processo> getProcessosConcluidos() { return Collections.unmodifiableList(processosConcluidos); }
    public int getTotalAdmitidos() { return totalAdmitidosHistorico; }
    public int getAdmitidosAtivos() { return admitidosAtivos; }
    public int getLimiteAdmissao() { return limiteAdmissao; }
    public int getTotalNaFilaExterna() { return filaExterna.size(); }
    public int getTotalProntos() { return filaProntos.size(); }
    public int getTotalConcluidos() { return processosConcluidos.size(); }
}
