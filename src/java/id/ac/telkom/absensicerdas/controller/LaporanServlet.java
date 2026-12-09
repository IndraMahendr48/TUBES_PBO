package id.ac.telkom.absensicerdas.controller;

import id.ac.telkom.absensicerdas.model.*;
import id.ac.telkom.absensicerdas.service.KelasService;
import id.ac.telkom.absensicerdas.service.NotifikasiService;
import id.ac.telkom.absensicerdas.service.RekapService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.util.List;

@WebServlet(name = "LaporanServlet", urlPatterns = {"/laporan"})
public class LaporanServlet extends HttpServlet {
    private final KelasService kelasService = new KelasService();
    private final RekapService rekapService = new RekapService();
    private final NotifikasiService notifikasiService = new NotifikasiService();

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

        List<RekapService.RekapMahasiswa> rekapList = (selectedKelas != null)
                ? rekapService.getRekapKelas(selectedKelas)
                : List.of();

        List<Notifikasi> notifikasiList = (user.getRole() == Role.MAHASISWA)
                ? notifikasiService.getNotifikasiPengguna(user.getIdPengguna())
                : notifikasiService.getSemuaNotifikasi();

        req.setAttribute("user", user);
        req.setAttribute("daftarKelas", daftarKelas);
        req.setAttribute("selectedKelas", selectedKelas);
        req.setAttribute("rekapList", rekapList);
        req.setAttribute("notifikasiList", notifikasiList);
        req.getRequestDispatcher("/WEB-INF/views/laporan.jsp").forward(req, resp);
    }
}
