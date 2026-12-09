package id.ac.telkom.absensicerdas.controller;

import id.ac.telkom.absensicerdas.model.*;
import id.ac.telkom.absensicerdas.service.*;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.util.List;

@WebServlet(name = "DashboardServlet", urlPatterns = {"/dashboard"})
public class DashboardServlet extends HttpServlet {
    private final KelasService kelasService = new KelasService();
    private final AbsensiService absensiService = new AbsensiService();
    private final NotifikasiService notifikasiService = new NotifikasiService();
    private final RekapService rekapService = new RekapService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        Pengguna user = (session != null) ? (Pengguna) session.getAttribute("user") : null;
        if (user == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        List<KelasKuliah> daftarKelas = kelasService.getKelasUntukPengguna(user);
        List<SesiPerkuliahan> sesiAktif = kelasService.getSesiAktif();
        List<Notifikasi> notifikasi = (user.getRole() == Role.ADMIN)
                ? notifikasiService.getSemuaNotifikasi()
                : notifikasiService.getNotifikasiPengguna(user.getIdPengguna());

        req.setAttribute("user", user);
        req.setAttribute("daftarKelas", daftarKelas);
        req.setAttribute("sesiAktif", sesiAktif);
        req.setAttribute("notifikasi", notifikasi);
        req.setAttribute("totalAbsensi", absensiService.getSemuaAbsensi().size());

        if (user instanceof Mahasiswa && !daftarKelas.isEmpty()) {
            double persenUtama = rekapService.hitungPersentaseMahasiswaDiKelas(
                    ((Mahasiswa) user).getNim(), daftarKelas.get(0).getIdKelas());
            req.setAttribute("persenUtama", persenUtama);
        }

        req.getRequestDispatcher("/WEB-INF/views/dashboard.jsp").forward(req, resp);
    }
}
