# Hướng dẫn code khung Menu và chia nhánh Git – Bài giữa kỳ Android

> Bám theo đề: ứng dụng Android **Java**, gồm 3 phân hệ **TipCalculator, Caro, Mortgage**, mở qua **Options Menu** ở màn hình chính, tổ chức theo **MVC**.
> Thứ tự làm: **Người 1 code khung menu và đẩy lên `main` trước** → mỗi người tạo nhánh riêng từ `main` và code **một chức năng** → cuối giờ merge lại.

| Người | Nhánh | Phạm vi được sửa |
|---|---|---|
| Người 1 (bạn) | `main` (khung), sau đó `feature/tip` | Khung menu + TipCalculator |
| Người 2 | `feature/caro` | Package `caro` + `activity_caro.xml` |
| Người 3 | `feature/mortgage` | Package `mortgage` + `activity_mortgage.xml`, `activity_mortgage_input.xml` |

---

## PHẦN A – Code khung menu (Người 1, khoảng 15 phút)

Đề (mục 2, 1,0 điểm) yêu cầu khung menu như sau:
- Màn hình chính có **Options Menu trên ActionBar/Toolbar**, khai báo trong **`res/menu`**, gồm **đúng 3 mục**: TipCalculator, Caro, Mortgage.
- Xử lý chọn menu **trong Controller** (MainActivity), mở đúng Activity bằng **Intent**. **Không dùng 3 nút** để thay hoàn toàn menu.
- Từ mỗi phân hệ, **Back trở về màn hình chính**. Từ màn hình **nhập Mortgage**, **Back trở về màn hình kết quả Mortgage**.

### A1. Tạo project
1. Android Studio → **New Project → Empty Views Activity**.
2. Name: `KiemTraAndroid` · Package: `com.nhom.kiemtra` · Language: **Java** · Minimum SDK: API 24.
3. Chạy thử một lần trên AVD cho chắc project build được.

### A2. Bật ActionBar (quan trọng, dễ quên)
Template mới thường dùng theme **NoActionBar**, khi đó menu ⋮ sẽ **không hiện**.
Mở `res/values/themes.xml` (và `values-night/themes.xml` nếu có), đổi `parent`:

```xml
<style name="Base.Theme.KiemTraAndroid" parent="Theme.Material3.DayNight.DarkActionBar">
```
(Nếu template dùng `Theme.MaterialComponents...NoActionBar` thì đổi thành `Theme.MaterialComponents.DayNight.DarkActionBar`.)

### A3. Cấu trúc thư mục khung
Tên lớp lấy theo bảng gợi ý ánh xạ ở mục 6.1 của đề:

```
app/src/main/java/com/nhom/kiemtra/
├── MainActivity.java                  (Controller menu)
├── tip/
│   ├── TipCalculator.java             (Model – stub)
│   └── TipActivity.java               (Controller – stub)
├── caro/
│   ├── CaroGame.java                  (Model – stub)
│   ├── CaroBoardView.java             (View – stub)
│   └── CaroActivity.java              (Controller – stub)
└── mortgage/
    ├── Mortgage.java                  (Model – stub)
    ├── MortgageStorage.java           (Lớp hỗ trợ lưu – stub)
    ├── MortgageActivity.java          (Controller màn kết quả – stub)
    └── MortgageInputActivity.java     (Controller màn nhập – stub)

app/src/main/res/
├── menu/menu_main.xml
├── layout/activity_main.xml
├── layout/activity_tip.xml            (stub)
├── layout/activity_caro.xml           (stub)
├── layout/activity_mortgage.xml       (stub)
└── layout/activity_mortgage_input.xml (stub)
```

Tạo package: chuột phải `com.nhom.kiemtra` → **New → Package** → `tip`, `caro`, `mortgage`.

### A4. `res/menu/menu_main.xml`
Chuột phải `res` → **New → Android Resource Directory** → Resource type: `menu`. Sau đó tạo file `menu_main.xml`:

