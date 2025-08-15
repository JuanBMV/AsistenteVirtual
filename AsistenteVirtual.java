import java.util.Scanner;
import java.time.LocalTime;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.io.*;
import java.util.Random;

public class Main {
    // ===============================
    // CONSTANTES DEL PROGRAMA
    // ===============================

    // Nombre del archivo donde se guardan los datos del asistente
    private static final String ARCHIVO_DATOS = "datos_asistente.dat";
    // Máximo de usuarios y tareas que se pueden almacenar
    private static final int MAX_USUARIOS = 100;
    private static final int MAX_TAREAS = 50;

    // Opciones del menú principal (se usan como identificadores en el switch)
    private static final int SALUDAR = 1;
    private static final int REGISTRAR = 2;
    private static final int MOSTRAR_USUARIOS = 3;
    private static final int MOSTRAR_HORA = 4;
    private static final int MOSTRAR_CLIMA = 5;
    private static final int CALCULADORA = 6;
    private static final int TAREAS = 7;
    private static final int CHISTE = 8;
    private static final int PERSONALIZAR = 9;
    private static final int SALIR = 10;

    // Códigos de color ANSI para texto en consola
    private static final String RESET = "\u001B[0m";
    private static final String ROJO = "\u001B[31m";
    private static final String VERDE = "\u001B[32m";
    private static final String AZUL = "\u001B[34m";
    private static final String FONDO_AZUL = "\u001B[44m";

    // ===============================
    // VARIABLES DE ALMACENAMIENTO
    // ===============================
    private static String[] usuarios = new String[MAX_USUARIOS];       // Nombres de usuario
    private static String[] contrasenas = new String[MAX_USUARIOS];    // Contraseñas
    private static int contadorUsuarios = 0;                           // Cantidad de usuarios registrados

    private static String[] tareas = new String[MAX_TAREAS];           // Lista de tareas
    private static boolean[] tareasCompletadas = new boolean[MAX_TAREAS]; // Estado de las tareas
    private static int contadorTareas = 0;                             // Cantidad de tareas guardadas

    // Configuración del asistente
    private static String nombreAsistente = "Asistente";               // Nombre que el usuario le pone al asistente
    private static String usuarioActual = null;                        // Usuario que está logueado
    private static String colorTexto = AZUL;                           // Color de texto usado en mensajes

    // ===============================
    // MÉTODO PRINCIPAL
    // ===============================
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        cargarDatos(); // Cargar datos guardados en el archivo

        mostrarBienvenida(); // Mostrar banner inicial

        // Iniciar sesión o registrarse
        if (!iniciarSesion(scanner)) {
            System.out.println(ROJO + "Error al iniciar sesión. Saliendo..." + RESET);
            return; // Termina el programa si falla el login
        }

        // Mostrar menú principal
        ejecutarMenuPrincipal(scanner);

