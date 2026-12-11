# Taller Mecánico Ruedas del Norte

Proyecto programado de ISW-321 (UTN). Sistema de escritorio en Java y JavaFX para controlar las órdenes de trabajo, el inventario de repuestos y el trabajo de los mecánicos de un taller en Ciudad Quesada. Toda la información se guarda en memoria y se carga al iniciar desde la clase `DatosPrueba`.

## Integrantes

| Nombre | Carné |
|---|---|
| _Completar: nombre completo (José Pablo)_ | _Completar_ |
| _Completar: nombre completo (Pablo, usuario Pancito25)_ | _Completar_ |

Repositorio: https://github.com/w3zzc0tt/taller

## Requisitos

- JDK 17 o superior
- Maven (el proyecto incluye `mvnw`, no hace falta instalarlo)
- IntelliJ IDEA (recomendado)

## Cómo ejecutar

**Desde IntelliJ IDEA**

1. Abrir la carpeta del proyecto (`File > Open` y elegir `pom.xml`, como proyecto).
2. Esperar a que Maven descargue las dependencias (JavaFX 21 y JUnit).
3. Ejecutar la clase `cr.ac.utn.taller.vista.TallerApp` (tiene el método `main`).

**Desde la terminal**

```bash
./mvnw clean javafx:run     # abre la aplicación
./mvnw test                 # corre las pruebas JUnit
```

Al iniciar ya hay datos cargados, así que se puede probar sin capturar nada.

## Estructura

```
src/main/java/cr/ac/utn/taller/
  modelo/   reglas de negocio (no importa nada de javafx)
  vista/    ventanas JavaFX
src/test/java/cr/ac/utn/taller/modelo/   pruebas JUnit del modelo
```

**Modelo:** `Taller` (administra todas las colecciones), `Cliente`, `Carro`, `Orden`, `EstadoOrden` (enum), `LineaOrden` (abstracta) con `LineaRepuesto`, `LineaManoObra` y `LineaServicioExterno`, `Repuesto`, `Mecanico`, `Especialidad` (enum), `Cuadrilla` y `DatosPrueba`.

**Vista:** `TallerApp` (ventana principal con `MenuBar` y la vista de órdenes), `VistaClientes` (clientes y vehículos), `VistaMecanicosCuadrillas` y `VistaConsultas`.

## Qué hace

Se navega con el menú **Vistas**:

- **Clientes y Vehículos:** registrar y modificar clientes y vehículos, con la cédula y el correo validados con expresiones regulares. El traspaso se hace modificando el dueño del vehículo y no pierde sus órdenes.
- **Órdenes:** se elige un cliente y una de sus órdenes, o se abre una nueva para uno de sus vehículos. Se modifican el kilometraje, el problema y el estado, y se agregan o quitan líneas de repuesto, de mano de obra (con cuadrilla y mecánico) y de servicio externo. Se muestran el subtotal de cada línea, el subtotal de la orden, el IVA y el total.
- **Mecánicos y Cuadrillas:** registrar mecánicos, crear cuadrillas, agregar, quitar y trasladar mecánicos, y deshacer una cuadrilla.
- **Consultas:** órdenes por estado, historial de un vehículo por placa, horas y total generado por mecánico, y repuestos con menos de 5 unidades.

## Reglas de negocio (las hace cumplir el modelo)

- La orden pasa por **Recibida, En proceso, Lista y Entregada**. Cualquier otra transición se rechaza con una excepción, y la ventana la muestra en un `Alert`.
- Solo se puede **cancelar** una orden recibida o en proceso. Cancelar no la elimina: cambia su estado a Cancelada y los repuestos de sus líneas vuelven al inventario.
- Solo se agregan, quitan o modifican datos y líneas mientras la orden está recibida o en proceso.
- Al agregar un repuesto a una orden, sale del inventario; si se quita o se cancela la orden, vuelve. No se puede agregar más de lo que hay.
- La línea de repuesto **guarda el precio del momento en que se agregó**, así un cambio posterior en el catálogo no altera órdenes ya hechas.
- Mano de obra: horas cobradas por la tarifa del taller (₡12 000 por hora). Servicio externo: el costo del proveedor más un 15 % de recargo. Al subtotal de la orden se le suma el IVA del 13 %.
- El total de la orden se calcula recorriendo las líneas con `calcularSubTotal()`, sin preguntar de qué tipo es cada una.
- Un mecánico está en una sola cuadrilla a la vez. Al deshacer una cuadrilla, sus mecánicos quedan sin cuadrilla pero siguen en el taller.
- El consecutivo de la orden (`ORD-0001`, `ORD-0002`...) lo asigna el sistema.

## Datos de arranque

`DatosPrueba` carga 5 clientes, 6 vehículos (uno con un traspaso ya hecho), 8 repuestos, 6 mecánicos, 2 cuadrillas y 4 órdenes en estados distintos. Un mecánico queda sin cuadrilla, como uno recién ingresado.

## Pruebas

10 pruebas JUnit sobre el modelo: total de una orden con los tres tipos de línea, existencias al agregar, quitar y cancelar, transición de estado inválida, precio congelado en la línea de repuesto, historial de un vehículo después de un traspaso, traslado de un mecánico entre cuadrillas, deshacer una cuadrilla y la regla de una sola cuadrilla por mecánico.

## Supuestos

El enunciado no aclaraba estos puntos, así que tomamos estas decisiones:

1. **Horas reales.** Hoy las "horas reales" de un mecánico se toman de las horas de sus líneas de mano de obra, que son las horas cobradas al cliente. El modelo todavía no separa las horas reales trabajadas de las cobradas con una clase intermedia mecánico–orden (decisión D5), así que ambas coinciden en esta versión.
2. **Total generado por mecánico.** Se calcula como esas horas por el costo por hora del mecánico (₡12 000), sin IVA. Las órdenes canceladas no cuentan.
3. **Mecánico en cada línea de mano de obra.** Cada línea tiene un solo mecánico y la cuadrilla en la que trabajó, que se elige entre las cuadrillas existentes y sus mecánicos.
4. **Qué se puede modificar de una orden.** Además de las líneas, el kilometraje y el problema solo se editan mientras la orden está recibida o en proceso. El estado no puede retroceder.
5. **Cancelación.** Al cancelar, la orden conserva sus líneas para no perder el historial, y la pantalla de órdenes deja de mostrarlas y de sumar sus totales.
6. **Traspaso.** No hay un botón aparte: se cambia el dueño al modificar el vehículo. Cambiar de dueño no altera las órdenes anteriores del vehículo; el historial por placa muestra todas.
7. **Validaciones.** La cédula debe tener 9 dígitos y el correo un formato válido. La placa se convierte a mayúsculas, y en la consulta del historial debe tener entre 3 y 10 letras, números o guiones.
8. **Datos en memoria.** No hay persistencia: al cerrar la aplicación los cambios se pierden y se vuelven a cargar los datos de arranque.

## Documentos de entrega

El diagrama de clases, el registro de decisiones (D1 a D7) y la bitácora de IA se entregan por Campus Virtual junto con este proyecto.
