package Modelo;

/**
 * Cola (FIFO) implementada con nodos enlazados.
 * Representa la fila de socios que esperan pasar por recepción:
 * el primero que llega es el primero en ingresar.
 */
public class ColaIngreso<T> {

    private Nodo<T> frente;
    private Nodo<T> fin;
    private int tamanio;

    public ColaIngreso() {
        frente = null;
        fin = null;
        tamanio = 0;
    }

    public boolean estaVacia() {
        return frente == null;
    }

    // Encolar: agrega al final de la fila - O(1)
    public void encolar(T dato) {
        Nodo<T> nuevo = new Nodo<>(dato);
        if (estaVacia()) {
            frente = nuevo;
        } else {
            fin.setSiguiente(nuevo);
        }
        fin = nuevo;
        tamanio++;
    }

    // Desencolar: atiende al primero de la fila - O(1)
    public T desencolar() {
        if (estaVacia()) {
            return null;
        }
        T dato = frente.getDato();
        frente = frente.getSiguiente();
        if (frente == null) {
            fin = null;
        }
        tamanio--;
        return dato;
    }

    public T verFrente() {
        return estaVacia() ? null : frente.getDato();
    }

    public Nodo<T> getFrente() {
        return frente;
    }

    public int getTamanio() {
        return tamanio;
    }
}
