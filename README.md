# مدیریت کارهای روزانه

## اجرا

<p dir="rtl">از پوشهٔ اصلی پروژه در ترمینال مک یا لینوکس اجرا کنید. نسخهٔ ۱۷ یا بالاتر کیت توسعهٔ جاوا لازم است.</p>

```sh
javac -encoding UTF-8 -d out $(find src tests -name '*.java')
java -cp out todo.Main
```

<p dir="rtl">برای اجرای آزمون‌ها پس از کامپایل، این دو دستور را وارد کنید.</p>

```sh
java -cp out Stories
java -cp out Storage
```

## ساختار پروژه

| مسیر | کاربرد |
|:---|---:|
| `src/todo/Main.java` | شروع برنامه |
| `src/todo/cli` | منوی خط فرمان |
| `src/todo/domain` | مدل‌ها و قواعد |
| `src/todo/service` | منطق برنامه |
| `src/todo/repository` | واسط‌های مخزن |
| `src/todo/memory` | ذخیره‌سازی در حافظه |
| `tests` | آزمون‌ها |
| `docs` | گزارش، نمودارها و قرارداد متدها |
