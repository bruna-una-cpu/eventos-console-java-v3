import models.Usuario;
import models.Evento;
import models.Categoria;
import services.EventService;
import utils.FileManager;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

public class Main {
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    // Pasta fixa de dados no usuário (evita "arquivo não encontrado")
    private static final Path DATA_DIR = Paths.get(System.getProperty("user.home"), ".eventosconsole");
    private static final String EVENTS_FILE = DATA_DIR.resolve("events.data").toString();
    private static final String USER_FILE   = DATA_DIR.resolve("user.data").toString();

    private static final Scanner sc = new Scanner(System.in);
    private static final EventService eventService = new EventService();
    private static Usuario usuarioAtual = null;

    public static void main(String[] args) {
        try {
            Files.createDirectories(DATA_DIR);
        } catch (Exception e) {
            System.out.println("Aviso: não foi possível garantir a pasta de dados: " + DATA_DIR);
        }

        // Carregar eventos e usuário (se não existirem, tudo bem)
        eventService.loadFromFile(EVENTS_FILE);
        usuarioAtual = FileManager.loadUser(USER_FILE).orElseGet(Main::cadastrarUsuarioInicial);
        FileManager.saveUser(USER_FILE, usuarioAtual);

        System.out.println("Bem-vindo(a), " + usuarioAtual.getNome() + " (" + usuarioAtual.getCidade() + ")!");
        var agora = eventService.getHappeningNow();
        if (!agora.isEmpty()) {
            System.out.println("\n*** Eventos acontecendo AGORA ***");
            agora.forEach(System.out::println);
        }

        int opcao;
        do {
            mostrarMenu();
            opcao = lerInt("Escolha uma opção: ");
            switch (opcao) {
                case 1 -> cadastrarEvento();
                case 2 -> listarEventos();
                case 3 -> participarEvento();
                case 4 -> cancelarParticipacao();
                case 5 -> verMeusEventos();
                case 6 -> listarEventosAcontecendoAgora();
                case 7 -> listarEventosPassados();
                case 8 -> {
                    eventService.saveToFile(EVENTS_FILE);
                    System.out.println("Salvo.");
                }
                case 0 -> System.out.println("Saindo...");
                default -> System.out.println("Opção inválida.");
            }
            if (opcao == 1 || opcao == 3 || opcao == 4) {
                eventService.saveToFile(EVENTS_FILE);
            }
        } while (opcao != 0);

        eventService.saveToFile(EVENTS_FILE);
    }

    private static void mostrarMenu() {
        System.out.println("\n--- MENU ---");
        System.out.println("1. Cadastrar evento");
        System.out.println("2. Listar eventos (todos / por categoria / futuros)");
        System.out.println("3. Participar de um evento");
        System.out.println("4. Cancelar participação em um evento");
        System.out.println("5. Ver meus eventos confirmados");
        System.out.println("6. Ver eventos acontecendo AGORA");
        System.out.println("7. Ver eventos já ocorridos");
        System.out.println("8. Salvar");
        System.out.println("0. Sair");
    }

    private static Usuario cadastrarUsuarioInicial() {
        System.out.println("== Cadastro de Usuário ==");
        System.out.print("Nome (enter para exemplo): ");
        String nome = sc.nextLine().trim();
        if (nome.isEmpty()) nome = "Ana Souza (Exemplo)";
        System.out.print("E-mail (enter para exemplo): ");
        String email = sc.nextLine().trim();
        if (email.isEmpty()) email = "ana.souza@example.com";
        System.out.print("Cidade (enter para exemplo): ");
        String cidade = sc.nextLine().trim();
        if (cidade.isEmpty()) cidade = "Jataí";
        return new Usuario(nome, email, cidade);
    }

