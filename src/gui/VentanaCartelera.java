package gui;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

import domain.Pelicula;
import domain.Sesion;
import domain.Usuario;


public class VentanaCartelera extends JFrame {
	
	private static final int PELIS_POR_PAGINA = 12;
	private int paginaActual = 0;

	private JPanel panelPeliculas;
	private JLabel lblPagina;
	private JButton btnAnterior;
	private JButton btnSiguiente;
	private CardLayout cardLayout;
	private JPanel panelCentral;

	private static final long serialVersionUID = 1L;

	private List<Pelicula> peliculas;
	private List<Sesion> sesiones;
	private VentanaPerfil perfil;
	private Usuario usuario;

	public VentanaCartelera(List<Pelicula> peliculas, List<Sesion> sesiones) {
		this.peliculas = peliculas;
		this.sesiones = sesiones;

		setTitle("Cine - Cartelera");
		setSize(1000, 680);
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setLocationRelativeTo(null);
		setLayout(new BorderLayout());

		add(crearBarraSuperior(), BorderLayout.NORTH);
		cardLayout = new CardLayout();
		panelCentral = new JPanel(cardLayout);

		add(panelCentral, BorderLayout.CENTER);

		JPanel contenido = new JPanel(new BorderLayout(10, 10));
		contenido.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

		JLabel lblTitulo = new JLabel("Cartelera");
		lblTitulo.setFont(new Font("Arial", Font.BOLD, 24));
		contenido.add(lblTitulo, BorderLayout.NORTH);

		panelPeliculas = new JPanel(new GridLayout(0, 4, 15, 15));

		JPanel envoltorio = new JPanel(new BorderLayout());
		envoltorio.add(panelPeliculas, BorderLayout.NORTH);
		contenido.add(envoltorio, BorderLayout.CENTER);

		contenido.add(crearPanelPaginas(), BorderLayout.SOUTH);

		add(contenido, BorderLayout.CENTER);

		mostrarPagina();
	}

	private JPanel crearBarraSuperior() {
		Header header = new Header();

		header.getbPerfil().addActionListener(e -> {
			abrirPerfil();
			setVisible(false);
		});
		header.getbResenas().addActionListener(e -> {
			new VentanaReseñas(this, peliculas).setVisible(true);
			setVisible(false);
			
		});
		
		header.getbJuego().addActionListener(e->{
			abrirJuego();
		});

		return header;
	}

	public List<Pelicula> getPeliculas() {
		return peliculas;
	}

	public void setPeliculas(List<Pelicula> peliculas) {
		this.peliculas = peliculas;
	}

	public static JLabel crearPoster(Pelicula p, int ancho, int alto) {
		JLabel lblPoster = new JLabel("Sin póster", SwingConstants.CENTER);
		lblPoster.setPreferredSize(new Dimension(ancho, alto));
		File f = new File("resources/images/posters/" + p.getId() + ".jpg");
		if (f.exists()) {
			Image img = new ImageIcon(f.getPath()).getImage().getScaledInstance(ancho, alto, Image.SCALE_SMOOTH);
			lblPoster.setText(null);
			lblPoster.setIcon(new ImageIcon(img));
		} else {
			lblPoster.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));
		}
		return lblPoster;
	}

	private JPanel crearTarjeta(Pelicula p) {
		JPanel tarjeta = new JPanel(new BorderLayout(12, 0));
		tarjeta.setBackground(Color.WHITE);
		tarjeta.setBorder(BorderFactory.createCompoundBorder(
				BorderFactory.createLineBorder(Color.LIGHT_GRAY),
				BorderFactory.createEmptyBorder(10, 10, 10, 10)));
		tarjeta.setCursor(new Cursor(Cursor.HAND_CURSOR));

		JPanel textos = new JPanel();
		textos.setLayout(new BoxLayout(textos, BoxLayout.Y_AXIS));
		textos.setOpaque(false);

		JLabel lblTitulo = new JLabel(p.getNombre());
		lblTitulo.setFont(new Font("Arial", Font.BOLD, 16));
		lblTitulo.setToolTipText(p.getNombre());

		JLabel lblGenero = new JLabel(p.getGenero());
		JLabel lblEdad = new JLabel("Edad: +" + p.getEdadMinima());

		textos.add(lblTitulo);
		textos.add(lblGenero);
		textos.add(lblEdad);

		tarjeta.add(crearPoster(p, 70, 105), BorderLayout.WEST);
		tarjeta.add(textos, BorderLayout.CENTER);

		tarjeta.addMouseListener(new MouseAdapter() {
			@Override
			public void mouseClicked(MouseEvent e) {
				abrirSesiones(p);
			}
		});

		return tarjeta;
	}

	private void abrirSesiones(Pelicula p) {
		VentanaSesiones ventana = new VentanaSesiones(p, sesiones, this);
		ventana.setVisible(true);
		setVisible(false);
	}
	private JPanel crearPanelPaginas() {
	    JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 0));

	    btnAnterior = new JButton("< Anterior");
	    btnSiguiente = new JButton("Siguiente >");
	    lblPagina = new JLabel();

	    btnAnterior.addActionListener(e -> {
	        paginaActual--;
	        mostrarPagina();
	    });
	    btnSiguiente.addActionListener(e -> {
	        paginaActual++;
	        mostrarPagina();
	    });

	    panel.add(btnAnterior);
	    panel.add(lblPagina);
	    panel.add(btnSiguiente);
	    return panel;
	}

	private void mostrarPagina() {
	    panelPeliculas.removeAll();

	    int inicio = paginaActual * PELIS_POR_PAGINA;
	    int fin = Math.min(inicio + PELIS_POR_PAGINA, peliculas.size());
	    for (int i = inicio; i < fin; i++) {
	        panelPeliculas.add(crearTarjeta(peliculas.get(i)));
	    }

	    int totalPaginas = (peliculas.size() + PELIS_POR_PAGINA - 1) / PELIS_POR_PAGINA;
	    if (totalPaginas == 0) {
	        totalPaginas = 1;
	    }

	    lblPagina.setText("Página " + (paginaActual + 1) + " de " + totalPaginas);
	    btnAnterior.setEnabled(paginaActual > 0);
	    btnSiguiente.setEnabled(paginaActual < totalPaginas - 1);

	    panelPeliculas.revalidate();
	    panelPeliculas.repaint();
	}

	public void setPerfil(VentanaPerfil perfil) {
		this.perfil = perfil;
	}

	public void abrirPerfil() {
		if (usuario == null) {
			new VentanaAcceso(this).setVisible(true);
		} else {
			if (perfil == null) {
				perfil = new VentanaPerfil(this, usuario);
			}
			perfil.setVisible(true);
		}
	}

	public Usuario getUsuario() {
		return usuario;
	}

	public void setUsuario(Usuario usuario) {
		this.usuario = usuario;
	}
	
	public void abrirJuego() {
	    if (usuario == null) {
	        JOptionPane.showMessageDialog(this, "Inicia sesión para poder jugar y ganar entradas.");
	        new VentanaAcceso(this, this).setVisible(true);
	        setVisible(false);
	    } else {
	        new VentanaPremio(usuario).setVisible(true);
	    }
	}
}