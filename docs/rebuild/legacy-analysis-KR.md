# 레거시 문제 분석
이 문서는 레거시 구현에서 식별된 문제들을 다루고 있습니다.
각 문제는 그 특성에 따라 분류되었고, 이에 대한 해결 방안은 `rebuild-solutions-KR.md` 의 동일한 항목 번호로 확인할 수 있습니다.
예를 들어, `A1 - 하드코딩된 문자열` 에 대한 해결 방안은 `rebuild-solutions-KR.md` 에서 `A1 - 문자열 보간 도입` 처럼 대응하는 제목을 통해 확인할 수 있습니다.

# A - 모델과 책임의 경계
## A1 - 모델의 부재
레거시 코드에 의하면, 레거시 앱은 서버의 응답을 수동으로 역직렬화하여 구글 맵 SDK의 마커를 생성합니다.

```
JSONArray markers = new JSONArray(responseData);
    handler.post(() -> {
        for(int i=0; i<markers.length(); i++) {
            try {
                JSONObject marker = markers.getJSONObject(i);
                String name = marker.getString("name");
                double latitude = marker.getDouble("latitude");
                double longitude = marker.getDouble("longitude");
                String description = marker.getString("description");
                LatLng markerLocation = new LatLng(latitude, longitude);

                mMap.addMarker(new MarkerOptions().position(markerLocation).title(name).snippet(description));
            } catch(JSONException e) {
                e.printStackTrace();
            }
        }
    });
```

이러한 접근 방식 자체에는 문제가 없으나, 구글 맵 SDK의 마커를 생성한 이후에는 모델의 정보가 보존되지 않아, 마커의 ID 또한 보존되지 않았으며, 결과적으로 앱은 지도에 표시된 마커가 데이터베이스 상의 어떤 마커에 해당하는지 식별할 수 있는 정보가 없고, 이로 인해 마커와 상호작용하기에 앞서 서버에 해당 마커의 ID를 다시 요청하고 있습니다.

## A2 - DTO의 부재
레거시 코드에 의하면, 서버는 데이터베이스에서 조회한 결과를 그대로 응답 본문에 담아서 반환합니다.

```
app.get('/allmarkers', (req, res) => {
    console.log(req.body);
    db.all(`SELECT * FROM markers`, (err, markers) => {
        if(err) {
            console.log("Database error occurred.");
            return res.status(500).json({ message: "Database error occurred."});
        }
        console.log("All markers fetched.");
        return res.status(200).json(markers);
    });
});
```

이러한 접근 방식은 엔티티의 모든 컬럼을 노출하며, 당시에는 이러한 접근 방식 자체가 심각한 보안 위협이 되지는 않았으나, 이후 엔티티가 더 많은 컬럼을 포함하도록 확장될 경우 의도하지 않은 민감한 정보의 유출로 이어질 수 있습니다.

# B - 데이터베이스 스키마
## B1 - 초기 데이터 적재 중 중복 방지 장치의 부재.
레거시 코드에 의하면, 서버는 초기 데이터 적재 코드를 통해 지정된 마커들을 데이터베이스에 적재합니다.

```
db.run(
    `CREATE TABLE IF NOT EXISTS markers (
        id INTEGER PRIMARY KEY AUTOINCREMENT,
        name TEXT NOT NULL,
        latitude REAL NOT NULL,
        longitude REAL NOT NULL,
        description TEXT
    )`
);

const initDataForMarker = db.prepare(`INSERT OR IGNORE INTO markers (name, latitude, longitude) VALUES (?, ?, ?)`);
initDataForMarker.run("Bloodbank HCM", 10.732262174528072, 106.71787156711427);
initDataForMarker.run("Bloodbank Hanoi", 21.02561576027318, 105.83525910965318);
initDataForMarker.finalize();
```

하지만 동일한 이름을 가진 마커의 삽입을 제한하는 제약 조건이 존재하지 않아, 데이터 삽입을 건너뛰지 않고 서버가 실행될 때마다 마커가 추가됩니다.
또한, 마커를 조회하는 쿼리가 마커의 이름을 기준으로 수행되므로, 동일한 이름을 가진 중복 마커들은 마커 조회 시 잘못된 결과를 반환할 수도 있습니다.

```
app.get('/marker/:name', (req, res) => {
    console.log(req.body);
    const {name} = req.params;

    db.get(`SELECT * FROM markers WHERE name = ?`, [name], (err, marker) => {
        if(err) {
            console.log("500");
            return res.status(500).json({ message: "Database error occurred."});
        }
        if(!marker) {
            console.log("404");
            return res.status(404).json({ message: "Database error occurred. marker name might be incorrect."});
        }
        console.log("200");
        return res.status(200).json(marker);
    });
});
```