    private static void cadastrarEvento() {
        System.out.println("== Novo Evento ==");
        System.out.print("Nome: ");
        String nome = sc.nextLine().trim();
        System.out.print("Endereço: ");
        String endereco = sc.nextLine().trim();
        System.out.print("Descrição: ");
        String descricao = sc.nextLine().trim();

        System.out.println("Categorias:");
        Categoria[] cats = Categoria.values();
        for (int i = 0; i < cats.length; i++) {
            System.out.printf("%d. %s%n", i + 1, cats[i]);
        }
        int idx = lerInt("Escolha a categoria: ");
        if (idx < 1 || idx > cats.length) {
            System.out.println("Categoria inválida.");
            return;
        }
        Categoria categoria = cats[idx - 1];

        System.out.print("Data e hora (dd/MM/yyyy HH:mm): ");
        String sData = sc.nextLine().trim();
        java.time.LocalDateTime horario;
        try {
            horario = java.time.LocalDateTime.parse(sData, FMT);
        } catch (Exception e) {
            System.out.println("Formato de data/hora inválido.");
            return;
        }

        Evento ev = new Evento(
                eventService.nextId(),
                nome,
                endereco,
                categoria,
                horario,
                descricao
        );
        eventService.addEvent(ev);
        System.out.println("Evento cadastrado com sucesso! ID: " + ev.getId());
    }

    private static void listarEventos() {
        System.out.println("== Listagem ==");
        System.out.println("1. Todos (ordenados por data)");
        System.out.println("2. Por categoria");
        System.out.println("3. Apenas futuros (próximos primeiro)");
        int op = lerInt("Opção: ");
        List<Evento> lista;
        switch (op) {
            case 1 -> lista = eventService.getAllSortedByDate();
            case 2 -> {
                Categoria cat = escolherCategoria();
                if (cat == null) return;
                lista = eventService.getByCategory(cat);
            }
            case 3 -> lista = eventService.getUpcomingSorted();
            default -> {
                System.out.println("Opção inválida.");
                return;
            }
        }
        if (lista.isEmpty()) System.out.println("Nenhum evento.");
        else lista.forEach(System.out::println);
    }

    private static Categoria escolherCategoria() {
        Categoria[] cats = Categoria.values();
        for (int i = 0; i < cats.length; i++) {
            System.out.printf("%d. %s%n", i + 1, cats[i]);
        }
        int idx = lerInt("Categoria: ");
        if (idx < 1 || idx > cats.length) {
            System.out.println("Categoria inválida.");
            return null;
        }
        return cats[idx - 1];
    }

    private static void participarEvento() {
        int id = lerInt("Informe o ID do evento para participar: ");
        java.util.Optional<Evento> opt = eventService.findById(id);
        if (opt.isEmpty()) {
            System.out.println("Evento não encontrado.");
            return;
        }
        boolean ok = eventService.confirmParticipation(id, usuarioAtual.getEmail());
        System.out.println(ok ? "Participação confirmada!" : "Você já estava confirmado(a) neste evento.");
    }

    private static void cancelarParticipacao() {
        int id = lerInt("Informe o ID do evento para cancelar participação: ");
        java.util.Optional<Evento> opt = eventService.findById(id);
        if (opt.isEmpty()) {
            System.out.println("Evento não encontrado.");
            return;
        }
        boolean ok = eventService.cancelParticipation(id, usuarioAtual.getEmail());
        System.out.println(ok ? "Participação cancelada." : "Você não estava confirmado(a) neste evento.");
    }

    private static void verMeusEventos() {
        List<Evento> meus = eventService.getEventsByParticipant(usuarioAtual.getEmail());
        if (meus.isEmpty()) System.out.println("Você não confirmou nenhum evento.");
        else meus.stream().sorted((a,b)->a.getHorario().compareTo(b.getHorario())).forEach(System.out::println);
    }

    private static void listarEventosAcontecendoAgora() {
        var agora = eventService.getHappeningNow();
        if (agora.isEmpty()) System.out.println("Nenhum evento acontecendo agora.");
        else agora.forEach(System.out::println);
    }

    private static void listarEventosPassados() {
        var passados = eventService.getPastSorted();
        if (passados.isEmpty()) System.out.println("Nenhum evento já ocorreu.");
        else passados.forEach(System.out::println);
    }

    private static int lerInt(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                String s = sc.nextLine().trim();
                return Integer.parseInt(s);
            } catch (NumberFormatException e) {
                System.out.println("Digite um número válido.");
            }
        }
    }
}
