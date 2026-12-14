package gui;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;
import java.awt.Font;
import java.awt.Image;
import java.awt.Insets;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import db.GestorBD;
import domain.Usuario;

import domain.Butaca;
import domain.Sala;
import domain.Sesion;

public class VentanaButacas extends JFrame {

	private static final long serialVersionUID = 1L;

	private static final ImageIcon ICONO_LIBRE = cargarIcono("resources/images/butacas/butacaVacia.png");
	private static final ImageIcon ICONO_SELECCIONADA = cargarIcono("resources/images/butacas/butacaSeleccionada.png");
	private static final ImageIcon ICONO_OCUPADA = cargarIcono("resources/images/butacas/butacaOcupada.png");
	private static final ImageIcon ICONO_DESHABILITADA = cargarIcono("resources/images/butacas/butacaDeshabilitada.png");

	private List<Butaca> seleccionadas = new ArrayList<>();
	private boolean esAdmin;

	public VentanaButacas(Sesion sesion, VentanaCartelera cartelera) {
		Sala sala = sesion.getSala();
		
		// Si ha iniciado sesión el usuario "admin", al pulsar una butaca la deshabilita o la habilita
		Usuario usuario = (cartelera != null) ? cartelera.getUsuario() : null;
		esAdmin = usuario != null && usuario.getNombre().equals("admin");
		
		setTitle("Elegir butacas - " + sesion.getPelicula().getNombre());
		setSize(Math.max(700, 60 + sala.getButacasPorFila() * 44), Math.max(500, 130 + sala.getFilas() * 36));
		setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
		setLocationRelativeTo(null);
		setLayout(new BorderLayout());

		JLabel lblPantalla = new JLabel("PANTALLA", SwingConstants.CENTER);
		add(lblPantalla, BorderLayout.NORTH);

		// butaca por boton
		JPanel panelButacas = new JPanel(new GridLayout(sala.getFilas(), sala.getButacasPorFila() + 1, 4, 4));
		for (Butaca b : sala.getButacas()) {
			if (b.getNumero() == 1) {
				JLabel lbFila = new JLabel("Fila " + b.getFila(), SwingConstants.CENTER);
				lbFila.setFont(new Font("Arial", Font.BOLD, 11));
				panelButacas.add(lbFila);
			}
			JButton btn = new JButton(String.valueOf(b.getNumero()));
			btn.setFont(new Font("Arial", Font.BOLD, 10));
			btn.setToolTipText("Fila " + b.getFila() + ", butaca " + b.getNumero());
			
			// El numero debajo de la foto
			btn.setHorizontalTextPosition(SwingConstants.CENTER);
			btn.setVerticalTextPosition(SwingConstants.BOTTOM);
			btn.setIconTextGap(0);
			
			// Quita el borde del botón
			btn.setContentAreaFilled(false);
			btn.setBorderPainted(false);
			btn.setFocusPainted(false);
			btn.setMargin(new Insets(0, 0, 0, 0));

			boolean deshabilitada = sala.getButacasDeshabilitadas().contains(b);
			// Imagen de la butaca cuando no está seleccionada
			ImageIcon iconoNormal = deshabilitada ? ICONO_DESHABILITADA : ICONO_LIBRE;

			if (sesion.getButacasOcupadas().contains(b)) {
				btn.setIcon(ICONO_OCUPADA);
				btn.setDisabledIcon(ICONO_OCUPADA);   // si no, Swing la pinta en gris
				btn.setEnabled(false);
			} else if (esAdmin) {
				// Admin: cambia la butaca entre normal y deshabilitada y lo guarda en la BD
				btn.setIcon(iconoNormal);
				btn.addActionListener(e -> {
					GestorBD gestorBD = new GestorBD();
					if (sala.getButacasDeshabilitadas().contains(b)) {
						sala.getButacasDeshabilitadas().remove(b);
						gestorBD.borrarButacaDeshabilitada(b);
						btn.setIcon(ICONO_LIBRE);
					} else {
						sala.getButacasDeshabilitadas().add(b);
						gestorBD.insertarButacaDeshabilitada(b);
						btn.setIcon(ICONO_DESHABILITADA);
					}
				});
			} else {
				// Cliente: se puede seleccionar cualquier butaca no ocupada (también las deshabilitadas)
				btn.setIcon(iconoNormal);
				btn.addActionListener(e -> {
					if (seleccionadas.contains(b)) {
						seleccionadas.remove(b);
						btn.setIcon(iconoNormal);
					} else {
						seleccionadas.add(b);
						btn.setIcon(ICONO_SELECCIONADA);
					}
				});
			}
			panelButacas.add(btn);
		}
		add(panelButacas, BorderLayout.CENTER);

		JButton btnContinuar = new JButton("Continuar");
		btnContinuar.addActionListener(e -> {
			if (!seleccionadas.isEmpty()) {
				new VentanaResumen(sesion, seleccionadas, cartelera).setVisible(true);
				dispose();
			}
		});
		add(btnContinuar, BorderLayout.SOUTH);
	}

	// Carga y pone la imagen pequeña
	private static ImageIcon cargarIcono(String ruta) {
		Image img = new ImageIcon(ruta).getImage().getScaledInstance(30, 30, Image.SCALE_SMOOTH);
		return new ImageIcon(img);
	}
}