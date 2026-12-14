package gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;
import domain.Resena;
import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import java.awt.FlowLayout;
import javax.swing.DefaultListCellRenderer;
import javax.swing.DefaultListModel;
import javax.swing.SwingConstants;
import java.awt.CardLayout;
import java.awt.GridLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

import javax.swing.JButton;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;

import Data.LeerCSV;
import db.GestorBD;
import domain.Pelicula;

public class VentanaReseñas extends JFrame {
	private static final long serialVersionUID = 1L;
	private VentanaCartelera cartelera;
	private List<Pelicula> peliculas;
	
	
	private JComboBox<Pelicula> cbPeliculas = new JComboBox<>();
	private CardLayout cardLayout = new CardLayout();
	private JPanel pCentro = new JPanel(cardLayout);
	private JPanel pPoster = new JPanel(new BorderLayout());
	private JLabel lbNombre = new JLabel();
	private JLabel lbDetalle = new JLabel();
	private JSpinner spGeneral = new JSpinner(new SpinnerNumberModel(5, 1, 10, 1));
	private JSpinner spDireccion = new JSpinner(new SpinnerNumberModel(5, 1, 10, 1));
	private JSpinner spReparto = new JSpinner(new SpinnerNumberModel(5, 1, 10, 1));
	private JTextField comentario = new JTextField();
	private JButton bEnviar = new JButton("Enviar valoración");
	private DefaultListModel<String> modeloResenas = new DefaultListModel<>();
	private JList<String> listaResenas = new JList<>(modeloResenas);
	private JPanel pPosterLista = new JPanel(new BorderLayout());
	private JLabel lbNombreLista = new JLabel();
	private JButton bHacerResena = new JButton("Hacer reseña");
	private JButton bVolver = new JButton("← Volver al listado");
	
	
	public VentanaReseñas(VentanaCartelera cartelera, List<Pelicula> peliculas) {
		this.cartelera = cartelera;
		this.peliculas = peliculas;

		setTitle("Cine - Reseñas");
		setSize(1000, 650);
		setLocationRelativeTo(null);
		setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
		setLayout(new BorderLayout());

		Header header = new Header();
		header.getbCartelera().addActionListener(e -> volverACartelera());
		header.getbPerfil().addActionListener(e -> {
			if (cartelera != null) {
				cartelera.abrirPerfil();
			}
			dispose();
		});
		header.getbJuego().addActionListener(e -> {
			if (cartelera != null) {
				boolean sinSesion = cartelera.getUsuario() == null;
				cartelera.abrirJuego();
				if (sinSesion) {
					dispose();
				}
			}
		});
		add(header, BorderLayout.NORTH);

		addWindowListener(new WindowAdapter() {
			@Override
			public void windowClosing(WindowEvent e) {
				volverACartelera();
			}
		});

		JPanel pContenido = new JPanel(new BorderLayout(0, 15));
		pContenido.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));
		pContenido.add(crearPanelArriba(), BorderLayout.NORTH);

		JLabel lbVacio = new JLabel("Elige una película en el desplegable para valorarla", SwingConstants.CENTER);
		lbVacio.setForeground(Color.GRAY);
		lbVacio.setFont(new Font("Arial", Font.ITALIC, 16));
		pCentro.add(lbVacio, "vacio");
		pCentro.add(crearTarjeta(), "tarjeta");
		pCentro.add(crearListado(), "listado");
		pContenido.add(pCentro, BorderLayout.CENTER);
		add(pContenido, BorderLayout.CENTER);
		cbPeliculas.addActionListener(e -> {
			Pelicula p = (Pelicula) cbPeliculas.getSelectedItem();
			if (p != null) {
				mostrarListado(p);
			}
		});
		bEnviar.addActionListener(e -> {
			Pelicula p = (Pelicula) cbPeliculas.getSelectedItem();
			String com = comentario.getText().trim();
			if (com.isEmpty()) {
				JOptionPane.showMessageDialog(this, "Escribe un comentario.");
				return;
			}

			String usuario = "Anónimo";
			if (cartelera != null && cartelera.getUsuario() != null) {
				usuario = cartelera.getUsuario().getNombre();
			}

			Resena r = new Resena(p, usuario, com,
					(int) spGeneral.getValue(), (int) spDireccion.getValue(), (int) spReparto.getValue());
			p.getResenas().add(r);
			new GestorBD().insertarResenas(r);

			JOptionPane.showMessageDialog(this, "¡Valoración enviada!");
			mostrarListado(p);		
			});
		bHacerResena.addActionListener(e -> {
			Pelicula p = (Pelicula) cbPeliculas.getSelectedItem();
			if (p == null) {
				JOptionPane.showMessageDialog(this, "Primero elige una película.");
				return;
			}
			mostrarPelicula(p);
		});
		bVolver.addActionListener(e -> mostrarListado((Pelicula) cbPeliculas.getSelectedItem()));
	}
	private JPanel crearPanelArriba() {
		JLabel lbTitulo = new JLabel("Reseñas");
		lbTitulo.setFont(new Font("Arial", Font.BOLD, 24));

		for (Pelicula p : peliculas) {
			cbPeliculas.addItem(p);
		}
		cbPeliculas.setSelectedIndex(-1);
		cbPeliculas.setPreferredSize(new Dimension(350, 30));

		cbPeliculas.setRenderer(new DefaultListCellRenderer() {
			private static final long serialVersionUID = 1L;

			@Override
			public Component getListCellRendererComponent(JList<?> list, Object value, int index,
					boolean isSelected, boolean cellHasFocus) {
				super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
				if (value == null) {
					setText("-- Elige una película --");
				} else {
					setText(((Pelicula) value).getNombre());
				}
				return this;
			}
		});
		JPanel pFila = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
		pFila.add(new JLabel("Película:  "));
		pFila.add(cbPeliculas);

		JPanel panel = new JPanel(new BorderLayout(0, 10));
		panel.add(lbTitulo, BorderLayout.NORTH);
		panel.add(pFila, BorderLayout.CENTER);
		panel.add(bHacerResena, BorderLayout.EAST);
		return panel;
	}
	
	private JPanel crearTarjeta() {
		JPanel tarjeta = new JPanel(new BorderLayout(25, 0));
		tarjeta.setBackground(Color.WHITE);
		tarjeta.setBorder(BorderFactory.createCompoundBorder(
				BorderFactory.createLineBorder(Color.LIGHT_GRAY),
				BorderFactory.createEmptyBorder(20, 20, 20, 20)));

		pPoster.setOpaque(false);
		tarjeta.add(pPoster, BorderLayout.WEST);

		lbNombre.setFont(new Font("Arial", Font.BOLD, 20));
		lbDetalle.setForeground(Color.GRAY);

		JPanel pTextos = new JPanel(new BorderLayout(0, 5));
		pTextos.setOpaque(false);
		pTextos.add(lbNombre, BorderLayout.NORTH);
		pTextos.add(lbDetalle, BorderLayout.CENTER);

		JPanel pDerecha = new JPanel(new BorderLayout(0, 15));
		pDerecha.setOpaque(false);
		pDerecha.add(pTextos, BorderLayout.NORTH);
		pDerecha.add(crearFormulario(), BorderLayout.CENTER);
		tarjeta.add(pDerecha, BorderLayout.CENTER);

		return tarjeta;
	}
	private JPanel crearListado() {
		JPanel tarjeta = new JPanel(new BorderLayout(25, 0));
		tarjeta.setBackground(Color.WHITE);
		tarjeta.setBorder(BorderFactory.createCompoundBorder(
				BorderFactory.createLineBorder(Color.LIGHT_GRAY), BorderFactory.createEmptyBorder(20, 20, 20, 20)));

		pPosterLista.setOpaque(false);
		lbNombreLista.setFont(new Font("Arial", Font.BOLD, 18));
		lbNombreLista.setVerticalAlignment(SwingConstants.TOP);

		JPanel pIzquierda = new JPanel(new BorderLayout(0, 10));
		pIzquierda.setOpaque(false);
		pIzquierda.add(pPosterLista, BorderLayout.NORTH);
		pIzquierda.add(lbNombreLista, BorderLayout.CENTER);
		tarjeta.add(pIzquierda, BorderLayout.WEST);

		tarjeta.add(new JScrollPane(listaResenas), BorderLayout.CENTER);
		return tarjeta;
	}
	private JPanel crearFormulario() {
		JPanel pNotas = new JPanel(new GridLayout(3, 2, 10, 8));
		pNotas.setOpaque(false);
		pNotas.add(new JLabel("Valoración general (1-10)"));
		pNotas.add(spGeneral);
		pNotas.add(new JLabel("Dirección (1-10)"));
		pNotas.add(spDireccion);
		pNotas.add(new JLabel("Reparto (1-10)"));
		pNotas.add(spReparto);


		JPanel panel = new JPanel(new BorderLayout(0, 10));
		panel.setOpaque(false);
		panel.add(pNotas, BorderLayout.NORTH);
		panel.add(new JScrollPane(comentario), BorderLayout.CENTER);
		JPanel pBotones = new JPanel(new BorderLayout());
		pBotones.setOpaque(false);
		pBotones.add(bVolver, BorderLayout.WEST);
		pBotones.add(bEnviar, BorderLayout.EAST);
		panel.add(pBotones, BorderLayout.SOUTH);		return panel;
	}

	
	
	private void mostrarPelicula(Pelicula p) {
		lbNombre.setText(p.getNombre());
		lbDetalle.setText(p.getDirector() + " · " + p.getAño());

		pPoster.removeAll();
		pPoster.add(VentanaCartelera.crearPoster(p, 170, 255), BorderLayout.NORTH);
		pPoster.revalidate();
		pPoster.repaint();
		spGeneral.setValue(5);
		spDireccion.setValue(5);
		spReparto.setValue(5);
		comentario.setText("");
		cardLayout.show(pCentro, "tarjeta");
	}
	private void mostrarListado(Pelicula p) {
		lbNombreLista.setText(p.getNombre());
		pPosterLista.removeAll();
		pPosterLista.add(VentanaCartelera.crearPoster(p, 170, 255), BorderLayout.NORTH);
		pPosterLista.revalidate();
		pPosterLista.repaint();
		
		modeloResenas.clear();
		for (Resena r : p.getResenas()) {
			String notas = "Sin nota";
			if (r.getNotaGeneral() > 0) {
				notas = "General " + r.getNotaGeneral() + " · Dirección " + r.getNotaDireccion() + " · Reparto " + r.getNotaReparto();
			}
			modeloResenas.addElement(r.getUsuario() + "  (" + notas + "):  " + r.getTexto());
		}
		if (modeloResenas.isEmpty()) {
			modeloResenas.addElement("Todavía no hay reseñas de esta película");
		}
		cardLayout.show(pCentro, "listado");
	
	}
	private void volverACartelera() {
		if (cartelera != null) {
			cartelera.setVisible(true);
		}
		dispose();
	}

	public static void main(String[] args) {
		List<Pelicula> peliculas = main.main.crearPeliculas();
		new GestorBD().cargarResenas(peliculas);
		new VentanaReseñas(null, peliculas).setVisible(true);
	}
}

