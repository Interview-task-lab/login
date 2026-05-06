#!/bin/bash

# Proje kök dizinine git (scriptin bulunduğu yerin bir üstü)
cd "$(dirname "$0")/.."

echo "🚀 target/report klasörü temizleniyor..."
rm -rf target/report

echo "🚀 Otomasyon testleri başlatılıyor: mvn test"

# Maven komutunu tam yoluyla çalıştır
/opt/homebrew/bin/mvn test

# Çıkış kodunu yakala
EXIT_CODE=$?

if [ $EXIT_CODE -eq 0 ]; then
    echo "✅ Testler başarıyla tamamlandı."
else
    echo "❌ Testler sırasında hata oluştu! (Exit Code: $EXIT_CODE)"
fi

exit $EXIT_CODE