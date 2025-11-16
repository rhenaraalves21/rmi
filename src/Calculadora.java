import java.rmi.AccessException;
import java.rmi.AccessException;
import java.rmi.AlreadyBoundException;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.rmi.server.UnicastRemoteObject;

public class Calculadora implements ICalculadora {

    private static final long serialVersionUID = 1L;
    private static int chamadas = 0;

    // -------------------------
    // MÉTODOS REMOTOS BÁSICOS
    //---------------------------

    public int soma(int a, int b) throws RemoteException {
        System.out.println("Método soma chamado " + chamadas++);
        return a + b;
    }

    public int subtrai(int a, int b) throws RemoteException {
        System.out.println("Método subtrai chamado " + chamadas++);
        return a - b;
    }

    public int multiplica(int a, int b) throws RemoteException {
        System.out.println("Método multiplica chamado " + chamadas++);
        return a * b;
    }

    public int divide(int a, int b) throws RemoteException {
        System.out.println("Método divide chamado " + chamadas++);
        if (b == 0)
            throw new RemoteException("Divisão por zero!");
        return a / b;
    }

    // -------------------------
    // EXPRESSÕES NO SERVIDOR
    // -------------------------

    @Override
    public int calculaExpressao(String expr) throws RemoteException {
        System.out.println("Método calculaExpressao chamado " + chamadas++);

        if (expr == null || expr.trim().isEmpty())
            throw new RemoteException("Expressão vazia");

        try {
            expr = expr.replace(" ", "");
            return avaliaExpressao(expr);
        } catch (Exception e) {
            throw new RemoteException("Erro ao avaliar expressão: " + e.getMessage());
        }
    }

    // -------------------------
    // PARSER RECURSIVO SIMPLES
    // -------------------------

    private int avaliaExpressao(String expr) throws Exception {
        return parseSoma(expr);
    }

    // Nível de soma/subtração
    private int parseSoma(String expr) throws Exception {
        int idx = encontraOperadorForaParenteses(expr, '+', '-');
        if (idx != -1) {
            char op = expr.charAt(idx);
            int left = parseSoma(expr.substring(0, idx));
            int right = parseProduto(expr.substring(idx + 1));
            return (op == '+') ? left + right : left - right;
        }
        return parseProduto(expr);
    }

    // Nível de multiplicação/divisão
    private int parseProduto(String expr) throws Exception {
        int idx = encontraOperadorForaParenteses(expr, '*', '/');
        if (idx != -1) {
            char op = expr.charAt(idx);
            int left = parseProduto(expr.substring(0, idx));
            int right = parseParenteses(expr.substring(idx + 1));
            if (op == '*') return left * right;
            if (right == 0) throw new Exception("Divisão por zero");
            return left / right;
        }
        return parseParenteses(expr);
    }

    // Parênteses
    private int parseParenteses(String expr) throws Exception {
        if (expr.startsWith("(") && expr.endsWith(")")) {
            return avaliaExpressao(expr.substring(1, expr.length() - 1));
        }
        return Integer.parseInt(expr);  // caso base: número
    }

    // Encontra operador de nível superior (fora dos parênteses)
    private int encontraOperadorForaParenteses(String expr, char op1, char op2) {
        int nivel = 0;
        for (int i = expr.length() - 1; i >= 0; i--) {
            char c = expr.charAt(i);

            if (c == ')') nivel++;
            else if (c == '(') nivel--;
            else if (nivel == 0 && (c == op1 || c == op2))
                return i;
        }
        return -1;
    }


    // -------------------------
    // MAIN DO SERVIDOR
    // -------------------------

    public static void main(String[] args)
            throws AccessException, RemoteException, AlreadyBoundException {

        Calculadora calculadora = new Calculadora();

        // Exporta objeto remoto na porta 1100
        ICalculadora stub = (ICalculadora) UnicastRemoteObject
                .exportObject(calculadora, 1100);

        Registry reg;

        try {
            System.out.println("Criando registry...");
            reg = LocateRegistry.createRegistry(1099);   // cria registry
        } catch (Exception e) {
            System.out.println("Registry já existe. Conectando...");
            reg = LocateRegistry.getRegistry(1099);      // conecta ao existente
        }

        reg.rebind("calculadora", stub);                  // registra serviço
        System.out.println("Servidor RMI pronto!");
    }
}
