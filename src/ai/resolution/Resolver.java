import java.io.*;
import java.util.*;

/**
 * Resolver.java
 * Implementa el algoritmo de resolución por refutación con trazado explicativo y separación por iteraciones.
 * Ahora también muestra las cláusulas iniciales antes de iniciar el proceso.
 */
public class Resolver {

    private List<Clause> clauses;
    private String traceFile;

    public Resolver(List<Clause> clauses, String traceFile) {
        this.clauses = new ArrayList<>(clauses);
        this.traceFile = traceFile;
    }

    public boolean resolve() throws IOException {
        try (PrintWriter pw = new PrintWriter(new FileWriter(traceFile))) {
            pw.println("INICIO DEL TRAZADO DE RESOLUCIÓN");
            pw.println("============================================================");
            pw.println("Objetivo: demostrar contradicción (cláusula vacía) a partir de las premisas dadas.");
            pw.println("El algoritmo avanza por iteraciones; en cada una se generan nuevas cláusulas resolventes.");
            pw.println("============================================================\n");

            // 🔹 Mostrar las cláusulas iniciales
            pw.println("=== CLAUSULAS INICIALES (CNF) ===");
            int idx = 1;
            for (Clause c : clauses) {
                pw.println("C" + idx++ + ": " + c);
            }
            pw.println("============================================================");
            pw.println("A continuación se inicia el proceso de resolución por refutación.\n");

            // 🔹 Estructuras auxiliares
            Set<String> seen = new HashSet<>();
            seen.addAll(clauses.stream().map(Object::toString).toList());
            int step = 1;
            int iteration = 1;

            boolean foundNew;
            do {
                foundNew = false;
                pw.println("============================================================");
                pw.println("=== ITERACIÓN " + iteration + " ===");
                pw.println("============================================================");

                List<Clause> newClauses = new ArrayList<>();

                for (int i = 0; i < clauses.size(); i++) {
                    for (int j = i + 1; j < clauses.size(); j++) {
                        Clause c1 = clauses.get(i);
                        Clause c2 = clauses.get(j);

                        Clause resolvent = tryResolve(c1, c2, pw, step, iteration);
                        if (resolvent == null) continue;

                        String repr = resolvent.toString();
                        if (resolvent.lits.isEmpty()) {
                            pw.println("✅ Se obtuvo cláusula vacía ({}).");
                            pw.println("Esto indica contradicción: la conclusión se ha probado por refutación.");
                            pw.println("============================================================");
                            pw.println("FIN DEL TRAZADO DE RESOLUCIÓN");
                            return true;
                        }
                        if (!seen.contains(repr)) {
                            seen.add(repr);
                            newClauses.add(resolvent);
                            foundNew = true;
                        }
                        step++;
                    }
                }

                if (!newClauses.isEmpty()) {
                    pw.println("------------------------------------------------------------");
                    pw.println("Nuevas cláusulas generadas en la iteración " + iteration + ":");
                    int k = 1;
                    for (Clause c : newClauses)
                        pw.println("  [" + k++ + "] " + c);
                    pw.println("Estas se añaden al conjunto de cláusulas conocidas para la siguiente iteración.");
                    pw.println("------------------------------------------------------------\n");
                    clauses.addAll(newClauses);
                } else {
                    pw.println("No se generaron nuevas cláusulas en esta iteración.");
                }

                iteration++;
            } while (foundNew);

            pw.println("❌ No se obtuvo cláusula vacía tras " + (iteration - 1) + " iteraciones.");
            pw.println("No se pudo demostrar la conclusión a partir de las premisas dadas.");
            pw.println("============================================================");
            pw.println("FIN DEL TRAZADO DE RESOLUCIÓN");
        }
        return false;
    }

    private Clause tryResolve(Clause c1, Clause c2, PrintWriter pw, int step, int iteration) {
        for (Clause.Literal l1 : c1.lits) {
            for (Clause.Literal l2 : c2.lits) {
                if (l1.neg == l2.neg) continue;
                if (!l1.pred.name.equals(l2.pred.name)) continue;
                if (l1.pred.terms.size() != l2.pred.terms.size()) continue;

                Map<String, Term> theta = Unifier.unify(l1.pred, l2.pred);
                if (theta != null) {
                    Clause resolvent = new Clause();
                    for (Clause.Literal lit : c1.lits) {
                        if (lit == l1) continue;
                        Predicate p = Unifier.applySubst(lit.pred, theta);
                        resolvent.lits.add(new Clause.Literal(lit.neg, p));
                    }
                    for (Clause.Literal lit : c2.lits) {
                        if (lit == l2) continue;
                        Predicate p = Unifier.applySubst(lit.pred, theta);
                        resolvent.lits.add(new Clause.Literal(lit.neg, p));
                    }

                    pw.println("------------------------------------------------------------");
                    pw.println("[Iteración " + iteration + " | Paso " + step + "]");
                    pw.println("Resolviendo par de cláusulas:");
                    pw.println("C1: " + c1);
                    pw.println("C2: " + c2);
                    pw.println("Descripción: Se busca un par de literales complementarios (uno positivo y otro negado)");
                    pw.println("  que puedan unificarse mediante sustitución θ.");
                    if (!theta.isEmpty())
                        pw.println("  Sustitución encontrada θ = " + theta);
                    else
                        pw.println("  No se aplicó sustitución (θ = {}).");
                    pw.println("Resultado: Resolvente = " + resolvent);
                    pw.println("------------------------------------------------------------");

                    return resolvent;
                }
            }
        }
        return null;
    }
}
