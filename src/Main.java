
import javax.swing.SwingUtilities;
import interfaceGrafica.TelaPrincipal;

public class Main {
	
    public static void main(String[] args) {
    	
        SwingUtilities.invokeLater(() -> new TelaPrincipal().setVisible(true));
    }
}