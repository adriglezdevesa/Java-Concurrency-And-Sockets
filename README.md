# ☕ Java Concurrency & Network Programming Portfolio

Repositorio que recopila una serie de implementaciones avanzadas sobre programación concurrente, paralela y distribuida en Java. Los proyectos exploran desde la gestión básica del ciclo de vida de los hilos hasta arquitecturas Cliente-Servidor multihilo y sincronización de memoria compartida.

## 🗂️ Estructura del Repositorio

### 1. Conceptos Básicos y Gestión de Hilos (`01_Threads_Basics`)
- Creación de hilos mediante `Runnable` y `Thread`.
- Gestión de estados de vida (`join()`, `isAlive()`, interrupciones).
- Uso avanzado de **ThreadLocal** para evitar condiciones de carrera en variables de estado interno sin bloquear recursos.
- Procesamiento paralelo de matrices (ej. Filtrado de imágenes dividiendo carga por píxeles entre distintos hilos).

> **💡 Ejecución de la Práctica 3 (Procesamiento de imágenes):**
> Para probar el filtro de imagen concurrente, compila y ejecuta el programa pasándole el número de hilos y la ruta de la imagen como argumentos:
> ```bash
> cd 01_Threads_Basics
> javac P3.java
> java P3 4 test.jpg
> ```

### 2. Sincronización y Exclusión Mutua (`02_Synchronization`)
- Manejo de Secciones Críticas.
- Comparación de rendimiento entre bloques `synchronized`, cerrojos de alto nivel (`ReentrantLock`) y variables atómicas (*Lock-free programming* con `AtomicInteger`).
- **Problema resuelto:** Contador concurrente compartido por múltiples hilos evitando condiciones de carrera.

### 3. Coordinación Avanzada de Tareas (`03_Advanced_Coordination`)
Resolución de problemas clásicos de concurrencia simulando escenarios de la vida real:
- **Problema Productor-Consumidor:** Patrón implementado con `wait()` y `notifyAll()` para simular chefs y camareros con una barra de capacidad limitada.
- **Control de Aforo y Permisos:** Uso de `Semaphore` para simular la exclusión mutua limitando el número máximo de cajeros o corredores de relevos operando simultáneamente.
- **Sincronización por Fases:** Uso de `CyclicBarrier` y `CountDownLatch` para sincronizar hilos que deben esperar a que todos alcancen un punto común (ej. exploradores llegando a un punto de control antes de avanzar).

### 4. Programación Distribuida (Sockets TCP) (`04_Socket_Programming`)
Implementación de un sistema Cliente-Servidor concurrente utilizando `ServerSocket` y `Socket`.
- **Servidor Multihilo:** Capacidad de aceptar múltiples clientes simultáneos, derivando cada conexión a un nuevo hilo de ejecución.
- **Chat Room Dinámico:** Servidor de mensajería (*Broadcast*) con gestión de aforo, control de nombres de usuario y envío de mensajes globales (Uso de listas *Thread-Safe* como `CopyOnWriteArrayList`).
- **Desconexión Controlada:** Mecanismos de apagado seguro tanto desde el lado del cliente como apagados de mantenimiento desde el servidor avisando a los usuarios activos.

## 🛠️ Tecnologías Empleadas
* **Lenguaje:** Java SE (17+)
* **Concurrencia:** `java.util.concurrent` (Locks, Semaphores, Barriers, Atomics)
* **Redes:** `java.net` (TCP Sockets)

---
**Autor:** Adrián González Devesa