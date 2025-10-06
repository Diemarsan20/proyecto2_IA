import java.util.*;
import java.util.stream.Collectors;

/**
 * Representación de fórmulas y términos para el motor de resolución.
 * Muestra los símbolos lógicos correctamente:
 *  ¬  → Negación
 *  ∧  → Conjunción
 *  V  → Disyunción
 *  →  → Implicación
 *  ∀, ∃ → Cuantificadores
 */

abstract class Formula {
    public abstract String toString();
}

/* ---------- Predicados ---------- */
class Predicate extends Formula {
    String name;
    List<Term> terms;

    public Predicate(String name, List<Term> terms) {
        this.name = name;
        this.terms = terms;
    }

    public String toString() {
        return name + "(" + terms.stream().map(Object::toString).collect(Collectors.joining(", ")) + ")";
    }
}

/* ---------- Conectivos ---------- */
class Connective extends Formula {
    enum Type { AND, OR, IMPLIES }
    Type type;
    Formula left, right;

    public Connective(Type t, Formula l, Formula r) {
        type = t; left = l; right = r;
    }

    public String toString() {
        String symbol = switch (type) {
            case AND -> " ∧ ";
            case OR -> " V "; // ✅ Disyunción mostrada con 'V'
            case IMPLIES -> " → ";
        };
        return "(" + left + symbol + right + ")";
    }
}

/* ---------- Negación ---------- */
class Not extends Formula {
    Formula inner;
    public Not(Formula f) { inner = f; }
    public String toString() { return "¬" + inner; }
}

/* ---------- Cuantificadores ---------- */
class Quantifier extends Formula {
    enum Type { FORALL, EXISTS }
    Type type;
    String var;
    Formula inner;

    public Quantifier(Type t, String v, Formula f) {
        type = t; var = v; inner = f;
    }

    public String toString() {
        String symbol = (type == Type.FORALL) ? "∀" : "∃";
        return symbol + var + ".(" + inner + ")";
    }
}

/* ---------- Términos ---------- */
abstract class Term {
    public abstract String toString();
}

class Variable extends Term {
    String name; public Variable(String n){ name=n; }
    public String toString(){ return name; }
}

class Constant extends Term {
    String name; public Constant(String n){ name=n; }
    public String toString(){ return name; }
}

class Function extends Term {
    String name; List<Term> args;
    public Function(String n, List<Term> a){ name=n; args=a; }
    public String toString(){ return name + "(" + args.stream().map(Object::toString).collect(Collectors.joining(", ")) + ")"; }
}

/* ---------- Cláusulas ---------- */
class Clause {
    static class Literal {
        boolean neg;
        Predicate pred;
        public Literal(boolean n, Predicate p){ neg=n; pred=p; }

        public String toString(){ return (neg ? "¬" : "") + pred.toString(); }

        @Override public boolean equals(Object o){
            if(!(o instanceof Literal)) return false;
            Literal l=(Literal)o;
            return neg==l.neg && pred.toString().equals(l.pred.toString());
        }
        @Override public int hashCode(){ return Objects.hash(neg, pred.toString()); }
    }

    Set<Literal> lits = new LinkedHashSet<>();
    public Clause() {}
    public Clause(Collection<Literal> c){ lits.addAll(c); }

    public String toString(){
        if (lits.isEmpty()) return "{}";
        return lits.stream().map(Object::toString).collect(Collectors.joining(" V ")); // ✅ Disyunción con 'V'
    }
}
