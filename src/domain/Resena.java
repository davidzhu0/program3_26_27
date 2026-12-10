//IAG (herramienta: Claude)
//SIN CAMBIOS
package domain;

public class Resena {
	private Pelicula pelicula;
	private String usuario;
	private String texto;
	private int notaGeneral;
	private int notaDireccion;
	private int notaReparto;

	public Resena() {
		super();
	}

	public Resena(Pelicula pelicula, String usuario, String texto) {
		super();
		this.pelicula = pelicula;
		this.usuario = usuario;
		this.texto = texto;
	}
	public Resena(Pelicula pelicula, String usuario, String texto, int notaGeneral, int notaDireccion, int notaReparto) {
		this(pelicula, usuario, texto);
		this.notaGeneral = notaGeneral;
		this.notaDireccion = notaDireccion;
		this.notaReparto = notaReparto;
	}

	public Pelicula getPelicula() {
		return pelicula;
	}

	public void setPelicula(Pelicula pelicula) {
		this.pelicula = pelicula;
	}

	public String getUsuario() {
		return usuario;
	}

	public void setUsuario(String usuario) {
		this.usuario = usuario;
	}

	public String getTexto() {
		return texto;
	}

	public void setTexto(String texto) {
		this.texto = texto;
	}
	public int getNotaGeneral() {
		return notaGeneral;
	}

	public int getNotaDireccion() {
		return notaDireccion;
	}

	public int getNotaReparto() {
		return notaReparto;
	}

	@Override
	public String toString() {
		return "Reseña [pelicula=" + pelicula.getNombre() + ", usuario=" + usuario + ", texto=" + texto + "]";
	}
}