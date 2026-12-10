package co.edu.notas;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/*
 * ENTREGA DEL TALLER
 * Nombre completo: Juan Jose Montano Abonce
 * 1. Bug encontrado (método y línea de CarritoCompras.java):
 *    Método agregarProducto, línea 24. La validación era "if (cantidad < 0)", que deja
 *    pasar la cantidad 0. R1 exige cantidad MAYOR a 0, así que se corrigió a
 *    "if (cantidad <= 0)". Prueba de fuego: al volver a poner "< 0" la prueba se pone
 *    roja; con "<= 0" queda verde.
 * 2. Prueba que lo detectó (nombre del método):
 *    agregarProducto_cantidadCero_lanzaExcepcion
 *    ("Expected IllegalArgumentException to be thrown, but nothing was thrown").
 * 3. Sugerencia de la IA que rechacé o corregí, y por qué
 *    (si todas eran correctas: cómo verifiqué una de ellas con las reglas):
 *    Las pruebas las escribió la IA (Claude) a partir de las reglas R1 a R6 y no hubo
 *    que rechazar ninguna. Verificación con las reglas de
 *    calcularTotal_valorConIvaMenorA150Mil_sumaEnvio: libro de $100.000, sin cupón →
 *    descuento 0; con IVA 100.000 × 1,19 = 119.000; como 119.000 < 150.000 se cobra
 *    envío de 12.000 (R6) → total esperado 131.000, el mismo valor de la pista de la
 *    guía. Además, cuando la prueba de cantidad 0 falló, no se cambió la prueba para que
 *    pasara: R1 dice "cantidad mayor a 0", así que el error estaba en el código.
 */
class CarritoComprasTest {

    private CarritoCompras carrito;

    @BeforeEach
    void setUp() { carrito = new CarritoCompras(); }

    @Test
    @DisplayName("Subtotal = precio × cantidad de cada producto")
    void calcularSubtotal_variosProductos_sumaCorrecta() {
        // Arrange
        carrito.agregarProducto("Cuaderno", 8_000, 3);
        carrito.agregarProducto("Esfero", 2_000, 5);
        // Act
        double subtotal = carrito.calcularSubtotal();
        // Assert
        assertEquals(34_000, subtotal, 0.001);
    }

    // ---------------- Parte A: R1 (validaciones) y R2 (carrito vacío) ----------------

    @Test
    @DisplayName("R1: rechaza un producto con nombre vacío")
    void agregarProducto_nombreVacio_lanzaExcepcion() {
        // Arrange: el carrito lo crea @BeforeEach
        // Act + Assert
        assertThrows(IllegalArgumentException.class,
                () -> carrito.agregarProducto("", 8_000, 1));
    }

    @Test
    @DisplayName("R1: rechaza un producto con nombre nulo")
    void agregarProducto_nombreNulo_lanzaExcepcion() {
        // Act + Assert
        assertThrows(IllegalArgumentException.class,
                () -> carrito.agregarProducto(null, 8_000, 1));
    }

    @Test
    @DisplayName("R1: rechaza un producto con precio 0")
    void agregarProducto_precioCero_lanzaExcepcion() {
        // Act + Assert
        assertThrows(IllegalArgumentException.class,
                () -> carrito.agregarProducto("Cuaderno", 0, 1));
    }

    @Test
    @DisplayName("R1: rechaza un producto con cantidad 0")
    void agregarProducto_cantidadCero_lanzaExcepcion() {
        // Act + Assert
        assertThrows(IllegalArgumentException.class,
                () -> carrito.agregarProducto("Cuaderno", 8_000, 0));
    }

    @Test
    @DisplayName("R2: el subtotal de un carrito vacío es 0")
    void calcularSubtotal_carritoVacio_retornaCero() {
        // Act
        double subtotal = carrito.calcularSubtotal();
        // Assert
        assertEquals(0, subtotal, 0.001);
    }

    @Test
    @DisplayName("R2: el total de un carrito vacío es 0")
    void calcularTotal_carritoVacio_retornaCero() {
        // Act
        double total = carrito.calcularTotal();
        // Assert
        assertEquals(0, total, 0.001);
    }

    // ---------------- Parte B: R3 a R6 (cupones y total) ----------------

    @Test
    @DisplayName("R3: SENA10 descuenta el 10 % del subtotal")
    void calcularDescuento_cuponSena10_retornaDiezPorCiento() {
        // Arrange
        carrito.agregarProducto("Libro", 100_000, 1);
        carrito.aplicarCupon("SENA10");
        // Act
        double descuento = carrito.calcularDescuento();
        // Assert: 100.000 × 10 % = 10.000
        assertEquals(10_000, descuento, 0.001);
    }

