# Catatan Koordinasi & Orkestrasi Agent (TEAMWORK.md)

Terakhir diperbarui: 2026-11-11 (Siklus 4)

## 1. Status Skill Teamwork & Mekanisme Fallback

- **Temuan Lingkungan:** Tidak terdapat skill eksternal khusus bernama `teamwork` terpasang di `.agent/skills/` maupun master global `C:\Users\BAJAK-LAUT\.gemini\config\skills\semua\`.
- **Fallback Resmi yang Diterapkan:** Koordinasi antar-lapisan dan pembagian tanggung jawab dijalankan langsung melalui tata kelola proyek dan master skill `semua`:
  1. **Precedence Ladder (C0):** `Malik (L0) > Hard Gates (L1) > TOTAL_AUDIT_PROMPT.md & SELESAIKAN_PROMPT.md (L2) > ACUAN.md & desktop/ACUAN.md (L3) > docs/design/tokens.md & DESIGN.md (L4) > Skill Modules (L5)`.
  2. **Role Routing (`semua/ROUTER.md`):** Pemisahan tegas antara *Producer* (yang menulis perubahan kode/teks) dan *Checkers* (detector, scorer, script verifikasi) agar tidak saling menimpa (`R4`: satu rewriter per teks).
  3. **Kunci Perangkat Multi-Emulator (`KUNCI_emulator-5554.txt`, `KUNCI_emulator-5556.txt`):** Mencegah bentrokan ADB antar-proses saat pengujian paralel di `AVD-J7` (`emulator-5554`) dan `AVD-36` (`emulator-5556`); seluruh kunci dibersihkan sebelum serah terima (`W14`).
  4. **Checkpointing & Resume Audit (`_uji_adb/total_audit/2026-11-10/CHECKPOINT.md`):** Setiap kelanjutan dari jeda wajib memverifikasi ulang status di disk (`git log`, hash biner, re-run test nyata) tanpa mempercayai catatan checkpoint secara buta.
  5. **Independensi Audit Akhir (`Law 12 / C22`):** Implementer menyiapkan paket fakta dan bukti di `docs/koordinasi/A7-PACKET.md` (`W13`), sementara `docs/koordinasi/AUDIT-A7.md` hanya boleh diisi pada sesi konteks baru yang terpisah.
