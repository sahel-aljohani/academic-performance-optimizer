[English](README.md) | **العربية**

<div dir="rtl">

# محسّن الأداء الأكاديمي (Academic Performance Optimizer)

![Java](https://img.shields.io/badge/Java-ED8B00?style=flat&logo=openjdk&logoColor=white)
![JavaFX](https://img.shields.io/badge/JavaFX-GUI-blue?style=flat)

برنامج سطح مكتب مبني بـ JavaFX، يساعد الطالب يعرف وش المواد اللي لازم يركز عليها. تدخل واجباتك واختباراتك مع درجتك الحالية في كل مادة، والبرنامج ينبهك على المواد اللي مستواك فيها ضعيف.

![محسّن الأداء الأكاديمي](screenshots/app.png)

*المهام اللي درجتها أقل من 60 يتلوّن صفها بالأحمر، وتاخذ أولوية قصوى.*

## المميزات
- إضافة مهمة (واجب أو اختبار) مع العنوان، والمادة، والدرجة، وتاريخ التسليم
- عرض المهام في جدول: المادة، والتاريخ، والنوع، والأولوية، والعنوان
- المواد اللي درجتها أقل من 60 تاخذ **أولوية قصوى**، وصفها يتلوّن بالأحمر
- تنبيه يطلع للطالب لما يدخل درجة منخفضة
- رسالة خطأ إذا البيانات ناقصة أو غلط
- واجهة البرنامج بالعربي

## صور من البرنامج
| تنبيه الدرجة المنخفضة | التحقق من المدخلات |
|---|---|
| ![تنبيه لما تكون الدرجة أقل من 60](screenshots/low-grade-warning.png) | ![رسالة خطأ لما تكون البيانات ناقصة](screenshots/input-error.png) |
| يطلع لما تنضاف مهمة درجتها أقل من 60، وفيه اسم الطالب | يطلع لما تكون فيه خانة فاضية، أو الدرجة مو رقم |

## المهارات المستخدمة
| المهارة | وين استخدمتها |
|---|---|
| الكلاس المجرد (Abstract) | كلاس `Task` مجرد، وفيه الميثود `getType()` |
| الوراثة (Inheritance) | الكلاسين `AssignmentTask` و`ExamTask` يورثون من `Task` |
| تعدد الأشكال (Polymorphism) | كل كلاس ابن يرجّع نوعه الخاص |
| JavaFX | `TableView`، و`ObservableList`، و`DatePicker`، و`ComboBox`، و`Alert` |
| التعامل مع الأحداث | تعبير Lambda على زر الإضافة |
| التعامل مع الأخطاء | `try/catch` للمدخلات الغلط |

## هيكل المشروع
```
academic-performance-optimizer/
├── src/
│   └── AcademicPerformanceOptimizer.java   # البرنامج كامل: الكلاسات والواجهة
├── docs/
│   ├── WALKTHROUGH.md                      # شرح الكود خطوة خطوة (إنجليزي)
│   └── WALKTHROUGH.ar.md                   # شرح الكود خطوة خطوة (عربي)
└── screenshots/                        # صور البرنامج
```

## الفريق ودوري
هذا **مشروع فريق** قدمناه كـ**اختبار عملي نهائي** في مادة جامعية.

- **دوري:** كتبت البرنامج كامل بنفسي، من تصميم الكلاسات، إلى واجهة JavaFX، ومنطق الجدول، والتحقق من المدخلات.
- ونسّقت الفريق: قسمت الكود لأجزاء، وعطيت كل عضو جزء يشرحه وقت العرض.

## طريقة التشغيل
**الطريقة الأولى، من VS Code أو NetBeans أو IntelliJ:** افتح المشروع وشغّل `AcademicPerformanceOptimizer`. وإذا كانت نسخة الجافا اللي عندك ما فيها JavaFX، أضف مجلد `lib` حق JavaFX SDK لإعدادات المشروع.

**الطريقة الثانية، من سطر الأوامر** باستخدام [JavaFX SDK](https://gluonhq.com/products/javafx/). وبدل `PATH_TO_FX` اكتب مسار المجلد اللي فكيته:

</div>

```bash
javac --module-path "PATH_TO_FX/lib" --add-modules javafx.controls -d out src/AcademicPerformanceOptimizer.java
java  --module-path "PATH_TO_FX/lib" --add-modules javafx.controls -cp out AcademicPerformanceOptimizer
```

<div dir="rtl">

وإذا كانت نسخة الجافا عندك فيها JavaFX من الأساس، مثل Zulu JDK FX أو Liberica Full JDK، يكفي `javac` و`java` بدون إضافات.

## شرح الكود
تلقى الشرح الكامل خطوة خطوة في **[docs/WALKTHROUGH.ar.md](docs/WALKTHROUGH.ar.md)**.

## أفكار للتطوير
- حفظ المهام في قاعدة بيانات SQLite عشان تبقى بعد ما يتسكّر البرنامج
- ترتيب الجدول حسب التاريخ أو الأولوية
- إمكانية تعديل المهام وحذفها

---
*مشروع فريق، نظم المعلومات، جامعة طيبة.*

</div>