```xml
<?xml version="1.0" encoding="utf-8"?>
<menu xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto">

    <item
        android:id="@+id/menu_tip"
        android:title="TipCalculator"
        app:showAsAction="never" />

    <item
        android:id="@+id/menu_caro"
        android:title="Caro"
        app:showAsAction="never" />

    <item
        android:id="@+id/menu_mortgage"
        android:title="Mortgage"
        app:showAsAction="never" />
</menu>
```

### A5. `res/layout/activity_main.xml`
Chỉ hiển thị thông tin và lời hướng dẫn, **không đặt 3 nút** thay cho menu.

```xml
<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:gravity="center"
    android:orientation="vertical"
    android:padding="24dp">

    <TextView
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:text="Ứng dụng tổng hợp"
        android:textSize="24sp"
        android:textStyle="bold" />

    <TextView
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:layout_marginTop="8dp"
        android:text="Nhóm: ..." />

    <TextView
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:layout_marginTop="24dp"
        android:gravity="center"
        android:text="Chọn chức năng TipCalculator, Caro hoặc Mortgage\ntừ menu ⋮ ở góc trên bên phải" />
</LinearLayout>
```

### A6. `MainActivity.java` (Controller điều phối menu)

```java
package com.nhom.kiemtra;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;

import androidx.appcompat.app.AppCompatActivity;

import com.nhom.kiemtra.caro.CaroActivity;
import com.nhom.kiemtra.mortgage.MortgageActivity;
import com.nhom.kiemtra.tip.TipActivity;

/**
 * Controller của màn hình chính: tạo Options Menu và mở từng phân hệ bằng Intent.
 */
public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
    }

    /** Nạp menu khai báo trong res/menu/menu_main.xml lên ActionBar. */
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    /** Xử lý lựa chọn menu: mở đúng Activity của phân hệ. */
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.menu_tip) {
            startActivity(new Intent(this, TipActivity.class));
            return true;
        } else if (id == R.id.menu_caro) {
            startActivity(new Intent(this, CaroActivity.class));
            return true;
        } else if (id == R.id.menu_mortgage) {
            startActivity(new Intent(this, MortgageActivity.class));
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
```
> Dùng `if/else` chứ không dùng `switch`, vì từ AGP 8 các `R.id` không còn là hằng số nên `switch` sẽ báo lỗi.

### A7. Stub Activity cho 3 phân hệ
Mỗi stub chỉ cần chạy được và Back đúng. Người phụ trách sẽ **ghi đè nội dung** trên nhánh của mình.

**`tip/TipActivity.java`**
```java
package com.nhom.kiemtra.tip;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import com.nhom.kiemtra.R;

/** Controller phân hệ TipCalculator (Người 1 hoàn thiện trên nhánh feature/tip). */
public class TipActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tip);
        setTitle("TipCalculator");
    }
}
```

**`caro/CaroActivity.java`**: viết giống hệt, đổi package thành `...caro`, layout `R.layout.activity_caro`, title `"Caro"`.

**`mortgage/MortgageActivity.java`**: màn kết quả, có sẵn nút mở màn nhập để kiểm tra luồng Back ngay từ khung:
```java
package com.nhom.kiemtra.mortgage;

import android.content.Intent;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import com.nhom.kiemtra.R;

/** Controller màn hình kết quả Mortgage (Người 3 hoàn thiện trên nhánh feature/mortgage). */
public class MortgageActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_mortgage);
        setTitle("Mortgage");
        findViewById(R.id.btnEdit).setOnClickListener(v ->
                startActivity(new Intent(this, MortgageInputActivity.class)));
    }
}
```

**`mortgage/MortgageInputActivity.java`**
```java
package com.nhom.kiemtra.mortgage;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import com.nhom.kiemtra.R;

/** Controller màn hình nhập/chỉnh sửa khoản vay. Back → về MortgageActivity. */
public class MortgageInputActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_mortgage_input);
        setTitle("Nhập khoản vay");
    }
}
```

