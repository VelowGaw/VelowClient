# Ambient particle direction work

The particle admission policy previously prepared the camera direction and its dot product for every allow-listed ambient particle whenever filtering was active. That direction can affect the existing behind-camera policy only beyond eight blocks and with the Behind option enabled.

The Yarn and native adapters now request direction only when the shared policy needs it. Near-particle exemptions, admission quotas, density coalescing, combat safeguards and Monitor counters retain their existing paths. No settings, simulation or entity visibility range is changed by this revision. This removes redundant CPU calculations; it is not a measured FPS gain.

Isolated source bb63c61f3ee8c06eaff9525686e5610a93ee7774 passed preflight 53297338252: five builds/shared Java tests/driver compilation and 162 Python tests normally and with -O. New shared tests compare eager and lazy direction inputs across both option switches, exact distance boundaries, NaN/infinities, density, quotas and lifecycle/counter behavior. Combined source still needs its own production verification and performance observations.

Bahasa Indonesia: perhitungan arah kamera untuk partikel sekarang hanya dilakukan saat dipakai oleh opsi Behind. Aturan partikel dan setelan tetap sama. Dampak FPS belum diukur; jangan menganggap perubahan kecil ini sebagai bukti seluruh optimasi atau kestabilan perangkat sudah selesai.
