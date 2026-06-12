package es.urjc.grafo.ABII.Algorithms;

import es.urjc.grafo.ABII.Model.Instance;
import es.urjc.grafo.ABII.Model.Solution;

import java.util.ArrayList;
import java.util.Collections;

public class Algorithm2 implements Algorithm {

    public Solution run(Instance instance) {
        // TODO: Implement this method

        String name = instance.getName();
        int numberOfElements = instance.getNumberOfElements();
        int numberOfGroups = instance.getNumberOfGroups();
        double [][]  distances = instance.getDistances();
        int sizeOfGroups = instance.getSizeOfGroups();

        ArrayList<ArrayList<Integer>> array_Groups = new ArrayList<>(numberOfGroups);
        for (int i = 0; i < numberOfGroups; i++) {
            array_Groups.add(new ArrayList<>(sizeOfGroups));
        }

        Solution solution = new Solution(GRASP(5, 0.25,
                name, numberOfElements, numberOfGroups, sizeOfGroups,  distances));

        return solution;

//        throw new UnsupportedOperationException("Not implemented yet");
    }

    // GRASP
    Integer [] GRASP(int maxIteraciones, double alpha, String name, int numberOfElements, int numberOfGroups, int sizeOfGroups, double[][] distances) {

        Integer [] Global_Solution = new Integer[maxIteraciones];
        double Global_Eval = 0;

        int iteraciones = 0;
        while (maxIteraciones > iteraciones) {
            // Fase Constructiva --- Criterio Voraz
            Integer[] asignaciones = new Integer[numberOfElements];
            ArrayList<ArrayList<Integer>> array_Groups = new ArrayList<>(numberOfGroups);
            for (int i = 0; i < numberOfGroups; i++) array_Groups.add(new ArrayList<>(sizeOfGroups));

            double best_Eval = 0;
            int grupo = 0;
            int num_AsigancionesEnGrupoActual = 0;

            int i = 0;
            asignaciones[i] = grupo;
            array_Groups.get(grupo).add(i);
            num_AsigancionesEnGrupoActual++;

            ArrayList<Integer> candidatos = new ArrayList<>();

            while (grupo < numberOfGroups) {
                int mejor = i;

                double MEJOR_EVAL = -1*Double.MIN_VALUE;
                double PEOR_EVAL = Double.MAX_VALUE;

                for (int j = 0; j < numberOfElements; j++) {
                    if (asignaciones[j] == null) {
                        double peso = distances[i][j];
                        if (MEJOR_EVAL <= peso) MEJOR_EVAL = peso;
                        if (PEOR_EVAL >= peso) PEOR_EVAL = peso;
                    }
                }

                double umbral = MEJOR_EVAL - alpha * (MEJOR_EVAL-PEOR_EVAL);

                for (int j = 0; j < numberOfElements; j++) {
                    if (asignaciones[j] == null && distances[i][j] >= umbral) {
                        candidatos.add(j);
                    }
                }


                Collections.sort(candidatos);
                mejor = candidatos.getFirst();
                candidatos.clear();


                asignaciones[mejor] = grupo;
                array_Groups.get(grupo).add(mejor);
                num_AsigancionesEnGrupoActual++;

                i = mejor;

                if (num_AsigancionesEnGrupoActual == sizeOfGroups) {
                    grupo++;
                    num_AsigancionesEnGrupoActual = 0;
                }
            }

            // Fase de búsqueda local
            best_Eval = FO(array_Groups, sizeOfGroups, distances);
            best_Eval = FI(name, asignaciones, best_Eval, array_Groups, distances);

            // Comprobar mejor solución
            if (Global_Eval <  best_Eval) {
                Global_Eval = best_Eval;
                Global_Solution = asignaciones.clone();
            }


            iteraciones++;
        }

        return Global_Solution;
    }

    //  First Improvement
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
    double FO(ArrayList<ArrayList<Integer>> array_Groups, int sizeOfGroups, double [][] distances) {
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
        return "Algorithm2";
    }
}