## B2 - Enum 변수의 미사용
레거시 코드에 의하면, `role` 과 `blood_type` 은 일반 문자열로 다뤄집니다.

- Server
```
db.run(
    `CREATE TABLE IF NOT EXISTS users (
        id TEXT PRIMARY KEY,
        pw TEXT NOT NULL,
        role TEXT NOT NULL
    )`
);
```

```
db.run(
    `CREATE TABLE IF NOT EXISTS donation (
        id INTEGER PRIMARY KEY AUTOINCREMENT,
        user_id TEXT NOT NULL,
        marker_id INTEGER NOT NULL,
        name TEXT NOT NULL,
        blood_type TEXT NOT NULL,
        FOREIGN KEY (user_id) REFERENCES users(id),
        FOREIGN KEY (marker_id) REFERENCES markers(id)
    )`
);
```

- Application
```
EditText bloodTypeField = popupView.findViewById(R.id.blood_type);
builder.setView(popupView);
builder.setPositiveButton("Submit", (dialog, which) -> {
    String name = nameField.getText().toString();
    String bloodType = bloodTypeField.getText().toString();
    if(name.isEmpty() || bloodType.isEmpty()) {
        Toast.makeText(requireActivity(), "Either name or blood type is empty.", Toast.LENGTH_SHORT).show();
    } else {
        submit(name, bloodType);
    }
});
```

이러한 접근 방식은 오타를 엄격하게 검사한다면 정상적으로 동작할 수 있으나, 단 한 글자의 불일치만으로도 오류가 발생할 수 있다는 취약점을 가집니다.

## B3 - 미흡한 서버 측 검증
레거시 코드에 의하면, 매개변수의 유효성 검증은 해당 값이 비어 있는지를 확인하는 방식으로만 이루어집니다.

```
app.post('/setMarker', (req, res) => {    
    console.log(req.body);
    const {name, description, latitude, longitude} = req.body;
    if(!name || !latitude || !longitude) {
        console.log("Marker information is missing.");
        return res.status(400).json({ message: "Marker information is missing."});
    }
    const check = `SELECT * FROM markers WHERE name = ? AND latitude = ? AND longitude = ?`;
    db.get(check, [name, latitude, longitude], (err, row) => {
        if(err) {
            console.log("Database error occurred.");
            return res.status(500).json({ message: "Database error occurred."});
        }
        if(row) {
            console.log("Marker already exists.");
            return res.status(409).json({ message: "Marker already exists."});
        }
        const insert = `INSERT INTO markers (name, latitude, longitude, description) VALUES (?, ?, ?, ?)`
        db.run(insert, [name, latitude, longitude, description], function(err) {
            if(err) {
                console.log("An error occurred while inserting marker.");
                return res.status(500).json({ message: "An error occurred while inserting marker."});
            }
            console.log("Marker added successfully.");
            res.status(200).json({ message: "Marker added successfully"});
        });
    });
});
```
```
app.post('/volunteer/:markerId', (req, res) => {
    const {markerId} = req.params;
    const {name, date} = req.body;
    console.log(req.body);
    if(!name || !date) {
        console.log("Either name or date is empty.");
        return res.status(400).json({ message: "Either name or date is empty."});
    }
    const check = `SELECT id FROM markers WHERE id = ?`
    db.get(check, [markerId], (err, row) => {
        if(err) {
            console.log("Database error occurred.");
            return res.status(500).json({ message: "Database error occurred."});
        }
        if(!row) {
            console.log("Marker information is incorrect.");
            return res.status(404).json({ message: "Marker information is incorrect."});
        }
            const query = `
            INSERT INTO volunteer (marker_id, name, date) 
            VALUES (?, ?, ?)
        `;
        db.run(query, [markerId, name, date], function(err) {
            if(err) {
                console.log("Database error occurred.");
                return res.status(500).json({ message: "Database error occurred."});
            }
            console.log("Volunteer registration succeeded.");
            res.status(201).json({ message: "Volunteer registration succeed."});
        });
    });
});
```

이러한 접근 방식은 `(999, 999)` 와 같이 구글 맵에 올바르게 표시할 수 없는 유효 범위 밖의 위도 및 경도 값이 등록되거나, 이미 지난 날짜에 자원봉사를 신청하는 결과로 이어질 수 있습니다.

