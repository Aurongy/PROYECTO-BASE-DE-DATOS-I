# Registro de Productos en Múltiples Bases de Datos

Aplicación de escritorio en **Java (Swing + JDBC)** que permite registrar
productos indistintamente en **MySQL**, **Microsoft SQL Server** u
**Oracle Database**, sin cambiar la lógica de la aplicación según el motor
elegido.

## Arquitectura

El proyecto aplica el patrón **DAO + Factory** para desacoplar la lógica de
negocio del motor de base de datos:

```
com.empresa.productos
├── Main.java                     Punto de entrada
├── model/
│   └── Producto.java              Entidad de negocio
├── exception/
│   └── ProductoException.java     Errores de validación / reglas de negocio
├── util/
│   └── ValidadorProducto.java     Validaciones antes de guardar
├── conexion/
│   ├── MotorBD.java                Enum con los 3 motores soportados (URL/driver)
│   ├── ParametrosConexion.java     Datos de conexión ingresados por el usuario
│   └── ConexionFactory.java        Abre la conexión JDBC según el motor
├── dao/
│   ├── ProductoDAO.java            Interfaz común (contrato único)
│   ├── ProductoDAOBase.java        CRUD SQL-92 compartido por los 3 motores
│   ├── MySQLProductoDAO.java
│   ├── SQLServerProductoDAO.java
│   ├── OracleProductoDAO.java
│   └── ProductoDAOFactory.java     Entrega el DAO correspondiente al motor elegido
└── ui/
    └── MainFrame.java              Interfaz gráfica (Swing)
```

**Idea clave:** la interfaz gráfica y las validaciones sólo conocen la
interfaz `ProductoDAO`. Al seleccionar el motor en el combo de la pantalla,
`ProductoDAOFactory` entrega la implementación adecuada
(`MySQLProductoDAO`, `SQLServerProductoDAO` u `OracleProductoDAO`), pero el
resto del código (formulario, validaciones, tabla, mensajes) permanece
exactamente igual.

## Requisitos previos

- JDK 11 o superior
- Maven 3.8+
- Acceso a al menos una instancia de MySQL, SQL Server u Oracle (no es
  necesario tener las tres para probar la aplicación)

### Driver de Oracle

El driver `ojdbc11` no está disponible en Maven Central por licencia. Antes
de compilar, descárguelo desde el sitio oficial de Oracle e instálelo en el
repositorio local:

```
mvn install:install-file -Dfile=ojdbc11.jar \
    -DgroupId=com.oracle.database.jdbc -DartifactId=ojdbc11 \
    -Dversion=23.4.0.24.05 -Dpackaging=jar
```

Si por ahora solo desea probar con MySQL y/o SQL Server, puede eliminar
temporalmente la dependencia de `ojdbc11` del `pom.xml`.

## Preparar las bases de datos

En la carpeta `sql/` se incluye un script por motor:

- `mysql_script.sql`
- `sqlserver_script.sql`
- `oracle_script.sql`

Los tres crean una tabla `PRODUCTO` con la misma estructura:

| Columna     | Tipo (equivalente)     | Restricción            |
|-------------|-------------------------|-------------------------|
| CODIGO      | VARCHAR(20)             | Clave primaria          |
| NOMBRE      | VARCHAR(100)            | Obligatorio             |
| DESCRIPCION | VARCHAR(500)            | Opcional                |
| PRECIO      | DECIMAL/NUMBER(12,2)    | Mayor que 0             |
| CANTIDAD    | INT/NUMBER(10)          | Mayor o igual a 0       |

## Compilar y ejecutar

```bash
mvn clean package
java -jar target/ProductosMultiBD.jar
```

## Uso de la aplicación

1. Seleccione el **motor de base de datos** en la parte superior.
2. Complete host, puerto, nombre de la base de datos (o SID/Service Name
   en el caso de Oracle), usuario y contraseña.
3. Presione **Conectar**. Si los datos son correctos, se habilita el
   formulario y se carga el listado de productos existentes.
4. Use **Registrar**, **Modificar**, **Eliminar** y **Buscar** para
   administrar los productos. Puede repetir el proceso conectándose a un
   motor distinto en cualquier momento, sin reiniciar la aplicación.

## Validaciones implementadas

- Código, nombre, precio y cantidad son obligatorios.
- El código solo admite letras, números, guiones y guiones bajos, con un
  máximo de 20 caracteres.
- El precio debe ser numérico y mayor que cero.
- La cantidad debe ser un entero mayor o igual a cero.
- **No se permite duplicar códigos de producto**: antes de insertar, el DAO
  verifica con `existeCodigo()` que el código no exista; antes de
  actualizar/eliminar, verifica que sí exista.
- Todos los errores (de validación o de conexión/SQL) se muestran al
  usuario mediante cuadros de diálogo (`JOptionPane`), y las operaciones
  exitosas muestran un mensaje de confirmación.
