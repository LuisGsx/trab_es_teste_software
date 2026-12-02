package br.edu.biblioteca;

import java.util.LinkedList;
import java.util.List;
import java.util.Optional;

/** Fila de reservas de exemplares com prioridade para professores. */
public class FilaReservas {

    private record Reserva(String usuario, TipoUsuario tipo) {
    }

    private final List<Reserva> fila = new LinkedList<>();
    private static final int CAPACIDADE_MAXIMA = 5;

    public void reservar(String usuario, TipoUsuario tipo) {
        if (usuario == null || usuario.isBlank()) {
            throw new IllegalArgumentException("usuário obrigatório");
        }
        if (tipo == null) {
            throw new IllegalArgumentException("tipo de usuário obrigatório");
        }
        if (tipo == TipoUsuario.VISITANTE) {
            throw new IllegalStateException("visitantes não podem reservar");
        }
        if (jaEstaNaFila(usuario)) {
            throw new IllegalStateException("usuário já está na fila");
        }
        if (fila.size() >= CAPACIDADE_MAXIMA) {
            throw new IllegalStateException("fila cheia");
        }
        Reserva reserva = new Reserva(usuario, tipo);
        if (tipo == TipoUsuario.PROFESSOR) {
            fila.add(indiceInsercaoProfessor(), reserva);
        } else {
            fila.add(reserva);
        }
    }

    private int indiceInsercaoProfessor() {
        int pos = 0;
        while (pos < fila.size() && fila.get(pos).tipo() == TipoUsuario.PROFESSOR) {
            pos++;
        }
        return pos;
    }

    private boolean jaEstaNaFila(String usuario) {
        return fila.stream().anyMatch(r -> r.usuario().equals(usuario));
    }

    public int tamanho() {
        return fila.size();
    }

    public int posicao(String usuario) {
        if (usuario == null || usuario.isBlank()) {
            throw new IllegalArgumentException("usuário obrigatório");
        }
        for (int i = 0; i < fila.size(); i++) {
            if (fila.get(i).usuario().equals(usuario)) {
                return i + 1;
            }
        }
        return 0;
    }

    public boolean cancelar(String usuario) {
        if (usuario == null || usuario.isBlank()) {
            throw new IllegalArgumentException("usuário obrigatório");
        }
        return fila.removeIf(r -> r.usuario().equals(usuario));
    }

    public Optional<String> proximo() {
        if (fila.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(fila.remove(0).usuario());
    }
}
