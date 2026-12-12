# Legacy issues analysis
This documentation covers the list the identified issues from legacy implementation.
Issues are labeled based on their characteristics, and the solution for the issue are labelled accordingly and can be reviewed on `rebuild-solutions.md`.
e.g. solution for `A1 - Hardcoded strings` can be found on `rebuild-solutions.md` with its corresponding heading such as `A1 - String interpolation`.

# A - Model and responsibility boundaries
## A1 - Absence of Model
According to the legacy codes, the application manually deserializes the response and constructs marker of Maps SDK.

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

This approach itself does not involve any issue. However, the information of the model is not preserved after constructing the Marker(Maps SDK's). As a result, marker ID was not preserved.

Consequently, the application has no context to identify which marker matches with the marker in the database, and therefore is asking the server to identify the marker ID prior to interactions with the marker.

## A2 - Absence of Dto
According to the legacy codes, the server responds with the body obtained straight from the database.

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

This approach reveals the entire column of the entity. Although this approach itself was not a severe security threat, however this approach can result in unwanted leakage of senstiive information when the entity is exapnded to cotnain more columns.

# B - Database Schema
## B1 - Absence of duplicate prevention in data seeding
According to the legacy codes, the server employs initial data loader to seed preset markers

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

However, due to the absence of constraint that prohibits marker being inserted with same name, the insertion is not skipped and the markers are added upon boot of the server.

These duplicated markers with same name can result in incorrect results in finding markers as the query is performed based on the marker name.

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

## B2 - Absence of Enum variables
According to the legacy codes, `role` and `blood_type` are pure String variables.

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

This approach works under strict typo checks, but still reveals its vulnerability that mismatch in a single letter can result in errors.

## B3 - Insufficient server-side validation
According to the legacy codes, parameters are validated if they are empty or not.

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

This approach can result in invalid latitude and longitude such as (999, 999) - which is invisible and cannot be deployed on Google Maps, or volunteer registration in past days.

# C - Authorization
## C1 - Absence of server-side authorization for access to the endpoints
According to the legacy codes, `GET /download/:markerId` endpoint exposes list of donations containing sensitive information such as blood type, name. Furthermore, this endpoint responds to anyone requests to the endpoint without proper authorization.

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

Although the UI to access the endpoint is available for the users whose role is manager, the access is not double-checked from the server.

## C2 - Forgeable authorization
According to the legacy codes, role is put in an Intent variable, and handed over to other activities.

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

Although there is no method that changes the user role, the code can be manipulated to bypass unauthorized access to the endpoints.
Taken together with `C1`, this dependency on client-carried authorization across the app leaves severe security vulnerabilities.

## C3 - Storing plain-text password
According to the legacy codes, password is directly stored in the database in a plain-text. Furthermore, the password is exposed to the console logs.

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

Although parameter binding is employed to prevent SQL injection, plain-text password without proper encryption results in straight exposure to the malicious attackers.

# D - Architecture
## D1 - Unseparated responsibilities for one class
According to the legacy codes, `MapFragment.java` has multiple responsibilities such as rendering view, interaction with view components, form validation, HTTP communications and converting response data, permission handling, saving or loading files. 

This concentrated code structure is problematic and often requires extensive structural changes to the existing code base when maintaining or expanding the features

## D2 - Inadequate handling of Asynchronous operations
According to the legacy codes, business logics are designed and chained with asynchronous operations without proper handling.

- `mId` is a shared variable, and is allocated a value in asynchronous callback.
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

This `mId` varaible is read by different features, and is set with a value in asynchronous callback.
Consequently, it cannot be guaranteed that those features can refer to the correct `mId`, leading to displaying different marker's detail.

- UI is updated separately with database operation.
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

This code does not guarantee that the server and application will share same state.
Consequently, if POST request to the server fails, the marker will only exists on the application and interaction with the marker will be forbidden without any clue.

## D3 - Insufficient error feedbacks
According to the legacy codes, server responds with status code and messages.
However, application does not print the messages that server provided.

```
client.newCall(request).enqueue(new Callback() {
    @Override
    public void onFailure(Call call, IOException e) {
        e.printStackTrace();
        handler.post(() -> {
            Toast.makeText(requireActivity(), "A network error occurred." + e.getMessage(), Toast.LENGTH_SHORT).show();
        });
    }

    @Override
    public void onResponse(Call call, Response response) throws IOException {
        if(response.isSuccessful()) {
            handler.post(() -> {
                Toast.makeText(requireActivity(), "Donation registration submitted.", Toast.LENGTH_SHORT).show();
            });
        } else {
            handler.post(() -> {
                Toast.makeText(requireActivity(), "An Error occurred. " + response.code() + response.message(), Toast.LENGTH_LONG).show();
            });
        }
    }
});
```

## D4 - Inefficient resource management
According to the legacy codes, `OkHttpClient` is initialized and stored as a member fields.
However, few methods are not using the client from the class member variable, but initializing their own client.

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

## D5 - Improper permission handling
- Irrelevant permissions for location access
According to the legacy codes, four different permissions must be granted to acquire the current location.

```
public void requestPermission() {
    ActivityCompat.requestPermissions(requireActivity(), new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE,
    Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION, Manifest.permission.POST_NOTIFICATIONS}, 1);
}
```

Consequently, current location cannot be acquired if one of the permissions are not granted.

- Mismatch between the permission request subject and absence of result propagation.
According to the legacy codes, Map is displayed as a part of MainActivity on a fragment container.
On this basis, MapFragment requests permissions with MainActivity's context.

However the permission request results received by MainActivity are never forwarded to MapFragment.
Consequently, location cannot be acquired even if the permissions are granted on first access to the map.



