package faculdade.fila.service;

import faculdade.fila.dto.Chamado;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("SistemaDeChamado")
class SistemaDeChamadoTest {

    private SistemaDeChamado sistema;

    @BeforeEach
    void setUp() {
        sistema = new SistemaDeChamado();
    }

    @Nested
    @DisplayName("adicionar(Chamado)")
    class Adicionar {

        @Test
        @DisplayName("adiciona um único chamado e ele entra na fila")
        void adicionaUmChamado() {
            Chamado c = new Chamado(1, "Impressora sem tinta");

            sistema.adicionar(c);

            assertEquals(1, sistema.tamanho());
            assertSame(c, sistema.consultarOProximo());
        }

        @Test
        @DisplayName("adiciona vários chamados e a ordenação resultante é por prioridade")
        void adicionaVariosOrdenaPorPrioridade() {
            Chamado baixa = new Chamado(3, "Trocar mouse");
            Chamado media = new Chamado(2, "Atualizar software");
            Chamado alta = new Chamado(1, "Servidor fora do ar");

            sistema.adicionar(baixa);
            sistema.adicionar(alta);
            sistema.adicionar(media);

            assertEquals(3, sistema.tamanho());
            assertSame(alta, sistema.consultarOProximo());
            assertEquals(
                    java.util.List.of(alta, media, baixa),
                    sistema.listar()
            );
        }

        @Test
        @DisplayName("prioridades diferentes: menor número é atendido primeiro")
        void prioridadesDiferentes() {
            Chamado p10 = new Chamado(10, "Tarefa não urgente");
            Chamado pMenos5 = new Chamado(-5, "Incidente crítico");
            Chamado p0 = new Chamado(0, "Falha grave");

            sistema.adicionar(p10);
            sistema.adicionar(p0);
            sistema.adicionar(pMenos5);

            assertEquals(
                    java.util.List.of(pMenos5, p0, p10),
                    sistema.listar()
            );
        }

        @Test
        @DisplayName("mesma prioridade: desempate por ordem de criação (FIFO)")
        void mesmaPrioridadeFifo() {
            Chamado primeiro = new Chamado(5, "Primeiro");
            Chamado segundo = new Chamado(5, "Segundo");
            Chamado terceiro = new Chamado(5, "Terceiro");

            sistema.adicionar(primeiro);
            sistema.adicionar(segundo);
            sistema.adicionar(terceiro);

            assertEquals(
                    java.util.List.of(primeiro, segundo, terceiro),
                    sistema.listar()
            );
        }
    }

    @Nested
    @DisplayName("proximo()")
    class Proximo {

        @Test
        @DisplayName("remove e retorna o chamado de maior prioridade")
        void removeMaiorPrioridade() {
            Chamado alta = new Chamado(1, "Crítico");
            Chamado baixa = new Chamado(9, "Trivial");
            sistema.adicionar(baixa);
            sistema.adicionar(alta);

            assertSame(alta, sistema.proximo());
            assertEquals(1, sistema.tamanho());
        }

        @Test
        @DisplayName("remoções sucessivas seguem a ordem completa de atendimento")
        void ordemCompletaDeAtendimento() {
            Chamado a = new Chamado(1, "A");
            Chamado b = new Chamado(2, "B");
            Chamado c = new Chamado(3, "C");
            sistema.adicionar(c);
            sistema.adicionar(a);
            sistema.adicionar(b);

            assertSame(a, sistema.proximo());
            assertSame(b, sistema.proximo());
            assertSame(c, sistema.proximo());
            assertTrue(sistema.estaVazia());
        }

        @Test
        @DisplayName("desempate por ordem de criação ao remover chamados de mesma prioridade")
        void desempateNaRemocao() {
            Chamado primeiro = new Chamado(2, "Primeiro");
            Chamado segundo = new Chamado(2, "Segundo");
            sistema.adicionar(primeiro);
            sistema.adicionar(segundo);

            assertSame(primeiro, sistema.proximo());
            assertSame(segundo, sistema.proximo());
        }

        @Test
        @DisplayName("tamanho() diminui a cada remoção")
        void tamanhoDiminui() {
            sistema.adicionar(new Chamado(1, "A"));
            sistema.adicionar(new Chamado(2, "B"));
            sistema.adicionar(new Chamado(3, "C"));

            assertEquals(3, sistema.tamanho());
            sistema.proximo();
            assertEquals(2, sistema.tamanho());
            sistema.proximo();
            assertEquals(1, sistema.tamanho());
            sistema.proximo();
            assertEquals(0, sistema.tamanho());
        }

        @Test
        @DisplayName("em fila vazia lança NoSuchElementException")
        void filaVaziaLancaExcecao() {
            assertThrows(NoSuchElementException.class, () -> sistema.proximo());
        }
    }

    @Nested
    @DisplayName("consultarOProximo()")
    class ConsultarOProximo {

