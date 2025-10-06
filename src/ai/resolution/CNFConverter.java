// src/ai/resolution/CNFConverter.java

import java.util.*;
import java.util.stream.Collectors;

/*
 * CNFConverter: implementa pasos principales:
 *  - eliminar <-> y ->
 *  - mover negaciones (De Morgan)
 *  - estandarizar variables (añadir sufijos)
 *  - skolemización (reemplazar exists por funciones/constantes)
 *  - eliminar cuantificadores
 *  - distribuir OR sobre AND (forma conjuntiva)
 *
 * Notas: implementacion práctica y suficiente para ejemplos de la tarea.
 */
public class CNFConverter {

    int varCounter = 0;
    int skolemCounter = 0;

    public List<Clause> toCNFClauses(Formula f) {
        Formula noImp = eliminateImplications(f);
        Formula nnf = moveNegations(noImp);
        Formula std = standardizeVariables(nnf, new HashMap<>());
        Formula sk = skolemize(std, new HashSet<>());
        Formula removed = removeQuantifiers(sk);
        Formula distributed = distributeOrOverAnd(removed);
        // ahora extraer conjunciones como clausulas
        List<Formula> conjClauses = splitConjunctions(distributed);
        List<Clause> clauses = new ArrayList<>();
        for (Formula cf : conjClauses) {
            Clause c = new Clause();
            // cada cf es disyunción de literales
            List<Predicate> lits = new ArrayList<>();
            List<Boolean> negs = new ArrayList<>();
            extractLiterals(cf, lits, negs);
            for (int i = 0; i < lits.size(); ++i) {
                c.lits.add(new Clause.Literal(negs.get(i), lits.get(i)));
            }
            clauses.add(c);
        }
        return clauses;
    }

    private Formula eliminateImplications(Formula f) {
        if (f instanceof Connective) {
            Connective c = (Connective)f;
            Formula L = eliminateImplications(c.left);
            Formula R = eliminateImplications(c.right);
            if (c.type == Connective.Type.IMPLIES) {
                // A -> B === ~A | B
                return new Connective(Connective.Type.OR, new Not(L), R);
            } else if (c.type == Connective.Type.AND) {
                return new Connective(Connective.Type.AND, L, R);
            } else {
                return new Connective(Connective.Type.OR, L, R);
            }
        } else if (f instanceof Not) {
            Not n = (Not)f;
            return new Not(eliminateImplications(n.inner));
        } else if (f instanceof Quantifier) {
            Quantifier q = (Quantifier)f;
            return new Quantifier(q.type, q.var, eliminateImplications(q.inner));
        } else return f;
    }

    private Formula moveNegations(Formula f) {
        if (f instanceof Not) {
            Formula inner = ((Not)f).inner;
            if (inner instanceof Not) return moveNegations(((Not)inner).inner); // ~~A -> A
            if (inner instanceof Connective) {
                Connective c = (Connective)inner;
                if (c.type == Connective.Type.AND) { // ~(A & B) -> ~A | ~B
                    return new Connective(Connective.Type.OR, moveNegations(new Not(c.left)), moveNegations(new Not(c.right)));
                } else { // ~(A | B) -> ~A & ~B
                    return new Connective(Connective.Type.AND, moveNegations(new Not(c.left)), moveNegations(new Not(c.right)));
                }
            } else if (inner instanceof Quantifier) {
                Quantifier q = (Quantifier)inner;
                // ~forall x. A  -> exists x. ~A
                // ~exists x. A  -> forall x. ~A
                if (q.type == Quantifier.Type.FORALL) {
                    return new Quantifier(Quantifier.Type.EXISTS, q.var, moveNegations(new Not(q.inner)));
                } else {
                    return new Quantifier(Quantifier.Type.FORALL, q.var, moveNegations(new Not(q.inner)));
                }
            } else if (inner instanceof Predicate) {
                return new Not(inner); // literal negado
            }
        } else if (f instanceof Connective) {
            Connective c = (Connective)f;
            return new Connective(c.type, moveNegations(c.left), moveNegations(c.right));
        } else if (f instanceof Quantifier) {
            Quantifier q = (Quantifier)f;
            return new Quantifier(q.type, q.var, moveNegations(q.inner));
        }
        return f;
    }

    private Formula standardizeVariables(Formula f, Map<String,String> mapping) {
        if (f instanceof Predicate) {
            Predicate p = (Predicate)f;
            List<Term> newTerms = p.terms.stream().map(t -> standardizeTerm(t, mapping)).collect(Collectors.toList());
            return new Predicate(p.name, newTerms);
        } else if (f instanceof Not) {
            return new Not(standardizeVariables(((Not)f).inner, mapping));
        } else if (f instanceof Connective) {
            Connective c = (Connective)f;
            return new Connective(c.type, standardizeVariables(c.left, mapping), standardizeVariables(c.right, mapping));
        } else if (f instanceof Quantifier) {
            Quantifier q = (Quantifier)f;
            String newVar = q.var + "_" + (++varCounter);
            Map<String,String> newMap = new HashMap<>(mapping);
            newMap.put(q.var, newVar);
            return new Quantifier(q.type, newVar, standardizeVariables(q.inner, newMap));
        }
        return f;
    }

    private Term standardizeTerm(Term t, Map<String,String> mapping) {
        if (t instanceof Variable) {
            Variable v = (Variable)t;
            String mv = mapping.getOrDefault(v.name, v.name);
            return new Variable(mv);
        } else if (t instanceof Function) {
            Function f = (Function)t;
            List<Term> nts = f.args.stream().map(a -> standardizeTerm(a, mapping)).collect(Collectors.toList());
            return new Function(f.name, nts);
        } else return t;
    }

