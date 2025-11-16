import javax.swing.*;
import java.awt.*;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

public class CalculadoraClienteGUI {

    private ICalculadora calc;        // Referência ao objeto remoto

    public CalculadoraClienteGUI() {

        try {
            Registry reg = LocateRegistry.getRegistry(1099);  // Obtém registry
            calc = (ICalculadora) reg.lookup("calculadora"); // Obtém stub remoto
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Erro RMI: " + e);
            System.exit(0);
        }

        // Criação da janela (GUI simplificada)
        JFrame frame = new JFrame("Calculadora RMI");
        frame.setSize(400, 200);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JTextField campoExpressao = new JTextField();
        JButton botaoCliente = new JButton("Calcular no Cliente");
        JButton botaoServidor = new JButton("Calcular no Servidor");
        JLabel resultado = new JLabel("Resultado: ", SwingConstants.CENTER);

        frame.setLayout(new GridLayout(4, 1));
        frame.add(campoExpressao);
        frame.add(botaoCliente);
        frame.add(botaoServidor);
        frame.add(resultado);

        // **Avaliação pelo cliente, chamando operações remotas básicas**
        botaoCliente.addActionListener(e -> {
            String expr = campoExpressao.getText();

            try {
                int valor = avaliaCliente(expr);
                resultado.setText("Resultado: " + valor);
            } catch (Exception ex) {
                resultado.setText("Erro: " + ex.getMessage());
            }
        });

        // **Avaliação inteira enviada ao servidor**
        botaoServidor.addActionListener(e -> {
            String expr = campoExpressao.getText();

            try {
                int valor = calc.calculaExpressao(expr);
                resultado.setText("Resultado: " + valor);
            } catch (Exception ex) {
                resultado.setText("Erro: " + ex.getMessage());
            }
        });

        frame.setVisible(true);
    }

    // Interpretador usando ScriptEngine para decompor expressão
    // Sobrescreve operadores chamando métodos remotos
    private int avaliaCliente(String expr) throws Exception {

        expr = expr.replace(" ", "");

        // Aqui simplificamos: usamos ScriptEngine mas substituímos "+" por chamadas remotas etc.
        return avaliaRecursivo(expr);
    }

    private int avaliaRecursivo(String expr) throws Exception {

        // Parênteses primeiro
        if (expr.contains("(")) {
            int ini = expr.lastIndexOf("(");
            int fim = expr.indexOf(")", ini);

            int valor = avaliaRecursivo(expr.substring(ini + 1, fim));

            return avaliaRecursivo(expr.substring(0, ini) + valor + expr.substring(fim + 1));
        }

        // Multiplicação
        if (expr.contains("*")) {
            String[] partes = expr.split("\\*", 2);
            return calc.multiplica(avaliaRecursivo(partes[0]), avaliaRecursivo(partes[1]));
        }

        // Divisão
        if (expr.contains("/")) {
            String[] partes = expr.split("/", 2);
            return calc.divide(avaliaRecursivo(partes[0]), avaliaRecursivo(partes[1]));
        }

        // Soma
        if (expr.contains("+")) {
            String[] partes = expr.split("\\+", 2);
            return calc.soma(avaliaRecursivo(partes[0]), avaliaRecursivo(partes[1]));
        }

        // Subtração
        if (expr.contains("-")) {
            String[] partes = expr.split("-", 2);
            return calc.subtrai(avaliaRecursivo(partes[0]), avaliaRecursivo(partes[1]));
        }

        return Integer.parseInt(expr); // Caso base
    }

    public static void main(String[] args) {
        new CalculadoraClienteGUI();
    }
}
