package com.cibertec.latiamaya.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Locale;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.cibertec.latiamaya.model.DetallePedido;
import com.cibertec.latiamaya.model.Pedido;
import com.cibertec.latiamaya.model.Producto;
import com.cibertec.latiamaya.model.Usuario;
import com.cibertec.latiamaya.repository.PedidoRepository;
import com.cibertec.latiamaya.repository.ProductoRepository;
import com.cibertec.latiamaya.repository.UsuarioRepository;

@Service
public class PedidoService {

    private final PedidoRepository pedidoRepository;
    private final ProductoRepository productoRepository;
    private final UsuarioRepository usuarioRepository;

    public PedidoService(PedidoRepository pedidoRepository,
                         ProductoRepository productoRepository,
                         UsuarioRepository usuarioRepository) {
        this.pedidoRepository = pedidoRepository;
        this.productoRepository = productoRepository;
        this.usuarioRepository = usuarioRepository;
    }

    public List<Pedido> listar() {
        return pedidoRepository.findAll();
    }

    public List<Pedido> ultimos() {
        return pedidoRepository.findTop5ByOrderByFechaDesc();
    }

    public Pedido buscarPorId(Integer idPedido) {
        return pedidoRepository.findById(idPedido)
                .orElseThrow(() -> new IllegalArgumentException("Pedido no encontrado."));
    }

    @Transactional
    public Pedido registrarPedido(Integer idCliente,
                                  Integer idProducto,
                                  Integer cantidad) {

        if(cantidad == null || cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad debe ser mayor que cero.");
        }

        Usuario cliente =
                usuarioRepository.findById(idCliente)
                        .orElseThrow(() -> new IllegalArgumentException("Cliente no encontrado."));

        Producto producto =
                productoRepository.findById(idProducto)
                        .orElseThrow(() -> new IllegalArgumentException("Producto no encontrado."));

        if(Boolean.FALSE.equals(producto.getEstado())) {
            throw new IllegalStateException("El producto no esta activo.");
        }

        if(producto.getStock() < cantidad) {
            throw new IllegalStateException("No hay stock suficiente.");
        }

        BigDecimal subtotal =
                producto.getPrecio().multiply(BigDecimal.valueOf(cantidad));

        producto.setStock(producto.getStock() - cantidad);

        Pedido pedido =
                crearPedido(cliente, subtotal, "", "EFECTIVO", "");

        DetallePedido detalle =
                crearDetalle(producto, cantidad, subtotal);

        pedido.agregarDetalle(detalle);

        productoRepository.save(producto);
        return pedidoRepository.save(pedido);
    }

    @Transactional
    public Pedido registrarPedidoCliente(String nombre,
                                         String telefono,
                                         String direccion,
                                         String correo,
                                         Integer idProducto,
                                         Integer cantidad,
                                         String detalleMenu,
                                         String modalidadMenu,
                                         String metodoPago,
                                         String comprobanteYape) {

        if(nombre == null || nombre.isBlank()
                || telefono == null || telefono.isBlank()
                || direccion == null || direccion.isBlank()) {
            throw new IllegalArgumentException("Complete nombre, telefono y direccion.");
        }

        if(cantidad == null || cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad debe ser mayor que cero.");
        }

        Usuario cliente =
                usuarioRepository.findFirstByTelefonoOrCorreo(telefono.trim(), correo == null ? "" : correo.trim())
                        .orElseGet(Usuario::new);

        cliente.setNombre(nombre.trim());
        cliente.setTelefono(telefono.trim());
        cliente.setDireccion(direccion.trim());
        cliente.setCorreo(correo == null || correo.isBlank() ? null : correo.trim());
        cliente.setPassword("123456");
        cliente.setRol("CLIENTE");
        cliente.setEstado(true);
        usuarioRepository.save(cliente);

        Producto producto =
                productoRepository.findById(idProducto)
                        .orElseThrow(() -> new IllegalArgumentException("Producto no encontrado."));

        if(Boolean.FALSE.equals(producto.getEstado()) || producto.getStock() < cantidad) {
            throw new IllegalStateException("No hay stock suficiente para el producto seleccionado.");
        }

        BigDecimal precioUnitario =
                precioUnitario(producto, modalidadMenu);

        BigDecimal subtotal =
                precioUnitario.multiply(BigDecimal.valueOf(cantidad));

        producto.setStock(producto.getStock() - cantidad);

        Pedido pedido =
                crearPedido(cliente, subtotal, detalleMenu, metodoPago, comprobanteYape);
        pedido.agregarDetalle(crearDetalle(producto, cantidad, precioUnitario, subtotal));

        productoRepository.save(producto);
        return pedidoRepository.save(pedido);
    }

