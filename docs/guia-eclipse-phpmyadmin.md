# Guia de ejecucion - La Tia Maya Spring Boot

## Requisitos

- Java 17.
- Eclipse IDE Enterprise o Spring Tool Suite.
- Maven integrado en Eclipse o Maven instalado.
- MySQL Server.
- phpMyAdmin.

## Base de datos en phpMyAdmin

1. Abrir phpMyAdmin.
2. Ir a la opcion Importar.
3. Seleccionar `database/bd_latiamaya_spring.sql`.
4. Ejecutar la importacion.
5. Confirmar que se haya creado la base de datos `bd_latiamaya_spring`.

## Configuracion de conexion

El archivo de conexion es:

`src/main/resources/application.properties`

Valores actuales:

- Base de datos: `bd_latiamaya_spring`
- Usuario MySQL: `root`
- Contrasena: vacia
- Puerto: `3306`

Si tu MySQL tiene clave, cambia:

```properties
spring.datasource.password=TU_CLAVE
```

## Importar en Eclipse

1. Abrir Eclipse.
2. Seleccionar `File > Import`.
3. Elegir `Maven > Existing Maven Projects`.
4. Seleccionar la carpeta del proyecto `LaTiaMayaSpringBoot`.
5. Confirmar que Eclipse detecte el archivo `pom.xml`.
6. Finalizar la importacion.

## Ejecutar

1. Abrir la clase `LaTiaMayaApplication`.
2. Ejecutar como `Spring Boot App`.
3. Abrir el navegador en `http://localhost:8080`.

## Usuarios de prueba

- Administrador: `admin@latiamaya.com` / `123456`
- Vendedor: `vendedor@latiamaya.com` / `123456`
- Almacen: `almacen@latiamaya.com` / `123456`

## Menu por rol

- Administrador: ve todas las opciones del sistema.
- Vendedor: ve dashboard, clientes, pedidos, consultas, reportes, pagina principal y cierre de sesion.
- Almacen: ve dashboard, categorias, productos, menu del dia, consultas, reportes, pagina principal y cierre de sesion.

## Alcance implementado

- Spring Boot.
- Maven.
- Spring MVC.
- Thymeleaf.
- JPA.
- Hibernate.
- MySQL administrado desde phpMyAdmin.
- Sesiones.
- Roles.
- Mantenimientos de categorias, productos, clientes, pedidos y menu del dia.
- Productos con link de imagen para que la carta del cliente se actualice visualmente.
- Menu del dia editable por entrada, segundo y bebida.
- Consultas de productos y pedidos.
- Reportes sin JasperReports.
- Caso transaccional de pedido con descuento de stock.
- Vista publica del cliente en `http://localhost:8080`.
- Pedido publico con opciones de menu solo cuando se elige `Menu del dia`.
- Precio de menu: solo segundo S/ 10.00 y completo S/ 12.00.
- Acceso interno en `http://localhost:8080/login`.
- Ticket imprimible por pedido y registro de pago por Yape/efectivo.
- Los comprobantes Yape adjuntados se guardan localmente en `uploads/yape`.

## GitHub

El proyecto esta listo para subirse a GitHub, pero el repositorio remoto no se puede crear desde esta entrega local sin una cuenta y permisos del usuario.

Pasos sugeridos:

```bash
git init
git add .
git commit -m "Proyecto La Tia Maya Spring Boot"
git branch -M main
git remote add origin URL_DEL_REPOSITORIO
git push -u origin main
```

## Excluido por indicacion del profesor

- JasperReports.
- Despliegue en Azure.
- GitHub Actions para despliegue.
- Video demo reel.
- Checklist de cumplimiento tecnico.
