<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="java.util.List"%>
<%@page import="id.ac.telkom.absensicerdas.model.*"%>
<%@page import="id.ac.telkom.absensicerdas.util.AppUtil"%>
<%
    Pengguna user = (Pengguna) request.getAttribute("user");
    List<KelasKuliah> daftarKelas = (List<KelasKuliah>) request.getAttribute("daftarKelas");
    List<SesiPerkuliahan> sesiAktif = (List<SesiPerkuliahan>) request.getAttribute("sesiAktif");
    List<Notifikasi> notifikasi = (List<Notifikasi>) request.getAttribute("notifikasi");
    Integer totalAbsensi = (Integer) request.getAttribute("totalAbsensi");
    Double persenUtama = (Double) request.getAttribute("persenUtama");
%>
<!DOCTYPE html>
<html lang="id">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Dashboard - Sistem Absensi Cerdas</title>
    <link rel="stylesheet" href="<%= request.getContextPath() %>/css/style.css">
</head>
<body>
    <%@include file="navbar.jspf" %>

    <div class="container">
        <div class="page-header">
            <div>
                <h1>Selamat Datang, <%= AppUtil.esc(user.getNama()) %></h1>
                <p>Identitas: <strong><%= AppUtil.esc(user.getIdentitasUtama()) %></strong> &middot; Role: <strong><%= user.getRole() %></strong></p>
            </div>
            <div>
                <% if (user.getRole() != Role.MAHASISWA) { %>
                    <a href="<%= request.getContextPath() %>/sesi" class="btn btn-primary">+ Kelola Sesi Perkuliahan</a>
                <% } else { %>
                    <a href="<%= request.getContextPath() %>/absensi" class="btn btn-primary">Isi Presensi Sekarang &rarr;</a>
                <% } %>
            </div>
        </div>

        <div class="grid-3">
            <div class="card">
                <div class="stat-label">Kelas Terdaftar</div>
                <div class="stat-value"><%= daftarKelas.size() %></div>
            </div>
            <div class="card">
                <div class="stat-label">Sesi Aktif Saat Ini</div>
                <div class="stat-value"><%= sesiAktif.size() %></div>
            </div>
            <div class="card">
                <% if (persenUtama != null) { %>
                    <div class="stat-label">Kehadiran PBO (DS-48-02)</div>
                    <div class="stat-value" style="color: <%= persenUtama < 75.0 ? "#dc2626" : "#16a34a" %>;"><%= persenUtama %>%</div>
                <% } else { %>
                    <div class="stat-label">Total Catatan Absensi</div>
                    <div class="stat-value"><%= totalAbsensi %></div>
                <% } %>
            </div>
        </div>

        <div class="grid-2">
            <div class="card">
                <h2>Daftar Kelas Perkuliahan</h2>
                <div class="table-wrap">
                    <table>
                        <thead>
                            <tr>
                                <th>Kode MK</th>
                                <th>Mata Kuliah</th>
                                <th>Kelas</th>
                                <th>Jadwal &amp; Ruang</th>
                            </tr>
                        </thead>
                        <tbody>
                        <% for (KelasKuliah k : daftarKelas) { %>
                            <tr>
                                <td><strong><%= AppUtil.esc(k.getMataKuliah().getKodeMk()) %></strong></td>
                                <td><%= AppUtil.esc(k.getMataKuliah().getNamaMk()) %></td>
                                <td><span class="badge badge-blue"><%= AppUtil.esc(k.getNamaKelas()) %></span></td>
                                <td><%= AppUtil.esc(k.getJadwalRingkas()) %> (<%= AppUtil.esc(k.getRuang()) %>)</td>
                            </tr>
                        <% } %>
                        </tbody>
                    </table>
                </div>
            </div>

            <div class="card">
                <h2>Notifikasi &amp; Peringatan</h2>
                <% if (notifikasi == null || notifikasi.isEmpty()) { %>
                    <p style="font-size: 13.5px; color: #64748b;">Belum ada notifikasi baru.</p>
                <% } else { %>
                    <% for (Notifikasi n : notifikasi) { %>
                        <div class="alert <%= "PERINGATAN_KEHADIRAN".equals(n.getJenis()) ? "alert-error" : "alert-info" %>" style="margin-bottom: 10px;">
                            <div style="font-weight: 700; font-size: 12px; margin-bottom: 2px;">
                                <%= AppUtil.esc(n.getJenis()) %> &middot; <%= AppUtil.formatDateTime(n.getWaktuBuat()) %>
                            </div>
                            <div style="font-size: 13.5px;"><%= AppUtil.esc(n.getPesan()) %></div>
                        </div>
                    <% } %>
                <% } %>
            </div>
        </div>
    </div>
</body>
</html>
