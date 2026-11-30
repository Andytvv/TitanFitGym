package Modelo;

/**
 * Pila (LIFO) implementada con nodos enlazados.
 * Guarda el historial de operaciones del sistema: la última
 * acción realizada es la primera que se muestra.
 */
public class PilaHistorial<T> {

    private Nodo<T> cima;
    private int tamanio;

    public PilaHistorial() {
        cima = null;
        tamanio = 0;
    }

    public boolean estaVacia() {
        return cima == null;
    }

    // Apilar: O(1)
    public void apilar(T dato) {
        Nodo<T> nuevo = new Nodo<>(dato);
        nuevo.setSiguiente(cima);
        cima = nuevo;
        tamanio++;
    }

    // Desapilar: O(1)
    public T desapilar() {
        if (estaVacia()) {
            return null;
        }
        T dato = cima.getDato();
        cima = cima.getSiguiente();
        tamanio--;
        return dato;
    }

    public T verCima() {
        return estaVacia() ? null : cima.getDato();
    }

    public Nodo<T> getCima() {
        return cima;
    }

    public int getTamanio() {
        return tamanio;
    }
}
