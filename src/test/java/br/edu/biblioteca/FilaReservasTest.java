package br.edu.biblioteca;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;

class FilaReservasTest {

    @Test
    @DisplayName("R1: fila nova tem tamanho 0 e proximo() devolve Optional.empty()")
    void filaNovaEstaVazia() {
        FilaReservas fila = new FilaReservas();
        assertEquals(0, fila.tamanho());
        assertEquals(Optional.empty(), fila.proximo());
    }
}
