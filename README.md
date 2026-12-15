# SRF Floating

Proyek Android Java yang dibangun melalui GitHub Actions. Tidak membutuhkan Android Studio, Java, atau Gradle di HP.

## Fitur versi awal
- Bubble SRF yang bisa digeser.
- Panel pilihan sampai lima aplikasi launcher.
- Bubble tetap aktif setelah aplikasi pilihan dibuka.
- Izin overlay diminta melalui pengaturan Android.
- Notifikasi foreground menjaga layanan tetap berjalan.

## Batasan penting versi awal
Versi ini membuka aplikasi yang dipilih secara normal, bukan memaksa aplikasi pihak ketiga menjadi jendela freeform. Overlay bubble dan jendela aplikasi pihak ketiga adalah dua kemampuan Android yang berbeda. Mode jendela bebas memerlukan dukungan sistem/OEM yang sesuai.

## Build
Push ke branch `main` atau jalankan workflow manual di tab Actions. APK tersedia sebagai artifact `SRF-Floating-APK`.
