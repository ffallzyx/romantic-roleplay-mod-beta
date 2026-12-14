# Romantic Roleplay Mod (Fabric 1.21.11)

Mod *roleplay* romantis non-eksplisit untuk dimainkan bersama di server *multiplayer* (wajib terpasang di **server** maupun **client** pemain).

## Fitur
- **Bergandengan Tangan**: `Shift + Klik Kanan` pemain lain atau gunakan `/gandeng <pemain>`. Target menerima dengan `/terima` atau menolak dengan `/tolak`. Ketik `/lepas` untuk melepas.
- **Tidur Bersama**: `Shift + Klik Kanan` kasur yang sedang dipakai pasanganmu, atau ketik `/tidurbersama <pemain>` saat berada di dekatnya.
- **Pelukan (`/peluk <pemain>`)**: Memberikan partikel hati, suara lembut, dan efek *Regeneration* singkat.
- **Headpat (`/elus <pemain>`)**: Mengelus kepala pasangan dengan efek partikel hati.

## Cara Build (.jar)
1. Pastikan **Java 21 (JDK 21)** sudah terpasang.
2. Siapkan Gradle Wrapper atau jalankan `gradle build` di folder proyek ini.
3. Ambil file hasil build di `build/libs/romantic-roleplay-1.0.0.jar`.
4. Pasang file `.jar` tersebut bersama **Fabric API (`0.141.7+1.21.11`)** ke folder `mods/` di server dan di client kamu serta temanmu.
