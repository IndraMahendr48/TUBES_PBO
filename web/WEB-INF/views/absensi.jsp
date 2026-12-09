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

    SesiPerkuliahan currentSesiObj = null;
    for (SesiPerkuliahan s : sesiAktif) {
        if (s.getIdSesi().equals(selectedSesi)) {
            currentSesiObj = s;
            break;
        }
    }
    if (currentSesiObj == null && !sesiAktif.isEmpty()) {
        currentSesiObj = sesiAktif.get(0);
    }
%>
<!DOCTYPE html>
<html lang="id">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Absensi - Sistem Absensi Cerdas</title>
    <link rel="stylesheet" href="<%= request.getContextPath() %>/css/style.css">
    <script src="<%= request.getContextPath() %>/js/qrcode.min.js"></script>
    <script src="<%= request.getContextPath() %>/js/html5-qrcode.min.js"></script>
</head>
<body>
    <%@include file="navbar.jspf" %>

    <div class="container">
        <div class="page-header">
            <div>
                <h1>Pencatatan Absensi</h1>
                <p>Presensi menggunakan Scan QR Code / Token dengan validasi sesi aktif &amp; anti-duplikat</p>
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
                <h2>Presensi Mandiri (Scan QR Code)</h2>
                <% if (sesiAktif.isEmpty()) { %>
                    <p style="font-size:14px; color:#64748b;">Tidak ada sesi aktif saat ini.</p>
                <% } else { %>
                <div class="qr-actions">
                    <button type="button" class="btn btn-primary btn-sm" id="btn-start-cam" onclick="startCameraScanner()">
                        Buka Kamera Scan QR
                    </button>
                    <button type="button" class="btn btn-danger btn-sm" id="btn-stop-cam" onclick="stopCameraScanner()" style="display:none;">
                        Tutup Kamera
                    </button>
                    <label class="btn btn-secondary btn-sm" style="margin:0; cursor:pointer;">
                        Scan dari Gambar QR
                        <input type="file" id="qr-file-input" accept="image/*" style="display:none;" onchange="scanFromFile(event)">
                    </label>
                </div>

                <div id="qr-reader" style="display:none;"></div>
                <div id="scan-status" style="font-size:13px; color:#2563eb; margin-bottom:10px; display:none;"></div>

                <form id="qr-form" method="post" action="<%= request.getContextPath() %>/absensi">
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
                        <label for="token">Token QR (Otomatis terisi saat scan, atau ketik manual)</label>
                        <input type="text" id="token" name="token" placeholder="Scan QR atau masukkan token..." required>
                    </div>
                    <button type="submit" class="btn btn-primary">Kirim Presensi QR</button>
                </form>

                <% if (currentSesiObj != null && currentSesiObj.getQrToken() != null) { %>
                <div style="margin-top: 18px; padding-top: 14px; border-top: 1px solid #e2e8f0; display:flex; align-items:center; gap:14px; flex-wrap:wrap;">
                    <div class="qr-box" style="padding:8px;">
                        <div id="demo-qr-mini"></div>
                    </div>
                    <div style="font-size: 12.5px; color: #475569;">
                        <div style="font-weight:700; margin-bottom:4px;">QR Code Sesi Aktif (untuk demo):</div>
                        <span class="token-box" style="font-size:11.5px; padding:4px 8px;"><%= AppUtil.esc(currentSesiObj.getQrToken()) %></span>
                        <div style="margin-top:6px;">
                            <button type="button" class="btn btn-secondary btn-sm" onclick="downloadMiniQR()">Download PNG untuk Uji Scan</button>
                        </div>
                    </div>
                </div>
                <% } %>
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

    <% if (user.getRole() == Role.MAHASISWA) { %>
    <script>
        let qrScanner = null;

        function setScanStatus(msg, isErr) {
            const el = document.getElementById("scan-status");
            el.style.display = "block";
            el.style.color = isErr ? "#dc2626" : "#16a34a";
            el.textContent = msg;
        }

        function onQrDecoded(decodedText) {
            document.getElementById("token").value = decodedText.trim();
            setScanStatus("QR terbaca: " + decodedText.trim() + " — mengirim presensi...", false);
            stopCameraScanner();
            setTimeout(() => document.getElementById("qr-form").submit(), 350);
        }

        function startCameraScanner() {
            const readerEl = document.getElementById("qr-reader");
            readerEl.style.display = "block";
            document.getElementById("btn-start-cam").style.display = "none";
            document.getElementById("btn-stop-cam").style.display = "inline-block";

            qrScanner = new Html5Qrcode("qr-reader");
            qrScanner.start(
                { facingMode: "environment" },
                { fps: 10, qrbox: { width: 220, height: 220 } },
                onQrDecoded,
                () => {}
            ).catch(err => {
                setScanStatus("Kamera tidak dapat diakses (" + err + "). Gunakan tombol 'Scan dari Gambar QR' atau input token.", true);
                stopCameraScanner();
            });
        }

        function stopCameraScanner() {
            if (qrScanner) {
                qrScanner.stop().then(() => qrScanner.clear()).catch(() => {});
                qrScanner = null;
            }
            const readerEl = document.getElementById("qr-reader");
            if (readerEl) readerEl.style.display = "none";
            const bStart = document.getElementById("btn-start-cam");
            const bStop = document.getElementById("btn-stop-cam");
            if (bStart) bStart.style.display = "inline-block";
            if (bStop) bStop.style.display = "none";
        }

        function scanFromFile(event) {
            const file = event.target.files[0];
            if (!file) return;
            const fileScanner = new Html5Qrcode("qr-reader");
            fileScanner.scanFile(file, false)
                .then(decodedText => {
                    fileScanner.clear();
                    onQrDecoded(decodedText);
                })
                .catch(err => {
                    setScanStatus("Gagal membaca QR dari gambar: " + err, true);
                });
        }

        <% if (currentSesiObj != null && currentSesiObj.getQrToken() != null) { %>
        const demoToken = "<%= AppUtil.esc(currentSesiObj.getQrToken()) %>";
        new QRCode(document.getElementById("demo-qr-mini"), {
            text: demoToken,
            width: 112,
            height: 112,
            colorDark: "#0f172a",
            colorLight: "#ffffff"
        });
        function downloadMiniQR() {
            const canvas = document.querySelector("#demo-qr-mini canvas");
            const img = document.querySelector("#demo-qr-mini img");
            const url = canvas ? canvas.toDataURL("image/png") : (img ? img.src : null);
            if (!url) return;
            const a = document.createElement("a");
            a.href = url;
            a.download = demoToken + ".png";
            a.click();
        }
        <% } %>
    </script>
    <% } %>
</body>
</html>