        // Mensaje de salida
        System.out.println(colorTexto + "\n¡Gracias por usar el asistente! Hasta pronto." + RESET);
        scanner.close();
    }

    // ===============================
    // MUESTRA EL ENCABEZADO DE BIENVENIDA
    // ===============================
    private static void mostrarBienvenida() {
        System.out.println(FONDO_AZUL + AZUL + "**************************************" + RESET);
        System.out.println(FONDO_AZUL + AZUL + "*      ASISTENTE VIRTUAL             *" + RESET);
        System.out.println(FONDO_AZUL + AZUL + "**************************************" + RESET);
    }

    // ===============================
    // MANEJA EL LOGIN Y REGISTRO
    // ===============================
    private static boolean iniciarSesion(Scanner scanner) {
        while (true) {
            System.out.println("\n1. Iniciar sesión");
            System.out.println("2. Registrarse");
            System.out.print(colorTexto + "Seleccione opción: " + RESET);

            int opcion = obtenerEntradaValida(scanner, 1, 2);
            scanner.nextLine(); // Limpiar buffer

            switch (opcion) {
                case 1: // Iniciar sesión
                    if (autenticarUsuario(scanner)) {
                        return true;
                    }
                    break;
                case 2: // Registro
                    registrarUsuario(scanner);
                    break;
            }
        }
    }

    // ===============================
    // AUTENTICAR UN USUARIO EXISTENTE
    // ===============================
    private static boolean autenticarUsuario(Scanner scanner) {
        System.out.print("\nUsuario: ");
        String usuario = scanner.nextLine();
        System.out.print("Contraseña: ");
        String contrasena = scanner.nextLine();

        // Buscar usuario en el arreglo
        for (int i = 0; i < contadorUsuarios; i++) {
            if (usuarios[i].equals(usuario) && contrasenas[i].equals(contrasena)) {
                usuarioActual = usuario; // Guardar usuario actual
                System.out.println(VERDE + "\n¡Bienvenido " + usuarioActual + "!" + RESET);
                return true;
            }
        }

        System.out.println(ROJO + "\nUsuario o contraseña incorrectos" + RESET);
        return false;
    }

    // ===============================
    // REGISTRO DE NUEVO USUARIO
    // ===============================
    private static void registrarUsuario(Scanner scanner) {
        System.out.print("\nNuevo usuario: ");
        String usuario = scanner.nextLine();

        // Validar si el usuario ya existe
        if (usuarioExiste(usuario)) {
            System.out.println(ROJO + "El usuario ya existe" + RESET);
            return;
        }

        System.out.print("Contraseña: ");
        String contrasena = scanner.nextLine();

        // Guardar en arrays si hay espacio
        if (contadorUsuarios < MAX_USUARIOS) {
            usuarios[contadorUsuarios] = usuario;
            contrasenas[contadorUsuarios] = contrasena;
            contadorUsuarios++;
            System.out.println(VERDE + "\n¡Registro exitoso!" + RESET);
            guardarDatos(); // Guardar cambios en el archivo
        } else {
            System.out.println(ROJO + "Límite de usuarios alcanzado" + RESET);
        }
    }

    // Verifica si un usuario ya está registrado
    private static boolean usuarioExiste(String usuario) {
        for (int i = 0; i < contadorUsuarios; i++) {
            if (usuarios[i].equals(usuario)) {
                return true;
            }
        }
        return false;
    }

    // ===============================
    // MENÚ PRINCIPAL
    // ===============================
    private static void ejecutarMenuPrincipal(Scanner scanner) {
        boolean ejecutando = true;

        while (ejecutando) {
            mostrarMenuPrincipal();
            int opcion = obtenerEntradaValida(scanner, 1, 10);
            scanner.nextLine(); // Limpiar buffer

            limpiarPantalla(); // Limpia la consola

            switch (opcion) {
                case SALUDAR: saludarUsuario(); break;
                case REGISTRAR: registrarUsuario(scanner); break;
                case MOSTRAR_USUARIOS: mostrarUsuariosRegistrados(); break;
                case MOSTRAR_HORA: mostrarHoraActual(); break;
                case MOSTRAR_CLIMA: mostrarClima(scanner); break;
                case CALCULADORA: ejecutarCalculadora(scanner); break;
                case TAREAS: gestionarTareas(scanner); break;
                case CHISTE: contarChiste(); break;
                case PERSONALIZAR: personalizarAsistente(scanner); break;
                case SALIR:
                    ejecutando = confirmarSalida(scanner); // Confirmar si realmente quiere salir
                    guardarDatos(); // Guardar antes de salir
                    break;
            }

            // Pausa antes de volver al menú
            if (ejecutando) {
                pausar(scanner);
                limpiarPantalla();
            }
        }
    }

    // Muestra las opciones del menú principal
    private static void mostrarMenuPrincipal() {
        System.out.println(colorTexto + "\n=== MENÚ PRINCIPAL ===" + RESET);
        System.out.println(SALUDAR + ". Saludo personalizado");
        System.out.println(REGISTRAR + ". Registrar usuario");
        System.out.println(MOSTRAR_USUARIOS + ". Mostrar usuarios");
        System.out.println(MOSTRAR_HORA + ". Mostrar hora actual");
        System.out.println(MOSTRAR_CLIMA + ". Consultar clima");
        System.out.println(CALCULADORA + ". Calculadora");
        System.out.println(TAREAS + ". Gestor de tareas");
        System.out.println(CHISTE + ". Contar un chiste");
        System.out.println(PERSONALIZAR + ". Personalizar asistente");
        System.out.println(SALIR + ". Salir");
        System.out.print(colorTexto + "Seleccione opción: " + RESET);
    }

    // ===============================
    // SALUDO SEGÚN HORA DEL DÍA
    // ===============================
    private static void saludarUsuario() {
        String saludo = obtenerSaludoPorHora();
        String[] emoticones = {"😊", "👋", "✨", "🌟", "🙌"};
        String emoticon = emoticones[new Random().nextInt(emoticones.length)];

        System.out.println(colorTexto + "\n" + saludo + " " + usuarioActual + "! " + emoticon + RESET);
        System.out.println(colorTexto + "Hoy es " + LocalDate.now().format(
            DateTimeFormatter.ofPattern("EEEE, d 'de' MMMM")) + RESET);
    }

    // Devuelve un saludo dependiendo de la hora
    private static String obtenerSaludoPorHora() {
        LocalTime ahora = LocalTime.now();
        if (ahora.isBefore(LocalTime.NOON)) {
            return "Buenos días";
        } else if (ahora.isBefore(LocalTime.of(18, 0))) {
            return "Buenas tardes";
        } else {
            return "Buenas noches";
        }
    }

    // ===============================
    // MUESTRA LISTA DE USUARIOS
    // ===============================
    private static void mostrarUsuariosRegistrados() {
        if (contadorUsuarios == 0) {
            System.out.println(ROJO + "\nNo hay usuarios registrados" + RESET);
            return;
        }

        System.out.println(colorTexto + "\n--- USUARIOS REGISTRADOS ---" + RESET);
        for (int i = 0; i < contadorUsuarios; i++) {
            System.out.println((i+1) + ". " + usuarios[i]);
        }
    }

    // ===============================
    // MUESTRA LA HORA ACTUAL
    // ===============================
    private static void mostrarHoraActual() {
        System.out.println(colorTexto + "\nHora actual: " +
            LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss")) + RESET);
    }

    // ===============================
    // CLIMA ALEATORIO
    // ===============================
    private static void mostrarClima(Scanner scanner) {
        System.out.print(colorTexto + "\nCiudad: " + RESET);
        String ciudad = scanner.nextLine();

        String[] condiciones = {"soleado", "nublado", "lluvioso", "parcialmente nublado"};
        String condicion = condiciones[new Random().nextInt(condiciones.length)];
        int temperatura = 15 + new Random().nextInt(25); // Temperatura aleatoria entre 15°C y 39°C

        System.out.println(colorTexto + "\n--- CLIMA EN " + ciudad.toUpperCase() + " ---" + RESET);
        System.out.println(colorTexto + "Temperatura: " + temperatura + "°C" + RESET);
        System.out.println(colorTexto + "Condiciones: " + condicion + RESET);
    }

    public static void ejecutarCalculadora(Scanner sc) {
        System.out.print("Ingrese el primer número: ");
        double num1 = sc.nextDouble();
        sc.nextLine(); 

        System.out.print("Ingrese el operador (+, -, *, /): ");
        String operador = sc.nextLine(); 

        System.out.print("Ingrese el segundo número: ");
        double num2 = sc.nextDouble();
        sc.nextLine();

        double resultado = 0;
        switch (operador) {
            case "+":
                resultado = num1 + num2;
                break;
            case "-":
                resultado = num1 - num2;
                break;
            case "*":
                resultado = num1 * num2;
                break;
            case "/":
                if (num2 != 0) {
                    resultado = num1 / num2;
                } else {
                    System.out.println("No se puede dividir entre cero.");
                    return;
                }
                break;
            default:
                System.out.println("Operador no válido.");
                return;
        }

        System.out.println("El resultado es: " + resultado);
    }


    // ===============================
    // GESTOR DE TAREAS
    // ===============================
    private static void gestionarTareas(Scanner scanner) {
        System.out.println(colorTexto + "\n=== GESTOR DE TAREAS ===" + RESET);
        System.out.println("1) Agregar tarea");
        System.out.println("2) Ver tareas");
        System.out.println("3) Marcar tarea como completada");

        int opcion = obtenerEntradaValida(scanner, 1, 3);
        scanner.nextLine(); // limpiar buffer

        switch (opcion) {
            case 1:
                if (contadorTareas < MAX_TAREAS) {
                    System.out.print("Ingrese nueva tarea: ");
                    tareas[contadorTareas] = scanner.nextLine();
                    tareasCompletadas[contadorTareas] = false;
                    contadorTareas++;
                    System.out.println(VERDE + "Tarea agregada" + RESET);
                    guardarDatos();
                } else {
                    System.out.println(ROJO + "Límite de tareas alcanzado" + RESET);
                }
                break;

            case 2:
                if (contadorTareas == 0) {
                    System.out.println(ROJO + "No hay tareas" + RESET);
                } else {
                    for (int i = 0; i < contadorTareas; i++) {
                        String estado = tareasCompletadas[i] ? "[✔]" : "[ ]";
                        System.out.println((i + 1) + ". " + estado + " " + tareas[i]);
                    }
                }
                break;

            case 3:
                System.out.print("Número de tarea a marcar: ");
                int num = obtenerEntradaValida(scanner, 1, contadorTareas);
                tareasCompletadas[num - 1] = true;
                System.out.println(VERDE + "Tarea marcada como completada" + RESET);
                guardarDatos();
                break;
        }
    }

    // ===============================
    // CONTAR CHISTE
    // ===============================
    private static void contarChiste() {
        String[] chistes = {
            "¿Qué le dice un techo a otro techo? Techo de menos.",
            "¿Por qué las focas miran siempre hacia arriba? ¡Porque ahí están los focos!",
            "—Oye, ¿cuál es tu plato favorito y por qué? —Pues el hondo, porque cabe más comida."
        };
        System.out.println(colorTexto + "\n" + chistes[new Random().nextInt(chistes.length)] + RESET);
    }

    // ===============================
    // PERSONALIZAR ASISTENTE
    // ===============================
    private static void personalizarAsistente(Scanner scanner) {
        System.out.print("Nuevo nombre para el asistente: ");
        nombreAsistente = scanner.nextLine();

        System.out.println("Seleccione color de texto: 1) Rojo  2) Verde  3) Azul");
        int opcion = obtenerEntradaValida(scanner, 1, 3);

        switch (opcion) {
            case 1: colorTexto = ROJO; break;
            case 2: colorTexto = VERDE; break;
            case 3: colorTexto = AZUL; break;
        }

        System.out.println(VERDE + "Personalización guardada" + RESET);
        guardarDatos();
    }

    // ===============================
    // FUNCIÓN PARA VALIDAR ENTRADAS NUMÉRICAS
    // ===============================
    private static int obtenerEntradaValida(Scanner scanner, int min, int max) {
        int entrada;
        while (true) {
            try {
                entrada = scanner.nextInt();
                if (entrada >= min && entrada <= max) {
                    return entrada; // Devuelve si está en el rango permitido
                }
            } catch (Exception e) {
                scanner.next(); // Limpiar entrada inválida
            }
            System.out.print(ROJO + "Entrada inválida. Ingrese un número (" + min + "-" + max + "): " + RESET);
        }
    }

    // ===============================
    // CONFIRMAR SALIDA
    // ===============================
    private static boolean confirmarSalida(Scanner scanner) {
        System.out.print(ROJO + "\n¿Confirmar salida? (s/n): " + RESET);
        return !scanner.nextLine().equalsIgnoreCase("s");
    }

    // ===============================
    // LIMPIAR PANTALLA (CONSOLAS COMPATIBLES)
    // ===============================
    private static void limpiarPantalla() {
        System.out.print("\033[H\033[2J");
        System.out.flush();
    }

    // ===============================
    // PAUSAR HASTA PULSAR ENTER
    // ===============================
    private static void pausar(Scanner scanner) {
        System.out.print(colorTexto + "\nPresione Enter para continuar..." + RESET);
        scanner.nextLine();
    }

    // ===============================
    // CARGAR DATOS DESDE ARCHIVO
    // ===============================
    private static void cargarDatos() {
        try (BufferedReader lector = new BufferedReader(new FileReader(ARCHIVO_DATOS))) {
            nombreAsistente = lector.readLine();
            contadorUsuarios = Integer.parseInt(lector.readLine());

            for (int i = 0; i < contadorUsuarios; i++) {
                usuarios[i] = lector.readLine();
                contrasenas[i] = lector.readLine();
            }

            contadorTareas = Integer.parseInt(lector.readLine());
            for (int i = 0; i < contadorTareas; i++) {
                tareas[i] = lector.readLine();
                tareasCompletadas[i] = Boolean.parseBoolean(lector.readLine());
            }
        } catch (Exception e) {
            // Si el archivo no existe o hay error, se ignora y se usan valores por defecto
        }
    }

    // ===============================
    // GUARDAR DATOS EN ARCHIVO
    // ===============================
    private static void guardarDatos() {
        try (PrintWriter escritor = new PrintWriter(new FileWriter(ARCHIVO_DATOS))) {
            escritor.println(nombreAsistente);
            escritor.println(contadorUsuarios);

            for (int i = 0; i < contadorUsuarios; i++) {
                escritor.println(usuarios[i]);
                escritor.println(contrasenas[i]);
            }

            escritor.println(contadorTareas);
            for (int i = 0; i < contadorTareas; i++) {
                escritor.println(tareas[i]);
                escritor.println(tareasCompletadas[i]);
            }
        } catch (Exception e) {
            System.out.println(ROJO + "Error al guardar datos" + RESET);
        }
    }
}
