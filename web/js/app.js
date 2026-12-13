const pageNames = {
    dashboard: "Dashboard",
    students: "Students",
    performance: "Performance",
    reports: "Reports",
    math: "Math challenge",
    chat: "Student chat",
    admin: "Administration"
};

const pageTitle = document.getElementById("page-title");
const toast = document.getElementById("nav-toast");
const moreButton = document.getElementById("more-button");
const moreMenu = document.getElementById("more-menu");
let toastTimer;

function showToast(message) {
    toast.textContent = message;
    toast.classList.add("visible");
    window.clearTimeout(toastTimer);
    toastTimer = window.setTimeout(() => toast.classList.remove("visible"), 2200);
}

function openScreen(name, addToHistory) {
    if (!pageNames[name]) name = "dashboard";

    document.querySelectorAll(".screen").forEach((screen) => {
        const isCurrent = screen.id === `screen-${name}`;
        screen.hidden = !isCurrent;
        screen.classList.toggle("active", isCurrent);
    });

    document.querySelectorAll("[data-screen]").forEach((control) => {
        const isCurrent = control.dataset.screen === name;
        control.classList.toggle("active", isCurrent);
        if (control.matches(".nav-item, .mobile-nav-item")) {
            if (isCurrent) control.setAttribute("aria-current", "page");
            else control.removeAttribute("aria-current");
        }
    });

    pageTitle.textContent = pageNames[name];
    document.title = `${pageNames[name]} · Student Companion`;
    moreMenu.hidden = true;
    moreButton.setAttribute("aria-expanded", "false");

    if (addToHistory && window.location.hash !== `#${name}`) {
        window.history.pushState({ screen: name }, "", `#${name}`);
    }
}

document.addEventListener("click", (event) => {
    const screenControl = event.target.closest("[data-screen]");
    if (screenControl) {
        event.preventDefault();
        const nextScreen = screenControl.dataset.screen;
        openScreen(nextScreen, true);
        showToast(`${pageNames[nextScreen]} opened`);
        return;
    }

    if (event.target.closest("#more-button")) {
        const isOpening = moreMenu.hidden;
        moreMenu.hidden = !isOpening;
        moreButton.setAttribute("aria-expanded", String(isOpening));
        return;
    }

    if (!event.target.closest("#more-menu")) {
        moreMenu.hidden = true;
        moreButton.setAttribute("aria-expanded", "false");
    }
});

window.addEventListener("popstate", () => {
    openScreen(window.location.hash.slice(1), false);
});

document.addEventListener("keydown", (event) => {
    if (event.key === "Escape") {
        moreMenu.hidden = true;
        moreButton.setAttribute("aria-expanded", "false");
    }
});

const dateElement = document.getElementById("today-date");
dateElement.textContent = new Intl.DateTimeFormat(undefined, {
    weekday: "short",
    month: "short",
    day: "numeric"
}).format(new Date());

openScreen(window.location.hash.slice(1) || "dashboard", false);

// Add ?verify-nav to exercise every screen control in a browser.
if (new URLSearchParams(window.location.search).has("verify-nav")) {
    const controls = Array.from(document.querySelectorAll("[data-screen]"));
    let passed = 0;

    controls.forEach((control) => {
        control.click();
        const activeScreen = document.querySelector(".screen.active");
        if (activeScreen && activeScreen.id === `screen-${control.dataset.screen}`
                && !activeScreen.hidden) {
            passed++;
        }
    });

    moreButton.click();
    const moreOpened = !moreMenu.hidden && moreButton.getAttribute("aria-expanded") === "true";
    moreButton.click();
    const moreClosed = moreMenu.hidden && moreButton.getAttribute("aria-expanded") === "false";
    const result = `Navigation check: ${passed}/${controls.length} screen controls; `
            + `More menu ${moreOpened && moreClosed ? "passed" : "failed"}.`;
    toast.textContent = result;
    toast.classList.add("visible", "test-result");
    console.log(result);
}

