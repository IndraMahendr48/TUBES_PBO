package id.ac.telkom.absensicerdas.controller;

import id.ac.telkom.absensicerdas.model.*;
import id.ac.telkom.absensicerdas.service.AbsensiService;
import id.ac.telkom.absensicerdas.service.KelasService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.util.List;

@WebServlet(name = "SesiServlet", urlPatterns = {"/sesi"})
public class SesiServlet extends HttpServlet {
    private final KelasService kelasService = new KelasService();
    private final AbsensiService absensiService = new AbsensiService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        Pengguna user = (session != null) ? (Pengguna) session.getAttribute("user") : null;
        if (user == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        List<KelasKuliah> daftarKelas = kelasService.getKelasUntukPengguna(user);
        String selectedKelas = req.getParameter("kelas");
        if ((selectedKelas == null || selectedKelas.isEmpty()) && !daftarKelas.isEmpty()) {
            selectedKelas = daftarKelas.get(0).getIdKelas();
        }

        List<SesiPerkuliahan> daftarSesi = (selectedKelas != null)
                ? kelasService.getSesiByKelas(selectedKelas)
                : kelasService.getSemuaSesi();

        req.setAttribute("user", user);
        req.setAttribute("daftarKelas", daftarKelas);
        req.setAttribute("selectedKelas", selectedKelas);
        req.setAttribute("daftarSesi", daftarSesi);
        req.setAttribute("absensiService", absensiService);
        req.getRequestDispatcher("/WEB-INF/views/sesi.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        HttpSession session = req.getSession(false);
        Pengguna user = (session != null) ? (Pengguna) session.getAttribute("user") : null;
        if (user == null || user.getRole() == Role.MAHASISWA) {
            resp.sendRedirect(req.getContextPath() + "/dashboard");
            return;
        }

        String action = req.getParameter("action");
        String idKelas = req.getParameter("idKelas");

        if ("buka".equals(action)) {
            String topik = req.getParameter("topik");
            String metodeStr = req.getParameter("metode");
            int durasi = 45;
            try {
                durasi = Integer.parseInt(req.getParameter("durasi"));
            } catch (Exception ignored) {}
            MetodeAbsensiType metode = "MANUAL".equalsIgnoreCase(metodeStr)
                    ? MetodeAbsensiType.MANUAL : MetodeAbsensiType.QR_CODE;
            kelasService.bukaSesiBaru(idKelas, topik, metode, durasi);
            resp.sendRedirect(req.getContextPath() + "/sesi?kelas=" + idKelas + "&msg=opened");
            return;
        } else if ("tutup".equals(action)) {
            String idSesi = req.getParameter("idSesi");
            kelasService.tutupSesi(idSesi);
            resp.sendRedirect(req.getContextPath() + "/sesi?kelas=" + idKelas + "&msg=closed");
            return;
        }

        resp.sendRedirect(req.getContextPath() + "/sesi");
    }
}
