# Diagnosis loading MobileGlues — font sementara

[Unduh build diagnosis](https://github.com/VelowGaw/VelowClient/actions/runs/53164518256/artifacts/18411826739) · [run Actions lulus](https://github.com/VelowGaw/VelowClient/actions/runs/53164518256) · [asal dan checksum](provenance.json) · [masalah yang diselidiki](../MOBILEGLUES-LOADING.md)

Bukan UI/font final dan bukan fix terkonfirmasi. Varian ini mengganti **hanya empat JSON font** dengan font bawaan Minecraft; seluruh payload entry lain tetap sama dengan JAR uji source bd2184e. Tujuannya memisahkan masalah pemuatan font dari jalur startup lain. Pilihan fitur/opt-in tetap tersimpan. Satu JAR Velow saja saat membandingkan.

JAR SHA-256: **1fc9ac60b18f354e06afa36c8004c0e373a5309857fd36736ecb5ba3609e2a91**.

Lulus launch game nyata Minecraft 1.21.4, Java 21, Ubuntu 24.04/Xvfb/Mesa software, dengan driver produksi terpisah: home/UI/HUD/crosshair/zoom dan scene selesai. Belum diuji ulang oleh pengguna pada Mojo Extended + MobileGlues. Tidak mengesahkan dukungan Android, semua GPU/CPU, lima engine varian ini atau rilis stable.

Tiga PNG di bawah adalah screenshot game asli 1920×1080, tanpa edit. Home dan Modules sudah ditinjau visual terbatas; seluruh ketajaman, layar dan perangkat belum dinilai. Angka 39 FPS pada satu capture Modules adalah counter sesaat di CI software rendering, **bukan benchmark atau prediksi FPS HP/PC**.

## Home

![Home dengan font diagnosis](home.png)

## Modules

![Modules dengan font diagnosis](modules.png)

## Cosmetics lokal saat ini

![Empat cape lokal pada UI diagnosis](cosmetics.png)

Empat cape ini tidak berarti target 32 cosmetics sudah selesai. Kelengkapan fitur, UI Jakarta/JetBrains final, grup/lintas versi dan bukti optimasi fisik tetap dibutuhkan.
