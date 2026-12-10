//IAG (herramienta: Claude)
//SIN CAMBIOS
package GUI;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.Random;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

import domain.Usuario;

public class VentanaPremio extends JFrame {

	private static final long serialVersionUID = 1L;

	private static final int NUMEROS = 10; // números del 0 al 9
	private static final int TIRADAS_MAX = 3;

	private transient Usuario usuario;
	private JLabel[] rodillos = new JLabel[3];
	private int[] resultado = new int[3];
	private JButton bBoton = new JButton("DETENER (o pulsa ESPACIO)");
	private JLabel lbTiradas = new JLabel("", SwingConstants.CENTER);
	private int tiradasRestantes = TIRADAS_MAX;
	private volatile boolean girando = false;
	private transient Thread hilo;
	private transient Random random = new Random();

	public VentanaPremio(Usuario usuario) {
		this.usuario = usuario;

		setTitle("Cine - Tragaperras");
		setSize(500, 350);
		setLocationRelativeTo(null);
		setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
		setLayout(new BorderLayout(10, 10));

		JLabel lbTitulo = new JLabel("Saca 3 iguales y gana una entrada gratis", SwingConstants.CENTER);
		lbTitulo.setFont(new Font("Arial", Font.BOLD, 18));
		lbTitulo.setBorder(BorderFactory.createEmptyBorder(15, 0, 0, 0));
		add(lbTitulo, BorderLayout.NORTH);

		JPanel pRodillos = new JPanel(new GridLayout(1, 3, 15, 0));
		pRodillos.setBorder(BorderFactory.createEmptyBorder(10, 40, 10, 40));
		for (int i = 0; i < rodillos.length; i++) {
			rodillos[i] = new JLabel("0", SwingConstants.CENTER);
			rodillos[i].setFont(new Font("Arial", Font.BOLD, 60));
			rodillos[i].setOpaque(true);
			rodillos[i].setBackground(Color.WHITE);
			rodillos[i].setBorder(BorderFactory.createLineBorder(Color.DARK_GRAY, 3));
			rodillos[i].setPreferredSize(new Dimension(100, 120));
			pRodillos.add(rodillos[i]);
		}
		add(pRodillos, BorderLayout.CENTER);

		JPanel pAbajo = new JPanel(new GridLayout(2, 1, 0, 5));
		pAbajo.setBorder(BorderFactory.createEmptyBorder(0, 0, 15, 0));
		JPanel pBoton = new JPanel(new FlowLayout(FlowLayout.CENTER));
		pBoton.add(bBoton);
		pAbajo.add(pBoton);
		pAbajo.add(lbTiradas);
		add(pAbajo, BorderLayout.SOUTH);
		actualizarTiradas();

		bBoton.addActionListener(e -> pulsarBoton());

		// Evento de teclado: la barra espaciadora hace lo mismo que el botón
		bBoton.addKeyListener(new KeyAdapter() {
			@Override
			public void keyPressed(KeyEvent e) {
				if (e.getKeyCode() == KeyEvent.VK_SPACE) {
					e.consume(); // para que el botón no haga también su clic
					pulsarBoton();
				}
			}
		});

		// Al cerrar la ventana se para el hilo
		addWindowListener(new WindowAdapter() {
			@Override
			public void windowClosed(WindowEvent e) {
				pararHilo();
			}
		});

		// Los números empiezan a moverse nada más abrir la ventana
		empezarAGirar();
		SwingUtilities.invokeLater(() -> bBoton.requestFocusInWindow());
	}

	// Si está girando, lo detiene; si está parado y quedan tiradas, vuelve a girar
	private void pulsarBoton() {
		if (girando) {
			detener();
		} else if (tiradasRestantes > 0) {
			empezarAGirar();
		}
	}

	private void empezarAGirar() {
		girando = true;
		ponerFondo(Color.WHITE); // por si venía en amarillo de un premio anterior
		bBoton.setText("DETENER (o pulsa ESPACIO)");

		// Hilo independiente de la GUI: cambia los números sin bloquear la ventana
		hilo = new Thread(() -> {
			try {
				while (girando) {
					for (int r = 0; r < rodillos.length; r++) {
						resultado[r] = random.nextInt(NUMEROS);
					}
					int[] copia = resultado.clone();
					SwingUtilities.invokeLater(() -> pintarRodillos(copia));
					Thread.sleep(70);
				}
			} catch (InterruptedException ex) {
				Thread.currentThread().interrupt(); // se ha pedido parar el hilo
			}
		});
		hilo.start();
	}

	// Para los 3 rodillos a la vez y comprueba el premio
	private void detener() {
		pararHilo();
		tiradasRestantes--;
		actualizarTiradas();
		pintarRodillos(resultado);
		if (tiradasRestantes > 0) {
			bBoton.setText("GIRAR OTRA VEZ");
		} else {
			bBoton.setText("Sin tiradas");
			bBoton.setEnabled(false);
		}

		if (resultado[0] == resultado[1] && resultado[1] == resultado[2]) {
			ponerFondo(Color.YELLOW);
			if (usuario != null) {
				usuario.setEntradasGratis(usuario.getEntradasGratis() + 1);
			}
			JOptionPane.showMessageDialog(this, "Has ganado una entrada gratis!",
					"Premio!", JOptionPane.INFORMATION_MESSAGE);
		} else if (tiradasRestantes == 0) {
			JOptionPane.showMessageDialog(this, "Vuelve a intentarlo otro día!");
		}

		bBoton.requestFocusInWindow();
	}

	// Para el hilo y espera a que termine, así los números ya no cambian
	private void pararHilo() {
		girando = false;
		if (hilo != null) {
			hilo.interrupt();
			try {
				hilo.join();
			} catch (InterruptedException ex) {
				Thread.currentThread().interrupt();
			}
		}
	}

	private void pintarRodillos(int[] valores) {
		for (int i = 0; i < rodillos.length; i++) {
			rodillos[i].setText(String.valueOf(valores[i]));
		}
	}

	private void ponerFondo(Color color) {
		for (JLabel rodillo : rodillos) {
			rodillo.setBackground(color);
		}
	}

	private void actualizarTiradas() {
		lbTiradas.setText("Tiradas restantes: " + tiradasRestantes);
	}

	public static void main(String[] args) {
		new VentanaPremio(null).setVisible(true);
	}
}