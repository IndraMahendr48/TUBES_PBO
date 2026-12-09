package id.ac.telkom.absensicerdas.controller;

import id.ac.telkom.absensicerdas.exception.AbsensiDuplikatException;
import id.ac.telkom.absensicerdas.exception.SesiTidakAktifException;
import id.ac.telkom.absensicerdas.model.*;
import id.ac.telkom.absensicerdas.repository.PenggunaRepository;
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

@WebServlet(name = "AbsensiServlet", urlPatterns = {"/absensi"})
public class AbsensiServlet extends HttpServlet {
    private final KelasService kelasService = new KelasService();
    private final AbsensiService absensiService = new AbsensiService();
    private final PenggunaRepository penggunaRepo = new PenggunaRepository();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        Pengguna user = (session != null) ? (Pengguna) session.getAttribute("user") : null;
        if (user == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        loadPageData(req, user);
        req.getRequestDispatcher("/WEB-INF/views/absensi.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        HttpSession session = req.getSession(false);
        Pengguna user = (session != null) ? (Pengguna) session.getAttribute("user") : null;
        if (user == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        String mode = req.getParameter("mode");
        String idSesi = req.getParameter("idSesi");

        try {
            if ("qr".equals(mode) && user instanceof Mahasiswa) {
                String token = req.getParameter("token");
                Absensi a = absensiService.catatAbsensiQR(idSesi, ((Mahasiswa) user).getNim(), token);
                req.setAttribute("success", "Presensi QR berhasil dicatat dengan status: " + a.getStatus());
            } else if ("manual".equals(mode) && user.getRole() != Role.MAHASISWA) {
                String nim = req.getParameter("nim");
                StatusAbsensi status = StatusAbsensi.valueOf(req.getParameter("status"));
                String ket = req.getParameter("keterangan");
                Absensi a = absensiService.catatAbsensiManual(idSesi, nim, status, ket);
                req.setAttribute("success", "Absensi manual NIM " + a.getNim() + " (" + a.getStatus() + ") berhasil disimpan.");
            }
        } catch (SesiTidakAktifException | AbsensiDuplikatException | IllegalArgumentException e) {
            req.setAttribute("error", e.getMessage());
        }

        loadPageData(req, user);
        req.getRequestDispatcher("/WEB-INF/views/absensi.jsp").forward(req, resp);
    }

    private void loadPageData(HttpServletRequest req, Pengguna user) {
        List<SesiPerkuliahan> sesiAktif = kelasService.getSesiAktif();
        String selectedSesi = req.getParameter("sesi");
        if ((selectedSesi == null || selectedSesi.isEmpty()) && !sesiAktif.isEmpty()) {
            selectedSesi = sesiAktif.get(0).getIdSesi();
        }

        req.setAttribute("user", user);
        req.setAttribute("sesiAktif", sesiAktif);
        req.setAttribute("selectedSesi", selectedSesi);
        req.setAttribute("semuaMahasiswa", penggunaRepo.findAllMahasiswa());
        req.setAttribute("daftarAbsensi", selectedSesi != null
                ? absensiService.getAbsensiBySesi(selectedSesi)
                : absensiService.getSemuaAbsensi());
        req.setAttribute("penggunaRepo", penggunaRepo);
    }
}
