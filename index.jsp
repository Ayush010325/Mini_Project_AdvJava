<%@ page contentType="text/html; charset=UTF-8" %>
<!DOCTYPE html>
<html>
<head>
    <title>Smart Timetable System</title>
    <style>
        * { margin: 0; padding: 0; box-sizing: border-box; }
        body { font-family: Arial, sans-serif; background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); min-height: 100vh; padding: 20px; }
        .container { background: white; padding: 40px; border-radius: 10px; box-shadow: 0 10px 25px rgba(0,0,0,0.2); max-width: 1200px; margin: 0 auto; }
        h1 { color: #333; text-align: center; margin-bottom: 20px; }
        .steps { background: #e3f2fd; border-left: 4px solid #1565c0; padding: 15px; border-radius: 4px; margin-bottom: 30px; }
        .steps p { margin: 8px 0; color: #1565c0; font-size: 14px; }
        .steps strong { color: #0d47a1; }
        .header { display: flex; gap: 10px; justify-content: center; margin-bottom: 30px; flex-wrap: wrap; }
        .btn { display: inline-block; padding: 12px 25px; background: #667eea; color: white; text-decoration: none; border-radius: 5px; cursor: pointer; border: none; font-size: 14px; font-weight: bold; }
        .btn:hover { background: #764ba2; }
        .btn-success { background: #4CAF50; }
        .btn-success:hover { background: #45a049; }
        .btn-danger { background: #f44336; }
        .btn-danger:hover { background: #da190b; }
        .tabs { display: flex; gap: 10px; margin-bottom: 20px; border-bottom: 2px solid #ddd; }
        .tab-btn { padding: 12px 20px; background: #f0f0f0; border: none; cursor: pointer; border-radius: 4px 4px 0 0; font-weight: bold; }
        .tab-btn.active { background: #667eea; color: white; }
        .tab-content { display: none; }
        .tab-content.active { display: block; }
        table { width: 100%; border-collapse: collapse; margin-top: 20px; }
        th, td { border: 1px solid #ddd; padding: 12px; text-align: left; }
        th { background: #667eea; color: white; }
        tr:hover { background: #f9f9f9; }
        .empty { text-align: center; padding: 30px; color: #999; }
        .success { background: #c8e6c9; color: #2e7d32; padding: 12px; border-radius: 4px; margin-bottom: 15px; }
        .warning { background: #fff3cd; color: #856404; padding: 12px; border-radius: 4px; margin-bottom: 15px; border-left: 4px solid #ffc107; }
        .info { background: #e3f2fd; color: #1565c0; padding: 12px; border-radius: 4px; margin-bottom: 15px; }
        .match { color: green; font-weight: bold; }
        .mismatch { color: red; font-weight: bold; }
    </style>
</head>
<body>    <div class="container">
        <h1>Smart Timetable System</h1>
        
        <div class="steps">
            <p><strong>WORKFLOW:</strong></p>
            <p>1. Go to <strong>Configuration</strong> and set total slots</p>
            <p>2. Add subjects with total hours and teachers</p>
            <p>3. When total subject hours = total slots, "Generate" button appears</p>
            <p>4. Click "Generate Timetable" to create schedule</p>
            <p>5. Click "Save Timetable" to store it</p>
            <p>6. Create more timetables as needed</p>
        </div>

        <div class="header">
            <a href="setup.jsp" class="btn">Configuration</a>
            <a href="addSubject.jsp" class="btn">Add Subject</a>
            <button class="btn btn-success" id="generateBtn" style="display: none;">Generate Timetable</button>
            <button class="btn btn-danger" onclick="if(confirm('Reset entire system and start fresh?')) window.location='clearData'">Reset System</button>
        </div>

        <div class="tabs">
            <button class="tab-btn active" onclick="showTab('subjects')">Subjects</button>
            <button class="tab-btn" onclick="showTab('timetable')">Timetable</button>
        </div>

        <!-- SUBJECTS TAB -->
        <div id="subjects" class="tab-content active">
            <h2>Subjects & Hours Status</h2>
            <div id="statusMsg"></div>
            <div id="subjectsContent"></div>
        </div>

        <!-- TIMETABLE TAB -->
        <div id="timetable" class="tab-content">
            <h2>Generated Timetable</h2>
            <div id="timetableContent" class="empty">No timetable generated yet</div>
        </div>
    </div>

    <script>
        function showTab(name) {
            var tabs = document.getElementsByClassName('tab-content');
            for (var i = 0; i < tabs.length; i++) {
                tabs[i].classList.remove('active');
            }
            var buttons = document.getElementsByClassName('tab-btn');
            for (var i = 0; i < buttons.length; i++) {
                buttons[i].classList.remove('active');
            }
            document.getElementById(name).classList.add('active');
            event.target.classList.add('active');
        }
          function calculateTimeSlots(config) {
            if (!config || !config.startTime || !config.endTime) {
                console.error("Missing config for time calculation", config);
                return [];
            }
            
            var slots = [];
            var currentTime = config.startTime;
            var slotDuration = parseInt(config.slotDuration) || 60;
            var breakDurations = (config.breakDurations && config.breakDurations.trim() !== '') ? config.breakDurations.split(',').map(Number) : [];
            var numBreaks = parseInt(config.numberOfBreaks) || 0;
            
            var startMin = parseInt(config.startTime.split(':')[0]) * 60 + parseInt(config.startTime.split(':')[1]);
            var endMin = parseInt(config.endTime.split(':')[0]) * 60 + parseInt(config.endTime.split(':')[1]);
            var totalMinutes = endMin - startMin;
            
            var totalBreakTime = breakDurations.reduce((a, b) => a + (parseInt(b) || 0), 0);
            var slotsPerDay = Math.floor((totalMinutes - totalBreakTime) / slotDuration);
            
            if (isNaN(slotsPerDay) || slotsPerDay <= 0) {
                console.error("Invalid slotsPerDay calculation", {totalMinutes, totalBreakTime, slotDuration});
                return [];
            }

            var currentTotalMinutes = startMin;
            var breakAfter = Math.floor(slotsPerDay / (numBreaks + 1));
            if (breakAfter < 1) breakAfter = 1;

            var slotCount = 0;
            var breakCount = 0;
            
            while (slotCount < slotsPerDay) {
                var start = formatMinutes(currentTotalMinutes);
                currentTotalMinutes += slotDuration;
                var end = formatMinutes(currentTotalMinutes);
                slots.push({ type: 'slot', time: start + ' - ' + end, index: slotCount });
                slotCount++;
                
                if (breakCount < numBreaks && slotCount % breakAfter === 0) {
                    var bStart = formatMinutes(currentTotalMinutes);
                    currentTotalMinutes += (breakDurations[breakCount] || 0);
                    var bEnd = formatMinutes(currentTotalMinutes);
                    slots.push({ type: 'break', time: bStart + ' - ' + bEnd, label: 'BREAK ' + (breakCount + 1) });
                    breakCount++;
                }
            }
            
            return slots;
        }
        
        function formatMinutes(m) {
            var h = Math.floor(m / 60);
            var min = m % 60;
            return (h < 10 ? '0' : '') + h + ':' + (min < 10 ? '0' : '') + min;
        }

        function loadSubjects() {
            fetch('api/data?action=subjects')
                .then(r => r.json())
                .then(data => {
                    console.log("Subjects data:", data);
                    if (data.success && data.totalSlots > 0) {
                        var totalAvailable = data.totalSlots;
                        var slotDur = parseInt(data.slotDuration) || 60;
                        var slotsPerHr = 60 / slotDur;
                        
                        var totalRequired = (data.subjects && data.subjects.length > 0) 
                            ? data.subjects.reduce((sum, s) => sum + (s.hours * slotsPerHr), 0) 
                            : 0;
                            
                        var statusMsg = document.getElementById('statusMsg');
                        if (totalRequired > totalAvailable) {
                            statusMsg.innerHTML = '<div class="warning">[OVERCAPACITY] Required slots (' + totalRequired + ') exceed available slots (' + totalAvailable + ')! Some subjects will be cut.</div>';
                        } else if (totalRequired > 0) {
                            statusMsg.innerHTML = '<div class="success">[OK] System ready! ' + totalRequired + ' lectures will be scheduled across ' + totalAvailable + ' available slots.</div>';
                        } else {
                            statusMsg.innerHTML = '<div class="info">[INFO] Available slots: ' + totalAvailable + ' - Please add subjects to start</div>';
                        }
                        document.getElementById('generateBtn').style.display = (data.subjects && data.subjects.length > 0) ? 'inline-block' : 'none';
                        
                        if (data.subjects && data.subjects.length > 0) {
                            var html = '<table><tr><th>ID</th><th>Subject</th><th>Teachers</th><th>Weekly Hours</th><th>Lecs/Week</th><th>Action</th></tr>';
                            for (var i = 0; i < data.subjects.length; i++) {
                                var s = data.subjects[i];
                                html += '<tr>';
                                html += '<td>' + s.id + '</td>';
                                html += '<td><strong>' + s.name + '</strong></td>';
                                html += '<td>' + s.teachers + '</td>';
                                html += '<td>' + s.hours + 'h</td>';
                                html += '<td>' + (s.hours * slotsPerHr) + '</td>';
                                html += '<td><div class="btn-group">' +
                                        '<button class="btn btn-primary" style="margin-right:5px;" onclick="editSubject(' + s.id + ')">Edit</button>' +
                                        '<button class="btn btn-danger" onclick="deleteSubject(' + s.id + ')">Delete</button>' +
                                        '</div></td>';
                                html += '</tr>';
                            }
                            html += '</table>';
                            document.getElementById('subjectsContent').innerHTML = html;
                        } else {
                            document.getElementById('subjectsContent').innerHTML = '<div class="empty">No subjects added. <a href="addSubject.jsp">Add one now</a></div>';
                        }
                    } else {
                        document.getElementById('statusMsg').innerHTML = '<div class="warning">[WARNING] Please configure the system first</div>';
                        document.getElementById('subjectsContent').innerHTML = '<div class="empty">Configuration needed. <a href="setup.jsp">Go to Configuration</a></div>';
                        document.getElementById('generateBtn').style.display = 'none';
                    }
                });
        }
        
        function editSubject(id) {
            window.location.href = 'editSubject.jsp?id=' + id;
        }
        
        function deleteSubject(id) {
            if (confirm('Delete this subject?')) {
                window.location.href = 'deleteSubject?id=' + id;
            }
        }
        
        function generateTimetable() {
            if (confirm('Generate timetable now?')) {
                fetch('generateTimetable', { method: 'POST' })
                    .then(r => {
                        if (r.ok) {
                            loadSubjects();
                            setTimeout(() => loadTimetable(), 500);
                            alert('Timetable generated successfully!');
                        } else {
                            alert('Error generating timetable');
                        }
                    })
                    .catch(e => alert('Error: ' + e));
            }
        }
        function loadTimetable() {
            fetch('api/data?action=timetable')
                .then(r => r.json())
                .then(data => {
                    console.log("Timetable data:", data);
                    if (data.success && data.config) {
                        var timeSlots = calculateTimeSlots(data.config);
                        if (timeSlots.length === 0) {
                            document.getElementById('timetableContent').innerHTML = '<div class="empty">No valid time slots found. Check configuration.</div>';
                            return;
                        }
                        var days = ['Monday', 'Tuesday', 'Wednesday', 'Thursday', 'Friday', 'Saturday', 'Sunday'];
                        var numDays = data.config.numberOfDays || 5;
                        
                        var html = '<table><tr><th>Day / Time</th>';
                        timeSlots.forEach(ts => {
                            html += '<th>' + ts.time + (ts.type === 'break' ? '<br><small>(Break)</small>' : '') + '</th>';
                        });
                        html += '</tr>';
                        
                        for (var day = 0; day < numDays; day++) {
                            html += '<tr><td><strong>' + days[day] + '</strong></td>';
                            timeSlots.forEach(ts => {
                                if (ts.type === 'break') {
                                    html += '<td style="background:#f0f0f0; text-align:center; color:#888; font-size:11px;">' + ts.label + '</td>';
                                } else {
                                    var alloc = data.allocations.find(a => a.dayIndex == day && a.slotIndex == ts.index);
                                    if (alloc) {
                                        var isFree = alloc.subjectName === 'Free';
                                        html += '<td style="' + (isFree ? 'color:#ccc;' : '') + '">' + 
                                                '<strong>' + alloc.subjectName + '</strong>' + 
                                                (alloc.teacherName ? '<br><small>' + alloc.teacherName + '</small>' : '') + 
                                                '</td>';
                                    } else {
                                        html += '<td>-</td>';
                                    }
                                }
                            });
                            html += '</tr>';
                        }
                        html += '</table>';
                        document.getElementById('timetableContent').innerHTML = html;
                    } else {
                        document.getElementById('timetableContent').innerHTML = '<div class="empty">No timetable generated yet</div>';
                    }
                });
        }
        
        document.getElementById('generateBtn').addEventListener('click', generateTimetable);
        
        document.addEventListener('DOMContentLoaded', function() {
            loadSubjects();
            loadTimetable();
        });
        setInterval(() => {
            loadSubjects();
            loadTimetable();
        }, 3000);
    </script>
</body>
</html>
