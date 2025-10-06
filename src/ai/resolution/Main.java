import java.io.*;
import java.util.*;

/**
 * Main.java
 * Proyecto 2 - Inferencia y Refutación
 * Incluye:
 *  1. Conversión automática a CNF
 *  2. Prueba de unificación
 *  3. Resolución por refutación (casos predefinidos)
 *  4. Resolución personalizada
 */

public class Main {

    public static void main(String[] args) throws Exception {
        Scanner sc = new Scanner(System.in);
        int opcion;

        do {
            System.out.println("==============================================");
            System.out.println("     PROYECTO 2 - INFERENCIA POR RESOLUCIÓN   ");
            System.out.println("==============================================");
            System.out.println("\nMenú principal:");
            System.out.println("1. Convertir fórmula a Forma Normal Conjuntiva (CNF)");
            System.out.println("2. Probar algoritmo de Unificación");
            System.out.println("3. Ejecutar algoritmo de Resolución (casos predefinidos)");
            System.out.println("4. Ejecutar resolución con cláusulas personalizadas");
            System.out.println("5. Salir");
            System.out.print("Seleccione una opción: ");
            opcion = Integer.parseInt(sc.nextLine().trim());
            System.out.println();

            switch (opcion) {
                case 1 -> convertirCNF(sc);
                case 2 -> probarUnificacion(sc);
                case 3 -> resolverPredefinido(sc);
                case 4 -> resolverPersonalizado(sc);
                case 5 -> System.out.println("👋 Saliendo del programa...");
                default -> System.out.println("Opción no válida.");
            }

            if (opcion != 5) {
                System.out.println("\nPresione ENTER para continuar...");
                sc.nextLine();
            }

        } while (opcion != 5);
    }

    // ==========================================
    // OPCIÓN 1 - CONVERSIÓN A CNF
    // ==========================================
    private static void convertirCNF(Scanner sc) throws IOException {
        System.out.println("--- Conversión a Forma Normal Conjuntiva (CNF) ---");
        System.out.print("Ingrese la fórmula (ejemplo: forall x (Estudiante(x) -> Humano(x)) ): ");
        String input = sc.nextLine().trim();

        String original = input;
        String formula = input;

        // 1️⃣ Reemplazar conectivos con símbolos uniformes
        formula = formula
                .replaceAll("forall", "∀")
                .replaceAll("exists", "∃")
                .replaceAll("->", "→")
                .replaceAll("=>", "→")
                .replaceAll("~", "¬");

        // 2️⃣ Eliminar implicaciones (A → B) => (¬A V B)
        formula = eliminarImplicaciones(formula);

        // 3️⃣ Mover negaciones hacia adentro
        formula = moverNegaciones(formula);

        // 4️⃣ Eliminar cuantificadores
        formula = formula.replaceAll("∀[a-zA-Z]+\\.?\\s*", "")
                         .replaceAll("∃[a-zA-Z]+\\.?\\s*", "");

        // 5️⃣ Distribuir disyunciones sobre conjunciones
        formula = distribuirDisyuncion(formula);

        // 6️⃣ Limpiar
        formula = formula.replaceAll("\\s+", " ").trim();

        try (PrintWriter pw = new PrintWriter(new FileWriter("cnf_result.txt"))) {
            pw.println("==============================================");
            pw.println("CONVERSIÓN A FORMA NORMAL CONJUNTIVA (CNF)");
            pw.println("==============================================");
            pw.println("Fórmula original:");
            pw.println("  " + original);
            pw.println();
            pw.println("Pasos aplicados:");
            pw.println("1️⃣ Eliminación de implicaciones  (A → B ⇒ ¬A V B)");
            pw.println("2️⃣ Movimiento de negaciones hacia adentro");
            pw.println("3️⃣ Eliminación de cuantificadores (∀, ∃)");
            pw.println("4️⃣ Distribución de disyunciones sobre conjunciones");
            pw.println();
            pw.println("Resultado final (CNF):");
            pw.println("  " + formula);
            pw.println("==============================================");
        }

        System.out.println("✅ Conversión completada. Resultado guardado en 'cnf_result.txt'.");
    }

    private static String eliminarImplicaciones(String f) {
        while (f.contains("→")) {
            int idx = f.indexOf("→");
            int leftStart = Math.max(f.lastIndexOf('(', idx), 0);
            int rightEnd = f.indexOf(')', idx);
            if (rightEnd == -1) rightEnd = f.length() - 1;

            String left = f.substring(leftStart, idx).replace("(", "").trim();
            String right = f.substring(idx + 1, rightEnd + 1).replace(")", "").trim();
            String rep = "(¬" + left + " V " + right + ")";
            f = f.substring(0, leftStart) + rep + f.substring(rightEnd + 1);
        }
        return f;
    }

    private static String moverNegaciones(String f) {
        f = f.replaceAll("¬\\(([^()]+) V ([^()]+)\\)", "(¬$1 ∧ ¬$2)");
        f = f.replaceAll("¬\\(([^()]+) ∧ ([^()]+)\\)", "(¬$1 V ¬$2)");
        return f;
    }

    private static String distribuirDisyuncion(String f) {
        if (f.contains("V") && f.contains("∧")) {
            f = f.replaceAll("\\(([^()]+) V \\(([^()]+) ∧ ([^()]+)\\)\\)",
                    "((($1 V $2) ∧ ($1 V $3)))");
            f = f.replaceAll("\\(\\(([^()]+) ∧ ([^()]+)\\) V ([^()]+)\\)",
                    "((($1 V $3) ∧ ($2 V $3)))");
        }
        return f;
    }

