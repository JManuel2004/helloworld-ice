import java.util.Scanner;
import java.net.InetAddress;

public class Client
{
    public static void main(String[] args)
    {
        java.util.List<String> extraArgs = new java.util.ArrayList<>();

        try(com.zeroc.Ice.Communicator communicator = com.zeroc.Ice.Util.initialize(args,"config.client",extraArgs))
        {
            Demo.PrinterPrx printer = Demo.PrinterPrx.checkedCast(
                communicator.propertyToProxy("Printer.Proxy")).ice_twoway().ice_secure(false);

            if(printer == null)
            {
                throw new Error("Invalid proxy");
            }

            String username = System.getProperty("user.name");
            String hostname = InetAddress.getLocalHost().getHostName();

            Scanner scanner = new Scanner(System.in);
            String message;

            while(true)
            {
                System.out.print("Ingrese un mensaje (o 'exit' para salir): ");
                message = scanner.nextLine();

                if(message.equalsIgnoreCase("exit"))
                {
                    break;
                }

                String prefixedMessage = username + ":" + hostname + ":" + message;
                String response = printer.printString(prefixedMessage);

                System.out.println("Respuesta del servidor: " + response);
            }

            scanner.close();
        }
        catch(Exception e)
        {
            e.printStackTrace();
        }
    }
}
