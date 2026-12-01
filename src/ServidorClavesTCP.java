import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.Random;

/**
 * Servidor TCP que evalúa la fortaleza de contraseñas y genera claves aleatorias.
 * Atiende a un cliente por turno, hasta que ese cliente envía FIN.
 */
public class ServidorClavesTCP {

    static final int PUERTO = 5100;

    // Longitudes usadas al evaluar y al generar.
    static final int LONGITUD_MINIMA = 8;
    static final int LONGITUD_MEDIA = 6;
    static final int LONGITUD_MAXIMA = 32;

    // Caracteres permitidos al generar una contraseña (solo alfanuméricos).
    static final String CARACTERES = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";

    public static void main(String[] args) {
        // try-with-resources cierra el ServerSocket al salir del bloque.
        try (ServerSocket servidor = new ServerSocket(PUERTO)) {
            System.out.println("ServidorClavesTCP escuchando en el puerto " + PUERTO + "...");

            // accept() dentro del while: atiende un cliente por turno.
            while (true) {
                // El try-with-resources cierra el socket de cada cliente al terminar.
                try (Socket cliente = servidor.accept()) {
                    // getHostAddress() devuelve la IP sin la barra inicial.
                    System.out.println("Cliente conectado desde " + cliente.getInetAddress().getHostAddress());

                    // Flujos de texto para leer y escribir líneas.
                    BufferedReader entrada = new BufferedReader(
                            new InputStreamReader(cliente.getInputStream()));
                    PrintWriter salida = new PrintWriter(cliente.getOutputStream(), true);

                    atenderCliente(entrada, salida);
                } catch (IOException e) {
                    // Si falla un cliente, el servidor sigue escuchando al siguiente.
                    System.err.println("Error con el cliente: " + e.getMessage());
                }
            }
        } catch (IOException e) {
            System.err.println("Error en el servidor: " + e.getMessage());
        }
    }

    /**
     * Lee comandos del cliente hasta que reciba FIN.
     */
    static void atenderCliente(BufferedReader entrada, PrintWriter salida) throws IOException {
        String linea;
        // readLine() devuelve null cuando el cliente cierra la conexión.
        while ((linea = entrada.readLine()) != null) {
            // trim() quita los espacios de los extremos de la línea.
            linea = linea.trim();

            // Separa el comando del argumento por el primer espacio.
            String comando;
            String parametro = "";
            int espacio = linea.indexOf(" ");
            if (espacio == -1) {
                comando = linea.toUpperCase();
            } else {
                comando = linea.substring(0, espacio).toUpperCase();
                // substring() conserva los espacios interiores de la contraseña.
                parametro = linea.substring(espacio + 1);
            }

            switch (comando) {
                case "EVALUAR":
                    salida.println(evaluar(parametro));
                    break;
                case "GENERAR":
                    salida.println(generar(parametro));
                    break;
                case "FIN":
                    salida.println("ADIOS");
                    return; // termina la atención de este cliente
                default:
                    salida.println("ERROR_COMANDO");
                    break;
            }
        }
    }

    /**
     * Devuelve FUERTE, MEDIA o DEBIL según la contraseña recibida.
     */
    static String evaluar(String password) {
        boolean mayuscula = false;
        boolean minuscula = false;
        boolean digito = false;

        // Recorre la contraseña carácter a carácter.
        for (int i = 0; i < password.length(); i++) {
            char c = password.charAt(i);
            if (Character.isUpperCase(c)) {
                mayuscula = true;
            } else if (Character.isLowerCase(c)) {
                minuscula = true;
            } else if (Character.isDigit(c)) {
                digito = true;
            }
        }

        if (password.length() >= LONGITUD_MINIMA && mayuscula && minuscula && digito) {
            return "FUERTE";
        } else if (password.length() >= LONGITUD_MEDIA) {
            return "MEDIA";
        } else {
            return "DEBIL";
        }
    }

    /**
     * Genera una contraseña alfanumérica de la longitud pedida.
     * Si la longitud no es numérica o está fuera de rango, devuelve ERROR_PARAMETRO.
     */
    static String generar(String parametro) {
        int longitud;
        try {
            // Convierte el texto en número; si no es numérico lanza una excepción.
            longitud = Integer.parseInt(parametro.trim());
        } catch (NumberFormatException e) {
            return "ERROR_PARAMETRO";
        }

        if (longitud < LONGITUD_MINIMA || longitud > LONGITUD_MAXIMA) {
            return "ERROR_PARAMETRO";
        }

        Random random = new Random();
        StringBuilder clave = new StringBuilder();
        for (int i = 0; i < longitud; i++) {
            // Elige una posición al azar dentro de CARACTERES.
            int posicion = random.nextInt(CARACTERES.length());
            clave.append(CARACTERES.charAt(posicion));
        }
        return clave.toString();
    }
}
