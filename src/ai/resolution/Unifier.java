// src/ai/resolution/Unifier.java

import java.util.*;

/*
 * Implementación del algoritmo de unificación (Robinson).
 * Devuelve substitución como Map<String, Term> (variables -> term).
 */
public class Unifier {

    public static Map<String, Term> unify(Predicate p1, Predicate p2) {
        if (!p1.name.equals(p2.name) || p1.terms.size() != p2.terms.size()) return null;
        Map<String, Term> theta = new HashMap<>();
        for (int i = 0; i < p1.terms.size(); ++i) {
            if (!unifyTerm(p1.terms.get(i), p2.terms.get(i), theta)) return null;
        }
        return theta;
    }

    private static boolean unifyTerm(Term t1, Term t2, Map<String, Term> theta) {
        t1 = substituteTerm(t1, theta);
        t2 = substituteTerm(t2, theta);
        if (t1 instanceof Variable) {
            return unifyVar((Variable)t1, t2, theta);
        } else if (t2 instanceof Variable) {
            return unifyVar((Variable)t2, t1, theta);
        } else if (t1 instanceof Constant && t2 instanceof Constant) {
            return ((Constant)t1).name.equals(((Constant)t2).name);
        } else if (t1 instanceof Function && t2 instanceof Function) {
            Function f1 = (Function)t1, f2=(Function)t2;
            if (!f1.name.equals(f2.name) || f1.args.size()!=f2.args.size()) return false;
            for (int i=0;i<f1.args.size();++i) {
                if (!unifyTerm(f1.args.get(i), f2.args.get(i), theta)) return false;
            }
            return true;
        } else return false;
    }

    private static boolean unifyVar(Variable v, Term t, Map<String, Term> theta) {
        if (theta.containsKey(v.name)) return unifyTerm(substituteTerm(theta.get(v.name), theta), t, theta);
        if (t instanceof Variable && theta.containsKey(((Variable)t).name)) return unifyTerm(v, substituteTerm(theta.get(((Variable)t).name), theta), theta);
        if (occursCheck(v, t, theta)) return false;
        theta.put(v.name, t);
        return true;
    }

    private static boolean occursCheck(Variable v, Term t, Map<String, Term> theta) {
        t = substituteTerm(t, theta);
        if (t instanceof Variable) return ((Variable)t).name.equals(v.name);
        else if (t instanceof Function) {
            for (Term arg : ((Function)t).args) if (occursCheck(v, arg, theta)) return true;
            return false;
        } else return false;
    }

    private static Term substituteTerm(Term t, Map<String, Term> theta) {
        if (t instanceof Variable && theta.containsKey(((Variable)t).name)) {
            return substituteTerm(theta.get(((Variable)t).name), theta);
        } else if (t instanceof Function) {
            Function f = (Function)t;
            List<Term> na = new ArrayList<>();
            for (Term a : f.args) na.add(substituteTerm(a, theta));
            return new Function(f.name, na);
        } else return t;
    }

    // Aplicar substitution a un predicado
    public static Predicate applySubst(Predicate p, Map<String, Term> theta) {
        List<Term> nts = new ArrayList<>();
        for (Term t : p.terms) nts.add(substituteTerm(t, theta));
        return new Predicate(p.name, nts);
    }
}
