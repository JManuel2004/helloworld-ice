import java.io.*;
import java.net.*;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.List;
import java.util.StringTokenizer;

public class PrinterI implements Demo.Printer {
    @Override
    public String printString(String message, com.zeroc.Ice.Current current) {
        try {
            StringTokenizer tokenizer = new StringTokenizer(message, ":");
            String username = tokenizer.nextToken();
            String hostname = tokenizer.nextToken();
            String command = tokenizer.nextToken();

            System.out.println("Mensaje recibido de " + username + "@" + hostname + ": " + command);

            if (command.matches("\\d+")) {
                int n = Integer.parseInt(command);
                return "Fibonacci: " + fibonacci(n) + ", Factores primos: " + primeFactors(n);
            } else if (command.startsWith("listifs")) {
                return listInterfaces();
            } else if (command.startsWith("listports")) {
                String ip = command.split(" ")[1];
                return listPorts(ip);
            } else if (command.startsWith("!")) {
                return executeCommand(command.substring(1));
            } else {
                return "Comando no reconocido.";
            }
        } catch (Exception e) {
            e.printStackTrace();
            return "Error procesando el mensaje.";
        }
    }

    private String fibonacci(int n) {
        List<Integer> series = new ArrayList<>();
        int a = 0, b = 1;
        for (int i = 0; i < n; i++) {
            series.add(a);
            int temp = a + b;
            a = b;
            b = temp;
        }
        return series.toString();
    }

    private String primeFactors(int n) {
        List<Integer> factors = new ArrayList<>();
        for (int i = 2; i <= n; i++) {
            while (n % i == 0) {
                factors.add(i);
                n /= i;
            }
        }
        return factors.toString();
    }

    private String listInterfaces() {
        try {
            StringBuilder result = new StringBuilder();
            Enumeration<NetworkInterface> interfaces = NetworkInterface.getNetworkInterfaces();
            while (interfaces.hasMoreElements()) {
                NetworkInterface netIf = interfaces.nextElement();
                result.append(netIf.getName())
                      .append(" - ")
                      .append(netIf.getDisplayName())
                      .append("\n");
            }
            return result.toString();
        } catch (Exception e) {
            return "Error obteniendo interfaces: " + e.getMessage();
        }
    }

    private String listPorts(String ip) {
        StringBuilder result = new StringBuilder();
        try {
            for (int port = 1; port <= 1024; port++) { // escaneo básico de puertos
                try (Socket socket = new Socket()) {
                    socket.connect(new InetSocketAddress(ip, port), 200);
                    result.append("Puerto abierto: ").append(port).append("\n");
                } catch (Exception ignored) {}
            }
        } catch (Exception e) {
            return "Error escaneando puertos: " + e.getMessage();
        }
        return result.length() == 0 ? "No se encontraron puertos abiertos." : result.toString();
    }

    private String executeCommand(String cmd) {
        try {
            Process process = Runtime.getRuntime().exec(cmd);
            BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
            StringBuilder output = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                output.append(line).append("\n");
            }
            return output.toString();
        } catch (IOException e) {
            return "Error ejecutando el comando.";
        }
    }
}
