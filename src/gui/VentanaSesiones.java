package gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

import domain.Pelicula;
import domain.Sesion;


public class VentanaSesiones extends JFrame {

	private static final long serialVersionUID = 1L;

	private Pelicula pelicula;
	private VentanaCartelera ventanaCartelera;

	public VentanaSesiones(Pelicula pelicula, List<Sesion> sesiones, VentanaCartelera ventanaCartelera) {
		this.pelicula = pelicula;
		this.ventanaCartelera = ventanaCartelera;

		setTitle("Cine - Sesiones de " + pelicula.getNombre());
		setSize(900, 600);
		setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
		setLocationRelativeTo(null);
		setLayout(new BorderLayout());

		add(crearBarraSuperior(), BorderLayout.NORTH);

		JPanel contenido = new JPanel(new BorderLayout(20, 10));
		contenido.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

		contenido.add(crearPanelPelicula(), BorderLayout.WEST);

		contenido.add(crearPanelSesiones(sesiones), BorderLayout.CENTER);

		JButton btnVolver = new JButton("Volver a cartelera");
		btnVolver.addActionListener(e -> volverACartelera());
		JPanel panelAbajo = new JPanel(new FlowLayout(FlowLayout.LEFT));
		panelAbajo.add(btnVolver);
		contenido.add(panelAbajo, BorderLayout.SOUTH);

		add(contenido, BorderLayout.CENTER);
	}

	private JPanel crearBarraSuperior() {
		Header header = new Header();

		header.getbCartelera().addActionListener(e -> volverACartelera());
		header.getbPerfil().addActionListener(e -> {
			ventanaCartelera.abrirPerfil();
			dispose();
		});

		return header;
	}

	private JPanel crearPanelPelicula() {
		JPanel panel = new JPanel();
		panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
		panel.setBackground(Color.WHITE);
		panel.setBorder(BorderFactory.createCompoundBorder(
				BorderFactory.createLineBorder(Color.LIGHT_GRAY),
				BorderFactory.createEmptyBorder(15, 15, 15, 15)));

		JLabel lblPoster = VentanaCartelera.crearPoster(pelicula, 140, 210);

		JLabel lblTitulo = new JLabel(pelicula.getNombre());
		lblTitulo.setFont(new Font("Arial", Font.BOLD, 20));

		panel.add(lblPoster);
		panel.add(Box.createVerticalStrut(10));
		panel.add(lblTitulo);
		panel.add(new JLabel(pelicula.getGenero()));
		panel.add(new JLabel("Edad: +" + pelicula.getEdadMinima()));

		return panel;
	}

	private JPanel crearPanelSesiones(List<Sesion> sesiones) {
		JPanel panel = new JPanel(new BorderLayout(5, 10));

		JLabel lblSesiones = new JLabel("Sesiones");
		lblSesiones.setFont(new Font("Arial", Font.BOLD, 20));
		panel.add(lblSesiones, BorderLayout.NORTH);

		String[] columnas = { "Fecha", "Hora", "Sala", "Precio" };
		DefaultTableModel modelo = new DefaultTableModel(columnas, 0) {
			private static final long serialVersionUID = 1L;

			@Override
			public boolean isCellEditable(int fila, int columna) {
				return false;
			}
		};
		
		DateTimeFormatter formatoFecha = DateTimeFormatter.ofPattern("EEE dd/MM", Locale.forLanguageTag("es-ES"));
		List<Sesion> sesionesPelicula = new ArrayList<>();
		for (Sesion s : sesiones) {
			if (s.getPelicula().getId().equals(pelicula.getId())) {
				sesionesPelicula.add(s);
				modelo.addRow(new Object[] {
						s.getFecha().format(formatoFecha),
						s.getHora(),
						"Sala " + s.getSala().getNumero(),
						String.format("%.2f €", s.getPrecio())
				});
			}
		}

		if (modelo.getRowCount() == 0) {
			panel.add(new JLabel("No hay sesiones para esta película."), BorderLayout.CENTER);
		} else {
			JTable tabla = new JTable(modelo);
			tabla.setRowHeight(30);
			tabla.getTableHeader().setFont(new Font("Arial", Font.BOLD, 14));
			
			// Butacas de cada Sesion
			tabla.addMouseListener(new MouseAdapter() {
				@Override
				public void mouseClicked(MouseEvent e) {
					int fila = tabla.getSelectedRow();
					if (fila!= -1) {
						new VentanaButacas(sesionesPelicula.get(fila), ventanaCartelera).setVisible(true);
					}
				}
			});
			
			panel.add(new JScrollPane(tabla), BorderLayout.CENTER);
		}

		return panel;
	}

	private void volverACartelera() {
		ventanaCartelera.setVisible(true);
		dispose();
	}
}