package hotel.aplicacion;

import hotel.modelo.Cliente;
import hotel.modelo.GestionHotel;
import hotel.modelo.Reserva;
import hotel.modelo.TipoHabitacion;
import hotel.utilidades.Utilidades;

import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Scanner;

/**
 * @author gema natalia salcedo
 *
 * Clase principal de la aplicacion de gestion del hotel.
 * Contiene el metodo main y el menu de interaccion con el usuario.
 * Incluye persistencia mediante serializacion Java y exportacion de
 * reservas a fichero de texto formateado con PrintWriter.
 */
public class Hotel {

    /** 
     * Nombre del archivo binario donde 
     * se persiste el estado del hotel entre sesiones. 
     */
    private static final String ARCHIVO_DATOS = "hotel.dat";

    // METODO PRINCIPAL

    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);

        // Al iniciar, intentamos recuperar los datos de la sesion anterior
        GestionHotel gestion = cargarDatos();

        int opcion = -1;

        do {
            System.out.println("**** MENU PRINCIPAL ****");
            System.out.println("1) Crear cliente");
            System.out.println("2) Eliminar cliente");
            System.out.println("3) Listado de clientes");
            System.out.println("4) Listado de reservas de cliente");
            System.out.println("5) Crear reserva");
            System.out.println("6) Estadisticas del hotel");
            System.out.println("7) Cargar datos de prueba");
            System.out.println("8) Exportar reservas de un cliente a un fichero");
            System.out.println("0) Salir");
            System.out.println("***********************************");
            System.out.print("Selecciona una opcion: ");

            try {
                opcion = Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                opcion = -1;
            }
            System.out.println();

            switch (opcion) {

                case 1: // CREAR CLIENTE
                    System.out.println("--- CREAR CLIENTE ---");
                    System.out.print("Nombre    : ");
                    String nombre = scanner.nextLine();

                    String dni = "";
                    boolean dniValido = false;
                    while (!dniValido) {
                        System.out.print("DNI       : ");
                        dni = scanner.nextLine().trim().toUpperCase();
                        try {
                            Utilidades.validarDNI(dni);
                            dniValido = true;
                        } catch (IllegalArgumentException e) {
                            System.out.println("ERROR: " + e.getMessage() + " Intentalo de nuevo.");
                        }
                    }

                    System.out.print("Telefono  : ");
                    String telefono = scanner.nextLine().trim();

                    String email = "";
                    boolean emailValido = false;
                    while (!emailValido) {
                        System.out.print("Email (opcional, Pulsa Enter para omitir): ");
                        email = scanner.nextLine().trim();
                        if (Utilidades.validarEmail(email)) {
                            emailValido = true;
                        } else {
                            System.out.println("Email con formato incorrecto. Intentalo de nuevo.");
                        }
                    }

                    Cliente nuevoCliente = new Cliente(nombre, dni, telefono, email);
                    if (gestion.agregarCliente(nuevoCliente)) {
                        System.out.println("Cliente creado correctamente. Codigo asignado: " +
                                nuevoCliente.getCodigo());
                    } else {
                        System.out.println("ERROR: Ya existe un cliente registrado con el DNI: " + dni);
                    }
                    break;

                case 2: // ELIMINAR CLIENTE
                    System.out.println("--- ELIMINAR CLIENTE ---");
                    System.out.println("Clientes registrados:");
                    System.out.println(gestion.listaResumidaClientes());

                    System.out.print("Introduce el DNI del cliente que desea eliminar: ");
                    String dniEliminar = scanner.nextLine().trim().toUpperCase();

                    Cliente clienteAEliminar = gestion.buscarClientePorDni(dniEliminar);
                    if (clienteAEliminar == null) {
                        System.out.println("ERROR: No existe ningun cliente con DNI: " + dniEliminar);
                        break;
                    }

                    boolean eliminarReservasCliente = false;
                    if (gestion.clienteTieneReservas(dniEliminar)) {
                        System.out.println("AVISO: El cliente tiene reservas activas.");
                        System.out.print("\u00bfDeseas eliminar tambien todas sus reservas? (s/n): ");
                        String respuesta = scanner.nextLine().trim();
                        if (respuesta.equalsIgnoreCase("s")) {
                            eliminarReservasCliente = true;
                        } else {
                            System.out.println("Operacion cancelada. El cliente NO ha sido eliminado.");
                            break;
                        }
                    }

                    System.out.println(gestion.eliminarCliente(dniEliminar, eliminarReservasCliente));
                    break;

                case 3: // LISTADO DE CLIENTES
                    System.out.println("--- LISTADO DE CLIENTES (orden alfabetico por nombre) ---");
                    System.out.println(gestion.listarClientesOrdenados());
                    break;

                case 4: // LISTADO DE RESERVAS DE UN CLIENTE
                    System.out.println("--- LISTADO DE RESERVAS DE UN CLIENTE ---");
                    System.out.println("Clientes registrados:");
                    System.out.println(gestion.listaResumidaClientes());

                    System.out.print("Introduce el DNI del cliente: ");
                    String dniReservas = scanner.nextLine().trim().toUpperCase();

                    Cliente clienteReservas = gestion.buscarClientePorDni(dniReservas);
                    if (clienteReservas == null) {
                        System.out.println("ERROR: No existe ningun cliente con DNI " + dniReservas + ".");
                    } else {
                        System.out.println("Reservas de " + clienteReservas.getNombre() +
                                " (ordenadas por fecha de entrada):");
                        System.out.println(gestion.listarReservasCliente(dniReservas));
                    }
                    break;

                case 5: // CREAR RESERVA
                    System.out.println("--- CREAR RESERVA ---");
                    System.out.println("Clientes registrados:");
                    System.out.println(gestion.listaResumidaClientes());

                    System.out.print("DNI del cliente para la reserva: ");
                    String dniReserva = scanner.nextLine().trim().toUpperCase();

                    Cliente clienteReserva = gestion.buscarClientePorDni(dniReserva);
                    if (clienteReserva == null) {
                        System.out.println("ERROR: No existe ningun cliente con DNI: " + dniReserva);
                        break;
                    }
                    System.out.println("Cliente encontrado: " + clienteReserva.getNombre());

                    LocalDate entrada = null;
                    LocalDate salida  = null;
                    boolean fechasValidas = false;
                    while (!fechasValidas) {
                        try {
                            entrada = Utilidades.leerFecha("Fecha de entrada:");
                            salida  = Utilidades.leerFecha("Fecha de salida:");
                            Utilidades.validarFecha(entrada, salida);
                            fechasValidas = true;
                        } catch (Exception e) {
                            System.out.println("Error " + e.getMessage() + " Intentalo de nuevo.");
                        }
                    }

                    TipoHabitacion tipo = null;
                    while (tipo == null) {
                        System.out.print("Tipo de habitacion (DOBLE / SUITE): ");
                        try {
                            tipo = TipoHabitacion.valueOf(scanner.nextLine().trim().toUpperCase());
                        } catch (IllegalArgumentException e) {
                            System.out.println("Escribe DOBLE o SUITE.");
                        }
                    }

                    System.out.print("\u00bfCama supletoria? (s/n): ");
                    boolean cama = scanner.nextLine().trim().equalsIgnoreCase("s");

                    String numHab = "";
                    boolean habitacionValida = false;
                    while (!habitacionValida) {
                        System.out.print("Numero de habitacion (ej: A122, B307): ");
                        numHab = scanner.nextLine().trim().toUpperCase();
                        if (Reserva.validarNumeroHabitacion(numHab)) {
                            habitacionValida = true;
                        } else {
                            System.out.println("Formato incorrecto: [A-C][1-7][0-9][0-9]. Intentalo de nuevo.");
                        }
                    }

                    try {
                        Reserva nuevaReserva = new Reserva(clienteReserva, entrada, salida, tipo, cama, numHab);
                        gestion.agregarReserva(nuevaReserva);
                        System.out.println("Reserva creada correctamente. Codigo: " +
                                nuevaReserva.getCodigoReserva());
                        System.out.printf("Importe total: %.2f EUR%n", nuevaReserva.getCosteTotal());
                    } catch (IllegalArgumentException e) {
                        System.out.println("ERROR al crear la reserva: " + e.getMessage());
                    }
                    break;

                case 6: // ESTADISTICAS DEL HOTEL
                    System.out.println("--- ESTADISTICAS DEL HOTEL ---");
                    System.out.println(gestion.obtenerEstadisticas());
                    break;

                case 7: // CARGAR DATOS DE PRUEBA
                    System.out.println("--- CARGANDO DATOS DE PRUEBA ---");
                    gestion.cargarDatosPrueba();
                    System.out.println("Datos de prueba cargados: 3 clientes y 6 reservas.");
                    System.out.println("(Los clientes con DNI duplicado se han omitido automaticamente)");
                    break;

                case 8: // EXPORTAR RESERVAS DE UN CLIENTE A FICHERO
                    System.out.println("--- EXPORTAR RESERVAS DE UN CLIENTE A FICHERO ---");
                    System.out.println("Clientes registrados:");
                    System.out.println(gestion.listaResumidaClientes());

                    System.out.print("Introduce el DNI del cliente: ");
                    String dniExportar = scanner.nextLine().trim().toUpperCase();

                    exportarReservasCliente(gestion, dniExportar);
                    break;

                case 0: // SALIR — guarda los datos antes de cerrar
                    guardarDatos(gestion);
                    break;

                default:
                    System.out.println("Opcion no valida. Elige un numero del 0 al 8.");
            }

        } while (opcion != 0);

        scanner.close();
    }

    // METODOS DE PERSISTENCIA

    /**
     * Guarda el objeto GestionHotel en el archivo binario
     * #ARCHIVO_DATOS mediante serializacion nativa de Java.
     * Si el archivo no puede crearse o escribirse, se muestra un mensaje de error
     *
     * @param gestion El objeto GestionHotel a serializar.
     */
    private static void guardarDatos(GestionHotel gestion) {
        try (ObjectOutputStream oos = new ObjectOutputStream(
                new FileOutputStream(ARCHIVO_DATOS))) {
            oos.writeObject(gestion);
            System.out.println("Datos guardados correctamente. \u00a1Hasta pronto!");
        } catch (FileNotFoundException e) {
            System.out.println("Error: no se pudo crear el archivo de datos '"
                    + ARCHIVO_DATOS + "': " + e.getMessage());
        } catch (IOException e) {
            System.out.println("Error de escritura al guardar los datos: " + e.getMessage());
        }
    }

    /**
     * Carga el objeto GestionHotel desde el archivo binario
     * #ARCHIVO_DATOS mediante deserializacion nativa de Java.
     * 
     * Comportamiento segun el estado del archivo:
     * 
     * Archivo existente y valido:recupera el estado anterior y muestra
     * "Datos cargados correctamente."
     * Archivo inexistente (primera ejecucion): devuelve un
     * GestionHotel vacio y muestra un mensaje
     * Archivo corrupto o clase no reconocida: devuelve un
     * GestionHotel vacio y muestra un mensaje de advertencia
     *
     * @return El objeto GestionHotel recuperado, o uno nuevo vacio si no hay
     * datos previos o si el archivo no puede leerse correctamente.
     */
    private static GestionHotel cargarDatos() {
        try (ObjectInputStream ois = new ObjectInputStream(
                new FileInputStream(ARCHIVO_DATOS))) {
            GestionHotel gestion = (GestionHotel) ois.readObject();
            System.out.println("Datos cargados correctamente.");
            return gestion;
        } catch (FileNotFoundException e) {
            // Primera ejecucion: el archivo aun no existe
            System.out.println("No se encontraron datos previos. Iniciando sesion nueva.");
            return new GestionHotel();
        } catch (ClassNotFoundException e) {
            System.out.println("AVISO: El archivo de datos contiene una clase no reconocida. "
                    + "Se inicia una sesion nueva. (" + e.getMessage() + ")");
            return new GestionHotel();
        } catch (IOException e) {
            System.out.println("AVISO: No se pudo leer el archivo de datos correctamente. "
                    + "Se inicia una sesion nueva. (" + e.getMessage() + ")");
            return new GestionHotel();
        }
    }

    // METODO DE EXPORTACION

    /**
     * Exporta las reservas de un cliente a un archivo de texto formateado
     * llamado {@code reservas_<DNI>.txt}, guardado en el directorio de trabajo.
     * 
     * Utiliza PrintWriter con OutputStreamWriter y codificacion
     * UTF-8.
     * 
     *
     * @param gestion El objeto GestionHotel que contiene los datos del hotel.
     * @param dni     El DNI del cliente cuyas reservas se van a exportar.
     */
    private static void exportarReservasCliente(GestionHotel gestion, String dni) {

        // Verificar que el cliente existe antes de abrir ningun fichero
        Cliente cliente = gestion.buscarClientePorDni(dni);
        if (cliente == null) {
            System.out.println("No existe ningun cliente con DNI: " + dni
                    + ". No se generara ningun archivo.");
            return;
        }

        String nombreArchivo = "reservas_" + dni + ".txt";

        // obtenerReservasPorDni ya devuelve la lista ordenada por POR_FECHA_ENTRADA
        List<Reserva> reservas = gestion.obtenerReservasPorDni(dni);

        DateTimeFormatter fmtFecha = DateTimeFormatter.ofPattern("dd-MM-yyyy");
        DateTimeFormatter fmtHora  = DateTimeFormatter.ofPattern("dd-MM-yyyy  HH:mm:ss");
        String separador = "============================================================";

        try (PrintWriter pw = new PrintWriter(
                new OutputStreamWriter(
                        new FileOutputStream(nombreArchivo), "UTF-8"))) {

            // ---- CABECERA ----
            pw.println(separador);
            pw.println("     HOTEL JAVA - LISTADO DE RESERVAS");
            pw.println(separador);
            pw.println("Cliente : " + cliente.getDni() + " - " + cliente.getNombre());
            pw.println("Generado: " + LocalDateTime.now().format(fmtHora));
            pw.println(separador);
            pw.println();

            // ---- CUERPO ----
            if (reservas.isEmpty()) {
                pw.println("Este cliente no tiene reservas registradas.");
            } else {
                // Cabecera de columnas
                pw.printf(" %-4s %-11s %-13s %-13s %-10s %-11s %s%n",
                        "N\u00ba", "Habitaci\u00f3n", "Entrada", "Salida",
                        "Tipo", "Supletoria", "Importe");
                pw.println("---- ----------- ------------- ------------- "
                         + "---------- ----------- --------");

                double totalImporte = 0.0;
                int numero = 1;

                for (Reserva r : reservas) {
                    String supletoria = r.isCamaSupletoria() ? "S\u00ed" : "No";
                    String importe = String.format("%.2f \u20ac",
                            r.getCosteTotal()).replace('.', ',');

                    pw.printf("%3d  %-11s %-13s %-13s %-10s %-11s %s%n",
                            numero,
                            r.getNumeroHabitacion(),
                            r.getFechaEntrada().format(fmtFecha),
                            r.getFechaSalida().format(fmtFecha),
                            r.getTipoHabitacion(),
                            supletoria,
                            importe);

                    totalImporte += r.getCosteTotal();
                    numero++;
                }

                pw.println();
                pw.println(separador);
                pw.println(" Total reservas : " + reservas.size());
                pw.println(" Importe total  : "
                        + String.format("%.2f \u20ac", totalImporte).replace('.', ','));
                pw.println(separador);
            }

            // Pie con totales a cero cuando no hay reservas
            if (reservas.isEmpty()) {
                pw.println();
                pw.println(separador);
                pw.println(" Total reservas : 0");
                pw.println(" Importe total  : 0,00 \u20ac");
                pw.println(separador);
            }

            System.out.println("Archivo generado correctamente: " + nombreArchivo);

        } catch (FileNotFoundException e) {
            System.out.println("Error al generar el archivo de reservas: " + e.getMessage());
        } catch (IOException e) {
            System.out.println("Error al generar el archivo de reservas: " + e.getMessage());
        }
    }
}
