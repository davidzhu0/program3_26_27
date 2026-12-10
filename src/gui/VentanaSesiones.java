package gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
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

		// Sesiones de esta película agrupadas por día (TreeMap -> días ordenados)
		Map<LocalDate, List<Sesion>> sesionesPorDia = new TreeMap<>();
		for (Sesion s : sesiones) {
			if (s.getPelicula().getId().equals(pelicula.getId())) {
				sesionesPorDia.putIfAbsent(s.getFecha(), new ArrayList<>());
				sesionesPorDia.get(s.getFecha()).add(s);
			}
		}

		if (sesionesPorDia.isEmpty()) {
			panel.add(new JLabel("No hay sesiones para esta película."), BorderLayout.CENTER);
			return panel;
		}

		// Arriba: título + desplegable con los días
		DateTimeFormatter formatoFecha = DateTimeFormatter.ofPattern("EEEE dd/MM", Locale.forLanguageTag("es-ES"));
		JComboBox<String> comboDias = new JComboBox<>();
		List<LocalDate> dias = new ArrayList<>(sesionesPorDia.keySet());
		for (LocalDate d : dias) {
			comboDias.addItem(d.format(formatoFecha));
		}

		JLabel lblSesiones = new JLabel("Sesiones");
		lblSesiones.setFont(new Font("Arial", Font.BOLD, 20));
		JPanel arriba = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
		arriba.add(lblSesiones);
		arriba.add(new JLabel("Día:"));
		arriba.add(comboDias);
		panel.add(arriba, BorderLayout.NORTH);

		// Tabla: solo hora, sala y precio del día elegido
		String[] columnas = { "Hora", "Sala", "Precio" };
		DefaultTableModel modelo = new DefaultTableModel(columnas, 0) {
			private static final long serialVersionUID = 1L;

			@Override
			public boolean isCellEditable(int fila, int columna) {
				return false;
			}
		};

		List<Sesion> sesionesDelDia = new ArrayList<>();
		Runnable cargarDia = () -> {
			LocalDate dia = dias.get(comboDias.getSelectedIndex());
			sesionesDelDia.clear();
			sesionesDelDia.addAll(sesionesPorDia.get(dia));
			modelo.setRowCount(0);
			for (Sesion s : sesionesDelDia) {
				modelo.addRow(new Object[] {
						s.getHora(),
						"Sala " + s.getSala().getNumero(),
						String.format("%.2f €", s.getPrecio())
				});
			}
		};
		comboDias.addActionListener(e -> cargarDia.run());
		cargarDia.run();

		JTable tabla = new JTable(modelo);
		tabla.setRowHeight(30);
		tabla.getTableHeader().setFont(new Font("Arial", Font.BOLD, 14));

		// Butacas de cada Sesion
		tabla.addMouseListener(new MouseAdapter() {
			@Override
			public void mouseClicked(MouseEvent e) {
				int fila = tabla.getSelectedRow();
				if (fila != -1) {
					new VentanaButacas(sesionesDelDia.get(fila), ventanaCartelera).setVisible(true);
				}
			}
		});

		panel.add(new JScrollPane(tabla), BorderLayout.CENTER);

		return panel;
	}

	private void volverACartelera() {
		ventanaCartelera.setVisible(true);
		dispose();
	}
}