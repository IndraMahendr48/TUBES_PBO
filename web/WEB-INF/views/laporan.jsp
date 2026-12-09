<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="java.util.List"%>
<%@page import="id.ac.telkom.absensicerdas.model.*"%>
<%@page import="id.ac.telkom.absensicerdas.service.RekapService"%>
<%@page import="id.ac.telkom.absensicerdas.util.AppUtil"%>
<%
    List<KelasKuliah> daftarKelas = (List<KelasKuliah>) request.getAttribute("daftarKelas");
    String selectedKelas = (String) request.getAttribute("selectedKelas");
    List<RekapService.RekapMahasiswa> rekapList = (List<RekapService.RekapMahasiswa>) request.getAttribute("rekapList");
    List<Notifikasi> notifikasiList = (List<Notifikasi>) request.getAttribute("notifikasiList");
%>
<!DOCTYPE html>
<html lang="id">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Rekap &amp; Analisis Kehadiran - Sistem Absensi Cerdas</title>
    <link rel="stylesheet" href="<%= request.getContextPath() %>/css/style.css">
</head>
<body>
    <%@include file="navbar.jspf" %>

    <div class="container">
        <div class="page-header">
            <div>
                <h1>Rekap &amp; Analisis Kehadiran</h1>
                <p>Analisis persentase kehadiran, keterlambatan, dan deteksi risiko ambang batas 75%</p>
            </div>
            <form method="get" action="<%= request.getContextPath() %>/laporan">
                <select name="kelas" onchange="this.form.submit()" style="width:auto;">
                    <% for (KelasKuliah k : daftarKelas) { %>
                        <option value="<%= k.getIdKelas() %>" <%= k.getIdKelas().equals(selectedKelas) ? "selected" : "" %>>
                            <%= AppUtil.esc(k.getMataKuliah().getNamaMk()) %> (<%= AppUtil.esc(k.getNamaKelas()) %>)
                        </option>
                    <% } %>
                </select>
            </form>
        </div>

        <div class="card">
            <h2>Tabel Analisis Mahasiswa</h2>
            <div class="table-wrap">
                <table>
                    <thead>
                        <tr>
                            <th>NIM</th>
                            <th>Nama Mahasiswa</th>
                            <th>Total Sesi</th>
                            <th>Hadir</th>
                            <th>Terlambat</th>
                            <th>Izin/Sakit</th>
                            <th>Alpa</th>
                            <th>Persentase</th>
                            <th>Status Risiko</th>
                        </tr>
                    </thead>
                    <tbody>
                    <% for (RekapService.RekapMahasiswa r : rekapList) {
                           String badge = "badge-green";
                           if (r.statusRisiko.startsWith("BERISIKO")) badge = "badge-red";
                           else if ("WASPADA".equals(r.statusRisiko)) badge = "badge-yellow";
                    %>
                        <tr>
                            <td><%= AppUtil.esc(r.nim) %></td>
                            <td><strong><%= AppUtil.esc(r.nama) %></strong></td>
                            <td><%= r.totalSesi %></td>
                            <td><%= r.jumlahHadir %></td>
                            <td><%= r.jumlahTerlambat %></td>
                            <td><%= r.jumlahIzinSakit %></td>
                            <td><%= r.jumlahAlpa %></td>
                            <td><strong><%= r.persentase %>%</strong></td>
                            <td><span class="badge <%= badge %>"><%= AppUtil.esc(r.statusRisiko) %></span></td>
                        </tr>
                    <% } %>
                    </tbody>
                </table>
            </div>
        </div>

        <div class="card">
            <h2>Log Notifikasi Sistem (Ambang 75%)</h2>
            <% if (notifikasiList.isEmpty()) { %>
                <p style="font-size:13.5px; color:#64748b;">Belum ada notifikasi peringatan.</p>
            <% } else { %>
                <% for (Notifikasi n : notifikasiList) { %>
                    <div class="alert <%= "PERINGATAN_KEHADIRAN".equals(n.getJenis()) ? "alert-error" : "alert-info" %>" style="margin-bottom:10px;">
                        <strong><%= AppUtil.esc(n.getJenis()) %></strong> &middot; <%= AppUtil.formatDateTime(n.getWaktuBuat()) %><br>
                        <%= AppUtil.esc(n.getPesan()) %>
                    </div>
                <% } %>
            <% } %>
        </div>
    </div>
</body>
</html>
