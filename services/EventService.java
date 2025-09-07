package services;

import models.Categoria;
import models.Evento;
import utils.FileManager;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

public class EventService {
    private final List<Evento> eventos = new ArrayList<>();
    private int nextId = 1;

    public void addEvent(Evento e) {
        eventos.add(e);
        nextId = Math.max(nextId, e.getId() + 1);
    }

    public int nextId() {
        return nextId++;
    }

    public List<Evento> getAllSortedByDate() {
        return eventos.stream()
                .sorted(Comparator.comparing(Evento::getHorario))
                .collect(java.util.stream.Collectors.toList());
    }

    public List<Evento> getUpcomingSorted() {
        LocalDateTime now = LocalDateTime.now();
        return eventos.stream()
                .filter(e -> e.getHorario().isAfter(now) || e.estaAcontecendoAgora())
                .sorted(Comparator.comparing(Evento::getHorario))
                .collect(Collectors.toList());
    }

    public List<Evento> getPastSorted() {
        return eventos.stream()
                .filter(Evento::jaOcorreu)
                .sorted(Comparator.comparing(Evento::getHorario))
                .collect(Collectors.toList());
    }

    public List<Evento> getHappeningNow() {
        return eventos.stream().filter(Evento::estaAcontecendoAgora).collect(Collectors.toList());
    }

    public List<Evento> getByCategory(Categoria cat) {
        return eventos.stream().filter(e -> e.getCategoria() == cat)
                .sorted(Comparator.comparing(Evento::getHorario))
                .collect(Collectors.toList());
    }

    public java.util.Optional<Evento> findById(int id) {
        return eventos.stream().filter(e -> e.getId() == id).findFirst();
    }

    public boolean confirmParticipation(int eventId, String email) {
        java.util.Optional<Evento> opt = findById(eventId);
        if (opt.isEmpty()) return false;
        Evento e = opt.get();
        return e.getParticipantes().add(email.toLowerCase());
    }

    public boolean cancelParticipation(int eventId, String email) {
        java.util.Optional<Evento> opt = findById(eventId);
        if (opt.isEmpty()) return false;
        Evento e = opt.get();
        return e.getParticipantes().remove(email.toLowerCase());
    }

    public List<Evento> getEventsByParticipant(String email) {
        String needle = email.toLowerCase();
        return eventos.stream()
                .filter(e -> e.getParticipantes().contains(needle))
                .sorted(Comparator.comparing(Evento::getHorario))
                .collect(Collectors.toList());
    }

    public void loadFromFile(String filename) {
        eventos.clear();
        eventos.addAll(FileManager.loadEvents(filename));
        nextId = eventos.stream().mapToInt(Evento::getId).max().orElse(0) + 1;
        if (eventos.isEmpty()) {
            // Seed de exemplo caso não haja arquivo
            eventos.add(new Evento(nextId++, "Feira de Inovação", "Centro de Convenções", models.Categoria.TECNOLOGIA,
                    LocalDateTime.now().plusDays(10).withHour(9).withMinute(0), "Palestras sobre IA e startups"));
            eventos.add(new Evento(nextId++, "Show no Parque", "Parque Municipal", models.Categoria.SHOW,
                    LocalDateTime.now().plusDays(12).withHour(20).withMinute(30), "Atrações regionais"));
            eventos.add(new Evento(nextId++, "Corrida da Cidade", "Praça Central", models.Categoria.ESPORTE,
                    LocalDateTime.now().minusDays(2).withHour(7).withMinute(0), "Prova de 5km e 10km"));
        }
    }

    public void saveToFile(String filename) {
        utils.FileManager.saveEvents(filename, eventos);
    }
}
