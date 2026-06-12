package es.urjc.grafo.ABII.Algorithms;

import es.urjc.grafo.ABII.Model.Instance;
import es.urjc.grafo.ABII.Model.Solution;

import java.util.ArrayList;
import java.util.Collections;

public class Algorithm1 implements Algorithm {

    public Solution run(Instance instance) {
        // TODO: Implement this method

        String name = instance.getName();
        int numberOfElements = instance.getNumberOfElements();
        int numberOfGroups = instance.getNumberOfGroups();
        double [][]  distances = instance.getDistances();
        int sizeOfGroups = instance.getSizeOfGroups();

//        Solution solution = new Solution(IG(45, 0.15,
//                name, numberOfElements, numberOfGroups, sizeOfGroups, distances));

                Solution solution = new Solution(IG(3, 0.15,
                name, numberOfElements, numberOfGroups, sizeOfGroups, distances));


        return solution;
//        throw new UnsupportedOperationException("Not implemented yet");
    }

    // Iterated Greedy
    Integer [] IG(int MAX_Iteraciones, double p_ruin, String name, int numberOfElements, int numberOfGroups, int sizeOfGroups, double [][] distances) {
        Integer[] asignaciones = new Integer[numberOfElements];
        ArrayList<ArrayList<Integer>> array_Groups = new ArrayList<>(numberOfGroups);
        for (int i = 0; i < numberOfGroups; i++) array_Groups.add(new ArrayList<>(sizeOfGroups));

        int grupo = 0;
        int num_AsigancionesEnGrupoActual = 0;

        int persona_actual = 0;
        array_Groups.get(grupo).add(persona_actual);
        asignaciones[persona_actual] = grupo;
        num_AsigancionesEnGrupoActual++;

        while (grupo < numberOfGroups) {
            double mejorPuntuacion_local = -1;
            int siguiente = -1;
            for (int i = 0; i < numberOfElements; i++) {
                if (asignaciones[i] == null && distances[persona_actual][i] >= mejorPuntuacion_local) {
                    siguiente = i;
                    mejorPuntuacion_local = distances[persona_actual][i];
                }
            }

            asignaciones[siguiente] = grupo;
            array_Groups.get(grupo).add(siguiente);
            num_AsigancionesEnGrupoActual++;
            persona_actual = siguiente;

            if (sizeOfGroups == num_AsigancionesEnGrupoActual) {
                grupo++;
                num_AsigancionesEnGrupoActual = 0;
            }
        }

        double best_Eval = FO(array_Groups, distances);
        best_Eval = FI(name, asignaciones, best_Eval, array_Groups, distances);

        Integer [] candidate_Asignaciones;

        for (int i = 0; i < MAX_Iteraciones; i++) {
            ArrayList<ArrayList<Integer>> candidate = new ArrayList<>(numberOfGroups);
            for (ArrayList<Integer> group : array_Groups) candidate.add(new ArrayList<>(group));
            candidate_Asignaciones = asignaciones.clone();
            destroyAndReconstruct(candidate, p_ruin, candidate_Asignaciones);
            double candidate_Eval = FO(candidate, distances);
            candidate_Eval = FI(name, candidate_Asignaciones, candidate_Eval, candidate, distances);
            if (candidate_Eval > best_Eval) {
                best_Eval = candidate_Eval;
                array_Groups = new ArrayList<>(numberOfGroups);
                for (ArrayList<Integer> group : candidate) array_Groups.add(new ArrayList<>(group));
                asignaciones = candidate_Asignaciones.clone();
            }
        }

        return asignaciones;
    }

    // Destruyo parcialmente las asignaciones y después reconstruyo con otras asignaciones
    void destroyAndReconstruct(ArrayList<ArrayList<Integer>> solution, double alpha, Integer [] asig) {
        int numberOfGroups = solution.size();
        int sizeOfGroup = solution.getFirst().size();
        int N = (int) Math.round(alpha*sizeOfGroup);

        ArrayList<Integer> redistribute = new ArrayList<>(N*numberOfGroups);

        for (ArrayList<Integer> group : solution) {
            Collections.shuffle(group);
            for (int i = 0; i < N; i++) {
                redistribute.add(group.get(i));
            }
        }

        Collections.shuffle(redistribute);
        int i = 0;
        int g = 0;
        for (ArrayList<Integer> group : solution) {
            for (int j=0; j<N; j++) {
                group.set(j, redistribute.get(i));
                asig[redistribute.get(i)] = g;
                i++;
            } g++;
        }

    }

    // First Improvement
    double FI(String name, Integer [] sol, double best_Eval, ArrayList<ArrayList<Integer>> array_Groups, double [][] distances) {

        boolean improvment = true;
        while (improvment) {
            improvment = false;

            for (int i = 0; i < sol.length; i++) {
                int Gx = sol[i];
                int px = array_Groups.get(Gx).lastIndexOf(i);
                for  (int j = 0; j < sol.length; j++) {
                    int  Gy = sol[j];
                    int py = array_Groups.get(Gy).lastIndexOf(j);
                    if (px == -1 || py == -1 || Gy == -1 || Gx == -1) {
                        int algo;
                    };
                    double eval_Cand = eval_if_SWAP(best_Eval, array_Groups, Gx, Gy, px, py, distances);
                    if (eval_Cand > best_Eval) {
                        best_Eval = eval_Cand;
                        SWAP_Sol(sol, i, j);
                        SWAP_ArrayGroups(array_Groups, Gx, Gy, px, py);
                        improvment = true;
                        break;
                    }
                } if (improvment) break;
            }
        } return best_Eval;
    }

    // Evaluacion de las asignaciones
    double FO(ArrayList<ArrayList<Integer>> array_Groups, double [][] distances) {
        int sizeOfGroups = array_Groups.getFirst().size();
        double suma = 0;
        for (ArrayList<Integer> asignaciones : array_Groups) {
            for (int i = 0; i < sizeOfGroups; i++) {
                for (int j = i+1; j < sizeOfGroups; j++) {
                    suma += distances[asignaciones.get(i)][asignaciones.get(j)];
                }
            }
        } return suma;
    }

    // Movimientos
    void SWAP_ArrayGroups(ArrayList<ArrayList<Integer>> array_Groups, int Gx, int Gy, int px, int py) {
        int temp = array_Groups.get(Gx).get(px);
        array_Groups.get(Gx).set(px, array_Groups.get(Gy).get(py));
        array_Groups.get(Gy).set(py, temp);
    }
    void SWAP_Sol(Integer [] sol, int i, int j) {
        int tmp =  sol[i];
        sol[i] = sol[j];
        sol[j] = tmp;
    }

    // Cálculo de puntuación si hacemos movimiento de manera mucho más eficiente
    double eval_if_SWAP(double act_Eval, ArrayList<ArrayList<Integer>> array_Groups, int Gx, int Gy, int px, int py, double[][] distances) {
        if (Gx == Gy && px == py) return act_Eval;
        double removed = 0;
        double added = 0;

        int idx = array_Groups.get(Gx).get(px);
        int idy = array_Groups.get(Gy).get(py);

        for (int  i = 0; i < array_Groups.getFirst().size(); i++) {
            removed += distances[idx][array_Groups.get(Gx).get(i)];
            removed += distances[idy][array_Groups.get(Gy).get(i)];
            if (py != i) added += distances[idx][array_Groups.get(Gy).get(i)];
            if (px != i) added += distances[idy][array_Groups.get(Gx).get(i)];
        }

        return act_Eval + (added - removed);
    }


    public String toString() {
        return "Algorithm1";
    }
}
