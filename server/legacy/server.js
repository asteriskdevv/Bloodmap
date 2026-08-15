const bodyParser = require('body-parser');
const express = require('express');
const app = express();
const port = 3000;
const sqlite3 = require('sqlite3').verbose();
const db = new sqlite3.Database(__dirname + '/lifesavers.db');
// app.use(bodyParser.json());
db.exec(`PRAGMA foreign_keys = ON;`);

app.use(express.json());
db.run(
    `CREATE TABLE IF NOT EXISTS users (
        id TEXT PRIMARY KEY,
        pw TEXT NOT NULL,
        role TEXT NOT NULL
    )`
);
const initDataForRole = db.prepare(`INSERT OR IGNORE INTO users (id, pw, role) VALUES (?, ?, ?)`);
initDataForRole.run("admin", "admin", "admin");
initDataForRole.run("user", "user", "user");
initDataForRole.run("manager", "manager", "manager");
initDataForRole.finalize();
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
db.run(
    `CREATE TABLE IF NOT EXISTS volunteer (
        id INTEGER PRIMARY KEY AUTOINCREMENT,
        marker_id INTEGER NOT NULL,
        name TEXT NOT NULL,
        date TEXT NOT NULL,
        FOREIGN KEY(marker_id) REFERENCES markers(id)
    )`
);
db.run(
    `CREATE TABLE IF NOT EXISTS announcements (
        id INTEGER PRIMARY KEY AUTOINCREMENT,
        title TEXT NOT NULL,
        content TEXT NOT NULL
    )`
);

app.post('/setAnnouncement', (req, res) => {
    console.log(req.body);
    const {title, content} = req.body;
    if(!title || !content) {
        return res.status(400).json({ message: "title or content are empty."});
    }
    const query = `INSERT OR REPLACE INTO announcements (id, title, content) VALUES (1, ?, ?)`;
    db.run(query, [title, content], function(err) {
        if(err) {
            console.log("Database error occurred.");
            return res.status(500).json({ message: "Database error occurred."});
        }
        res.status(201).json({ message: "Announcement successfully saved."});
    });
});

app.get('/getAnnouncement', (req, res) => {
    const query = `SELECT * FROM announcements WHERE id = 1`;
    db.get(query, (err,row) => {
        if(err) {
            console.log("Database error occurred.");
            return res.status(500).json({ message: "Database error occurred."});
        }
        if(row) {
            res.status(200).json(row);
        } else {
            res.status(404).json({ message: "No announcement was found."});
        }
    });
});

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

app.post('/login', (req, res) => {
    console.log(req.body);
    const {id, pw} = req.body;
    if(!id || !pw) {
        console.log("ID and password are empty.");
        return res.status(400).json({ message: "ID and password are empty."});
    }

    db.get(`SELECT * FROM users WHERE id = ?`, [id], (err, user) => {
        if(err) {
            console.log("Database error occurred.");
            return res.status(500).json({ message: "Database error occurred."});
        }
        if(!user) {
            console.log("Invalid credentials provided.");
            return res.status(401).json({ message: "Invalid credentials provided."});
        }
        if(user.pw === pw) {
            console.log("Login successful.");
            return res.status(200).json({ role: user.role});
        } else {
            console.log("Invalid credentials provided.");
            return res.status(401).json({ message: "Invalid credentials provided."});
        }
    });
});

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

app.post('/donation', (req, res) => {
    const {user_id, marker_id, name, blood_type} = req.body;
    console.log(req.body);
    
    if (!user_id || !marker_id || !name || !blood_type) {
        console.log("Either name or blood type is not given.");
        return res.status(400).json({ message: "Either name or blood type is not given." });
    }

    const insert = `INSERT INTO donation (user_id, marker_id, name, blood_type) VALUES (?, ?, ?, ?)`;
    db.run(insert, [user_id, marker_id, name, blood_type], function (err) {
        if(err) {
            console.log("Database error occurred.");
            return res.status(500).json({ message: "Database error occurred."});
        }
        console.log("Donation registration succeeded.");
        return res.status(201).json({ message: "Donation registration succeed."});
    });
});

app.get('/report/:markerId', (req, res) => {
    const {markerId} = req.params;
    const query = 
    `SELECT 
        markers.id AS marker_id, 
        markers.name AS marker_name, 
        donation.blood_type, 
        COUNT(DISTINCT donation.user_id) AS total_donors, 
        COUNT(DISTINCT donation.user_id) * 0.5 AS total_blood_volume
    FROM markers
        LEFT JOIN donation ON markers.id = donation.marker_id
        WHERE markers.id = ?
        GROUP BY markers.id, donation.blood_type;
    `;
    db.all(query, [markerId], (err, rows) => {
        if(err) {
            console.log("Database error occurred.");
            return res.status(500).json({ message: "Database error occurred."});
        }
        if(!rows || rows.length === 0) {
            console.log("There are no donations found for this marker.");
            return res.status(404).json({ message: "There are no donations found for this marker."});
        }
        const report = rows.map(row => ({
            bloodType: row.blood_type,
            totalDonors: row.total_donors,
            totalBloodVolume: row.total_blood_volume
        }));
        console.log("Report generated.");
        return res.status(200).json(report);
    });
});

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

app.listen(port, () => {
    console.log(`running at http://localhost:${port}`);
});