    @Transactional
    public void actualizarEstado(Integer idPedido,
                                 String estado) {

        Pedido pedido =
                pedidoRepository.findById(idPedido)
                        .orElseThrow(() -> new IllegalArgumentException("Pedido no encontrado."));

        pedido.setEstado(estado);
        pedidoRepository.save(pedido);
    }

    public List<Pedido> consultar(String estado,
                                  String cliente,
                                  String fechaInicio,
                                  String fechaFin) {

        LocalDateTime inicio =
                parseInicio(fechaInicio);
        LocalDateTime fin =
                parseFin(fechaFin);

        return pedidoRepository.consultarPedidos(
                valor(estado), valor(cliente), inicio, fin);
    }

    private String valor(String texto) {
        return texto == null ? "" : texto.trim();
    }

    private Pedido crearPedido(Usuario cliente,
                               BigDecimal subtotal,
                               String detalle,
                               String metodoPago,
                               String comprobanteYape) {

        Pedido pedido =
                new Pedido();
        pedido.setUsuario(cliente);
        pedido.setFecha(LocalDateTime.now());
        pedido.setEstado("Pendiente");
        pedido.setTotal(subtotal);
        pedido.setDetalle(detalle == null ? "" : detalle);
        pedido.setMetodoPago(normalizarPago(metodoPago));
        pedido.setComprobanteYape(comprobanteYape == null ? "" : comprobanteYape);
        pedido.setCodigoTicket(generarTicket());
        return pedido;
    }

    private DetallePedido crearDetalle(Producto producto,
                                       Integer cantidad,
                                       BigDecimal subtotal) {
        return crearDetalle(producto, cantidad, producto.getPrecio(), subtotal);
    }

    private DetallePedido crearDetalle(Producto producto,
                                       Integer cantidad,
                                       BigDecimal precioUnitario,
                                       BigDecimal subtotal) {

        DetallePedido detalle =
                new DetallePedido();
        detalle.setProducto(producto);
        detalle.setCantidad(cantidad);
        detalle.setPrecio(precioUnitario);
        detalle.setSubtotal(subtotal);
        return detalle;
    }

    private BigDecimal precioUnitario(Producto producto,
                                      String modalidadMenu) {

        if(producto.getNombre() != null
                && producto.getNombre().equalsIgnoreCase("Menu del dia")) {
            if("SOLO_SEGUNDO".equalsIgnoreCase(modalidadMenu)) {
                return new BigDecimal("10.00");
            }
            return new BigDecimal("12.00");
        }

        return producto.getPrecio();
    }

    private String normalizarPago(String metodoPago) {
        if(metodoPago == null || metodoPago.isBlank()) {
            return "EFECTIVO";
        }
        return metodoPago.trim().toUpperCase(Locale.ROOT);
    }

    private String generarTicket() {
        return "TM-" + System.currentTimeMillis();
    }

    private LocalDateTime parseInicio(String fecha) {
        if(fecha == null || fecha.isBlank()) {
            return null;
        }
        return LocalDate.parse(fecha).atStartOfDay();
    }

    private LocalDateTime parseFin(String fecha) {
        if(fecha == null || fecha.isBlank()) {
            return null;
        }
        return LocalDate.parse(fecha).atTime(LocalTime.MAX);
    }
}

