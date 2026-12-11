# Anti-X-Ray: yakında cevher açma

Bu özellik, Paper'ın kendi anti-xray motorunun gizlediği cevherleri, oyuncu yeterince yaklaştığında
gerçek hallerinde ona gösterir.

## Nasıl çalışır

1. Paper'ın anti-xray motoru gömülü cevherleri istemciye sahte (taş) olarak gönderir.
2. Bu eklenti her `check-interval-ticks` tickte bir, her oyuncunun `reveal-radius` blok içindeki cevherlere bakar.
3. Cevher mağaraya açıksa (havaya bitişikse) hiç dokunulmaz.
4. Kapalı bir cevher oyuncuya yeterince yakınsa `sendBlockChange` ile gerçek hali gönderilir.

Gizleme Paper'a bağlı olduğu için, bu özelliğin çalışması için **Paper'ın anti-xray ayarını açman gerekir**.
Ayar Paper'ın global yapılandırma dosyasında (`config/paper-global.yml`, anti-xray bölümü) bulunur.
Sürüme göre yapı değişebildiği için sunucundaki dosyayı kontrol et.

## Yapılandırma

`config.yml` içindeki `antixray` bölümü:

- `enabled`: Açık/kapalı.
- `reveal-radius`: Açılma mesafesi (blok).
- `check-interval-ticks`: Kontrol sıklığı (20 tick = 1 saniye).
- `worlds`: Boşsa tüm dünyalar.
- `ores`: Açılacak blok listesi.

Yetkisi olan oyuncular (`antixray.bypass`) bu eklentiden etkilenmez.

## Durum

Derleme ve test henüz yapılmadı. Önce bir test sunucusunda dene.
