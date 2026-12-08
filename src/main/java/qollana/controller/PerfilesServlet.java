package qollana.controller;

import java.io.IOException;
import java.util.HashSet;
import java.util.Set;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import qollana.dao.CatalogoDAO;
import qollana.dao.UsuarioDAO;
import qollana.model.Usuario;
import qollana.util.AppException;

/** CUS-18 Registro de trabajadores (Perfiles): crear, listar, editar, activar/desactivar y eliminar. */
@WebServlet("/perfiles")
public class PerfilesServlet extends BaseServlet {
    private final UsuarioDAO dao = new UsuarioDAO();
    private final CatalogoDAO catalogo = new CatalogoDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        String a = accion(req);
        if (a.equals("nuevo")) {
            Usuario u = new Usuario();
            u.setActivo(true);
            formulario(req, res, u, new HashSet<>());
        } else if (a.equals("editar")) {
            Usuario u = dao.porId(i(req, "id"));
            if (u == null) throw new AppException("Ese perfil no existe.");
            Set<Integer> sel = new HashSet<>();
            for (var m : catalogo.modulos()) if (u.getListaModulos().contains(m.getClave())) sel.add(m.getId());
            formulario(req, res, u, sel);
        } else {
            req.setAttribute("usuarios", dao.listar(s(req, "q")));
            req.setAttribute("q", s(req, "q"));
            req.setAttribute("totalModulos", catalogo.modulos().size());
            ver(req, res, "perfiles/lista");
        }
    }

    private void formulario(HttpServletRequest req, HttpServletResponse res, Usuario u, Set<Integer> sel) throws ServletException, IOException {
        req.setAttribute("u", u);
        req.setAttribute("modulosSel", sel);
        req.setAttribute("roles", catalogo.roles());
        req.setAttribute("modulos", catalogo.modulos());
        ver(req, res, "perfiles/form");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        String a = accion(req);
        if (a.equals("eliminar")) {
            int id = i(req, "id");
            if (id == usuario(req).getId()) throw new AppException("No puedes eliminar tu propio usuario.");
            dao.eliminar(id);
            aviso(req, "ok", "Perfil eliminado.");
            ir(req, res, "/perfiles");
            return;
        }
        // guardar
        Usuario u = new Usuario();
        u.setId(i(req, "id"));
        u.setNombres(s(req, "nombres"));
        u.setUsuario(s(req, "usuario").toLowerCase());
        u.setDni(s(req, "dni"));
        u.setTelefono(s(req, "telefono"));
        u.setRolId(i(req, "rolId"));
        u.setActivo(!"0".equals(req.getParameter("activo")));
        String clave = req.getParameter("clave") == null ? "" : req.getParameter("clave");
        Set<Integer> sel = new HashSet<>();
        for (String m : req.getParameterValues("modulos") == null ? new String[0] : req.getParameterValues("modulos"))
            try { sel.add(Integer.parseInt(m)); } catch (NumberFormatException e) { /* se ignora */ }
        try {
            validar(u, clave);
            if (u.getId() == usuario(req).getId()) {
                if (!u.isActivo()) throw new AppException("No puedes desactivar tu propio usuario.");
                int idPerfiles = catalogo.modulos().stream().filter(m -> m.getClave().equals("PERFILES")).findFirst().get().getId();
                if (!sel.contains(idPerfiles)) throw new AppException("No puedes quitarte el módulo Perfiles a ti mismo.");
            }
            dao.guardar(u, clave, sel.stream().mapToInt(Integer::intValue).toArray());
            aviso(req, "ok", u.getId() == 0 ? "Perfil creado." : "Perfil actualizado.");
            ir(req, res, "/perfiles");
        } catch (AppException e) {
            avisoAhora(req, "error", e.getMessage());
            formulario(req, res, u, sel);
        }
    }

    private void validar(Usuario u, String clave) {
        if (u.getNombres().length() < 3) throw new AppException("Escribe el nombre completo (mínimo 3 letras).");
        if (!u.getUsuario().matches("[a-z0-9._]{3,30}")) throw new AppException("El usuario usa de 3 a 30 caracteres: minúsculas, números, punto o guion bajo.");
        if (!u.getDni().isEmpty() && !u.getDni().matches("\\d{8}")) throw new AppException("El DNI debe tener 8 dígitos.");
        if (!u.getTelefono().isEmpty() && !u.getTelefono().matches("\\d{9,15}")) throw new AppException("El teléfono debe tener solo números (9 a 15).");
        if ((u.getId() == 0 || !clave.isEmpty()) && clave.length() < 6) throw new AppException("La contraseña debe tener al menos 6 caracteres.");
        if (u.getRolId() == 0) throw new AppException("Elige un rol.");
        if (dao.usuarioRepetido(u.getUsuario(), u.getId())) throw new AppException("Ese nombre de usuario ya existe.");
    }
}
