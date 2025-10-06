// src/ai/resolution/Parser.java

import java.util.*;
import java.util.regex.*;

/*
 * Parser simple: tokeniza y crea estructura de Formula/Term.
 * Sintaxis resumida:
 *  - quantificadores: forall x.  / exists x.
 *  - conectivos: ->, <->, &, |, ~
 *  - predicados: P(a,b), pred(X)
 *  - variables: empiezan en minúscula? -- en este parser: variables empiezan en mayúscula (X,Y) por convención del usuario.
 *
 * Este parser es robusto para ejemplos de tarea. No es un analizador completo de FOL.
 */
public class Parser {

    // Entry
    public static Formula parse(String s) {
        Tokenizer tk = new Tokenizer(s);
        return parseSentence(tk);
    }

    // Gramática simplificada:
    // sentence := quantifiers? disjunction
    // disjunction := conjunction ('|' conjunction)*
    // conjunction := implication ('&' implication)*
    // implication := unary ( '->' implication )?
    // unary := '~' unary | atom | '(' sentence ')'
    // atom := predicate | quantifier-block (handled above)
    private static Formula parseSentence(Tokenizer tk) {
        // support leading quantifiers
        if (tk.peekIs("forall") || tk.peekIs("exists")) {
            String q = tk.next(); // forall or exists
            String var = tk.next(); // variable name
            // Handle both "forall x." and "forall x (" formats
            if (tk.peekIs(".")) {
                tk.next(); // consume the dot
            } else if (tk.peekIs("(")) {
                // No dot, just continue parsing
            }
            Formula inner = parseSentence(tk);
            if (q.equals("forall")) return new Quantifier(Quantifier.Type.FORALL, var, inner);
            else return new Quantifier(Quantifier.Type.EXISTS, var, inner);
        }
        Formula left = parseImplication(tk);
        return left;
    }

    private static Formula parseImplication(Tokenizer tk) {
        Formula left = parseOr(tk);
        if (tk.peekIs("->")) {
            tk.next();
            Formula right = parseImplication(tk);
            return new Connective(Connective.Type.IMPLIES, left, right);
        }
        return left;
    }

    private static Formula parseOr(Tokenizer tk) {
        Formula left = parseAnd(tk);
        while (tk.peekIs("|")) {
            tk.next();
            Formula right = parseAnd(tk);
            left = new Connective(Connective.Type.OR, left, right);
        }
        return left;
    }

    private static Formula parseAnd(Tokenizer tk) {
        Formula left = parseUnary(tk);
        while (tk.peekIs("&")) {
            tk.next();
            Formula right = parseUnary(tk);
            left = new Connective(Connective.Type.AND, left, right);
        }
        return left;
    }

    private static Formula parseUnary(Tokenizer tk) {
        if (tk.peekIs("~")) {
            tk.next();
            Formula f = parseUnary(tk);
            return new Not(f);
        } else if (tk.peekIs("(")) {
            tk.next();
            Formula f = parseSentence(tk);
            tk.expect(")");
            return f;
        } else {
            return parseAtom(tk);
        }
    }

    private static Formula parseAtom(Tokenizer tk) {
        // predicate or boolean
        String name = tk.next();
        if (tk.peekIs("(")) {
            tk.next(); // (
            List<Term> terms = new ArrayList<>();
            if (!tk.peekIs(")")) {
                terms.add(parseTerm(tk));
                while (tk.peekIs(",")) {
                    tk.next();
                    terms.add(parseTerm(tk));
                }
            }
            tk.expect(")");
            return new Predicate(name, terms);
        } else {
            // allow atomic without parens (zero-arg)
            return new Predicate(name, Collections.emptyList());
        }
    }

    private static Term parseTerm(Tokenizer tk) {
        String tok = tk.next();
        if (tk.peekIs("(")) {
            // function-like: f( ... )
            String name = tok;
            tk.next(); // (
            List<Term> args = new ArrayList<>();
            if (!tk.peekIs(")")) {
                args.add(parseTerm(tk));
                while (tk.peekIs(",")) {
                    tk.next();
                    args.add(parseTerm(tk));
                }
            }
            tk.expect(")");
            return new Function(name, args);
        } else {
            // variable or constant: convention: variables start uppercase, constants lowercase
            if (Character.isUpperCase(tok.charAt(0))) return new Variable(tok);
            else return new Constant(tok);
        }
    }

    // Simple tokenizer inner class
    static class Tokenizer {
        List<String> tokens;
        int pos = 0;
        Tokenizer(String s) {
            tokens = new ArrayList<>();
            // normalize spacing
            s = s.replaceAll("\\(", " ( ").replaceAll("\\)", " ) ").replaceAll(",", " , ").replaceAll("\\.", " . ");
            s = s.replaceAll("->", " -> ").replaceAll("<->", " <-> ").replaceAll("&", " & ").replaceAll("\\|", " | ").replaceAll("~", " ~ ");
            String[] parts = s.trim().split("\\s+");
            for (String p : parts) if (!p.isEmpty()) tokens.add(p);
        }
        boolean hasNext() { return pos < tokens.size(); }
        String peek() { return hasNext() ? tokens.get(pos) : null; }
        String next() {
            if (!hasNext()) throw new RuntimeException("Unexpected end of tokens");
            return tokens.get(pos++);
        }
        boolean peekIs(String t) { return hasNext() && tokens.get(pos).equals(t); }
        void expect(String t) {
            String n = next();
            if (!t.equals(n)) throw new RuntimeException("Expected '" + t + "' got '" + n + "'");
        }
    }
}
