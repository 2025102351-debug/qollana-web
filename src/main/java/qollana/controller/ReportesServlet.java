package qollana.controller;

import java.io.IOException;
import java.io.PrintWriter;
import java.math.BigDecimal;
import java.sql.Date;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import qollana.dao.ReporteDAO;

/**
 * CUS-02 Análisis de ventas (Reportería).
 *
 * @author José Ricardo Mandujano Calderón
 * @author Joel Hugo León Huaman
 * @author Alejandra Cortez Sandoval
 * @version 3.2
 */
@WebServlet("/reportes")
public class ReportesServlet extends BaseServlet {
    /** Crea el controlador; lo instancia el servidor Tomcat. */
    public ReportesServlet() {}

    /** Acceso a datos del módulo. */
    private final ReporteDAO dao = new ReporteDAO();

    /**
     * Muestra la pantalla del módulo: la lista, el formulario o el detalle según el parámetro «accion».
     *
     * @param req solicitud HTTP
     * @param res respuesta HTTP
     * @throws ServletException si falla la vista
     * @throws IOException si falla la lectura o escritura de la respuesta
     */
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        Date hasta = fecha(req, "hasta") == null ? hoy() : fecha(req, "hasta");
        Date desde = fecha(req, "desde") == null ? Date.valueOf(LocalDate.now().minusDays(6)) : fecha(req, "desde");
        if (desde.after(hasta)) { Date t = desde; desde = hasta; hasta = t; }
        List<Map<String, Object>> dias = dao.porDia(desde, hasta);

        if (s(req, "exportar").equals("csv")) {
            res.setContentType("text/csv; charset=UTF-8");
            res.setHeader("Content-Disposition", "attachment; filename=\"ventas_" + desde + "_a_" + hasta + ".csv\"");
            PrintWriter w = res.getWriter();
            w.write('﻿');
            w.println("fecha;pedidos;total_soles");
            for (Map<String, Object> d : dias) w.println(d.get("dia") + ";" + d.get("pedidos") + ";" + d.get("total"));
            return;
        }
        BigDecimal max = BigDecimal.ZERO;
        for (Map<String, Object> d : dias) { BigDecimal t = new BigDecimal(d.get("total").toString()); if (t.compareTo(max) > 0) max = t; }
        req.setAttribute("resumen", dao.resumen(desde, hasta));
        req.setAttribute("dias", dias);
        req.setAttribute("maxDia", max);
        req.setAttribute("metodos", dao.porMetodo(desde, hasta));
        req.setAttribute("top", dao.topProductos(desde, hasta));
        req.setAttribute("mozos", dao.porMozo(desde, hasta));
        req.setAttribute("desde", desde);
        req.setAttribute("hasta", hasta);
        ver(req, res, "reportes/panel");
    }
}
