import java.rmi.Remote;
import java.rmi.RemoteException;

// Interface remota da calculadora: define métodos que podem ser chamados via RMI
public interface ICalculadora extends Remote {

    // Método remoto para soma
    int soma(int a, int b) throws RemoteException;

    // Método remoto para subtração
    int subtrai(int a, int b) throws RemoteException;

    // Método remoto para multiplicação
    int multiplica(int a, int b) throws RemoteException;

    // Método remoto para divisão
    int divide(int a, int b) throws RemoteException;

    // Método remoto para calcular expressão inteira no servidor
    int calculaExpressao(String expr) throws RemoteException;
}
