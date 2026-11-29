// ==========================================
// 1. LOGIN SECURITY & INITIALIZATION
// ==========================================
function handleLogin(event) {
    event.preventDefault();
    const user = document.getElementById('loginUser').value;
    const pass = document.getElementById('loginPass').value;

    // 🔐 YOUR CUSTOM USERNAME AND PASSWORD
    const myName = "Laxmi"; 
    const myPassword = "Laxmi@123";

    if (user === myName && pass === myPassword) {
        document.getElementById('login-screen').style.display = 'none';
        document.getElementById('dashboard-app').style.display = 'flex';
        
        // Initialize charts and load saved students after login
        initCharts();
        loadStudentsFromStorage(); 
    } else {
        alert("Access Denied! Incorrect Name or Password.");
        document.getElementById('loginPass').value = "";
    }
}

function logout() {
    if(confirm("Are you sure you want to log out?")) {
        location.reload(); 
    }
}

// ==========================================
// 2. CHART INITIALIZATION
// ==========================================
function initCharts() {
    const ctxAttendance = document.getElementById('attendanceChart').getContext('2d');
    if(ctxAttendance) { 
        new Chart(ctxAttendance, { 
            type: 'doughnut', 
            data: { labels: ['Present', 'Absent'], datasets: [{ data: [83.7, 16.3], backgroundColor: ['#6C5DD3', '#FF9800'], borderWidth: 0, cutout: '80%' }] }, 
            options: { responsive: true, maintainAspectRatio: false, plugins: { legend: { display: false } } } 
        }); 
    }
    
    const ctxGrade = document.getElementById('gradeChart').getContext('2d');
    if(ctxGrade) { 
        new Chart(ctxGrade, { 
            type: 'bar', 
            data: { labels: ['Grade 1', 'Grade 2', 'Grade 3', 'Grade 4', 'Grade 5'], datasets: [{ label: 'Students', data: [457, 769, 1000, 553, 678], backgroundColor: ['#6C5DD3', '#9C88FF', '#F0D9E5', '#4CAF50', '#FF9800'], borderRadius: 5, barThickness: 40 }] }, 
            options: { responsive: true, maintainAspectRatio: false, plugins: { legend: { display: false } }, scales: { y: { beginAtZero: true, grid: { display: false } }, x: { grid: { display: false } } } } 
        }); 
    }
}

// ==========================================
// 3. NAVIGATION & UTILITIES
// ==========================================
function showPage(pageName, element) {
    document.querySelectorAll('.nav-item').forEach(link => link.classList.remove('active'));
    if(element) element.classList.add('active');
    const views = ['home-view', 'students-view', 'teachers-view', 'library-view', 'routine-view', 'exam-view'];
    views.forEach(viewId => { const view = document.getElementById(viewId); if(view) view.style.display = 'none'; });
    const selectedView = document.getElementById(pageName + '-view');
    if(selectedView) selectedView.style.display = 'block';
}

function openModal(modalId) { document.getElementById(modalId).style.display = 'flex'; }
function closeModal(modalId) { 
    document.getElementById(modalId).style.display = 'none'; 
    const form = document.querySelector(`#${modalId} form`);
    if (form) form.reset();
    if (modalId === 'addStudentModal') {
        document.getElementById('subjects-container').innerHTML = `
            <div class="subject-row" style="display: grid; grid-template-columns: 2fr 1fr 1fr; gap: 10px; margin-bottom: 10px;">
                <input type="text" class="sub-name" placeholder="Subject Name" oninput="autoGenerateSubjectData(this)">
                <input type="number" class="sub-att" placeholder="Att %" min="0" max="100">
                <input type="number" class="sub-marks" placeholder="Marks %" min="0" max="100">
            </div>
        `;
    }
}

// ==========================================
// 4. AUTO-GENERATE SUBJECT DATA
// ==========================================
function autoGenerateSubjectData(inputElement) {
    const subjectName = inputElement.value.trim();
    const row = inputElement.closest('.subject-row');
    const attInput = row.querySelector('.sub-att');
    const markInput = row.querySelector('.sub-marks');
    if (subjectName.length >= 2 && attInput.value === "" && markInput.value === "") {
        attInput.value = Math.floor(Math.random() * (100 - 40 + 1)) + 40;
        markInput.value = Math.floor(Math.random() * (100 - 30 + 1)) + 30;
        attInput.style.backgroundColor = "#E5F7ED"; 
        setTimeout(() => attInput.style.backgroundColor = "", 1000);
    }
}

function addSubjectRow() {
    const container = document.getElementById('subjects-container');
    const newRow = document.createElement('div');
    newRow.className = 'subject-row';
    newRow.style = "display: grid; grid-template-columns: 2fr 1fr 1fr; gap: 10px; margin-bottom: 10px;";
    newRow.innerHTML = `
        <input type="text" class="sub-name" placeholder="Subject Name" oninput="autoGenerateSubjectData(this)">
        <input type="number" class="sub-att" placeholder="Att %" min="0" max="100">
        <input type="number" class="sub-marks" placeholder="Marks %" min="0" max="100">
    `;
    container.appendChild(newRow);
}

