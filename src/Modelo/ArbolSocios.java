package Modelo;

/**
 * Árbol Binario de Búsqueda (ABB) ordenado por DNI.
 * Permite buscar a un socio en recepción en O(log n) en promedio,
 * en lugar de recorrer toda la lista.
 */
public class ArbolSocios {

    private NodoArbol raiz;
    private int tamanio;

    public ArbolSocios() {
        raiz = null;
        tamanio = 0;
    }

    public boolean estaVacio() {
        return raiz == null;
    }

    public void insertar(M_Socio socio) {
        raiz = insertarRec(raiz, socio);
    }

    private NodoArbol insertarRec(NodoArbol nodo, M_Socio socio) {
        if (nodo == null) {
            tamanio++;
            return new NodoArbol(socio);
        }
        int cmp = socio.getDni().compareTo(nodo.getSocio().getDni());
        if (cmp < 0) {
            nodo.setIzquierda(insertarRec(nodo.getIzquierda(), socio));
        } else if (cmp > 0) {
            nodo.setDerecha(insertarRec(nodo.getDerecha(), socio));
        } else {
            nodo.setSocio(socio); // DNI repetido: se actualizan los datos
        }
        return nodo;
    }

    // Búsqueda iterativa por DNI
    public M_Socio buscar(String dni) {
        NodoArbol actual = raiz;
        while (actual != null) {
            int cmp = dni.compareTo(actual.getSocio().getDni());
            if (cmp == 0) {
                return actual.getSocio();
            }
            actual = (cmp < 0) ? actual.getIzquierda() : actual.getDerecha();
        }
        return null;
    }

    public void eliminar(String dni) {
        raiz = eliminarRec(raiz, dni);
    }

    private NodoArbol eliminarRec(NodoArbol nodo, String dni) {
        if (nodo == null) {
            return null;
        }
        int cmp = dni.compareTo(nodo.getSocio().getDni());
        if (cmp < 0) {
            nodo.setIzquierda(eliminarRec(nodo.getIzquierda(), dni));
        } else if (cmp > 0) {
            nodo.setDerecha(eliminarRec(nodo.getDerecha(), dni));
        } else {
            // Caso 1 y 2: cero o un hijo
            if (nodo.getIzquierda() == null) {
                tamanio--;
                return nodo.getDerecha();
            }
            if (nodo.getDerecha() == null) {
                tamanio--;
                return nodo.getIzquierda();
            }
            // Caso 3: dos hijos -> se reemplaza por el sucesor (mínimo del subárbol derecho)
            NodoArbol sucesor = nodo.getDerecha();
            while (sucesor.getIzquierda() != null) {
                sucesor = sucesor.getIzquierda();
            }
            nodo.setSocio(sucesor.getSocio());
            nodo.setDerecha(eliminarRec(nodo.getDerecha(), sucesor.getSocio().getDni()));
        }
        return nodo;
    }

    // Recorrido inorden: devuelve los socios ordenados por DNI
    public ListaEnlazada<M_Socio> inOrden() {
        ListaEnlazada<M_Socio> lista = new ListaEnlazada<>();
        inOrdenRec(raiz, lista);
        return lista;
    }

    private void inOrdenRec(NodoArbol nodo, ListaEnlazada<M_Socio> lista) {
        if (nodo != null) {
            inOrdenRec(nodo.getIzquierda(), lista);
            lista.agregar(nodo.getSocio());
            inOrdenRec(nodo.getDerecha(), lista);
        }
    }

    public int altura() {
        return alturaRec(raiz);
    }

    private int alturaRec(NodoArbol nodo) {
        if (nodo == null) {
            return 0;
        }
        return 1 + Math.max(alturaRec(nodo.getIzquierda()), alturaRec(nodo.getDerecha()));
    }

    public void limpiar() {
        raiz = null;
        tamanio = 0;
    }

    public NodoArbol getRaiz() {
        return raiz;
    }

    public int getTamanio() {
        return tamanio;
    }
}
