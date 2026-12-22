# ExpenseSplit — تقسیم هزینه

اپ تقسیم هزینه بین اعضای یک گروه: ساخت گروه، افزودن خرج، و در پایان
دیدن اینکه چه کسی به چه کسی چقدر بدهد.

## ساخت و اجرا

```bash
./gradlew assembleDebug
./gradlew installDebug
./gradlew testDebugUnitTest
```

اندروید استودیو: پروژه را باز کنید و Run را بزنید.

## تحویل تمرین

ضبط دمو الزامی است. از ایجنت بخواهید برنامه را روی گوشی یا شبیه‌ساز اجرا کند و با ADB از [سناریوی آزمون](AGENTS.md#verification) فیلم بگیرد.

[مخزن تمرین](https://github.com/AmirhosseinAghighi/week3-project) را در GitHub فورک کنید. فورک خودتان را عمومی نگه دارید و کد نهایی و `AGENTS.md` را روی آن پوش کنید.

این چهار فایل را در `Week3_{STUDENT_NUMBER}.zip` بفرستید.

- `transcript.md` برای گفت‌وگوهای همین تمرین در OpenCode. در هر گفت‌وگو `/export` را بزنید، قالب Markdown را انتخاب کنید و فایل را ذخیره کنید. اگر چند گفت‌وگو داشتید، خروجی‌ها را به ترتیب در همین فایل بگذارید.
- `repo.txt` که فقط لینک فورک عمومی خودتان را دارد.
- `app-debug.apk` که از پروژه خودتان ساخته‌اید.
- `demo.mp4` که ایجنت ضبط کرده است.

## ساختار

- `app/src/main/java/com/mse/expensesplit/data/SettlementCalculator.kt` — محاسبهٔ سهم‌ها (دست نمی‌خورد)
- `app/src/main/java/com/mse/expensesplit/data/GroupStore.kt` — نگهداری گروه‌ها در حافظه
- `app/src/main/java/com/mse/expensesplit/ui/components/` — کامپوننت‌های دکمه و ورودی (دست نمی‌خورد)
- `app/src/main/java/com/mse/expensesplit/ui/theme/` — تم و Design Tokenها (دست نمی‌خورد)
- `app/src/main/java/com/mse/expensesplit/ui/screens/HomeScreen.kt` — فهرست گروه‌ها
- `app/src/main/java/com/mse/expensesplit/ui/screens/GroupScreen.kt` — صفحهٔ هر گروه
- `docs/DesignMapping.md` — تناظر اسم کامپوننت‌ها و توکن‌ها با فایل طرح
