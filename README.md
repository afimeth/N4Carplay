# N4Carplay

Android telefonu ya da tableti kablosuz CarPlay ekranına çevirir.

[DiPlay](https://github.com/shihabal3amri/DiPlay) 0.2.23'ün değiştirilmiş hâlidir. Bu uygulamayı baştan yazmadık;
CarPlay alıcısının tamamı DiPlay ve onun temeli olan [xcertplay](https://github.com/shilapi/xcertplay) projesinden gelir.

## DiPlay'den farkı

25 Aralık 2026'da yapılan değişiklikler:

- Ad, uygulama kimliği (`tech.n4u.n4carplay`) ve ikon. DiPlay ile yan yana kurulabilir.
- Güncelleme denetimi DiPlay'in değil bu deponun sürümlerine bakar.
- CarPlay'in içindeki araç düğmesi BYD yerine N4 simgesini ve N4Carplay adını taşır. Basınca Android'in ana ekranı
  değil, N4Carplay'in kendi ekranı açılır; CarPlay arkada çalışmaya devam eder. iPhone ile henüz denenmedi.
- OPPO A5 2020'de ölçülerek seçilen varsayılanlar:

| Ayar | DiPlay | N4Carplay |
|---|---|---|
| Kare hızı | 30 | 60 |
| Smooth video | kapalı | açık |
| Direct video output | kapalı | açık |
| Düşük gecikmeli çözme | kapalı | açık |
| Çözünürlük | %100 | %150 |

Aynı kaydırma testinde ekrana çizilen kare hızı 52,4'ten 58,9'a çıktı (yarım saniyeden uzun takılmalar hariç).
Bu sonuç DiPlay 0.2.23'te aynı ayarlarla alındı, N4Carplay ile henüz ölçülmedi.

## iPhone'a bağlanması için gereken

iPhone, CarPlay ekranından Apple onaylı bir kimlik ister. Bu kimlik **bu depoda yok**, DiPlay'in kaynak kodunda da yok.
Kaynaktan derlenen uygulama açılır ama bu hâliyle iPhone'a bağlanamaz. Koddaki desteklenen yol, USB/CH341 adaptörüne
takılı bir Apple kimlik doğrulama çipidir: [docs/BUILD.md](docs/BUILD.md#authentication-for-source-builds).
Bu yol denenmedi.

## Derleme

JDK 25, Android SDK 37 ve NDK 28.2.13676358 gerekir.

```sh
./gradlew :mobile:assembleDebug
```

## DiPlay'in yeni sürümünü almak

```sh
git fetch upstream && git merge upstream/main
python3 scripts/n4-rebrand.py
```

Betik yalnızca sürücünün gördüğü adları değiştirir. Taşınmış bir metin bulursa adını yazar ve hata verir.

## Lisans

GPL-3.0 ([LICENSE](LICENSE)). Ayarlar ekranının bir bölümü AGPL-3.0'dır.
Kaynaklar ve bildirimler: [docs/THIRD_PARTY_NOTICES.md](docs/THIRD_PARTY_NOTICES.md).
BYD yön simgeleri yalnızca ticari olmayan kullanıma açıktır.

CarPlay, Apple Inc.'in markasıdır. Bu proje Apple, BYD ya da DiPlay tarafından onaylanmış veya desteklenmiş değildir.
