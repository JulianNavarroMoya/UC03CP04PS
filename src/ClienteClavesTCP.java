import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

/**
 * Cliente TCP que muestra un menú para evaluar o generar contraseñas
 * usando el servidor ServidorClavesTCP.
 */
public class ClienteClavesTCP {

    static final String HOST = "localhost";
    static final int PUERTO = 5100;

    public static void main(String[] args) {
        // try-with-resources cierra el socket y los flujos al salir del bloque.
        try (Socket socket = new Socket(HOST, PUERTO);
             BufferedReader entrada = new BufferedReader(
                     new InputStreamReader(socket.getInputStream()));
             PrintWriter salida = new PrintWriter(socket.getOutputStream(), true);
             BufferedReader teclado = new BufferedReader(
                     new InputStreamReader(System.in))) {

            System.out.println("Conectado al servicio de contraseñas.");

            boolean salir = false;
            while (!salir) {
                mostrarMenu();

                String opcion = teclado.readLine();
                if (opcion == null) {
                    break; // el usuario cerró la entrada
                }
                opcion = opcion.trim();

                if (opcion.equals("1")) {
                    // Pide la contraseña y envía el comando EVALUAR.
                    System.out.print("Introduce la contraseña a evaluar: ");
                    String password = teclado.readLine();
                    if (password == null) {
                        break;
                    }
                    salida.println("EVALUAR " + password);
                    // El servidor responde FUERTE, MEDIA o DEBIL.
                    System.out.println("Fortaleza: " + entrada.readLine());

                } else if (opcion.equals("2")) {
                    // Pide la longitud y envía el comando GENERAR.
                    System.out.print("Introduce la longitud (8-32): ");
                    String longitud = teclado.readLine();
                    if (longitud == null) {
                        break;
                    }
                    salida.println("GENERAR " + longitud.trim());
                    System.out.println("Respuesta: " + entrada.readLine());

                } else if (opcion.equals("3")) {
                    // Avisa al servidor y termina.
                    salida.println("FIN");
                    System.out.println("Servidor: " + entrada.readLine());
                    salir = true;
                }
            }

        } catch (IOException e) {
            System.err.println("Error de conexión: " + e.getMessage());
        }
    }

    /**
     * Muestra el menú de opciones por consola.
     */
    static void mostrarMenu() {
        System.out.println();
        System.out.println("1. Evaluar contraseña");
        System.out.println("2. Generar contraseña");
        System.out.println("3. Salir");
        System.out.print("Elige una opción: ");
    }
}