### A8. Stub layout
`activity_tip.xml`, `activity_caro.xml`, `activity_mortgage_input.xml` dùng cùng mẫu dưới đây, chỉ đổi chữ:
```xml
<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:gravity="center"
    android:orientation="vertical">

    <TextView
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:text="TipCalculator – đang phát triển" />
</LinearLayout>
```

`activity_mortgage.xml` có thêm nút `btnEdit`:
```xml
<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:gravity="center"
    android:orientation="vertical">

    <TextView
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:text="Mortgage – màn hình kết quả" />

    <Button
        android:id="@+id/btnEdit"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:text="Chỉnh sửa khoản vay" />
</LinearLayout>
```

### A9. Stub Model và lớp hỗ trợ (lớp rỗng, chỉ có comment vai trò)
Tạo sẵn để mọi người thấy rõ vị trí M–V–C. Model **không import `android.*`** (đề mục 6).

```java
package com.nhom.kiemtra.tip;
/** Model: tính giảm giá, tip, tổng tiền, chia tiền mỗi người. Không phụ thuộc Android. */
public class TipCalculator { }
```
```java
package com.nhom.kiemtra.caro;
/** Model: bàn cờ 10x10, lượt chơi, kiểm tra nước đi, thắng/hòa, khởi tạo ván. */
public class CaroGame { }
```
```java
package com.nhom.kiemtra.caro;

import android.content.Context;
import android.widget.GridLayout;

/** View: tạo 100 ô bằng Java và hiển thị trạng thái bàn cờ. Không chứa thuật toán xét thắng. */
public class CaroBoardView extends GridLayout {
    public CaroBoardView(Context context) { super(context); }
}
```
```java
package com.nhom.kiemtra.mortgage;
/** Model: công thức trả góp hằng tháng, tổng trả, tổng lãi. Không phụ thuộc Android. */
public class Mortgage { }
```
```java
package com.nhom.kiemtra.mortgage;
/** Lớp hỗ trợ đọc/ghi SharedPreferences cho Mortgage (được dùng Context). */
public class MortgageStorage { }
```

### A10. `AndroidManifest.xml`: khai báo đủ 5 Activity ngay trong khung
Như vậy Người 2 và 3 **không phải sửa Manifest**, tránh conflict.

```xml
<application ... >
    <activity
        android:name=".MainActivity"
        android:exported="true">
        <intent-filter>
            <action android:name="android.intent.action.MAIN" />
            <category android:name="android.intent.category.LAUNCHER" />
        </intent-filter>
    </activity>

    <activity android:name=".tip.TipActivity"
        android:parentActivityName=".MainActivity" />
    <activity android:name=".caro.CaroActivity"
        android:parentActivityName=".MainActivity" />
    <activity android:name=".mortgage.MortgageActivity"
        android:parentActivityName=".MainActivity" />
    <activity android:name=".mortgage.MortgageInputActivity"
        android:parentActivityName=".mortgage.MortgageActivity" />
</application>
```
Back của hệ thống sẽ `finish()` Activity hiện tại. Kết quả: Tip/Caro/Mortgage quay về Main, còn MortgageInput quay về MortgageActivity, đúng yêu cầu đề.

### A11. Kiểm tra khung trước khi đẩy lên
- [ ] Mở app thấy ActionBar có nút ⋮.
- [ ] Bấm ⋮ thấy **đúng 3 mục**: TipCalculator, Caro, Mortgage.
- [ ] Mỗi mục mở đúng màn hình stub, bấm Back về màn chính.
- [ ] Mortgage → "Chỉnh sửa khoản vay" → màn nhập → Back → về màn kết quả Mortgage → Back → về màn chính.
- [ ] Chụp 1 ảnh **menu đang mở** để làm minh chứng (đề mục 7 yêu cầu ít nhất 1 ảnh menu).

