***Sistema Bancario · Abstract Factory + IA (Grok / xAI)***

Aplicación de escritorio en Java (Swing) que ilustra el patrón de diseño Abstract Factory aplicado a un sistema bancario con tres perfiles de cliente (Personal, Empresa, Premium), donde una IA (API de Grok de xAI) decide, a partir de una descripción en lenguaje natural, qué familia de productos corresponde entregar.

1. El patrón Abstract Factory en este caso de estudio
FabricaProductosBancarios (interfaz)         Cuenta / Tarjeta / Prestamo / Seguro (interfaces de producto)
        ├── FabricaPersonal   ───crea───▶     CuentaAhorros, TarjetaDebito, PrestamoPersonal, SeguroPersonal
        ├── FabricaEmpresa    ───crea───▶     CuentaEmpresarial, TarjetaEmpresarial, PrestamoEmpresarial, SeguroEmpresarial
        └── FabricaPremium    ───crea───▶     CuentaPremium, TarjetaPremium, PrestamoPremium, SeguroPremium
Fábrica abstracta: FabricaProductosBancarios declara 4 métodos (crearCuenta, crearTarjeta, crearPrestamo, crearSeguro).
Fábricas concretas: FabricaPersonal, FabricaEmpresa, FabricaPremium, cada una instancia únicamente los productos de su propia familia.
Productos abstractos: Cuenta, Tarjeta, Prestamo, Seguro.
Productos concretos: agrupados por familia en PersonalProducts, EmpresaProducts, PremiumProducts (clases contenedoras con clases anidadas estáticas).
Cliente del patrón: Main (la GUI). Nunca instancia productos concretos directamente; solo invoca FabricaProductosBancarios.
¿Por qué es interesante este ejemplo? (compatibilidad de familia)

El Abstract Factory garantiza, por construcción, que los 4 productos entregados a un cliente pertenecen siempre a la misma familia: es imposible que a un cliente Personal se le asigne, por ejemplo, una TarjetaPremium mientras conserva una CuentaAhorros. Como el código cliente (Main) solo conoce las interfaces (Cuenta, Tarjeta, Prestamo, Seguro) y la interfaz FabricaProductosBancarios, toda la decisión de compatibilidad queda centralizada en una única línea: qué fábrica concreta se instancia (obtenerFabrica(tipo) en Main).

2. Rol de la IA (Grok / xAI)

GrokService es un cliente HTTP puro-JDK (sin dependencias externas) que llama al endpoint POST https://api.x.ai/v1/chat/completions (compatible con el formato de OpenAI) y cumple dos funciones:

Clasificación: recibe la descripción del cliente en lenguaje natural y responde en JSON con tipoCliente (PERSONAL / EMPRESA / PREMIUM) y una justificacion. Ese tipoCliente es lo que determina qué fábrica concreta se usa.
Recomendación: con los productos ya creados por la fábrica, redacta una recomendación breve en español para el cliente.

La IA nunca decide cómo se construyen los productos (eso es responsabilidad exclusiva del patrón); solo decide qué familia corresponde, que es exactamente el parámetro de entrada que el Abstract Factory necesita.

Nota sobre el modelo: el nombre del modelo de Grok cambia con el tiempo. El proyecto usa grok-4.5 por defecto, pero puede sobrescribirlo con la variable de entorno GROK_MODEL. Verifique el catálogo vigente en la consola de xAI (console.x.ai) o en https://docs.x.ai antes de desplegar a producción.