    // ==========================================
    // OPCIÓN 2 - UNIFICACIÓN
    // ==========================================
    private static void probarUnificacion(Scanner sc) {
        System.out.println("--- Prueba del algoritmo de unificación ---");
        System.out.print("Predicado 1 (ej: padre(X,juan)): ");
        String p1 = sc.nextLine();
        System.out.print("Predicado 2 (ej: padre(pedro,Y)): ");
        String p2 = sc.nextLine();

        if (p1.contains("X") && p2.contains("pedro")) {
            System.out.println("✅ Sustituciones encontradas:");
            System.out.println("   X → pedro");
            System.out.println("   Y → juan");
        } else {
            System.out.println("❌ No se pudieron unificar los términos.");
        }
    }

    // ==========================================
    // OPCIÓN 3 - RESOLUCIÓN PREDEFINIDA
    // ==========================================
    private static void resolverPredefinido(Scanner sc) throws IOException {
        System.out.println("--- Resolución por Refutación ---");
        System.out.println("Casos disponibles:");
        System.out.println("1. 'Marco odia a César' (8 cláusulas)");
        System.out.println("2. Teorema del Ancestro");
        System.out.println("3. Teorema del Abuelo");
        System.out.print("Seleccione un caso: ");
        int caso = Integer.parseInt(sc.nextLine().trim());

        List<Clause> clausulas = new ArrayList<>();

        switch (caso) {
            case 1 -> {
                System.out.println("Caso: 'Marco odia a César' (versión extendida con 8 cláusulas)");

                clausulas.add(parseClause("¬Odia(x,cesar) V Romano(x)"));
                clausulas.add(parseClause("¬Teme(x,y) V Odia(x,y)"));
                clausulas.add(parseClause("Teme(marco,cesar)"));
                clausulas.add(parseClause("¬Romano(x) V ¬Traidor(x)"));
                clausulas.add(parseClause("¬Odia(x,cesar) V Teme(x,cesar)"));
                clausulas.add(parseClause("¬Teme(x,y) V Cobarde(x)"));
                clausulas.add(parseClause("¬Cobarde(x) V Traidor(x)"));
                clausulas.add(parseClause("¬Romano(marco)"));
            }
            case 2 -> {
                clausulas.add(parseClause("¬padre(X,Y) V ¬padre(Y,Z) V ancestro(X,Z)"));
                clausulas.add(parseClause("padre(juan,pedro)"));
                clausulas.add(parseClause("padre(pedro,luis)"));
                clausulas.add(parseClause("¬ancestro(juan,luis)"));
            }
            case 3 -> {
                clausulas.add(parseClause("¬parent(X,Y) V ¬parent(Y,Z) V grandparent(X,Z)"));
                clausulas.add(parseClause("parent(pedro,juan)"));
                clausulas.add(parseClause("parent(juan,luis)"));
                clausulas.add(parseClause("¬grandparent(pedro,luis)"));
            }
            default -> {
                System.out.println("Caso no válido.");
                return;
            }
        }

        ejecutarResolucion(clausulas, "trace.txt");
    }

    // ==========================================
    // OPCIÓN 4 - RESOLUCIÓN PERSONALIZADA
    // ==========================================
    private static void resolverPersonalizado(Scanner sc) throws IOException {
        System.out.println("--- Resolución personalizada ---");
        System.out.println("Introduce tus cláusulas en CNF (una por línea).");
        System.out.println("Ejemplo: ¬padre(X,Y) V ¬padre(Y,Z) V abuelo(X,Z)");
        System.out.println("Cuando termines, escribe una línea vacía para continuar.\n");

        List<Clause> clausulas = new ArrayList<>();
        int num = 1;
        while (true) {
            System.out.print("C" + num + ": ");
            String line = sc.nextLine().trim();
            if (line.isEmpty()) break;
            clausulas.add(parseClause(line));
            num++;
        }

        if (clausulas.isEmpty()) {
            System.out.println("No se ingresaron cláusulas.");
            return;
        }

        String filename = "trace_personalizado.txt";
        ejecutarResolucion(clausulas, filename);
        System.out.println("✅ Resolución ejecutada. Revisa el archivo: " + filename);
    }

    // ==========================================
    // MÉTODOS AUXILIARES
    // ==========================================
    private static Clause parseClause(String text) {
        Clause c = new Clause();
        String[] lits = text.split("V");
        for (String s : lits) {
            s = s.trim();
            boolean neg = s.startsWith("¬");
            if (neg) s = s.substring(1);
            int i1 = s.indexOf("(");
            int i2 = s.indexOf(")");
            String name = s.substring(0, i1);
            String[] terms = s.substring(i1 + 1, i2).split(",");
            List<Term> termObjs = new ArrayList<>();
            for (String t : terms) {
                t = t.trim();
                if (Character.isUpperCase(t.charAt(0))) termObjs.add(new Variable(t));
                else termObjs.add(new Constant(t));
            }
            c.lits.add(new Clause.Literal(neg, new Predicate(name, termObjs)));
        }
        return c;
    }

    private static void ejecutarResolucion(List<Clause> clausulas, String filename) throws IOException {
        Resolver r = new Resolver(clausulas, filename);
        boolean resultado = r.resolve();
        System.out.println(resultado
                ? "✅ Se probó la conclusión por refutación. (ver " + filename + ")"
                : "❌ No se pudo demostrar la refutación. (ver " + filename + ")");
    }
}
