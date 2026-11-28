# Homework2 — نظام إدارة طلبات بسيط (Design Patterns)

## طريقة التشغيل


**من IntelliJ IDEA:** `File ▸ Open` واختيار مجلد `Homework2`، ثم تشغيل إعداد **Main** للقائمة التفاعلية، أو إعداد **Main (--demo)** لعرض كل السيناريوهات دفعة واحدة.

**من Eclipse:** `File ▸ New ▸ Java Project`، إلغاء `Use default location`، واختيار مجلد `Homework2`، ثم `Run As ▸ Java Application` على `src/hw2/app/Main.java`.

**من سطر الأوامر** (من داخل المجلد `Homework2`):

```
mkdir bin
javac -encoding UTF-8 -d bin src/hw2/*/*.java
java -cp bin hw2.app.Main
java -cp bin hw2.app.Main --demo
```

**القائمة:** 1 إنشاء طلب · 2 اختيار طريقة الدفع · 3 دفع · 4 شحن · 5 تسليم · 6 إلغاء · 7 عرض الحالة · 8 خروج.

## جدول الأنماط

| النمط | الكلاسات المشاركة | أين تجد الكود | المشكلة التي حلّها |
| --- | --- | --- | --- |
| **State** | `OrderState` (واجهة)، `Order` (Context)، `PendingState`، `PaidState`، `ShippedState`، `DeliveredState`، `CancelledState` | `src/hw2/state/OrderState.java`، `Order.java`، `PendingState.java`، `PaidState.java`، `ShippedState.java`، `DeliveredState.java`، `CancelledState.java` | العمليات المسموحة تتغير حسب حالة الطلب (لا يُشحن قبل الدفع، ولا يُلغى بعد الشحن). كل حالة تعرف ما يُسمح به منها وتطبع رسالة خطأ واضحة للعملية الممنوعة وتمنع الانتقال، بدل سلسلة `if/else` داخل `Order`. |
| **Strategy** | `PaymentStrategy` (واجهة)، `CardPayment`، `CashOnDelivery`، `PaymentContext` | `src/hw2/strategy/PaymentStrategy.java`، `CardPayment.java`، `CashOnDelivery.java`، `PaymentContext.java` | اختيار طريقة الدفع وتبديلها وقت التشغيل، وإضافة طرق جديدة بدون تعديل كود الدفع. لا يوجد `if/else` ولا `switch` لاختيار الطريقة: الطرق مسجّلة في `Map` ويُمرَّر الكائن المختار فقط. |
| **Adapter** | `PayPalAdapter` (Adapter)، `ExternalPayPalLib` (Adaptee)، `PaymentStrategy` (Target) | `src/hw2/adapter/PayPalAdapter.java`، `src/hw2/external/ExternalPayPalLib.java` | واجهة مكتبة PayPal مختلفة (`makeTransaction(double value, String currency)` وتُرجع رمز حالة) ولا يجوز تعديلها. المحوّل يترجم `pay(amount)` إلى `makeTransaction(...)` ورمز الحالة إلى `true/false`، فتُستخدم PayPal كأي طريقة دفع أخرى. |
| **Decorator** | `OrderService` (واجهة)، `BasicOrderService` (الأصلي)، `OrderServiceDecorator` (مجرّد)، `LoggingOrderService`، `CachingOrderService` | `src/hw2/decorator/OrderService.java`، `BasicOrderService.java`، `OrderServiceDecorator.java`، `LoggingOrderService.java`، `CachingOrderService.java` | إضافة Logging وCaching لخدمة الطلبات بدون تعديل الكلاس الأصلي، عبر تغليفه: `new LoggingOrderService(new CachingOrderService(new BasicOrderService()))`. |
| **Facade** | `CheckoutFacade`، `InventoryService`، `ShippingService`، `NotificationService` | `src/hw2/facade/CheckoutFacade.java`، `InventoryService.java`، `ShippingService.java`، `NotificationService.java` | عملية الشراء تحتاج عدة خدمات بترتيب محدد (فحص المخزون ← الدفع ← الشحن ← الإشعار). الواجهة تجمعها في `placeOrder()`، ويستدعيها `Main` مرة واحدة دون معرفة تفاصيل الخدمات. |

## مخطط UML

كل نمط داخل إطار ملوّن مكتوب عليه اسمه، وفوق كل كلاس دوره في النمط (`«Context»`، `«ConcreteStrategy»`، `«Adapter»`، `«Adaptee»`، `«ConcreteDecorator»`، `«Facade»`...)، وفي أسفل المخطط دليل لرموز العلاقات المستخدمة.

![مخطط UML](docs/uml-class-diagram.png)

النسخة المتجهية للتكبير والقراءة: [`docs/uml-class-diagram.svg`](docs/uml-class-diagram.svg).

## مثال تشغيل

نص مخرجات سيناريو ناجح كامل (إنشاء طلب ← اختيار البطاقة ← دفع عبر الواجهة ← شحن ← تسليم ← عرض الحالة):

```text
[LOG] createOrder(customer=Lina, lines=2)
[LOG] createOrder -> order #1, total $95.00
[ORDER] Order #1 created for Lina. Total: $95.00.

[ORDER] Payment method of order #1 set to Credit Card (**** **** **** 4242). Amount to pay: $95.00.

[CHECKOUT] Placing order #1...
[CHECKOUT] Step 1/4: inventory
[INVENTORY] All items of order #1 are in stock.
[CHECKOUT] Step 2/4: payment
[CARD] Charged $95.00 to card **** **** **** 4242 (Demo Customer). Payment approved.
[STATE] Order #1: PENDING -> PAID
[INVENTORY] Stock reserved for order #1.
[CHECKOUT] Step 3/4: shipping
[SHIPPING] Shipment scheduled for order #1 (tracking TRK-1001).
[CHECKOUT] Step 4/4: notification
[NOTIFY] To Lina: Your order #1 ($95.00) is confirmed. Tracking number: TRK-1001.
[CHECKOUT] Order #1 placed successfully. State: PAID.

[STATE] Order #1: PAID -> SHIPPED
[ORDER] Order #1 has left the warehouse. Tracking number: TRK-1001.
[STATE] Order #1: SHIPPED -> DELIVERED
[ORDER] Order #1 was delivered to Lina.

--- Order #1 ---
Customer : Lina
Item     : 2 x Mouse @ $25.00 = $50.00
Item     : 1 x Keyboard @ $45.00 = $45.00
Total    : $95.00
State    : DELIVERED
Payment  : Credit Card (**** **** **** 4242)
Tracking : TRK-1001
```

لقطات شاشة لتشغيل البرنامج (سيناريو ناجح بكل طريقة دفع، ومحاولة انتقال ممنوعة) في مجلد `docs/screenshots`.

## أسماء المجموعة والأرقام الجامعية ورقم المجموعة

**رقم المجموعة:** 77

| # | الاسم الثلاثي | الرقم الجامعي |
| --- | --- | --- |
| 1 | رغد ربيع صبح | 1723236564 |
| 2 | تسنيم خالد القشوع | 1723229811 |
| 3 | جويل باسل البطرس | 1721140731 |
| 4 | الكنانة ديب رستم جعفري | 1719032547 |
| 5 | ايهم عدنان حمدان | 1716003881 |