---

## PHẦN B – Đẩy khung lên Git và chia nhánh

### B1. Người 1 đẩy khung lên `main`
Kiểm tra `.gitignore` ở thư mục gốc project đã có `/build`, `/app/build`, `.gradle`, `local.properties`, `.idea` (Android Studio thường tạo sẵn).

```bash
git init
git add .
git commit -m "Khung project: Options Menu 3 muc, stub 3 phan he, Manifest"
git branch -M main
git remote add origin https://github.com/<tai-khoan>/KiemTraAndroid.git
git push -u origin main
```
Thêm 2 bạn làm Collaborator trên GitHub (Settings → Collaborators), hoặc dùng chung tài khoản nhóm.

### B2. Mỗi người tạo nhánh của mình
```bash
# Người 2, 3: clone về (Android Studio: File → New → Project from Version Control)
git clone https://github.com/<tai-khoan>/KiemTraAndroid.git

# Người 1
git checkout -b feature/tip
# Người 2
git checkout -b feature/caro
# Người 3
git checkout -b feature/mortgage
```

### B3. Quy tắc khi code trên nhánh
- **Chỉ sửa file thuộc phân hệ của mình** (xem bảng đầu file).
- **Không sửa** `MainActivity`, `menu_main.xml`, `AndroidManifest.xml`, `themes.xml`, `build.gradle`. Nếu cần sửa thì báo Người 1 sửa trên `main`.
- Chuỗi giao diện: viết thẳng trong layout của mình, hoặc tạo file riêng `values/strings_tip.xml`, `strings_caro.xml`, `strings_mortgage.xml`. **Không cùng sửa `strings.xml`.**
- Commit nhỏ, thường xuyên:
```bash
git add .
git commit -m "Caro: CaroGame kiem tra thang 4 huong"
git push -u origin feature/caro
```

### B4. Ghép code (khoảng 10g00–10g15)
Người 1 merge từng nhánh vào `main`, theo thứ tự từ nhánh nhỏ đến nhánh lớn:
```bash
git checkout main
git pull
git merge origin/feature/tip
git merge origin/feature/mortgage
git merge origin/feature/caro
git push
```
Sau khi merge: **Build → Clean Project → Rebuild**, chạy lại toàn bộ checklist A11 cùng các ca kiểm thử của từng phân hệ.
Nếu không quen dòng lệnh, có thể tạo Pull Request trên GitHub rồi bấm Merge.

---

## PHẦN C – Phạm vi chức năng trên từng nhánh (tóm tắt theo đề)

### `feature/tip`: Người 1 (đề mục 3, 2,0 điểm)
- **Model `TipCalculator`:** B ≥ 0; 0 ≤ d ≤ 100 (mặc định 0); 0 ≤ t ≤ 100 (mặc định 10); k nguyên 1–20 (mặc định 1).
  G = B·d/100 · S = B − G · T = S·t/100 · H = S + T · C = H/k. Dùng `double`, chỉ làm tròn 2 chữ số khi hiển thị.
- **View `activity_tip.xml`:** 4 ô nhập; 5 ô kết quả (tiền giảm, sau giảm, tip, tổng, mỗi người); nút **"Đặt lại"**.
- **Controller `TipActivity`:** TextWatcher tự cập nhật khi đổi bất kỳ ô nào; ô rỗng, sai kiểu hoặc ngoài miền thì báo lỗi, xóa hoặc đánh dấu kết quả cũ, không crash, không chia cho 0. Đặt lại đưa về B=0, d=0, t=10, k=1, kết quả bằng 0.
- **Ca đối chiếu:** (1000000, 10, 10, 4) → G=100.000; S=900.000; T=90.000; H=990.000; C=247.500. (200000, 100, 15, 2) → tất cả bằng 0. k=0, k=2,5, B rỗng → báo lỗi.

