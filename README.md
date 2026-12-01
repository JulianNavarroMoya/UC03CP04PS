# Caso práctico 4: Validador y Generador de Contraseñas Seguras

Servicio TCP en Java con dos clases:

- `ServidorClavesTCP`: escucha en el puerto `5100`.
- `ClienteClavesTCP`: muestra un menú para evaluar o generar contraseñas.

## Archivos

```
src/ServidorClavesTCP.java
src/ClienteClavesTCP.java
```

## Cómo ejecutar

En IntelliJ: ejecuta primero el servidor y después el cliente. Puedes abrir varios clientes.

## Comandos

- `EVALUAR <contraseña>`: responde `FUERTE`, `MEDIA` o `DEBIL`.
- `GENERAR <longitud>`: devuelve una contraseña alfanumérica de 8 a 32 caracteres, o `ERROR_PARAMETRO`.
- `FIN`: el servidor responde `ADIOS` y el cliente termina.

## Ejemplo

```
1. Evaluar contraseña
2. Generar contraseña
3. Salir
Elige una opción: 2
Introduce la longitud (8-32): 12
Respuesta: Xm0jtBsdOvgM

Elige una opción: 1
Introduce la contraseña a evaluar: Pepito?12!66
Fortaleza: FUERTE

Elige una opción: 3
Servidor: ADIOS
```
