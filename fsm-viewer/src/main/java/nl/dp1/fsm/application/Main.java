package nl.dp1.fsm.application;

import nl.dp1.fsm.io.FsmParser;
import nl.dp1.fsm.io.TextFileFsmReader;
import nl.dp1.fsm.model.State;
import nl.dp1.fsm.model.StateMachine;
import nl.dp1.fsm.presentation.ConsoleTextRenderer;
import nl.dp1.fsm.presentation.GraphicalFsmRenderer;
import nl.dp1.fsm.presentation.IFsmRenderer;
import nl.dp1.fsm.validation.*;

import java.io.File;
import java.util.Arrays;
import java.util.List;
import java.util.Scanner;

public class Main {

    private static final String FSM_TESTS_DIR = "fsm_tests";

    // Current renderer — swapped at runtime via the menu.
    private static IFsmRenderer renderer  = new ConsoleTextRenderer();
    private static boolean      graphical = false;

    public static void main(String[] args) {
        FsmParser    parser    = new FsmParser(new TextFileFsmReader());
        FsmValidator validator = new FsmValidator(List.of(
                new DeterminismValidator(),
                new FinalStateValidator(),
                new CompoundTargetValidator()
        ));
        FsmController controller = new FsmController(parser, validator, renderer);

        if (args.length > 0) {
            controller.loadAndShow(args[0]);
            return;
        }

        Scanner scanner = new Scanner(System.in);
        System.out.println("=== FSM Viewer — Design Patterns 1 ===");

        while (true) {
            List<File> fsmFiles = listFsmFiles();
            if (fsmFiles.isEmpty()) {
                System.out.println("\nGeen .fsm-bestanden gevonden in '" + FSM_TESTS_DIR + "/'.");
                System.out.println("Geef pad naar .fsm-bestand (of 'stop' om te stoppen):");
                String path = scanner.nextLine().trim();
                if (path.equalsIgnoreCase("stop") || path.equalsIgnoreCase("quit")) break;
                if (path.isEmpty()) continue;
                loadAndMenu(scanner, controller, path);
            } else {
                System.out.println("\nBeschikbare FSM-bestanden:");
                for (int i = 0; i < fsmFiles.size(); i++) {
                    System.out.printf("  %d. %s%n", i, fsmFiles.get(i).getName());
                }
                System.out.println("Kies een nummer (of 'stop' om te stoppen):");
                String input = scanner.nextLine().trim();
                if (input.equalsIgnoreCase("stop") || input.equalsIgnoreCase("quit")) break;
                int keuze;
                try {
                    keuze = Integer.parseInt(input);
                } catch (NumberFormatException e) {
                    System.out.println("Voer een geldig nummer in.");
                    continue;
                }
                if (keuze < 0 || keuze >= fsmFiles.size()) {
                    System.out.println("Nummer buiten bereik.");
                    continue;
                }
                loadAndMenu(scanner, controller, fsmFiles.get(keuze).getPath());
            }
        }

        System.out.println("Tot ziens.");
    }

    private static List<File> listFsmFiles() {
        File dir = new File(FSM_TESTS_DIR);
        if (!dir.isDirectory()) return List.of();
        File[] files = dir.listFiles(f -> f.isFile() && f.getName().endsWith(".fsm"));
        if (files == null) return List.of();
        Arrays.sort(files, (a, b) -> a.getName().compareToIgnoreCase(b.getName()));
        return List.of(files);
    }

    private static void loadAndMenu(Scanner scanner, FsmController controller, String path) {
        StateMachine fsm;
        try {
            fsm = controller.load(path);
        } catch (Exception e) {
            System.out.println("Fout bij laden: " + e.getMessage());
            return;
        }
        if (fsm == null) return;
        fsmMenu(scanner, controller, fsm);
    }

    private static void fsmMenu(Scanner scanner, FsmController controller, StateMachine fsm) {
        while (true) {
            String modusLabel = graphical ? "Grafisch" : "Tekst";
            System.out.println("\nGeladen: " + fsm.getName());
            System.out.println("  1. Toon volledig diagram");
            System.out.println("  2. Toon specifieke state");
            System.out.printf ("  3. Wissel weergave  (nu: %s)%n", modusLabel);
            System.out.println("  0. Nieuw bestand laden");
            System.out.print("Keuze: ");

            String keuze = scanner.nextLine().trim();
            switch (keuze) {
                case "1" -> controller.showDiagram(fsm);
                case "2" -> stateMenu(scanner, controller, fsm);
                case "3" -> toggleRenderer(controller);
                case "0" -> { return; }
                default  -> System.out.println("Ongeldige keuze, probeer opnieuw.");
            }
        }
    }

    private static void toggleRenderer(FsmController controller) {
        graphical = !graphical;
        renderer  = graphical ? new GraphicalFsmRenderer() : new ConsoleTextRenderer();
        controller.setRenderer(renderer);
        System.out.println("Weergave gewisseld naar: " + (graphical ? "Grafisch" : "Tekst"));
    }

    private static void stateMenu(Scanner scanner, FsmController controller, StateMachine fsm) {
        List<State> states = fsm.getAllStates();
        System.out.println("\nBeschikbare states:");
        for (int i = 0; i < states.size(); i++) {
            State s = states.get(i);
            System.out.printf("  %d. [%s] %s%n", i + 1, s.getLabel(), s.getName());
        }
        System.out.print("Kies een state (nummer): ");

        String input = scanner.nextLine().trim();
        try {
            int keuze = Integer.parseInt(input);
            if (keuze < 1 || keuze > states.size()) {
                System.out.println("Nummer buiten bereik.");
                return;
            }
            controller.showElement(states.get(keuze - 1));
        } catch (NumberFormatException e) {
            System.out.println("Ongeldig nummer.");
        }
    }
}