// ==========================================
// 5. LOCAL STORAGE LOGIC
// ==========================================
function saveStudentToStorage(studentData) {
    let students = JSON.parse(localStorage.getItem('spik_students')) || [];
    students.push(studentData);
    localStorage.setItem('spik_students', JSON.stringify(students));
}

function loadStudentsFromStorage() {
    const tableBody = document.querySelector('#student-table tbody');
    if(!tableBody) return;
    tableBody.innerHTML = ""; 
    let students = JSON.parse(localStorage.getItem('spik_students')) || [];
    students.forEach(student => {
        addStudentToTable(student);
    });
}

function addStudentToTable(student) {
    const resultBadgeClass = student.overallResult === 'Fail' ? 'grade-fail' : 'grade-a';
    const attBadgeClass = student.overallAttendance === 'Shortage' ? 'grade-shortage' : 'grade-a';

    const row = document.createElement('tr');
    row.innerHTML = `
        <td><b>${student.name}</b></td>
        <td>${student.studentId}</td>
        <td>${student.class}</td>
        <td data-phone="${student.phone}">${student.phone}</td>
        <td><span class="badge ${resultBadgeClass}">${student.overallResult}</span></td>
        <td><span class="badge ${attBadgeClass}">${student.overallAttendance}</span></td>
        <td>
            <i class="fa-solid fa-eye action-icon" style="color: #2196F3;" title="View Details" onclick="viewStudentDetails(this)"></i>
            <i class="fa-brands fa-whatsapp action-icon" style="color: #25D366; font-size: 1.2rem;" title="Send WhatsApp" onclick="sendWhatsAppFromTable(this)"></i>
            <i class="fa-regular fa-trash-can delete-icon" onclick="deleteRow(this)"></i>
        </td>
    `;
    row.setAttribute('data-subjects', JSON.stringify(student.subjects));
    document.querySelector('#student-table tbody').prepend(row);
}

function deleteRow(iconElement) {
    if (confirm("Delete this record permanently?")) {
        const row = iconElement.closest('tr');
        const studentName = row.cells[0].innerText;
        
        // Remove from UI
        row.remove();
        
        // Remove from LocalStorage
        let students = JSON.parse(localStorage.getItem('spik_students')) || [];
        students = students.filter(s => s.name !== studentName);
        localStorage.setItem('spik_students', JSON.stringify(students));
    }
}

// ==========================================
// 6. HANDLE ADD STUDENT
// ==========================================
function handleAddStudent(event) {
    event.preventDefault();
    const name = document.getElementById('sName').value;
    const id = document.getElementById('sId').value;
    const sClass = document.getElementById('sClass').value;
    const phone = document.getElementById('sPhone').value;

    const subjectRows = document.querySelectorAll('.subject-row');
    let subjectsData = [];
    let overallResult = "Pass"; 
    let overallAttendance = "Good"; 
    let hasValidSubject = false;

    subjectRows.forEach(row => {
        const subName = row.querySelector('.sub-name').value.trim();
        const subAttVal = row.querySelector('.sub-att').value;
        const subMarksVal = row.querySelector('.sub-marks').value;

        if (subName !== "") {
            hasValidSubject = true;
            const subAtt = subAttVal === "" ? 0 : parseInt(subAttVal);
            const subMarks = subMarksVal === "" ? 0 : parseInt(subMarksVal);
            
            let subResult = (subMarks < 40) ? "Fail" : "Pass";
            let subAttStatus = (subAtt < 75) ? "Shortage" : "Good";

            if (subResult === "Fail") overallResult = "Fail";
            if (subAttStatus === "Shortage") overallAttendance = "Shortage";

            subjectsData.push({ name: subName, attendance: subAtt, marks: subMarks, result: subResult, attStatus: subAttStatus });
        }
    });

    if (!hasValidSubject) {
        alert("Please enter at least one subject name.");
        return;
    }

    const studentData = {
        name: name,
        studentId: id,
        class: sClass,
        phone: phone,
        subjects: subjectsData,
        overallResult: overallResult,
        overallAttendance: overallAttendance
    };

    saveStudentToStorage(studentData);
    addStudentToTable(studentData);
    closeModal('addStudentModal');
}

// ==========================================
// 7. HANDLE OTHER FORMS (Teacher, Book, Routine, Exam)
// ==========================================
function handleAddTeacher(event) {
    event.preventDefault();
    const row = document.createElement('tr');
    row.innerHTML = `
        <td><b>${document.getElementById('tName').value}</b></td>
        <td>${document.getElementById('tSubject').value}</td>
        <td>${document.getElementById('tPhone').value}</td>
        <td>${document.getElementById('tEmail').value}</td>
        <td><i class="fa-regular fa-trash-can delete-icon" onclick="deleteRow(this)"></i></td>
    `;
    document.querySelector('#teacher-table tbody').prepend(row);
    closeModal('addTeacherModal');
}

