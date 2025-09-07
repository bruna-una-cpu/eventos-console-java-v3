package models;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

public class Evento {
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final int DURACAO_PADRAO_MINUTOS = 120; // 2h

    private int id;
    private String nome;
    private String endereco;
    private Categoria categoria;
    private LocalDateTime horario;
    private String descricao;
    private Set<String> participantes = new HashSet<>();

    public Evento(int id, String nome, String endereco, Categoria categoria, LocalDateTime horario, String descricao) {
        this.id = id;
        this.nome = nome;
        this.endereco = endereco;
        this.categoria = categoria;
        this.horario = horario;
        this.descricao = descricao;
    }

    public int getId() { return id; }
    public String getNome() { return nome; }
    public String getEndereco() { return endereco; }
    public Categoria getCategoria() { return categoria; }
    public LocalDateTime getHorario() { return horario; }
    public String getDescricao() { return descricao; }
    public Set<String> getParticipantes() { return participantes; }

    public boolean estaAcontecendoAgora() {
        LocalDateTime agora = LocalDateTime.now();
        LocalDateTime fim = horario.plusMinutes(DURACAO_PADRAO_MINUTOS);
        return (agora.equals(horario) || (agora.isAfter(horario) && agora.isBefore(fim)));
    }

    public boolean jaOcorreu() {
        return LocalDateTime.now().isAfter(horario.plusMinutes(DURACAO_PADRAO_MINUTOS));
    }

    @Override
    public String toString() {
        String status = estaAcontecendoAgora() ? " [AGORA]" : (jaOcorreu() ? " [JÁ OCORREU]" : "");
        return String.format("#%d | %s | %s | %s | %s | %s%s",
                id, nome, categoria, horario.format(FMT), endereco, descricao, status);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Evento)) return false;
        Evento evento = (Evento) o;
        return id == evento.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
