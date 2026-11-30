package Modelo;

/**
 * Nodo del árbol binario de búsqueda de socios.
 */
public class NodoArbol {

    private M_Socio socio;
    private NodoArbol izquierda;
    private NodoArbol derecha;

    public NodoArbol(M_Socio socio) {
        this.socio = socio;
        this.izquierda = null;
        this.derecha = null;
    }

    public M_Socio getSocio() {
        return socio;
    }

    public void setSocio(M_Socio socio) {
        this.socio = socio;
    }

    public NodoArbol getIzquierda() {
        return izquierda;
    }

    public void setIzquierda(NodoArbol izquierda) {
        this.izquierda = izquierda;
    }

    public NodoArbol getDerecha() {
        return derecha;
    }

    public void setDerecha(NodoArbol derecha) {
        this.derecha = derecha;
    }
}
