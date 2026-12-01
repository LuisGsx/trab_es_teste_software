package br.edu.biblioteca;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Fila de reservas de exemplares com prioridade para professores. */
public class FilaReservas {

    private final List<String> fila = new ArrayList<>();

    public void reservar(String usuario, TipoUsuario tipo) {
        fila.add(usuario);
    }

    public int tamanho() {
        return fila.size();
    }

    public int posicao(String usuario) {
        return 0;
    }

    public boolean cancelar(String usuario) {
        return false;
    }

    public Optional<String> proximo() {
        if (fila.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(fila.remove(0));
    }
}
