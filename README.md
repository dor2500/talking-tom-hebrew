# 🐱 טום המדבר — מהדורת עברית מלאה + מצב ערס (Talking Tom 2.7 Hebrew & Ars Mode)

![Banner](docs/images/banner.jpg)

גרסה משופרת, מתורגמת לעברית מלאה ומותאמת לאנדרואיד מודרני של **טום המדבר (Talking Tom Cat 2.7)** — כולל **מצב ערס מובנה** שמגיב אליכם אחרי כל משפט בעברית עם בועת דיבור וקול TTS!

![Features Showcase](docs/images/features-showcase.jpg)

---

## ✨ מה חדש בגרסה זו?

### 🇮🇱 תרגום מלא לעברית + תמיכה ב-RTL
- תרגום של **295 מחרוזות ממשק**, תפריטים, הגדרות, בקרת הורים, התראות ושם האפליקציה (**"טום המדבר"**) ב-`values`, `values-iw` ו-`values-he`.
- תרגום דפי המידע הפנימיים (`assets/info/about*.html`) עם תמיכת `dir="rtl"`.

### 😎 מצב ערס מובנה (`ArsModeHelper`)
- **תגובה אוטומטית אחרי דיבור**: בכל פעם שאתם אומרים משהו לטום והוא מסיים לחזור אחריכם, טום זורק עליכם יציאה בסגנון ערס ישראלי!
- **דיבור קולי בעברית (TextToSpeech)**: מקריא את היציאה בקול עמוק ומחוספס (`pitch=0.82`, `rate=1.06`) לצד בועת קומיקס מעל הראש של טום.
- **כפתורי שליטה צפים על המסך**:
  - `😎 מצב ערס: פעיל / כבוי` — להפעלה וכיבוי מהיר בכל רגע.
  - `🔥 זרוק יציאה` — לקבלת עקיצה מיידית בלחיצה.

### 📱 תאימות לאנדרואיד חדש (Android 6 – Android 16)
- עדכון `targetSdkVersion` ל-**28** (עוקף חסימת התקנה של גרסאות ישנות באנדרואיד 14/15/16+).
- הוספת `android:exported` לכל ה-Activities, Services ו-Receivers (נדרש באנדרואיד 12+).
- בקשת הרשאות בזמן ריצה (**Runtime Permissions**) למיקרופון (`RECORD_AUDIO`) ולאחסון (`WRITE_EXTERNAL_STORAGE`).
- הוספת `org.apache.http.legacy`, `usesCleartextTraffic="true"`, `requestLegacyExternalStorage="true"` ועקיפת `FileUriExposedException` ב-`StrictMode`.
- העתקת ספריות הנייטיב ל-`lib/armeabi-v7a` והפעלת `extractNativeLibs="true"`.
- מסך מלא סוחף (`IMMERSIVE_STICKY`) ושמירה על מסך דלוק (`FLAG_KEEP_SCREEN_ON`).

---

## 📥 התקנה
1. הורידו את קובץ ה-APK המוכן מעמוד ה-**[Releases](../../releases)**.
2. אשרו התקנה ממקורות לא מוכרים בהגדרות המכשיר.
3. התקינו, אשרו את הרשאת המיקרופון בהפעלה הראשונה, ודברו אל טום!

> **הערה למכשירי 64-bit בלבד**: ה-APK המקורי מכיל ספריות נייטיב (`libengine001`, `libffmpeg001`, `libsoundtouch001`) ב-32-bit בלבד (`armeabi`/`armeabi-v7a`). במכשירים שתומכים בהרצת 32-bit האפליקציה תרוץ כרגיל; במכשירים שתומכים ב-64-bit בלבד (כגון Pixel 7 ומעלה) המערכת חוסמת הרצת קוד 32-bit.

---

## 🛠️ מבנה הפרויקט ובנייה עצמית

```text
├── docs/
│   └── images/                  # תמונות ובאנרים של הפרויקט
├── src/java/com/outfit7/talkingtom/hebrew/
│   └── ArsModeHelper.java       # קוד ה-Java של מצב ערס ושיפורי התצוגה
├── scripts/
│   └── build.ps1                # סקריפט בנייה, מיזוג DEX וחתימה (PowerShell)
└── README.md
```

### דרישות לבנייה מקומית
- JDK 17+
- Android SDK Build-Tools 35+ (`d8`, `zipalign`, `apksigner`) ו-`android-35` platform
- `apktool` 3.0.3+
- Python 3.10+
