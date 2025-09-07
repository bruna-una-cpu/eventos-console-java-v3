package utils;

import models.Categoria;
import models.Evento;
import models.Usuario;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

public class FileManager {
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private static String escape(String s) {
        return s.replace("\\", "\\\\")
                .replace("|", "\\|")
                .replace("\n", "\\n")
                .replace("\r", "");
    }
    private static String unescape(String s) {
        StringBuilder out = new StringBuilder();
        boolean esc = false;
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (esc) {
                if (c == 'n') out.append('\n');
                else out.append(c);
                esc = false;
            } else {
                if (c == '\\') esc = true;
                else out.append(c);
            }
        }
        return out.toString().replace("\n", System.lineSeparator());
    }

    public static java.util.List<Evento> loadEvents(String filename) {
        File f = new File(filename);
        if (!f.exists()) return new java.util.ArrayList<>();
        java.util.List<Evento> list = new java.util.ArrayList<>();
        try (BufferedReader br = new BufferedReader(new InputStreamReader(new FileInputStream(f), StandardCharsets.UTF_8))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.isBlank()) continue;
                String[] raw = splitTopLevel(line, '|', 7);
                if (raw.length < 6) continue;
                int id = Integer.parseInt(raw[0]);
                String nome = unescape(raw[1]);
                String endereco = unescape(raw[2]);
                Categoria cat = Categoria.valueOf(raw[3]);
                LocalDateTime horario = LocalDateTime.parse(raw[4], FMT);
                String descricao = unescape(raw[5]);
                Evento e = new Evento(id, nome, endereco, cat, horario, descricao);
                if (raw.length >= 7 && !raw[6].isBlank()) {
                    for (String p : raw[6].split(",")) {
                        e.getParticipantes().add(p.trim().toLowerCase());
                    }
                }
                list.add(e);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    public static void saveEvents(String filename, java.util.List<Evento> eventos) {
        try (BufferedWriter bw = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(filename), StandardCharsets.UTF_8))) {
            for (Evento e : eventos) {
                String participantes = e.getParticipantes().stream().sorted().collect(Collectors.joining(","));
                String line = String.join("|",
                        String.valueOf(e.getId()),
                        escape(e.getNome()),
                        escape(e.getEndereco()),
                        e.getCategoria().name(),
                        e.getHorario().format(FMT),
                        escape(e.getDescricao()),
                        participantes
                );
                bw.write(line);
                bw.newLine();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static java.util.Optional<Usuario> loadUser(String filename) {
        File f = new File(filename);
        if (!f.exists()) return java.util.Optional.empty();
        try (BufferedReader br = new BufferedReader(new InputStreamReader(new FileInputStream(f), StandardCharsets.UTF_8))) {
            String line = br.readLine();
            if (line == null || line.isBlank()) return java.util.Optional.empty();
            String[] parts = line.split("\\|", -1);
            if (parts.length < 3) return java.util.Optional.empty();
            return java.util.Optional.of(new Usuario(parts[0], parts[1], parts[2]));
        } catch (IOException e) {
            return java.util.Optional.empty();
        }
    }

    public static void saveUser(String filename, Usuario u) {
        try (BufferedWriter bw = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(filename), StandardCharsets.UTF_8))) {
            bw.write(u.getNome() + "|" + u.getEmail() + "|" + u.getCidade());
            bw.newLine();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private static String[] splitTopLevel(String s, char sep, int maxParts) {
        ArrayList<String> parts = new ArrayList<>();
        StringBuilder cur = new StringBuilder();
        boolean esc = false;
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (esc) {
                cur.append(c);
                esc = false;
            } else if (c == '\\') {
                esc = true;
            } else if (c == sep) {
                parts.add(cur.toString());
                cur.setLength(0);
                if (maxParts > 0 && parts.size() == maxParts - 1) {
                    cur.append(s.substring(i + 1));
                    break;
                }
            } else {
                cur.append(c);
            }
        }
        if (cur.length() > 0) parts.add(cur.toString());
        return parts.toArray(new String[0]);
    }
}
