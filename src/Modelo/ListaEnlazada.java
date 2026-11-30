package Modelo;

import java.util.Iterator;

/**
 * Lista simplemente enlazada genérica.
 * Se usa para almacenar socios, pagos y asistencias en memoria.
 */
public class ListaEnlazada<T> implements Iterable<T> {

    private Nodo<T> primero;
    private Nodo<T> ultimo;
    private int tamanio;

    public ListaEnlazada() {
        this.primero = null;
        this.ultimo = null;
        this.tamanio = 0;
    }

    public boolean estaVacia() {
        return primero == null;
    }

    // Inserta al final: O(1) gracias a la referencia "ultimo"
    public void agregar(T dato) {
        Nodo<T> nuevo = new Nodo<>(dato);
        if (estaVacia()) {
            primero = nuevo;
            ultimo = nuevo;
        } else {
            ultimo.setSiguiente(nuevo);
            ultimo = nuevo;
        }
        tamanio++;
    }

    // Elimina la primera coincidencia: O(n)
    public boolean eliminar(T dato) {
        Nodo<T> actual = primero;
        Nodo<T> anterior = null;
        while (actual != null) {
            if (actual.getDato().equals(dato)) {
                if (anterior == null) {
                    primero = actual.getSiguiente();
                } else {
                    anterior.setSiguiente(actual.getSiguiente());
                }
                if (actual == ultimo) {
                    ultimo = anterior;
                }
                tamanio--;
                return true;
            }
            anterior = actual;
            actual = actual.getSiguiente();
        }
        return false;
    }

    // Devuelve el elemento en la posición indicada: O(n)
    public T obtener(int indice) {
        if (indice < 0 || indice >= tamanio) {
            return null;
        }
        Nodo<T> actual = primero;
        for (int i = 0; i < indice; i++) {
            actual = actual.getSiguiente();
        }
        return actual.getDato();
    }

    public void limpiar() {
        primero = null;
        ultimo = null;
        tamanio = 0;
    }

    public Nodo<T> getPrimero() {
        return primero;
    }

    public int getTamanio() {
        return tamanio;
    }

    // Permite recorrer la lista con for-each
    @Override
    public Iterator<T> iterator() {
        return new Iterator<T>() {
            private Nodo<T> actual = primero;

            @Override
            public boolean hasNext() {
                return actual != null;
            }

            @Override
            public T next() {
                T dato = actual.getDato();
                actual = actual.getSiguiente();
                return dato;
            }
        };
    }
}