    private Formula skolemize(Formula f, Set<String> universalVars) {
        if (f instanceof Quantifier) {
            Quantifier q = (Quantifier)f;
            if (q.type == Quantifier.Type.FORALL) {
                // mantener variable universal en contexto
                Set<String> newUni = new HashSet<>(universalVars);
                newUni.add(q.var);
                return new Quantifier(Quantifier.Type.FORALL, q.var, skolemize(q.inner, newUni));
            } else {
                // exists -> reemplazar variable por función/constante de Skolem que depende de universalVars
                String skName = "SK" + (++skolemCounter);
                Term replacement;
                if (universalVars.isEmpty()) replacement = new Constant(skName);
                else {
                    List<Term> args = new ArrayList<>();
                    for (String uv : universalVars) args.add(new Variable(uv));
                    replacement = new Function(skName, args);
                }
                Formula replaced = substituteInFormula(q.inner, q.var, replacement);
                return skolemize(replaced, universalVars);
            }
        } else if (f instanceof Connective) {
            Connective c = (Connective)f;
            return new Connective(c.type, skolemize(c.left, universalVars), skolemize(c.right, universalVars));
        } else if (f instanceof Not) {
            return new Not(skolemize(((Not)f).inner, universalVars));
        } else return f;
    }

    private Formula substituteInFormula(Formula f, String var, Term replacement) {
        if (f instanceof Predicate) {
            Predicate p = (Predicate)f;
            List<Term> newTerms = p.terms.stream().map(t -> substituteInTerm(t, var, replacement)).collect(Collectors.toList());
            return new Predicate(p.name, newTerms);
        } else if (f instanceof Connective) {
            Connective c = (Connective)f;
            return new Connective(c.type, substituteInFormula(c.left, var, replacement), substituteInFormula(c.right, var, replacement));
        } else if (f instanceof Not) {
            return new Not(substituteInFormula(((Not)f).inner, var, replacement));
        } else if (f instanceof Quantifier) {
            Quantifier q = (Quantifier)f;
            if (q.var.equals(var)) return q; // variable ligada, no substituir
            return new Quantifier(q.type, q.var, substituteInFormula(q.inner, var, replacement));
        } else return f;
    }

    private Term substituteInTerm(Term t, String var, Term repl) {
        if (t instanceof Variable) {
            if (((Variable)t).name.equals(var)) return repl;
            else return t;
        } else if (t instanceof Function) {
            Function f = (Function)t;
            List<Term> args = f.args.stream().map(a -> substituteInTerm(a, var, repl)).collect(Collectors.toList());
            return new Function(f.name, args);
        } else return t;
    }

    private Formula removeQuantifiers(Formula f) {
        if (f instanceof Quantifier) {
            return removeQuantifiers(((Quantifier)f).inner);
        } else if (f instanceof Connective) {
            Connective c = (Connective)f;
            return new Connective(c.type, removeQuantifiers(c.left), removeQuantifiers(c.right));
        } else if (f instanceof Not) {
            return new Not(removeQuantifiers(((Not)f).inner));
        } else return f;
    }

    private Formula distributeOrOverAnd(Formula f) {
        // Si es OR y uno de los lados es AND -> distribuir
        if (f instanceof Connective) {
            Connective c = (Connective)f;
            Formula L = distributeOrOverAnd(c.left);
            Formula R = distributeOrOverAnd(c.right);
            if (c.type == Connective.Type.OR) {
                if (L instanceof Connective && ((Connective)L).type == Connective.Type.AND) {
                    Connective la = (Connective)L;
                    return new Connective(Connective.Type.AND,
                            distributeOrOverAnd(new Connective(Connective.Type.OR, la.left, R)),
                            distributeOrOverAnd(new Connective(Connective.Type.OR, la.right, R)));
                } else if (R instanceof Connective && ((Connective)R).type == Connective.Type.AND) {
                    Connective ra = (Connective)R;
                    return new Connective(Connective.Type.AND,
                            distributeOrOverAnd(new Connective(Connective.Type.OR, L, ra.left)),
                            distributeOrOverAnd(new Connective(Connective.Type.OR, L, ra.right)));
                } else {
                    return new Connective(Connective.Type.OR, L, R);
                }
            } else if (c.type == Connective.Type.AND) {
                return new Connective(Connective.Type.AND, L, R);
            } else {
                return new Connective(Connective.Type.OR, L, R);
            }
        } else if (f instanceof Not) {
            return new Not(distributeOrOverAnd(((Not)f).inner));
        } else return f;
    }

    private List<Formula> splitConjunctions(Formula f) {
        if (f instanceof Connective && ((Connective)f).type == Connective.Type.AND) {
            List<Formula> left = splitConjunctions(((Connective)f).left);
            List<Formula> right = splitConjunctions(((Connective)f).right);
            List<Formula> combined = new ArrayList<>();
            combined.addAll(left); combined.addAll(right);
            return combined;
        } else {
            return Collections.singletonList(f);
        }
    }

    private void extractLiterals(Formula f, List<Predicate> preds, List<Boolean> negs) {
        if (f instanceof Connective && ((Connective)f).type == Connective.Type.OR) {
            extractLiterals(((Connective)f).left, preds, negs);
            extractLiterals(((Connective)f).right, preds, negs);
        } else if (f instanceof Not) {
            Formula in = ((Not)f).inner;
            if (in instanceof Predicate) {
                preds.add((Predicate)in);
                negs.add(true);
            } else {
                // raro, pero tratar recursivamente
                extractLiterals(in, preds, negs);
            }
        } else if (f instanceof Predicate) {
            preds.add((Predicate)f);
            negs.add(false);
        } else {
            // caso: literal extraño
            preds.add(new Predicate(f.toString(), Collections.emptyList()));
            negs.add(false);
        }
    }
}