function handleAddBook(event) {
    event.preventDefault();
    const row = document.createElement('tr');
    row.setAttribute('data-url', 'https://ncert.nic.in/textbook/pdf/leph101.pdf'); 
    row.innerHTML = `
        <td><b>${document.getElementById('bTitle').value}</b></td>
        <td>${document.getElementById('bAuthor').value}</td>
        <td>${document.getElementById('bCategory').value}</td>
        <td>${document.getElementById('bCopies').value}</td>
        <td>
            <i class="fa-solid fa-book-open action-icon" style="color: #2196F3;" title="Read Book" onclick="openBook(this)"></i>
            <i class="fa-regular fa-trash-can delete-icon" onclick="deleteRow(this)"></i>
        </td>
    `;
    document.querySelector('#library-table tbody').prepend(row);
    closeModal('addLibraryModal');
}

function handleAddRoutine(event) {
    event.preventDefault();
    const row = document.createElement('tr');
    row.innerHTML = `
        <td><b>${document.getElementById('rTime').value}</b></td>
        <td>${document.getElementById('rMon').value}</td>
        <td>${document.getElementById('rTue').value}</td>
        <td>${document.getElementById('rWed').value}</td>
        <td><i class="fa-regular fa-trash-can delete-icon" onclick="deleteRow(this)"></i></td>
    `;
    document.querySelector('#routine-table tbody').prepend(row);
    closeModal('addRoutineModal');
}

function handleAddExam(event) {
    event.preventDefault();
    const row = document.createElement('tr');
    const rawDate = document.getElementById('eDate').value;
    const dateParts = rawDate.split('-');
    const formattedDate = `${dateParts[2]}/${dateParts[1]}/${dateParts[0]}`;
    row.innerHTML = `
        <td><b>${document.getElementById('eName').value}</b></td>
        <td>${document.getElementById('eSubject').value}</td>
        <td>${formattedDate}</td>
        <td>${document.getElementById('eDuration').value}</td>
        <td><i class="fa-regular fa-trash-can delete-icon" onclick="deleteRow(this)"></i></td>
    `;
    document.querySelector('#exam-table tbody').prepend(row);
    closeModal('addExamModal');
}

// ==========================================
// 8. VIEW DETAILS, OPEN BOOK & WHATSAPP
// ==========================================
function viewStudentDetails(iconElement) {
    const row = iconElement.closest('tr');
    const name = row.cells[0].innerText;
    const subjects = JSON.parse(row.getAttribute('data-subjects'));
    let details = `📋 Detailed Report for ${name}\n\n`;
    subjects.forEach(sub => {
        details += `📚 ${sub.name}\n   Marks: ${sub.marks}% (${sub.result})\n   Attendance: ${sub.attendance}% (${sub.attStatus})\n\n`;
    });
    alert(details);
}

function openBook(iconElement) {
    const row = iconElement.closest('tr');
    const bookTitle = row.cells[0].innerText;
    const bookUrl = row.getAttribute('data-url');
    if (bookUrl && bookUrl !== "undefined" && bookUrl !== "") {
        window.open(bookUrl, '_blank');
    } else {
        alert(`Opening the digital copy of "${bookTitle}"...`);
    }
}

function sendWhatsAppFromTable(iconElement) {
    const row = iconElement.closest('tr');
    const studentName = row.cells[0].innerText;
    const parentPhone = row.cells[3].getAttribute('data-phone');
    const subjects = JSON.parse(row.getAttribute('data-subjects'));
    const overallResult = row.cells[4].innerText;
    const overallAtt = row.cells[5].innerText;

    if(!parentPhone) return alert("No phone number found.");
    const formattedPhone = parentPhone.replace(/\D/g, ''); 
    let message = `SPIK College Alert: Dear Parent of ${studentName},\n\nHere is the latest report:\n\n`;
    subjects.forEach(sub => {
        message += `📘 *${sub.name}*\n   Marks: ${sub.marks}% (${sub.result})\n   Attendance: ${sub.attendance}% (${sub.attStatus})\n\n`;
    });
    message += `📌 *Overall Result:* ${overallResult}\n📌 *Overall Attendance:* ${overallAtt}\n\n`;

    if (overallResult === "Fail") {
        message += `❌ *Action Required:* Your child has failed in one or more subjects.`;
    } else if (overallAtt === "Shortage") {
        message += `⚠️ *Action Required:* Your child has passed, but attendance is below 75%.`;
    } else {
        message += `✅ Excellent work! Keep it up.`;
    }
    
    const whatsappUrl = `https://wa.me/${formattedPhone}?text=${encodeURIComponent(message)}`;
    window.open(whatsappUrl, '_blank');
}

function simulateDailyCheck() {
    const studentName = "Laxmi";
    const parentPhone = "919876543210"; 
    const reason = "Attendance shortage (65%) and Failing Grade in Mathematics.";
    
    if(confirm(`System Check Complete:\n\n${studentName} has low attendance and a failing grade.\n\nSend WhatsApp alert to parent?`)) {
        const formattedPhone = parentPhone.replace(/\D/g, '');
        const message = `SPIK College Alert: Dear Parent, this is an automated message regarding ${studentName}. Issue: ${reason}. Please contact the college administration.`;
        const whatsappUrl = `https://wa.me/${formattedPhone}?text=${encodeURIComponent(message)}`;
        window.open(whatsappUrl, '_blank');
    }
}