# C - 인가
## C1 - 엔드포인트 접근에 대한 서버 측 검증의 부재
레거시 코드에 의하면, `GET /download/:markerId` 엔드포인트는 혈액형, 이름과 같은 민감한 정보가 포함된 헌혈 신청 목록을 반환합니다.
게다가, 해당 엔드포인트는 적절한 권한 검증 없이 요청을 보낸 모든 사용자에게 응답합니다.

```
app.get('/download/:markerId', (req, res) => {
    const {markerId} = req.params;
    const query = `
        SELECT 
            donation.user_id AS user_id,
            donation.name AS user_name,
            donation.blood_type
        FROM donation
        WHERE donation.marker_id = ?;
    `;
    db.all(query, [markerId], (err, rows) => {
        if (err) {
            console.log("Database error occurred:", err);
            return res.status(500).json({ message: "Database error occurred." });
        }
        if (!rows || rows.length === 0) {
            console.log("No donations found for this marker.");
            return res.status(404).json({ message: "No donations found for this marker." });
        }
        const list = rows.map(row => ({
            userId: row.user_id,
            userName: row.user_name,
            bloodType: row.blood_type
        }));

        console.log("Download list generated.");
        return res.status(200).json(list);
    });
});
```

비록 해당 엔드포인트에 접근하기 위한 UI는 역할이 `Manager` 인 사용자에게만 표시되지만, 서버 측에서는 해당 접근 권한을 재검증하지 않습니다.

## C2 - 위조 가능한 권한 정보
레거시 코드에 의하면, 사용자의 역할은 `Intent` 객체에 담겨 다른 액티비티로 전달됩니다.

```
if(response.isSuccessful()) {
    try {
        String responseBody = response.body().string();
        JSONObject jsonResponse = new JSONObject(responseBody);
        String role = jsonResponse.getString("role");

        Intent intent = new Intent(LoginActivity.this, MainActivity.class);
        intent.putExtra("role", role);
        intent.putExtra("id", id);
        startActivity(intent);
    } catch (Exception e) {
        e.printStackTrace();
        runOnUiThread(() -> Toast.makeText(LoginActivity.this, "A network error occurred." + e.getMessage(), Toast.LENGTH_SHORT).show());
    }
}
```

비록 사용자의 역할을 변경하는 메서드는 존재하지 않지만, 클라이언트 코드를 조작하여 접근 제한을 우회하고 권한이 없는 엔드포인트에 접근하는 것을 구조적으로 막지 못합니다. `C1` 의 문제와 더불어, 앱 전반에 걸쳐 클라이언트가 전달하는 권한 정보에 의존하는 이런 구조는 심각한 보안 취약점을 초래합니다.

## C3 - 비밀번호의 평문 저장
레거시 코드에 의하면, 비밀번호는 데이터베이스에 평문으로 저장됩니다. 또한, 콘솔 로그에도 평문 그대로 출력되고 있습니다.

```
app.post('/register', (req, res) => {
    console.log(req.body);
    const {id, pw, role} = req.body;
    if(!id || !pw || !role) {
        console.log("ID, PW, or ROLE are empty.");
        return res.status(400).json({ message: "ID, PW, or ROLE are empty."});
    }
    const check = `SELECT * FROM users WHERE id = ?`;
    db.get(check, [id], (err, row) => {
        if(err) {
            console.log("Database error occurred.");
            return res.status(500).json({ message: "Database error occurred."});
        }
        if(row) {
            console.log("User already exists.");
            return res.status(409).json({ message: "User already exists."});
        }
        const insert = `INSERT INTO users (id, pw, role) VALUES (?, ?, ?)`;
        db.run(insert, [id, pw, role], function (err) {
            if(err) {
                console.log("Database error occurred.");
                return res.status(500).json({ message: "Database error occurred."});
            }
            console.log("Registration succeeded.");
            res.status(201).json({ message: "Registration succeed."});
        });
    });
});
```

비록 SQL 인젝션을 방지하기 위한 매개변수 바인딩을 사용하고 있으나, 비밀번호가 별도의 보호 조치 없이 평문으로 저장되므로 공격자가 저장된 데이터에 접근할 경우 비밀번호가 그대로 노출됩니다.

# D - 아키텍쳐
## D1 - 단일 클래스에 밀집된 책임
레거시 코드에 의하면, `MapFragment.java` 는 화면 렌더링, UI 구성 요소와의 상호작용, 입력 폼의 유효성 검증, HTTP 통신 및 응답 데이터 변환, 권한 처리, 파일 저장 및 불러오기 같은 여러 책임을 가지고 있습니다.

