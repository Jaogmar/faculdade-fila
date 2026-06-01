package faculdade.fila.service;

import faculdade.fila.dto.Chamado;

import java.util.LinkedList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;

public class SistemaDeChamado {

    private final LinkedList<Chamado> chamados = new LinkedList<>();

    public void adicionar(Chamado chamado) {
        Objects.requireNonNull(chamado, "chamado não pode ser null");

        int posicao = 0;
        for (Chamado existente : chamados) {
            if (existente.getPrioridade() > chamado.getPrioridade()) {
                break;
            }
            posicao++;
        }
        chamados.add(posicao, chamado);
    }

    public Chamado proximo() {
        if (chamados.isEmpty()) {
            throw new NoSuchElementException("Não há chamados na fila.");
        }
        return chamados.removeFirst();
    }


    public Chamado consultarOProximo() {
        if (chamados.isEmpty()) {
            throw new NoSuchElementException("Não há chamados na fila.");
        }
        return chamados.getFirst();
    }

    public long tamanho() {
        return chamados.size();
    }

    public boolean estaVazia() {
        return chamados.isEmpty();
    }

    public List<Chamado> listar() {
        return List.copyOf(chamados);
    }
}
