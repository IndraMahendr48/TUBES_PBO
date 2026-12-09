<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="java.util.List"%>
<%@page import="id.ac.telkom.absensicerdas.model.*"%>
<%@page import="id.ac.telkom.absensicerdas.service.AbsensiService"%>
<%@page import="id.ac.telkom.absensicerdas.util.AppUtil"%>
<%
    Pengguna user = (Pengguna) request.getAttribute("user");
    List<KelasKuliah> daftarKelas = (List<KelasKuliah>) request.getAttribute("daftarKelas");
    String selectedKelas = (String) request.getAttribute("selectedKelas");
    List<SesiPerkuliahan> daftarSesi = (List<SesiPerkuliahan>) request.getAttribute("daftarSesi");
    AbsensiService absensiService = (AbsensiService) request.getAttribute("absensiService");
    String msg = request.getParameter("msg");
%>
<!DOCTYPE html>
<html lang="id">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Sesi Perkuliahan - Sistem Absensi Cerdas</title>
    <link rel="stylesheet" href="<%= request.getContextPath() %>/css/style.css">
</head>
<body>
    <%@include file="navbar.jspf" %>

    <div class="container">
        <div class="page-header">
            <div>
                <h1>Sesi Perkuliahan</h1>
                <p>Kelola sesi presensi Manual &amp; QR Code beserta token aktif</p>
            </div>
            <form method="get" action="<%= request.getContextPath() %>/sesi" style="display:flex; gap:8px; align-items:center;">
                <select name="kelas" onchange="this.form.submit()" style="width:auto;">
                    <% for (KelasKuliah k : daftarKelas) { %>
                        <option value="<%= k.getIdKelas() %>" <%= k.getIdKelas().equals(selectedKelas) ? "selected" : "" %>>
                            <%= AppUtil.esc(k.getMataKuliah().getNamaMk()) %> (<%= AppUtil.esc(k.getNamaKelas()) %>)
                        </option>
                    <% } %>
                </select>
            </form>
        </div>

        <% if ("opened".equals(msg)) { %>
            <div class="alert alert-success">Sesi perkuliahan baru berhasil dibuka!</div>
        <% } else if ("closed".equals(msg)) { %>
            <div class="alert alert-info">Sesi perkuliahan telah ditutup.</div>
        <% } %>

        <% if (user.getRole() != Role.MAHASISWA) { %>
        <div class="card">
            <h2>Buka Sesi Perkuliahan Baru</h2>
            <form method="post" action="<%= request.getContextPath() %>/sesi" style="display:grid; grid-template-columns: 2fr 1fr 1fr auto; gap:12px; align-items:end;">
                <input type="hidden" name="action" value="buka">
                <input type="hidden" name="idKelas" value="<%= AppUtil.esc(selectedKelas) %>">
                <div>
                    <label for="topik">Topik Pertemuan</label>
                    <input type="text" id="topik" name="topik" placeholder="Contoh: Pengujian & Integrasi JDBC" required>
                </div>
                <div>
                    <label for="metode">Metode Absensi</label>
                    <select id="metode" name="metode">
                        <option value="QR_CODE">QR Code (Token)</option>
                        <option value="MANUAL">Manual (Dosen)</option>
                    </select>
                </div>
                <div>
                    <label for="durasi">Durasi (Menit)</label>
                    <input type="number" id="durasi" name="durasi" value="45" min="5" max="180">
                </div>
                <div>
                    <button type="submit" class="btn btn-primary">Buka Sesi</button>
                </div>
            </form>
        </div>
        <% } %>

        <div class="card">
            <h2>Riwayat &amp; Sesi Aktif</h2>
            <div class="table-wrap">
                <table>
                    <thead>
                        <tr>
                            <th>Pertemuan</th>
                            <th>Topik</th>
                            <th>Waktu Mulai</th>
                            <th>Metode</th>
                            <th>Token QR</th>
                            <th>Status</th>
                            <th>Tercatat</th>
                            <th>Aksi</th>
                        </tr>
                    </thead>
                    <tbody>
                    <% for (SesiPerkuliahan s : daftarSesi) {
                           int count = absensiService.getAbsensiBySesi(s.getIdSesi()).size();
                    %>
                        <tr>
                            <td><strong>Ke-<%= s.getPertemuanKe() %></strong></td>
                            <td><%= AppUtil.esc(s.getTopik()) %></td>
                            <td><%= AppUtil.formatDateTime(s.getWaktuMulai()) %></td>
                            <td><span class="badge badge-blue"><%= s.getMetode() %></span></td>
                            <td>
                                <% if (s.getQrToken() != null && s.isAktif()) { %>
                                    <span class="token-box"><%= AppUtil.esc(s.getQrToken()) %></span>
                                <% } else { %>
                                    <span style="color:#94a3b8;">-</span>
                                <% } %>
                            </td>
                            <td>
                                <span class="badge <%= s.isAktif() ? "badge-green" : "badge-gray" %>"><%= s.getStatus() %></span>
                            </td>
                            <td><%= count %> mhs</td>
                            <td>
                                <% if (s.isAktif()) { %>
                                    <a href="<%= request.getContextPath() %>/absensi?sesi=<%= s.getIdSesi() %>" class="btn btn-primary btn-sm">Absensi</a>
                                    <% if (user.getRole() != Role.MAHASISWA) { %>
                                        <form method="post" action="<%= request.getContextPath() %>/sesi" style="display:inline;">
                                            <input type="hidden" name="action" value="tutup">
                                            <input type="hidden" name="idKelas" value="<%= AppUtil.esc(selectedKelas) %>">
                                            <input type="hidden" name="idSesi" value="<%= s.getIdSesi() %>">
                                            <button type="submit" class="btn btn-danger btn-sm">Tutup</button>
                                        </form>
                                    <% } %>
                                <% } else { %>
                                    <a href="<%= request.getContextPath() %>/absensi?sesi=<%= s.getIdSesi() %>" class="btn btn-secondary btn-sm">Lihat</a>
                                <% } %>
                            </td>
                        </tr>
                    <% } %>
                    </tbody>
                </table>
            </div>
        </div>
    </div>
</body>
</html>
