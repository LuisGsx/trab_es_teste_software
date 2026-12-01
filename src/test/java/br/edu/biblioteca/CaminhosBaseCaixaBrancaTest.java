package br.edu.biblioteca;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Testes de caixa-branca correspondentes aos caminhos independentes do conjunto-base
 * (Fase 2) para os métodos multaCentavos, podeRenovar e multaTotalCentavos.
 */
class CaminhosBaseCaixaBrancaTest {

    private final RegrasBiblioteca regras = new RegrasBiblioteca();

    // --- multaCentavos (V(G) = 3) ---

    @Test
    @DisplayName("multaCentavos - Caminho 1: não-professor, dias <= 11")
    void multaCentavos_caminho1_naoProfessorFaixa1() {
        assertEquals(500, regras.multaCentavos(TipoUsuario.ALUNO, 5));
    }

    @Test
    @DisplayName("multaCentavos - Caminho 2: professor com carência (3 dias) e faixa 1")
    void multaCentavos_caminho2_professorFaixa1() {
        // Pela especificação: 5 dias de atraso - 3 dias de carência = 2 dias cobrados -> 200 centavos.
        // Falha devido ao defeito de implementação que subtrai 2 em vez de 3.
        assertEquals(200, regras.multaCentavos(TipoUsuario.PROFESSOR, 5));
    }

    @Test
    @DisplayName("multaCentavos - Caminho 3: não-professor, dias > 11 (faixa 2)")
    void multaCentavos_caminho3_naoProfessorFaixa2() {
        assertEquals(1400, regras.multaCentavos(TipoUsuario.ALUNO, 12));
    }

    // --- podeRenovar (V(G) = 6 no grafo com curto-circuito de &&; P+1 = 3) ---

    @Test
    @DisplayName("podeRenovar - Caminho 1: renovacoesFeitas negativo lança exceção")
    void podeRenovar_caminho1_renovacoesNegativas() {
        assertThrows(IllegalArgumentException.class,
                () -> regras.podeRenovar(TipoUsuario.ALUNO, -1, false, false));
    }

    @Test
    @DisplayName("podeRenovar - Caminho 2: professor dentro do limite sem reserva e sem atraso")
    void podeRenovar_caminho2_professorPermitido() {
        assertTrue(regras.podeRenovar(TipoUsuario.PROFESSOR, 2, false, false));
    }

    @Test
    @DisplayName("podeRenovar - Caminho 3: aluno atingiu limite de renovações")
    void podeRenovar_caminho3_alunoLimiteAtingido() {
        assertFalse(regras.podeRenovar(TipoUsuario.ALUNO, 2, false, false));
    }

    @Test
    @DisplayName("podeRenovar - Caminho 4: aluno dentro do limite mas com reserva")
    void podeRenovar_caminho4_comReserva() {
        assertFalse(regras.podeRenovar(TipoUsuario.ALUNO, 0, true, false));
    }

    @Test
    @DisplayName("podeRenovar - Caminho 5: aluno dentro do limite, sem reserva, mas em atraso")
    void podeRenovar_caminho5_emAtraso() {
        assertFalse(regras.podeRenovar(TipoUsuario.ALUNO, 0, false, true));
    }

    @Test
    @DisplayName("podeRenovar - Caminho 6: aluno dentro do limite, sem reserva e sem atraso")
    void podeRenovar_caminho6_alunoPermitido() {
        assertTrue(regras.podeRenovar(TipoUsuario.ALUNO, 0, false, false));
    }

    // --- multaTotalCentavos (V(G) = 4) ---

    @Test
    @DisplayName("multaTotalCentavos - Caminho 1: lista nula lança exceção")
    void multaTotalCentavos_caminho1_listaNula() {
        assertThrows(IllegalArgumentException.class,
                () -> regras.multaTotalCentavos(TipoUsuario.ALUNO, null));
    }

    @Test
    @DisplayName("multaTotalCentavos - Caminho 2: lista vazia não entra no laço")
    void multaTotalCentavos_caminho2_listaVazia() {
        assertEquals(0, regras.multaTotalCentavos(TipoUsuario.ALUNO, new int[]{}));
    }

    @Test
    @DisplayName("multaTotalCentavos - Caminho 3: entra no laço e total fica abaixo do teto")
    void multaTotalCentavos_caminho3_abaixoDoTeto() {
        assertEquals(500, regras.multaTotalCentavos(TipoUsuario.ALUNO, new int[]{0, 5}));
    }

    @Test
    @DisplayName("multaTotalCentavos - Caminho 4: entra no laço e total excede teto global (10000)")
    void multaTotalCentavos_caminho4_acimaDoTeto() {
        assertEquals(10000, regras.multaTotalCentavos(TipoUsuario.ALUNO, new int[]{0, 100, 100}));
    }
}
