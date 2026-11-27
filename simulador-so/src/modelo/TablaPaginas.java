package modelo;

public class TablaPaginas {
    private final Pagina[] paginas;

    public TablaPaginas(int n) {
        paginas = new Pagina[n];
        for (int i = 0; i < n; i++) paginas[i] = new Pagina();
    }

    public int tamano() { return paginas.length; }
    public Pagina get(int i) { return paginas[i]; }
}