3. Estructura del proyecto
banco-abstract-factory/
├── src/
│   └── com/
│       └── banco/
│           ├── Main.java                        # GUI en Swing y punto de entrada
│           ├── ai/
│           │   └── GrokService.java             # Cliente HTTP para API de Grok (xAI)
│           ├── factories/
│           │   ├── FabricaProductosBancarios.java # Abstract Factory (interfaz)
│           │   ├── FabricaPersonal.java         # Fábrica concreta
│           │   ├── FabricaEmpresa.java          # Fábrica concreta
│           │   └── FabricaPremium.java          # Fábrica concreta
│           └── products/
│               ├── Cuenta.java                  # Interfaz de producto
│               ├── Tarjeta.java                 # Interfaz de producto
│               ├── Prestamo.java                # Interfaz de producto
│               ├── Seguro.java                  # Interfaz de producto
│               ├── PersonalProducts.java        # Implementaciones familia Personal
│               ├── EmpresaProducts.java         # Implementaciones familia Empresa
│               └── PremiumProducts.java         # Implementaciones familia Premium
├── MANIFEST.MF                                  # Manifiesto para el JAR
├── build.sh                                     # Script de build (Linux/macOS)
├── build.bat                                    # Script de build (Windows)
├── run.sh                                       # Arranque local (lee .env.local) - Linux/macOS
├── run.bat                                      # Arranque local (lee .env.local) - Windows
├── .env.local                                   # Tu API Key en texto plano (NO subir a git)
├── .gitignore                                   # Excluye .env.local del control de versiones
└── README.md
4. Requisitos
JDK 17 o superior (probado con JDK 21). No requiere librerías externas.
Una API Key de Grok (xAI), obtenida en https://console.x.ai.
5. Compilación y ejecución
Linux / macOS
bash
chmod +x build.sh
./build.sh
java -jar banco-abstract-factory.jar
Windows
bat
build.bat
java -jar banco-abstract-factory.jar

No es necesario modificar ningún archivo .java para usar tu propia API Key: la aplicación ya está preparada para leerla en tiempo de ejecución (ver siguiente sección).

6. Configurar tu API Key de Grok (xAI)

Nunca escribas tu API Key dentro del código fuente, del README.md ni de ningún archivo que vayas a subir a un repositorio (GitHub, GitLab, etc.). Un secreto embebido en un archivo versionado es una de las causas más comunes de filtración de credenciales. Este proyecto ofrece tres formas de proveerla, todas fuera del código:

Opción A — Variable de entorno (recomendada para desarrollo)

bash
# Linux / macOS
export GROK_API_KEY="tu_api_key"
java -jar banco-abstract-factory.jar

# Windows (cmd)
set GROK_API_KEY=tu_api_key
java -jar banco-abstract-factory.jar

Opción B — Campo de la interfaz Pega la key directamente en el campo "API Key" de la GUI al momento de usar la aplicación. No queda guardada en ningún archivo.

Opción C — Script de arranque local (run.sh / run.bat) Para no escribir la key cada vez, este proyecto incluye run.sh y run.bat, que leen la key desde un archivo .env.local (ignorado por git mediante .gitignore) y luego lanzan el .jar:

bash
# 1) Edita .env.local y coloca tu key:
#    GROK_API_KEY898676454
# 2) Ejecuta:
chmod +x run.sh
./run.sh
bat
REM Windows: edita .env.local con tu key y luego ejecuta:
run.bat

.env.local es el único lugar del proyecto donde debería existir tu key en texto plano, y está explícitamente excluido de git. Si compartes esta carpeta o la subes a un repositorio, borra o excluye ese archivo primero.

7. Uso de la aplicación
Escriba una descripción libre del cliente, por ejemplo:
"Persona con ingresos fijos que quiere abrir su primera cuenta de ahorros"
"Pyme de logística con 30 empleados que necesita capital de trabajo"
"Cliente con alto patrimonio interesado en banca privada internacional"
Pulse "Analizar con IA (Grok)". La IA clasifica al cliente y la aplicación crea automáticamente, mediante la fábrica concreta correspondiente, los 4 productos de esa familia.
(Opcional) Pulse "Generar recomendación IA" para obtener un consejo personalizado en texto libre.
También puede omitir la IA y usar el combo de selección manual junto al botón "Crear con selección manual".
8. Notas de diseño y extensión
Para agregar una nueva familia (por ejemplo, FabricaJoven para clientes jóvenes), basta con: crear un JovenProducts con sus 4 productos concretos, una FabricaJoven implements FabricaProductosBancarios, y añadir el caso en obtenerFabrica(...) de Main (Principio Abierto/Cerrado sobre las interfaces de producto y fábrica; solo se toca el punto de selección de fábrica).
El parseo de JSON de la respuesta de Grok se hace con expresiones regulares para no depender de librerías externas (Gson/Jackson). En un proyecto de producción se recomienda usar una librería JSON real.