        @Test
        @DisplayName("retorna o próximo sem removê-lo (tamanho não muda)")
        void naoRemove() {
            Chamado alta = new Chamado(1, "Crítico");
            sistema.adicionar(alta);
            sistema.adicionar(new Chamado(2, "Outro"));

            assertSame(alta, sistema.consultarOProximo());
            assertEquals(2, sistema.tamanho());
        }

        @Test
        @DisplayName("consultas repetidas retornam sempre o mesmo elemento")
        void consultasRepetidas() {
            Chamado alta = new Chamado(1, "Crítico");
            sistema.adicionar(alta);
            sistema.adicionar(new Chamado(5, "Outro"));

            assertSame(alta, sistema.consultarOProximo());
            assertSame(alta, sistema.consultarOProximo());
            assertSame(alta, sistema.consultarOProximo());
            assertEquals(2, sistema.tamanho());
        }

        @Test
        @DisplayName("reflete o estado atual após adições e remoções")
        void refleteEstadoAtual() {
            Chamado alta = new Chamado(1, "Crítico");
            Chamado media = new Chamado(2, "Médio");
            sistema.adicionar(media);
            sistema.adicionar(alta);

            assertSame(alta, sistema.consultarOProximo());

            sistema.proximo();
            assertSame(media, sistema.consultarOProximo());

            Chamado novaAlta = new Chamado(0, "Novo crítico");
            sistema.adicionar(novaAlta);
            assertSame(novaAlta, sistema.consultarOProximo());
        }

        @Test
        @DisplayName("em fila vazia lança NoSuchElementException")
        void filaVaziaLancaExcecao() {
            assertThrows(NoSuchElementException.class, () -> sistema.consultarOProximo());
        }
    }

    @Nested
    @DisplayName("tamanho()")
    class Tamanho {

        @Test
        @DisplayName("retorna 0 em fila recém-criada")
        void filaNova() {
            assertEquals(0, sistema.tamanho());
            assertTrue(sistema.estaVazia());
        }

        @Test
        @DisplayName("retorna a contagem correta após várias adições")
        void aposAdicoes() {
            sistema.adicionar(new Chamado(1, "A"));
            sistema.adicionar(new Chamado(1, "B"));
            sistema.adicionar(new Chamado(2, "C"));

            assertEquals(3, sistema.tamanho());
        }

        @Test
        @DisplayName("retorna a contagem correta após adições e remoções intercaladas")
        void adicoesERemocoesIntercaladas() {
            assertEquals(0, sistema.tamanho());

            sistema.adicionar(new Chamado(1, "A"));
            sistema.adicionar(new Chamado(2, "B"));
            assertEquals(2, sistema.tamanho());

            sistema.proximo();
            assertEquals(1, sistema.tamanho());

            sistema.adicionar(new Chamado(3, "C"));
            sistema.adicionar(new Chamado(0, "D"));
            assertEquals(3, sistema.tamanho());

            sistema.proximo();
            sistema.proximo();
            sistema.proximo();
            assertEquals(0, sistema.tamanho());
        }
    }

    @Nested
    @DisplayName("Cenário integrado")
    class CenarioIntegrado {

        @Test
        @DisplayName("drena a fila inteira respeitando prioridade + ordem de criação")
        void drenarFilaCompleta() {
            // Conjunto misto: prioridades variadas e repetidas.
            Chamado c1 = new Chamado(2, "c1 - p2 (1ª inserção p2)");
            Chamado c2 = new Chamado(1, "c2 - p1 (1ª inserção p1)");
            Chamado c3 = new Chamado(3, "c3 - p3");
            Chamado c4 = new Chamado(1, "c4 - p1 (2ª inserção p1)");
            Chamado c5 = new Chamado(2, "c5 - p2 (2ª inserção p2)");
            Chamado c6 = new Chamado(0, "c6 - p0 (mais urgente)");

            sistema.adicionar(c1);
            sistema.adicionar(c2);
            sistema.adicionar(c3);
            sistema.adicionar(c4);
            sistema.adicionar(c5);
            sistema.adicionar(c6);

            assertEquals(6, sistema.tamanho());

            // Ordem esperada de atendimento:
            // p0: c6
            // p1: c2, c4 (ordem de criação)
            // p2: c1, c5 (ordem de criação)
            // p3: c3
            Chamado[] esperado = {c6, c2, c4, c1, c5, c3};

            long restante = sistema.tamanho();
            for (Chamado chamado : esperado) {
                assertEquals(restante, sistema.tamanho());
                assertSame(chamado, sistema.consultarOProximo());
                assertSame(chamado, sistema.proximo());
                restante--;
                assertEquals(restante, sistema.tamanho());
            }

            assertEquals(0, sistema.tamanho());
            assertTrue(sistema.estaVazia());
            assertThrows(NoSuchElementException.class, () -> sistema.proximo());
        }
    }
}
