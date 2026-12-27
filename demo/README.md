# الفريق

| الاسم | الرقم الجامعي | حساب GitHub |
|---|---|---|
| تسنيم خالد القشوع | 1723229811 | @TasneemAlkashoua |
| رغد ربيع صبح | 1723236564 | @raghads99 |
| الكنانة ديب رستم جعفري | 1719032547 | @G0Null |
| ايهم عدنان حمدان | 1716003881 | @Ayham99Hamdan |
| جويل باسل البطرس | 1721140731 | @Joelle-albotros |

# Book API

API بسيط لإدارة الكتب، مبني بـ Spring Boot ومقسّم لثلاث طبقات: Controller وService وRepository.

## التشغيل بـ Docker
cd demo
docker compose up --build
التطبيق بيشتغل على
http://localhost:8080
.

## التشغيل بدون Docker

يحتاج Java 17 وMaven.
cd demo
mvn package
java -jar target/demo-0.0.1-SNAPSHOT.jar
## نقاط النهاية

| الطلب | المسار | الوصف |
|---|---|---|
| GET |
/api/books
| عرض كل الكتب |
| POST |
/api/books
| إضافة كتاب (يرجع 400 إذا العنوان أو المؤلف فاضي) |
| DELETE |
/api/books/{id}
| حذف كتاب (يرجع 404 إذا ما كان موجود) |

مثال إضافة كتاب:
curl -X POST http://localhost:8080/api/books -H "Content-Type: application/json" -d "{\"title\":\"Clean Code\",\"author\":\"Robert Martin\",\"isbn\":\"9780132350884\",\"publishedYear\":2008}"
## الطبقات

-
controller
: يستقبل طلبات HTTP ويمررها للخدمة فقط.
-
service
: قواعد العمل والتحقق.
-
repository
: التخزين في قائمة بالذاكرة.

الـ Controller ما بيوصل للـ Repository مباشرة، والربط بين الطبقات عبر Interface وحقن الاعتمادية بالـ constructor.

## CI

ملف الـ workflow في
.github/workflows/demo-build.yml
(بجذر المستودع) بيشتغل عند كل
push
وبينفذ
mvn -B package
.
