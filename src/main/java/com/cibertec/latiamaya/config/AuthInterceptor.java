package com.cibertec.latiamaya.config;

import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import com.cibertec.latiamaya.model.Usuario;
import com.cibertec.latiamaya.service.AuthService;

@Component
public class AuthInterceptor implements HandlerInterceptor {

    private final AuthService authService;

    public AuthInterceptor(AuthService authService) {
        this.authService = authService;
    }

    @Override
    public boolean preHandle(HttpServletRequest request,
                             HttpServletResponse response,
                             Object handler) throws Exception {

        HttpSession session =
                request.getSession(false);

        Usuario usuario =
                session == null ? null : (Usuario) session.getAttribute("usuarioSesion");

        if(usuario == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return false;
        }

        String uri =
                request.getRequestURI();

        if(uri.contains("/admin/productos")
                || uri.contains("/admin/categorias")
                || uri.contains("/admin/menu")) {
            return permitir(response, usuario, "ADMINISTRADOR", "ADMIN", "ALMACEN");
        }

        if(uri.contains("/admin/clientes") || uri.contains("/admin/pedidos")) {
            return permitir(response, usuario, "ADMINISTRADOR", "ADMIN", "VENDEDOR");
        }

        if(uri.contains("/admin/dashboard")
                || uri.contains("/admin/consultas")
                || uri.contains("/admin/reportes")) {
            return permitir(response, usuario, "ADMINISTRADOR", "ADMIN", "VENDEDOR", "ALMACEN");
        }

        return true;
    }

    private boolean permitir(HttpServletResponse response,
                             Usuario usuario,
                             String... roles) throws Exception {

        if(authService.tieneRol(usuario, roles)) {
            return true;
        }

        response.sendError(HttpServletResponse.SC_FORBIDDEN,
                "No tiene permisos para este modulo.");
        return false;
    }
}

