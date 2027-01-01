# مدیریت کارهای روزانه

برنامهٔ خط فرمان جاوا برای مدیریت فهرست‌ها و کارهای شخصی. داده‌ها فقط تا پایان فرایند در حافظه می‌مانند.

## اجرا

به JDK 17 یا جدیدتر و ترمینال UTF-8 نیاز دارید. در macOS یا Linux از ریشهٔ مخزن اجرا کنید.

```sh
mkdir -p out
javac --release 17 -encoding UTF-8 -d out $(find src tests -name '*.java')
java -cp out todo.Main
```

در PowerShell ویندوز از این دستورات استفاده کنید.

```powershell
New-Item -ItemType Directory -Force out
$sources = (Get-ChildItem src,tests -Recurse -Filter *.java).FullName
javac --release 17 -encoding UTF-8 -d out $sources
java "-Dfile.encoding=UTF-8" -cp out todo.Main
```

یک حساب با رمز حداقل هشت نویسه بسازید و سپس با گزینهٔ ۲ وارد شوید. با ۴ فهرست بسازید و شناسهٔ آن را برای گزینهٔ ۷ وارد کنید. اولویت باید کم، متوسط یا زیاد باشد. تاریخ را به شکل YYYY-MM-DD با ارقام لاتین وارد کنید یا خالی بگذارید. امروز بر اساس ساعت محلی دستگاه تعیین می‌شود.

برای ویرایش، Enter مقدار قبلی را نگه می‌دارد و علامت منفی مهلت را حذف می‌کند. حذف کار فقط با «بله» یا y تأیید می‌شود. گزینهٔ ۳ به منوی مهمان برمی‌گردد و گزینهٔ ۰ برنامه را می‌بندد. با بستن برنامه داده‌ها پاک می‌شوند.

## آزمون

```sh
java -cp out Stories
java -cp out Storage
java -cp out todo.Main < tests/menu.txt
```

Stories با ساعت ثابت هر ۱۲ داستان را بررسی می‌کند. Storage خطای دسترسی به مخزن را از نبود داده تفکیک می‌کند. برای مقایسهٔ رفتار، در یک نسخهٔ جدا از برچسب v1-initial دستور کامپایل و آزمون Stories را تکرار کنید. خروجی‌های ثبت‌شده در [نتایج](docs/results) قرار دارند. فایل menu.txt ورودی نمونهٔ ترمینال است و تاریخ نمونه برای اجرای پیش از سال ۲۰۳۲ در نظر گرفته شده است.

## ساختار

| مسیر | مسئولیت |
|---|---|
|src/todo/Main.java|راه‌اندازی و تزریق وابستگی‌ها|
|src/todo/cli|منوی فارسی، ورودی و نمایش نتیجه|
|src/todo/domain|موجودیت‌ها، مقادیر و قواعد|
|src/todo/service|نشست، مالکیت و اجرای عملیات|
|src/todo/repository|واسط‌های ذخیره‌سازی و استثنای دسترسی|
|src/todo/memory|پیاده‌سازی درون‌حافظه‌ای|
|tests|تست‌های مستقل از کتابخانهٔ خارجی|

## مستندات

- [گزارش پروژه](docs/ToDo-Report.pdf)
- [داستان‌ها و مسیرهای جایگزین](docs/diagrams/stories.md)
- [مدل دامنه](docs/diagrams/domain.md)
- [قراردادهای مخزن](docs/contracts.md)
- [کلاس](docs/diagrams/classes.svg)، [شیء](docs/diagrams/objects.svg)، [فعالیت](docs/diagrams/activity.svg)، [کامپوننت](docs/diagrams/components.svg)، [استقرار](docs/diagrams/deployment.svg) و [توالی](docs/diagrams/sequence.svg)