    @Test
    @DisplayName("R4: BIENVENIDO descuenta $5.000 con subtotal de exactamente $50.000")
    void calcularDescuento_bienvenidoSubtotalCincuentaMil_retornaCincoMil() {
        // Arrange
        carrito.agregarProducto("Mochila", 50_000, 1);
        carrito.aplicarCupon("BIENVENIDO");
        // Act
        double descuento = carrito.calcularDescuento();
        // Assert: 50.000 ≥ 50.000 → descuenta 5.000
        assertEquals(5_000, descuento, 0.001);
    }

    @Test
    @DisplayName("R4: BIENVENIDO no descuenta con subtotal de $49.999")
    void calcularDescuento_bienvenidoSubtotalMenorACincuentaMil_retornaCero() {
        // Arrange
        carrito.agregarProducto("Mochila", 49_999, 1);
        carrito.aplicarCupon("BIENVENIDO");
        // Act
        double descuento = carrito.calcularDescuento();
        // Assert: 49.999 < 50.000 → no descuenta
        assertEquals(0, descuento, 0.001);
    }

    @Test
    @DisplayName("R5: rechaza un cupón que no existe")
    void aplicarCupon_cuponInvalido_lanzaExcepcion() {
        // Act + Assert
        assertThrows(IllegalArgumentException.class,
                () -> carrito.aplicarCupon("DESCUENTO50"));
    }

    @Test
    @DisplayName("R6: total con IVA y envío pagado cuando no llega a $150.000")
    void calcularTotal_valorConIvaMenorA150Mil_sumaEnvio() {
        // Arrange
        carrito.agregarProducto("Libro", 100_000, 1);
        // Act
        double total = carrito.calcularTotal();
        // Assert: 100.000 × 1,19 = 119.000 (< 150.000) + 12.000 de envío = 131.000
        assertEquals(131_000, total, 0.001);
    }

    @Test
    @DisplayName("R6: total con IVA y envío gratis desde $150.000")
    void calcularTotal_valorConIvaMayorA150Mil_envioGratis() {
        // Arrange
        carrito.agregarProducto("Monitor", 500_000, 1);
        // Act
        double total = carrito.calcularTotal();
        // Assert: 500.000 × 1,19 = 595.000 (≥ 150.000) → sin envío
        assertEquals(595_000, total, 0.001);
    }

    @Test
    @DisplayName("R3 + R6: total con cupón SENA10, IVA y envío gratis")
    void calcularTotal_conCuponSena10_aplicaDescuentoAntesDelIva() {
        // Arrange
        carrito.agregarProducto("Monitor", 500_000, 1);
        carrito.aplicarCupon("SENA10");
        // Act
        double total = carrito.calcularTotal();
        // Assert: (500.000 − 50.000) × 1,19 = 535.500 (≥ 150.000) → sin envío
        assertEquals(535_500, total, 0.001);
    }

    // ---------------- Parte C: casos agregados tras revisar el reporte de JaCoCo ----------------

    @Test
    @DisplayName("R1: rechaza un producto cuyo nombre solo tiene espacios")
    void agregarProducto_nombreSoloEspacios_lanzaExcepcion() {
        // Act + Assert
        assertThrows(IllegalArgumentException.class,
                () -> carrito.agregarProducto("   ", 8_000, 1));
    }

    @Test
    @DisplayName("R1: cada producto válido agregado queda en el carrito")
    void cantidadDeItems_dosProductosValidos_retornaDos() {
        // Arrange
        carrito.agregarProducto("Cuaderno", 8_000, 3);
        carrito.agregarProducto("Esfero", 2_000, 5);
        // Act
        int cantidad = carrito.cantidadDeItems();
        // Assert
        assertEquals(2, cantidad);
    }

    @Test
    @DisplayName("R6: frontera de envío, con IVA justo por debajo de $150.000 se paga envío")
    void calcularTotal_valorConIvaJustoDebajoDe150Mil_sumaEnvio() {
        // Arrange
        carrito.agregarProducto("Calculadora", 126_000, 1);
        // Act
        double total = carrito.calcularTotal();
        // Assert: 126.000 × 1,19 = 149.940 (< 150.000) + 12.000 de envío = 161.940
        assertEquals(161_940, total, 0.001);
    }

    @Test
    @DisplayName("R6: frontera de envío, con IVA justo en $150.000 o más el envío es gratis")
    void calcularTotal_valorConIvaJustoEncimaDe150Mil_envioGratis() {
        // Arrange
        carrito.agregarProducto("Calculadora", 126_051, 1);
        // Act
        double total = carrito.calcularTotal();
        // Assert: 126.051 × 1,19 = 150.000,69 (≥ 150.000) → sin envío, redondeado al peso = 150.001
        assertEquals(150_001, total, 0.001);
    }
}