### `feature/caro`: Người 2 (đề mục 4, 3,0 điểm)
- **Model `CaroGame`:** mảng 10×10, người đến lượt (X đi trước), kiểm tra nước đi, kiểm tra thắng (≥ 5 liên tiếp theo ngang, dọc, 2 hướng chéo, ở **mọi vị trí**, chuỗi có khoảng trống không tính), kiểm tra thắng **trước**, hòa **sau** khi bàn đầy, khởi tạo ván.
- **View `CaroBoardView extends GridLayout`:** tạo 100 ô **bằng Java**, không khai báo trong XML; phân biệt rõ X và O.
- **Controller `CaroActivity`:** hiển thị lượt; chạm ô đã đánh hoặc sau khi kết thúc thì không đổi gì; kết thúc thì hiện "X thắng", "O thắng" hoặc "Hòa", khóa bàn, **AlertDialog** có lựa chọn chơi lại; nút **"Ván mới"** dùng được cả khi đang chơi và sau khi kết thúc.
- **Ca đối chiếu:** thắng đủ 4 hướng; 4 quân hoặc 5 quân có khoảng trống thì chưa thắng; nối 2 đoạn thành chuỗi 6 thì thắng; bàn đầy mà nước cuối thắng thì kết luận thắng, không kết luận hòa; Ván mới/Chơi lại → X đi trước trên bàn trống.

### `feature/mortgage`: Người 3 (đề mục 5, 2,0 điểm)
- **Model `Mortgage`:** P > 0; 0 ≤ a ≤ 100 (%/năm); y nguyên 1–50. N = 12y; r = a/1200; r > 0 → M = P·r/[1 − (1+r)^(−N)]; r = 0 → M = P/N; A = M·N; I = A − P.
- **`MortgageStorage`:** SharedPreferences lưu bộ dữ liệu hợp lệ gần nhất, **kể cả kỳ hạn tùy chọn**; lần đầu dùng P = 100.000, a = 3,5, y = 30.
- **View:** `activity_mortgage.xml` hiển thị P, a, y, M, A, I; `activity_mortgage_input.xml` có ô P, ô a, lựa chọn 10/15/30/**Khác** (ô nhập số năm).
- **Controller:** nút **"Lưu/Tính"** kiểm tra bằng Model; sai thì thông báo và ở lại màn nhập; đúng thì cập nhật Model, lưu và quay về màn kết quả. Back khi chưa lưu thì hủy thay đổi. Mở lại app khôi phục dữ liệu và tính lại.
- **Ca đối chiếu:** (120000, 0, 10) → M = 1.000,00; A = 120.000,00; I = 0,00. (100000, 6, 15) → M ≈ 843,86; A ≈ 151.894,23; I ≈ 51.894,23. Khác y = 7, lưu, đóng rồi mở lại → vẫn 7 năm. P ≤ 0, a < 0, y = 0 hoặc 7,5 → báo lỗi, không ghi đè dữ liệu hợp lệ.

---

## Mốc thời gian
| Giờ | Việc |
|---|---|
| 8g25–8g45 | Người 1 code khung (Phần A) và push `main`. Người 2, 3 viết trước Model Java thuần (`CaroGame`, `Mortgage`) ra file nháp. |
| 8g45 | Cả nhóm pull `main`, tạo nhánh riêng (B2), chép Model vào đúng package. |
| 8g45–10g00 | Code chức năng trên nhánh, commit và push thường xuyên. |
| 10g00–10g15 | Người 1 merge 3 nhánh vào `main` (B4). |
| 10g15–10g45 | Chạy kiểm thử toàn app, sửa lỗi, chụp ảnh minh chứng gửi người viết báo cáo. |
| 10g45–10g55 | Build APK (**Build → Build APK(s)**), nén `TenNhom_KiemTraAndroid.zip` gồm `Project/` (bỏ `build`, `.gradle`), `App/app-debug.apk`, `BaoCao_TenNhom.docx`. |
| ≤ 11g00 | Nộp. |