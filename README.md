# Lab 01 — Invoice Refactoring

## الفريق: team1723229811

| الاسم الثلاثي | الرقم الجامعي | GitHub | الدور |
| --- | --- | --- | --- |
| [تسنيم خالد القشوع] | [1723229811] | [@TasneemAlkashoua] | [تنفيذ إعادة الهيكلة ] |
| [رغد ربيع صبح]| [1723236564] | [@raghads99] | [تنفيذ النسخة القديمةومقارنة المخرجات بين النسختين] |
| [الكنانة ديب رستم جعفري] | [1719032547] | [@G0Null] | [ رسم مخططات UML (قبل وبعد)] |
| [ ايهم عدنان حمدان] | [1716003881] | [@Ayham99Hamdan] | [تحليل المسؤوليات وحساب LCOM1] |
| [ جويل باسل البطرس] | [1721140731] | [@Joelle-albotros] | [ والتوثيق وإعداد ملف التحقق verification.pdf
] |

## التشغيل
- النسخة القديمة: Run As ثم Java Application على `s1.lab1.Main`
- النسخة الجديدة: Run As ثم Java Application على `s1.lab2.Main`

## التصميم الجديد
- مخطط UML قبل: docs/uml-before.png
- مخطط UML بعد: docs/uml-after.png

| الصنف | مسؤوليته | LCOM1 |
| --- | --- | --- |
| `InvoiceData` | يحمل بيانات الفاتورة (الرقم والبريد والبنود) | 0 |
| `InvoiceItem` | بند واحد وسعره الجزئي | 0 |
| `PriceCalculator` | الحساب: الخصم والضريبة | لا ينطبق |
| `InvoiceFormatter` | التنسيق: بناء نص الفاتورة | لا ينطبق |
| `InvoiceStorage` (واجهة) | عقد التخزين | لا ينطبق |
| `DatabaseStorage` | تخزين في «قاعدة البيانات» | 0 |
| `FileStorage` | تخزين في «الملفات» | 0 |
| `InvoiceSender` (واجهة) | عقد الإرسال | لا ينطبق |
| `EmailSender` | إرسال بالبريد | لا ينطبق |
| `WhatsAppSender` | إرسال بواتساب | لا ينطبق |
| `InvoiceService` | تنسيق الخطوات (الطباعة والحفظ والإرسال) | 3 |
| `Main` (lab2) | نقطة التجميع: اختيار التنفيذات وإنشاء الخدمات | لا ينطبق |

## التحقق
`docs/verification.pdf` 


---

## تحليل النسخة القديمة (المهمة 2)

### جدول المسؤوليات وأسباب التغيير

| المسؤولية | الدوال | سبب التغيير |
| --- | --- | --- |
| إدارة البيانات | `addItem`, `getItems` + الحقول | تغيّر بنية الفاتورة (مثلًا حقل جديد) |
| الحساب | `calculateTotal` | تغيّر حد الخصم 1000 أو نسبته 5% أو الضريبة 15% |
| التنسيق/الطباعة | `printInvoice` | تغيّر شكل نص الفاتورة |
| التخزين | `saveToDatabase` | تغيّر مكان الحفظ أو شكل السطر `رقم;بريد;مجموع` |
| الإرسال | `sendEmail`, `sendwhatsapp` | تغيّر قناة الإرسال أو شكل الرسالة |

### حساب LCOM1 للصنف القديم `Invoice`


| الدالة | حقول الكائن المستخدمة |
| --- | --- |
| `addItem` | items |
| `calculateTotal` | items |
| `printInvoice` | number, items |
| `saveToDatabase` | number, customerEmail |
| `sendEmail` | customerEmail, number |
| `sendwhatsapp` | number |

جدول الأزواج كاملًا (6 دوال ← 15 زوجًا):

| # | الزوج | حقل مشترك؟ |
| --- | --- | --- |
| 1 | addItem – calculateTotal | نعم (items) |
| 2 | addItem – printInvoice | نعم (items) |
| 3 | addItem – saveToDatabase | لا |
| 4 | addItem – sendEmail | لا |
| 5 | addItem – sendwhatsapp | لا |
| 6 | calculateTotal – printInvoice | نعم (items) |
| 7 | calculateTotal – saveToDatabase | لا |
| 8 | calculateTotal – sendEmail | لا |
| 9 | calculateTotal – sendwhatsapp | لا |
| 10 | printInvoice – saveToDatabase | نعم (number) |
| 11 | printInvoice – sendEmail | نعم (number) |
| 12 | printInvoice – sendwhatsapp | نعم (number) |
| 13 | saveToDatabase – sendEmail | نعم (number, customerEmail) |
| 14 | saveToDatabase – sendwhatsapp | نعم (number) |
| 15 | sendEmail – sendwhatsapp | نعم (number) |

**LCOM1(Invoice) = 6**

---

## القياس بعد التعديل (المهمة 6)

### تفصيل `InvoiceService`
الدوال المحسوبة وحقولها المستخدمة مباشرةً: `printInvoice` {calculator, formatter}، `save` {storage, calculator}، `send` {sender}، `total` {calculator}.

| الزوج | حقل مشترك؟ |
| --- | --- |
| printInvoice – save | نعم (calculator) |
| printInvoice – send | لا |
| printInvoice – total | نعم (calculator) |
| save – send | لا |
| save – total | نعم (calculator) |
| send – total | لا |

**LCOM1(InvoiceService) = 3.** 

### باقي الأصناف
- `InvoiceData` و`InvoiceItem` و`DatabaseStorage` و`FileStorage`: دالة محسوبة واحدة فقط (`addItem` و`subtotal` و`save` على التوالي) والباقي getters، فلا أزواج وقيمة LCOM1 = 0.
- `PriceCalculator` و`InvoiceFormatter` و`EmailSender` و`WhatsAppSender` و`Main` ولا ينطبق».

### المقارنة قبل وبعد

| | قبل | بعد |
| --- | --- | --- |
| الأصناف | `Invoice` واحد بخمس مسؤوليات | أصناف كل منها بمسؤولية واحدة + واجهتان |
| أعلى قيمة LCOM1 | 6 (`Invoice`) | 3 (`InvoiceService`) |
| باقي الأصناف | — | 0 أو «لا ينطبق» |
| الاقتران | `Invoice` يعرف كل التفاصيل | `InvoiceService` يتعامل مع الواجهتين فقط |