const api = async (path, options = {}) => {
    const response = await fetch(`/api${path}`, { ...options, headers: { "Content-Type": "application/json", ...(options.headers || {}) } });
    if (response.status === 204) return null;
    const body = await response.json().catch(() => ({}));
    if (!response.ok) throw new Error(body.error || `Request failed (${response.status})`);
    return body;
};
let allStudents = [];
let assignments = [];
let editingStudentId = null;
let editingAssignmentId = null;
const escapeHtml = value => String(value ?? "").replace(/[&<>"']/g, c => ({"&":"&amp;","<":"&lt;",">":"&gt;",'"':"&quot;", "'":"&#39;"}[c]));
const studentFormFields = student => `
    <label>Full name<input name="name" required maxlength="100" value="${escapeHtml(student.name || "")}"></label>
    <label>USN<input name="usn" required minlength="4" maxlength="15" pattern="[A-Za-z0-9]+" value="${escapeHtml(student.usn || "")}"></label>
    <label>Department<input name="department" required value="${escapeHtml(student.department || "")}"></label>
    <label>Semester<select name="semester" required>${Array.from({length:8}, (_,i)=>i+1).map(n=>`<option ${Number(student.semester||1)===n?"selected":""}>${n}</option>`).join("")}</select></label>
    <label>Email<input name="email" type="email" value="${escapeHtml(student.email||"")}"></label>
    <label>Age<input name="age" type="number" min="15" max="100" required value="${Number(student.age||18)}"></label>
    <label>Marks<input name="marks" type="number" min="0" max="100" required value="${Number(student.marks||0)}"></label>
    <label>Attendance (%)<input name="attendance" type="number" min="0" max="100" required value="${Number(student.attendance||0)}"></label>
    <label>Student type<select name="studentType"><option ${student.studentType!=="Scholarship"?"selected":""}>Regular</option><option ${student.studentType==="Scholarship"?"selected":""}>Scholarship</option></select></label>`;
document.body.insertAdjacentHTML("beforeend", `
<dialog id="student-dialog" class="app-dialog"><form id="student-form"><div class="dialog-heading"><div><p class="eyebrow">STUDENT PROFILE</p><h2 id="student-dialog-title">Add student</h2></div><button class="dialog-close" type="button" data-close-dialog>×</button></div><div class="form-grid" id="student-form-fields"></div><p class="form-error" id="student-form-error" role="alert"></p><div class="dialog-actions"><button type="button" class="outline-button" data-close-dialog>Cancel</button><button class="primary-button" type="submit">Save student</button></div></form></dialog>
<dialog id="assignment-dialog" class="app-dialog"><form id="assignment-form"><div class="dialog-heading"><div><p class="eyebrow">STUDENT WORK</p><h2>Create assignment</h2></div><button class="dialog-close" type="button" data-close-dialog>×</button></div><div class="form-grid"><label>Title<input name="title" required maxlength="120"></label><label>Due date<input name="dueDate" type="date"></label><label class="form-wide">Description<textarea name="description" rows="3"></textarea></label></div><p class="form-error" id="assignment-form-error" role="alert"></p><div class="dialog-actions"><button type="button" class="outline-button" data-close-dialog>Cancel</button><button class="primary-button" type="submit">Save assignment</button></div></form></dialog>
<dialog id="profile-dialog" class="app-dialog"><div id="profile-content"></div><div class="dialog-actions"><button class="primary-button" type="button" data-close-dialog>Close</button></div></dialog>`);
const closeDialogs = () => document.querySelectorAll("dialog[open]").forEach(dialog => dialog.close());
const showError = error => showToast(error.message || "The request could not be completed");

function renderStudents() {
    const query=document.getElementById("student-search").value.trim().toLowerCase(), department=document.getElementById("department-filter").value, semester=document.getElementById("semester-filter").value;
    const visible=allStudents.filter(s=>(!query||s.name.toLowerCase().includes(query)||s.usn.toLowerCase().includes(query))&&(!department||s.department===department)&&(!semester||String(s.semester)===semester));
    document.getElementById("student-count").textContent=`${visible.length} of ${allStudents.length} student${allStudents.length===1?"":"s"}`;
    document.getElementById("student-rows").innerHTML=visible.length?visible.map(s=>`<tr><td><button class="student-name-button" data-profile="${s.id}" type="button">${escapeHtml(s.name)}</button></td><td>${escapeHtml(s.usn)}</td><td>${escapeHtml(s.department)}</td><td>${s.semester}</td><td><span class="marks-chip">${s.marks}/100</span></td><td>${escapeHtml(s.studentType)}</td><td><div class="row-actions"><button type="button" data-edit="${s.id}">Edit</button><button type="button" data-delete="${s.id}" class="danger-button">Delete</button></div></td></tr>`).join(""):`<tr><td colspan="7"><div class="empty-table"><b>${allStudents.length?"No matching students":"No students registered yet"}</b><small>${allStudents.length?"Change your search or filters.":"Add a student to create the first record."}</small></div></td></tr>`;
}
function renderChart(element, students) {
    const area=element.querySelector(".chart-area"); area.querySelector(".chart-empty-message")?.remove();
    let plot=area.querySelector(".chart-bars"); if(!plot){plot=document.createElement("div");plot.className="chart-bars";area.append(plot);}
    plot.innerHTML=students.length?students.slice(0,12).map(s=>`<div class="chart-bar-item" title="${escapeHtml(s.name)}: ${s.marks}"><span class="chart-bar" style="height:${Math.max(2,s.marks)}%"></span><small>${escapeHtml(s.name.split(" ")[0])}</small></div>`).join(""):`<div class="chart-empty-message"><b>No marks available</b><small>Add student records to see performance.</small></div>`;
}
function renderAssignments(){document.getElementById("assignment-list").innerHTML=assignments.length?assignments.map(a=>`<article class="assignment-item ${a.completed?"is-complete":""}"><label><input type="checkbox" data-assignment-toggle="${a.id}" ${a.completed?"checked":""}><span><b>${escapeHtml(a.title)}</b><small>${escapeHtml(a.description||"No description")}${a.dueDate?` · Due ${escapeHtml(a.dueDate)}`:""}</small></span></label><div class="row-actions"><button type="button" data-assignment-edit="${a.id}">Edit</button><button type="button" class="danger-button" data-assignment-delete="${a.id}">Delete</button></div></article>`).join(""):`<div class="empty-table"><b>No assignments yet</b><small>Create an assignment to track it here.</small></div>`;}
function renderReports(){const select=document.getElementById("report-student"), current=select.value;select.innerHTML=`<option value="">Choose a student</option>${allStudents.map(s=>`<option value="${s.id}">${escapeHtml(s.name)} · ${escapeHtml(s.usn)}</option>`).join("")}`;if(allStudents.some(s=>String(s.id)===current))select.value=current;}
async function refreshAll(){
    try {
        const [students,dashboard,assignmentData]=await Promise.all([api("/students"),api("/dashboard"),api("/assignments")]); allStudents=students;assignments=assignmentData;
        const dept=document.getElementById("department-filter"), selected=dept.value, departments=[...new Set(students.map(s=>s.department).filter(Boolean))].sort();
        dept.innerHTML=`<option value="">All departments</option>${departments.map(d=>`<option>${escapeHtml(d)}</option>`).join("")}`;dept.value=selected;
        renderStudents();renderAssignments();renderReports();
        document.getElementById("dashboard-student-count").textContent=dashboard.totalStudents;
        document.getElementById("dashboard-average").textContent=dashboard.totalStudents?dashboard.averageMarks.toFixed(1):"—";
        document.getElementById("dashboard-topper").textContent=dashboard.topper?`${dashboard.topper.name} · ${dashboard.topper.marks}`:"—";
        document.getElementById("dashboard-above").textContent=dashboard.aboveAverage.length;
        document.getElementById("dashboard-assignment-count").textContent=dashboard.totalAssignments;
        document.getElementById("performance-average").textContent=dashboard.totalStudents?dashboard.averageMarks.toFixed(1):"—";
        document.getElementById("performance-high").textContent=dashboard.topper?dashboard.topper.marks:"—";
        document.getElementById("performance-above").textContent=dashboard.aboveAverage.length;
        renderChart(document.getElementById("dashboard-chart"),students);renderChart(document.getElementById("performance-chart"),students);
        document.getElementById("above-average-list").innerHTML=dashboard.aboveAverage.length?dashboard.aboveAverage.map(s=>`<div class="insight-item"><span class="insight-number">${s.marks}</span><div><b>${escapeHtml(s.name)}</b><small>${escapeHtml(s.usn)}</small></div></div>`).join(""):`<p class="empty-copy">No students are currently above the class average.</p>`;
    } catch(error){document.getElementById("student-rows").innerHTML=`<tr><td colspan="7"><div class="empty-table"><b>Unable to connect to Student Companion</b><small>${escapeHtml(error.message)}. Start the app with ./run.sh and reload.</small></div></td></tr>`;document.getElementById("assignment-list").textContent=`Unable to load assignments: ${error.message}`;showError(error);}
}
document.getElementById("add-student-button").addEventListener("click",()=>{editingStudentId=null;document.getElementById("student-dialog-title").textContent="Add student";document.getElementById("student-form-fields").innerHTML=studentFormFields({});document.getElementById("student-form-error").textContent="";document.getElementById("student-dialog").showModal();});
document.getElementById("student-form").addEventListener("submit",async event=>{event.preventDefault();const data=Object.fromEntries(new FormData(event.currentTarget));for(const key of ["semester","age","marks","attendance"])data[key]=Number(data[key]);try{await api(editingStudentId?`/students/${editingStudentId}`:"/students",{method:editingStudentId?"PUT":"POST",body:JSON.stringify(data)});closeDialogs();await refreshAll();showToast(editingStudentId?"Student updated":"Student added");}catch(error){document.getElementById("student-form-error").textContent=error.message;}});
document.getElementById("student-search").addEventListener("input",renderStudents);document.getElementById("department-filter").addEventListener("change",renderStudents);document.getElementById("semester-filter").addEventListener("change",renderStudents);
document.getElementById("student-rows").addEventListener("click",async event=>{const edit=event.target.closest("[data-edit]"),remove=event.target.closest("[data-delete]"),profile=event.target.closest("[data-profile]");if(edit){const s=allStudents.find(x=>x.id===Number(edit.dataset.edit));if(!s)return;editingStudentId=s.id;document.getElementById("student-dialog-title").textContent="Edit student";document.getElementById("student-form-fields").innerHTML=studentFormFields(s);document.getElementById("student-form-error").textContent="";document.getElementById("student-dialog").showModal();}else if(remove){const s=allStudents.find(x=>x.id===Number(remove.dataset.delete));if(s&&confirm(`Delete ${s.name} (${s.usn})?`))try{await api(`/students/${s.id}`,{method:"DELETE"});await refreshAll();showToast("Student deleted");}catch(error){showError(error);}}else if(profile){try{const s=await api(`/students/${profile.dataset.profile}`);document.getElementById("profile-content").innerHTML=`<div class="dialog-heading"><div><p class="eyebrow">STUDENT PROFILE</p><h2>${escapeHtml(s.name)}</h2></div><button class="dialog-close" type="button" data-close-dialog>×</button></div><dl class="profile-details">${[["USN",s.usn],["Department",s.department],["Semester",s.semester],["Email",s.email],["Age",s.age],["Marks",`${s.marks}/100`],["Attendance",`${s.attendance}%`],["Type",s.studentType]].map(([k,v])=>`<div><dt>${k}</dt><dd>${escapeHtml(v)}</dd></div>`).join("")}</dl>`;document.getElementById("profile-dialog").showModal();}catch(error){showError(error);}}});
document.getElementById("add-assignment-button").addEventListener("click",()=>{editingAssignmentId=null;document.getElementById("assignment-form").reset();document.querySelector("#assignment-dialog h2").textContent="Create assignment";document.getElementById("assignment-form-error").textContent="";document.getElementById("assignment-dialog").showModal();});
document.getElementById("assignment-form").addEventListener("submit",async event=>{event.preventDefault();try{await api(editingAssignmentId?`/assignments/${editingAssignmentId}`:"/assignments",{method:editingAssignmentId?"PUT":"POST",body:JSON.stringify(Object.fromEntries(new FormData(event.currentTarget)))});closeDialogs();await refreshAll();showToast(editingAssignmentId?"Assignment updated":"Assignment created");}catch(error){document.getElementById("assignment-form-error").textContent=error.message;}});
document.getElementById("assignment-list").addEventListener("change",async event=>{const input=event.target.closest("[data-assignment-toggle]");if(!input)return;const item=assignments.find(a=>a.id===Number(input.dataset.assignmentToggle));try{await api(`/assignments/${item.id}`,{method:"PUT",body:JSON.stringify({...item,completed:input.checked})});await refreshAll();showToast("Assignment updated");}catch(error){showError(error);}});
document.getElementById("assignment-list").addEventListener("click",async event=>{const edit=event.target.closest("[data-assignment-edit]"),button=event.target.closest("[data-assignment-delete]");if(edit){const item=assignments.find(a=>a.id===Number(edit.dataset.assignmentEdit));if(!item)return;editingAssignmentId=item.id;const form=document.getElementById("assignment-form");form.elements.title.value=item.title;form.elements.dueDate.value=item.dueDate||"";form.elements.description.value=item.description||"";document.querySelector("#assignment-dialog h2").textContent="Edit assignment";document.getElementById("assignment-dialog").showModal();}else if(button&&confirm("Delete this assignment?"))try{await api(`/assignments/${button.dataset.assignmentDelete}`,{method:"DELETE"});await refreshAll();showToast("Assignment deleted");}catch(error){showError(error);}});
document.getElementById("report-student").addEventListener("change",async event=>{if(!event.target.value)return;try{const r=await api(`/reports/${event.target.value}`);document.getElementById("student-report-output").innerHTML=`<article class="report-card"><span class="report-icon report-marks">▥</span><p class="eyebrow">ACADEMIC</p><h2>Marks report</h2><p>${escapeHtml(r.marksReport)}</p></article><article class="report-card"><span class="report-icon report-details">♙</span><p class="eyebrow">PROFILE</p><h2>Student details</h2><p>${escapeHtml(r.detailsReport)}</p></article><article class="report-card"><span class="report-icon report-attendance">◷</span><p class="eyebrow">ENGAGEMENT</p><h2>Attendance report</h2><p>${escapeHtml(r.attendanceReport)}</p></article>`;}catch(error){showError(error);}});
document.getElementById("start-math-button").addEventListener("click",async event=>{const button=event.currentTarget;button.disabled=true;try{const result=await api("/math/start",{method:"POST",body:"{}"});document.getElementById("math-status").textContent=result.message;}catch(error){document.getElementById("math-status").textContent=error.message;}finally{window.setTimeout(()=>button.disabled=false,10000);}});
document.addEventListener("click",event=>{if(event.target.closest("[data-close-dialog]"))closeDialogs();});
refreshAll();
