package br.edu.biblioteca;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FilaReservasTest {

    @Test
    @DisplayName("R1: fila nova tem tamanho 0 e proximo() devolve Optional.empty()")
    void filaNovaEstaVazia() {
        FilaReservas fila = new FilaReservas();
        assertEquals(0, fila.tamanho());
        assertEquals(Optional.empty(), fila.proximo());
    }

    @Test
    @DisplayName("R2: proximo() remove e devolve alunos em ordem de chegada")
    void alunosEmOrdemDeChegada() {
        FilaReservas fila = new FilaReservas();
        fila.reservar("Ana", TipoUsuario.ALUNO);
        fila.reservar("Bruno", TipoUsuario.ALUNO);

        assertEquals(2, fila.tamanho());
        assertEquals(Optional.of("Ana"), fila.proximo());
        assertEquals(1, fila.tamanho());
        assertEquals(Optional.of("Bruno"), fila.proximo());
        assertEquals(0, fila.tamanho());
        assertEquals(Optional.empty(), fila.proximo());
    }

    @Test
    @DisplayName("R3: professor fica à frente de todos os alunos")
    void professorFicaAFrenteDeAlunos() {
        FilaReservas fila = new FilaReservas();
        fila.reservar("Ana", TipoUsuario.ALUNO);
        fila.reservar("Prof. Carlos", TipoUsuario.PROFESSOR);

        assertEquals(Optional.of("Prof. Carlos"), fila.proximo());
        assertEquals(Optional.of("Ana"), fila.proximo());
    }

    @Test
    @DisplayName("R3: entre professores vale a ordem de chegada")
    void professoresEmOrdemDeChegada() {
        FilaReservas fila = new FilaReservas();
        fila.reservar("Ana", TipoUsuario.ALUNO);
        fila.reservar("Prof. Carlos", TipoUsuario.PROFESSOR);
        fila.reservar("Prof. Diana", TipoUsuario.PROFESSOR);

        assertEquals(Optional.of("Prof. Carlos"), fila.proximo());
        assertEquals(Optional.of("Prof. Diana"), fila.proximo());
        assertEquals(Optional.of("Ana"), fila.proximo());
    }

    @Test
    @DisplayName("R4: visitantes não podem reservar e lançam IllegalStateException")
    void visitanteNaoPodeReservar() {
        FilaReservas fila = new FilaReservas();

        assertThrows(IllegalStateException.class,
                () -> fila.reservar("Visitante", TipoUsuario.VISITANTE));
        assertEquals(0, fila.tamanho());
    }

    @Test
    @DisplayName("R5: usuário não pode estar duas vezes na fila e lança IllegalStateException")
    void usuarioNaoPodeEstarDuasVezesNaFila() {
        FilaReservas fila = new FilaReservas();
        fila.reservar("Ana", TipoUsuario.ALUNO);

        assertThrows(IllegalStateException.class,
                () -> fila.reservar("Ana", TipoUsuario.ALUNO));
        assertEquals(1, fila.tamanho());
    }

    @Test
    @DisplayName("R6: a fila comporta no máximo 5 reservas; a sexta, de qualquer tipo, lança IllegalStateException")
    void filaComportaNoMaximoCincoReservas() {
        FilaReservas fila = new FilaReservas();
        for (int i = 1; i <= 5; i++) {
            fila.reservar("Aluno" + i, TipoUsuario.ALUNO);
        }
        assertEquals(5, fila.tamanho());

        assertThrows(IllegalStateException.class,
                () -> fila.reservar("Aluno6", TipoUsuario.ALUNO));
        assertThrows(IllegalStateException.class,
                () -> fila.reservar("Prof. Eva", TipoUsuario.PROFESSOR));
        assertEquals(5, fila.tamanho());
    }

    @Test
    @DisplayName("R7: cancelar(usuario) remove o usuário da fila e devolve true")
    void cancelarRemoveUsuarioEDevolveTrue() {
        FilaReservas fila = new FilaReservas();
        fila.reservar("Ana", TipoUsuario.ALUNO);
        fila.reservar("Bruno", TipoUsuario.ALUNO);

        assertTrue(fila.cancelar("Ana"));
        assertEquals(1, fila.tamanho());
        assertEquals(Optional.of("Bruno"), fila.proximo());
    }

    @Test
    @DisplayName("R7: cancelar(usuario) devolve false se o usuário não estava na fila")
    void cancelarUsuarioAusenteDevolveFalse() {
        FilaReservas fila = new FilaReservas();
        fila.reservar("Ana", TipoUsuario.ALUNO);

        assertFalse(fila.cancelar("Zé"));
        assertEquals(1, fila.tamanho());
    }

    @Test
    @DisplayName("R8: posicao(usuario) devolve a posição na fila, a partir de 1")
    void posicaoComecaEmUm() {
        FilaReservas fila = new FilaReservas();
        fila.reservar("Ana", TipoUsuario.ALUNO);
        fila.reservar("Bruno", TipoUsuario.ALUNO);

        assertEquals(1, fila.posicao("Ana"));
        assertEquals(2, fila.posicao("Bruno"));
    }

    @ParameterizedTest(name = "usuário [{0}] lança IllegalArgumentException")
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    @DisplayName("R8: reservar com usuário nulo ou em branco lança IllegalArgumentException")
    void reservarComUsuarioNuloOuEmBrancoLancaExcecao(String usuario) {
        FilaReservas fila = new FilaReservas();

        assertThrows(IllegalArgumentException.class,
                () -> fila.reservar(usuario, TipoUsuario.ALUNO));
        assertEquals(0, fila.tamanho());
    }

    @Test
    @DisplayName("R8: reservar com tipo nulo lança IllegalArgumentException")
    void reservarComTipoNuloLancaExcecao() {
        FilaReservas fila = new FilaReservas();

        assertThrows(IllegalArgumentException.class,
                () -> fila.reservar("Ana", null));
        assertEquals(0, fila.tamanho());
    }

    @ParameterizedTest(name = "usuário [{0}] lança IllegalArgumentException")
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    @DisplayName("R8: posicao com usuário nulo ou em branco lança IllegalArgumentException")
    void posicaoComUsuarioNuloOuEmBrancoLancaExcecao(String usuario) {
        FilaReservas fila = new FilaReservas();
        fila.reservar("Ana", TipoUsuario.ALUNO);

        assertThrows(IllegalArgumentException.class, () -> fila.posicao(usuario));
    }

    @ParameterizedTest(name = "usuário [{0}] lança IllegalArgumentException")
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    @DisplayName("R8: cancelar com usuário nulo ou em branco lança IllegalArgumentException")
    void cancelarComUsuarioNuloOuEmBrancoLancaExcecao(String usuario) {
        FilaReservas fila = new FilaReservas();
        fila.reservar("Ana", TipoUsuario.ALUNO);

        assertThrows(IllegalArgumentException.class, () -> fila.cancelar(usuario));
        assertEquals(1, fila.tamanho());
    }
}
