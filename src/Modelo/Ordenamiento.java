package Modelo;

/**
 * Algoritmos de ordenamiento y búsqueda usados en los reportes.
 */
public class Ordenamiento {

    // Convierte la lista enlazada a arreglo para poder ordenarla por índice
    public static M_Socio[] aArreglo(ListaEnlazada<M_Socio> lista) {
        M_Socio[] arr = new M_Socio[lista.getTamanio()];
        Nodo<M_Socio> actual = lista.getPrimero();
        int i = 0;
        while (actual != null) {
            arr[i++] = actual.getDato();
            actual = actual.getSiguiente();
        }
        return arr;
    }

    // QuickSort por apellidos (A-Z) - O(n log n) en promedio
    public static void quickSortPorApellido(M_Socio[] arr, int inicio, int fin) {
        if (inicio < fin) {
            int p = particion(arr, inicio, fin);
            quickSortPorApellido(arr, inicio, p - 1);
            quickSortPorApellido(arr, p + 1, fin);
        }
    }

    private static int particion(M_Socio[] arr, int inicio, int fin) {
        String pivote = arr[fin].getApellidos();
        int i = inicio - 1;
        for (int j = inicio; j < fin; j++) {
            if (arr[j].getApellidos().compareToIgnoreCase(pivote) <= 0) {
                i++;
                M_Socio tmp = arr[i];
                arr[i] = arr[j];
                arr[j] = tmp;
            }
        }
        M_Socio tmp = arr[i + 1];
        arr[i + 1] = arr[fin];
        arr[fin] = tmp;
        return i + 1;
    }

    // Ordenamiento por inserción según días restantes de membresía (los que vencen antes, primero)
    public static void insercionPorVencimiento(M_Socio[] arr) {
        for (int i = 1; i < arr.length; i++) {
            M_Socio clave = arr[i];
            int j = i - 1;
            while (j >= 0 && arr[j].getFechaVencimiento().isAfter(clave.getFechaVencimiento())) {
                arr[j + 1] = arr[j];
                j--;
            }
            arr[j + 1] = clave;
        }
    }

    // Búsqueda binaria por apellido sobre un arreglo YA ordenado - O(log n)
    public static int busquedaBinariaApellido(M_Socio[] arr, String apellido) {
        int izq = 0, der = arr.length - 1;
        while (izq <= der) {
            int medio = (izq + der) / 2;
            int cmp = arr[medio].getApellidos().compareToIgnoreCase(apellido);
            if (cmp == 0) {
                return medio;
            } else if (cmp < 0) {
                izq = medio + 1;
            } else {
                der = medio - 1;
            }
        }
        return -1;
    }
}
