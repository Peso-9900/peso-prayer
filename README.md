# 🕌 صلاتي يا بيسو — Peso Prayer

تطبيق أندرويد أصيل (Native Android / Java) لمواقيت الصلاة والأذكار، مصمم خصيصًا لقرية **برهمتوش، مركز السنبلاوين، محافظة الدقهلية** — بتصميم ليلي فاخر (كحلي × زمردي × ذهبي) وزخارف إسلامية وتنبيهات صوتية دافئة باللهجة المصرية.

A native Android prayer-times & adhkar app with offline astronomical calculation (Egyptian General Authority of Survey method), full adhan playback, warm Egyptian-dialect voice reminders, and a hand-crafted RTL interface — no external UI libraries, everything drawn in code.

![Splash](screenshots/preview-splash.png)
![Home](screenshots/preview-home.png)

## ✨ المزايا | Features

- **مواقيت دقيقة بدون إنترنت** — حساب فلكي محلي (Solar position algorithm) بطريقة الهيئة المصرية العامة للمساحة (فجر 19.5°، عشاء 17.5°، عصر شافعي) لإحداثيات السنبلاوين (30.883, 31.463)
- **أذان كامل** بصوت الشيخ **ناصر القطامي** أو **نصر الدين طوبار** مع اختيار المؤذن
- **تنبيه صوتي قبل كل صلاة بـ5 دقائق** — 12 تسجيلًا صوتيًا بالعامية المصرية، لكل صلاة رسالتها الخاصة
- **تذكير «صلّي على النبي»** كل 30 دقيقة (قابل للتعديل: 15/30/60/120) مع تدوير التسجيلات
- **تنبيهات خلفية حقيقية** — AlarmManager exact alarms + Foreground service + BootReceiver، تعمل والشاشة مقفولة وبعد إعادة التشغيل
- **أذكار** صباح/مساء/بعد الصلاة بعدّادات تفاعلية، و**سبحة إلكترونية** بحلقة تقدم واهتزاز
- **تصميم من الصفر** — Splash screen متحركة، عدّاد دائري حي للصلاة القادمة، زخرفة نجوم ثمانية مرسومة برمجيًا، خطوط عربية مضمّنة (Amiri + Tajawal)، أيقونة adaptive
- تاريخ هجري (أم القرى) وميلادي، واجهة عربية RTL كاملة

## 🛠️ التقنيات | Tech Stack

- **Java** (Native Android, minSdk 26, targetSdk 34) — بدون أي مكتبات خارجية
- Canvas / VectorDrawable للرسم والزخارف، ObjectAnimator للأنيميشن
- AlarmManager + BroadcastReceiver + Foreground Service للتنبيهات
- بناء يدوي كامل: `aapt2 → javac → d8 → zipalign → apksigner` (انظر `build.sh`)

## 📦 البناء | Build

```bash
# يحتاج JDK 17 + Android SDK (platform 34, build-tools)
./build.sh
```

## 👨‍💻 المطوّر | Developer

**بيسو** — مهندس ميكاترونكس، جامعة الدلتا للعلوم والتكنولوجيا
Mechatronics Engineering student, Delta University for Science & Technology
