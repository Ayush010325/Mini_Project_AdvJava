# 🎓 Smart Timetable System

**Status:** ✅ PRODUCTION READY

---

## 🚀 QUICK START

1. **Go to:** http://localhost:8080/SmartTimeTable/
2. **Configure:** Click "⚙️ Configuration" → Set total slots (e.g., 40)
3. **Add Subjects:** Click "➕ Add Subject" → Add subjects with teachers
4. **Generate:** When total hours match slots → Click "📅 Generate Timetable"

---

## 📦 PROJECT STRUCTURE

```
SmartTimeTable/
├── src/
│   ├── controller/      (6 servlets: Add, Save, Delete, Clear, Data, Generate)
│   ├── dao/             (4 DAOs: Config, Subject, Teacher, Timetable)
│   ├── model/           (3 models: Config, Subject, Teacher)
│   └── util/            (DB connection + TimetableGeneratorV3 algorithm)
├── WEB-INF/
│   ├── classes/         (17 compiled .class files)
│   ├── web.xml          (servlet mappings)
│   └── lib/             (mysql-connector-j-9.6.0.jar)
├── index.jsp            (main dashboard)
├── setup.jsp            (configuration page)
├── addSubject.jsp       (add subject form)
└── error.jsp            (error page)
```

---

## ⚙️ KEY FEATURES

✅ **Randomized Distribution** - Non-sequential subject allocation  
✅ **One Teacher Per Slot** - Enforced constraint  
✅ **Multi-Teacher Support** - Multiple teachers per subject  
✅ **Hour Validation** - Subject hours must match total slots  
✅ **RESTful API** - JSON endpoints for data access  
✅ **Responsive UI** - Works on desktop and mobile  

---

## 🗄️ DATABASE

| Table | Purpose |
|-------|---------|
| `config` | System configuration (slot duration, breaks, total slots) |
| `subjects` | Subject definitions (id, name, total_hours) |
| `subject_teachers` | Teacher allocations (subject_id, teacher_name, allocated_hours) |
| `timetable_slots` | Generated schedule (day_index, slot_index, subject_id, teacher_id) |

**Connection:** `localhost:3306/timetable_db` (root/Amn@1325)

---

## 🔗 API ENDPOINTS

```
GET /api/data?action=subjects     → Returns subjects with totalSlots
GET /api/data?action=config       → Returns configuration
GET /api/data?action=timetable    → Returns generated timetable
```

---

## 💻 TECHNOLOGY STACK

- **Backend:** Java 23 (Servlets)
- **Frontend:** JSP, HTML5, CSS3, JavaScript
- **Database:** MySQL 8.0
- **Server:** Apache Tomcat 9.0.117
- **Driver:** MySQL Connector J 9.6.0

---

## ✅ SYSTEM STATUS

| Component | Status |
|-----------|--------|
| Tomcat 8080 | ✅ Running |
| MySQL Connection | ✅ Active |
| Java Classes | ✅ Compiled |
| JSP Pages | ✅ Ready |
| Database Schema | ✅ Created |
| API Endpoints | ✅ Working |

---

**Ready to use! 🎉**
