# مدیریت کارهای روزانه

## اجرا

با JDK 17 یا بالاتر، از پوشهٔ اصلی پروژه در ترمینال مک یا لینوکس اجرا کنید.

```sh
javac -encoding UTF-8 -d out $(find src tests -name '*.java')
java -cp out todo.Main
```

برای اجرای تست‌ها از `java -cp out Stories` و `java -cp out Storage` استفاده کنید.

## ساختار پروژه

در `src/todo` برنامه از `Main.java` شروع می‌شود. منو در `cli`، مدل‌ها در `domain` و منطق برنامه در `service` قرار دارند. واسط‌های مخزن در `repository` و پیاده‌سازی آن‌ها در `memory` هستند.

پوشهٔ `tests` شامل تست‌ها و پوشهٔ `docs` شامل گزارش، نمودارها و قرارداد متدهاست.
