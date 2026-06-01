package faculdade.fila.dto;

import java.util.Objects;

public final class Chamado {

    private final int prioridade;
    private final String descricao;

    public Chamado(int prioridade, String descricao) {
        this.prioridade = prioridade;
        this.descricao = Objects.requireNonNull(descricao, "descricao não pode ser null");
    }

    public int getPrioridade() {
        return prioridade;
    }

    public String getDescricao() {
        return descricao;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Chamado other)) {
            return false;
        }
        return prioridade == other.prioridade && descricao.equals(other.descricao);
    }

    @Override
    public int hashCode() {
        return Objects.hash(prioridade, descricao);
    }

    @Override
    public String toString() {
        return "Chamado{prioridade=" + prioridade + ", descricao='" + descricao + "'}";
    }
}
