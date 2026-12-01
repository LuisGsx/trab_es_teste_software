package br.edu.biblioteca;

import java.util.Optional;

/** Fila de reservas de exemplares com prioridade para professores. */
public class FilaReservas {

    public void reservar(String usuario, TipoUsuario tipo) {
    }

    public int tamanho() {
        return 0;
    }

    public int posicao(String usuario) {
        return 0;
    }

    public boolean cancelar(String usuario) {
        return false;
    }

    public Optional<String> proximo() {
        return Optional.empty();
    }
}