이러한 하나의 클래스에 코드가 집중된 구조는 기존 기능을 유지보수하거나 확장하는 과정에서 기존 코드베이스에 큰 구조적 변경을 요구할 수 있기에 문제가 됩니다.

## D2 - 미흡한 비동기 작업 처리
레거시 코드에 의하면, 비동기 작업에 대한 적절한 처리 없이 비즈니스 로직이 설계되고 비동기 작업들과 연결되어 있습니다.

- 비동기 콜백을 통한 공유 변수 `mId` 의 값 할당
```
public class MapFragment extends Fragment implements OnMapReadyCallback {
    private int mId;
}
```
```
if(response.isSuccessful()) {
   try {
        String responseData = response.body().string();
        JSONObject jsonObject = new JSONObject(responseData);
        String title = jsonObject.getString("name");
        String description = jsonObject.optString("description");
        if(description.equals("null")) {
            description = "No description is provided.";
        }
        final String descriptionFinal = description;
        mId = jsonObject.getInt("id");

        handler.post(() -> {
            marker.setTitle(title);
            marker.setSnippet(descriptionFinal);
            howOptions(marker);
        });

    } catch(JSONException e) {
        e.printStackTrace();
    }
}
```

`mId` 는 여러 기능에서 참조하는 변수이며, 비동기 콜백 내부에서 값이 할당되고 있습니다.
결과적으로, 각각의 기능이 올바른 `mId` 값을 참조한다는 것을 보장할 수 없으며, 이는 다른 마커의 정보가 표시되는 결과로 이어질 수 있습니다.

- 데이터베이스 작업과 평행하게 실행되는 UI 갱신
```
if(markerName.isEmpty() || description.isEmpty()) {
    Toast.makeText(requireActivity(), "Either name or description is empty.", Toast.LENGTH_SHORT).show();
} else {
    MarkerOptions markerOptions = new MarkerOptions().position(latLng).title(markerName).snippet(description);
    mMap.addMarker(markerOptions);
    setMarker(markerName, description, latLng);
}
```
```
public void setMarker(String markerName, String description, LatLng latLng) {
    String url = "http://10.0.2.2:3000/setMarker";
    double latitude = latLng.latitude;
    double longitude = latLng.longitude;
    OkHttpClient client = new OkHttpClient();
    
    ...
}
```

이 코드는 서버와 앱이 동일한 상태를 공유하는 것을 보장하지 않습니다.
결과적으로, 서버에 대한 POST 요청이 실패할 경우 해당 마커는 앱에만 존재하게 되며, 사용자는 마커와 상호작용을 하지 못하면서 원인을 알 수 없게 됩니다.

## D3 - 비효율적인 자원 관리
레거시 코드에 의하면, `OkHttpClient` 객체는 초기화되어 멤버 필드에 보관됩니다.
그러나, 일부 메서드에서는 클래스의 멤버 필드에 보관된 클라이언트를 사용하지 않고 자체적으로 클라이언트를 생성, 초기화하여 사용하고 있습니다.

```
public class MapFragment extends Fragment implements OnMapReadyCallback {
    private final OkHttpClient client = new OkHttpClient();
}
```
```
public void setMarker(String markerName, String description, LatLng latLng) {
    String url = "http://10.0.2.2:3000/setMarker";
    double latitude = latLng.latitude;
    double longitude = latLng.longitude;
    OkHttpClient client = new OkHttpClient();

    ...
}
```

## D4 - 부적절한 권한 처리
- 위치정보 접근과 무관한 권한 요청
레거시 코드에 의하면, 현재 위치를 획득하기 위해 네 개의 서로 다른 권한이 모두 허용되어야 합니다.

```
public void requestPermission() {
    ActivityCompat.requestPermissions(requireActivity(), new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE,
    Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION, Manifest.permission.POST_NOTIFICATIONS}, 1);
}
```

결과적으로, 이 권한들 중 하나라도 허용되지 않을 경우 현재 위치를 획득할 수 없습니다.

- 권한 요청 주체와 결과 수신 주체의 불일치 및 전달의 부재
레거시 코드에 의하면, 지도는 `MainActivity` 의 프래그먼트 컨테이너를 통해 해당 액티비티의 일부로 표시됩니다.
이러한 구조에서, `MapFragment` 는 `MainActivity` 의 컨텍스트를 통해 권한을 요청하고 있습니다.

그러나, `MainActivity` 가 수신한 요청 결과는 `MapFragment` 에 전달되지 않으므로, 사용자가 지도에 최초 진입했을 때 권한을 허용하더라도 현재 위치를 획득할 수 없게 됩니다.



