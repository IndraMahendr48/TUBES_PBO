<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="java.util.List"%>
<%@page import="id.ac.telkom.absensicerdas.model.*"%>
<%@page import="id.ac.telkom.absensicerdas.repository.PenggunaRepository"%>
<%@page import="id.ac.telkom.absensicerdas.util.AppUtil"%>
<%
    Pengguna user = (Pengguna) request.getAttribute("user");
    List<SesiPerkuliahan> sesiAktif = (List<SesiPerkuliahan>) request.getAttribute("sesiAktif");
    String selectedSesi = (String) request.getAttribute("selectedSesi");
    List<Mahasiswa> semuaMahasiswa = (List<Mahasiswa>) request.getAttribute("semuaMahasiswa");
    List<Absensi> daftarAbsensi = (List<Absensi>) request.getAttribute("daftarAbsensi");
    PenggunaRepository penggunaRepo = (PenggunaRepository) request.getAttribute("penggunaRepo");
    String success = (String) request.getAttribute("success");
    String error = (String) request.getAttribute("error");
%>
<!DOCTYPE html>
<html lang="id">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Absensi - Sistem Absensi Cerdas</title>
    <link rel="stylesheet" href="<%= request.getContextPath() %>/css/style.css">
</head>
<body>
    <%@include file="navbar.jspf" %>

    <div class="container">
        <div class="page-header">
            <div>
                <h1>Pencatatan Absensi</h1>
                <p>Absensi dengan validasi sesi aktif, token QR, dan pencegahan duplikat (unique sesi + NIM)</p>
            </div>
        </div>

        <% if (success != null) { %>
            <div class="alert alert-success"><%= AppUtil.esc(success) %></div>
        <% } %>
        <% if (error != null) { %>
            <div class="alert alert-error"><%= AppUtil.esc(error) %></div>
        <% } %>

        <div class="grid-2">
            <% if (user.getRole() == Role.MAHASISWA) { %>
            <div class="card">
                <h2>Presensi Mandiri (QR Token)</h2>
                <% if (sesiAktif.isEmpty()) { %>
                    <p style="font-size:14px; color:#64748b;">Tidak ada sesi aktif saat ini.</p>
                <% } else { %>
                <form method="post" action="<%= request.getContextPath() %>/absensi">
                    <input type="hidden" name="mode" value="qr">
                    <div class="form-group">
                        <label for="idSesi">Pilih Sesi Aktif</label>
                        <select id="idSesi" name="idSesi" required>
                            <% for (SesiPerkuliahan s : sesiAktif) { %>
                                <option value="<%= s.getIdSesi() %>" <%= s.getIdSesi().equals(selectedSesi) ? "selected" : "" %>>
                                    <%= s.getIdSesi() %> - Pertemuan <%= s.getPertemuanKe() %>: <%= AppUtil.esc(s.getTopik()) %>
                                </option>
                            <% } %>
                        </select>
                    </div>
                    <div class="form-group">
                        <label for="token">Masukkan Token QR dari Dosen</label>
                        <input type="text" id="token" name="token" placeholder="Contoh: QR-SES-04-XXXXXX" required>
                    </div>
                    <button type="submit" class="btn btn-primary">Kirim Presensi QR</button>
                </form>
                <div style="margin-top:14px; font-size:12.5px; color:#64748b;">
                    Token aktif untuk demo:
                    <% for (SesiPerkuliahan s : sesiAktif) { if (s.getQrToken() != null) { %>
                        <span class="token-box" style="margin-left:6px;"><%= AppUtil.esc(s.getQrToken()) %></span>
                    <% }} %>
                </div>
                <% } %>
            </div>
            <% } else { %>
            <div class="card">
                <h2>Input Absensi Manual (Dosen / Admin)</h2>
                <% if (sesiAktif.isEmpty()) { %>
                    <p style="font-size:14px; color:#64748b;">Buka sesi terlebih dahulu di menu <strong>Sesi Perkuliahan</strong>.</p>
                <% } else { %>
                <form method="post" action="<%= request.getContextPath() %>/absensi">
                    <input type="hidden" name="mode" value="manual">
                    <div class="form-group">
                        <label for="idSesi">Sesi Aktif</label>
                        <select id="idSesi" name="idSesi" required>
                            <% for (SesiPerkuliahan s : sesiAktif) { %>
                                <option value="<%= s.getIdSesi() %>" <%= s.getIdSesi().equals(selectedSesi) ? "selected" : "" %>>
                                    <%= s.getIdSesi() %> - Pertemuan <%= s.getPertemuanKe() %> (<%= AppUtil.esc(s.getTopik()) %>)
                                </option>
                            <% } %>
                        </select>
                    </div>
                    <div class="form-group">
                        <label for="nim">Mahasiswa</label>
                        <select id="nim" name="nim" required>
                            <% for (Mahasiswa m : semuaMahasiswa) { %>
                                <option value="<%= m.getNim() %>"><%= m.getNim() %> - <%= AppUtil.esc(m.getNama()) %></option>
                            <% } %>
                        </select>
                    </div>
                    <div class="form-group">
                        <label for="status">Status Kehadiran</label>
                        <select id="status" name="status" required>
                            <option value="HADIR">HADIR</option>
                            <option value="TERLAMBAT">TERLAMBAT</option>
                            <option value="IZIN">IZIN</option>
                            <option value="SAKIT">SAKIT</option>
                            <option value="ALPA">ALPA</option>
                        </select>
                    </div>
                    <div class="form-group">
                        <label for="keterangan">Keterangan (Opsional)</label>
                        <input type="text" id="keterangan" name="keterangan" placeholder="Contoh: Hadir tepat waktu">
                    </div>
                    <button type="submit" class="btn btn-primary">Simpan Absensi Manual</button>
                </form>
                <% } %>
            </div>
            <% } %>

            <div class="card">
                <h2>Daftar Kehadiran Sesi (<%= selectedSesi != null ? AppUtil.esc(selectedSesi) : "Semua" %>)</h2>
                <div class="table-wrap">
                    <table>
                        <thead>
                            <tr>
                                <th>NIM</th>
                                <th>Nama</th>
                                <th>Status</th>
                                <th>Metode</th>
                                <th>Waktu</th>
                            </tr>
                        </thead>
                        <tbody>
                        <% if (daftarAbsensi.isEmpty()) { %>
                            <tr>
                                <td colspan="5" style="text-align:center; color:#64748b; padding:24px;">
                                    Belum ada mahasiswa yang tercatat pada sesi ini.
                                </td>
                            </tr>
                        <% } else {
                            for (Absensi a : daftarAbsensi) {
                                String namaMhs = penggunaRepo.findMahasiswaByNim(a.getNim())
                                        .map(Mahasiswa::getNama).orElse(a.getNim());
                                String badgeClass = "badge-blue";
                                if (a.getStatus() == StatusAbsensi.HADIR) badgeClass = "badge-green";
                                else if (a.getStatus() == StatusAbsensi.TERLAMBAT) badgeClass = "badge-yellow";
                                else if (a.getStatus() == StatusAbsensi.ALPA) badgeClass = "badge-red";
                        %>
                            <tr>
                                <td><%= AppUtil.esc(a.getNim()) %></td>
                                <td><strong><%= AppUtil.esc(namaMhs) %></strong></td>
                                <td><span class="badge <%= badgeClass %>"><%= a.getStatus() %></span></td>
                                <td><%= a.getMetode() %></td>
                                <td><%= AppUtil.formatDateTime(a.getWaktuCatat()) %></td>
                            </tr>
                        <% }} %>
                        </tbody>
                    </table>
                </div>
            </div>
        </div>
    </div>
</body>
</html>
