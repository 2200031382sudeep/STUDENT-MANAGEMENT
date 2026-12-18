const token = () => localStorage.getItem("sms_token");
const headers = () => ({ "Authorization": `Bearer ${token()}`, "Content-Type": "application/json" });
const showToast = (message) => { const toast = document.querySelector("#toast"); toast.textContent = message; toast.classList.remove("d-none"); setTimeout(() => toast.classList.add("d-none"), 3000); };

async function api(path, options = {}) {
  const response = await fetch(path, { ...options, headers: { ...headers(), ...(options.headers || {}) } });
  if (response.status === 204) return null;
  const data = await response.json();
  if (!response.ok) throw new Error(data.detail || "Request failed");
  return data;
}

document.querySelector("#login-form").addEventListener("submit", async (event) => {
  event.preventEvent?.();
  event.preventDefault();
  const error = document.querySelector("#login-error");
  error.classList.add("d-none");
  try {
    const data = await fetch("/api/auth/login", { method:"POST", headers:{ "Content-Type":"application/json" }, body:JSON.stringify({ username:document.querySelector("#username").value, password:document.querySelector("#password").value }) }).then(r => r.json());
    if (!data.access_token) throw new Error(data.detail || "Invalid credentials");
    localStorage.setItem("sms_token", data.access_token);
    localStorage.setItem("sms_role", data.role);
    document.querySelector("#login-view").classList.add("d-none");
    document.querySelector("#app-view").classList.remove("d-none");
    await initialize();
  } catch (err) { error.textContent = err.message; error.classList.remove("d-none"); }
});

document.querySelector("#logout").addEventListener("click", () => { localStorage.clear(); location.reload(); });

document.querySelectorAll(".side-nav button").forEach((button) => button.addEventListener("click", () => {
  document.querySelectorAll(".side-nav button").forEach(b => b.classList.remove("active"));
  button.classList.add("active");
  document.querySelectorAll(".section-view").forEach(section => section.classList.add("d-none"));
  document.querySelector(`#${button.dataset.section}-section`).classList.remove("d-none");
  document.querySelector("#page-title").textContent = button.textContent;
}));

async function initialize() {
  const me = await api("/api/auth/me");
  document.querySelector("#user-role").textContent = me.role;
  document.querySelector("#user-name").textContent = me.username;
  await loadOverview();
  if (["ADMIN", "HOD"].includes(me.role)) await loadStudents();
  else document.querySelector("#students-section").remove();
  await loadCourses();
  await loadAttendance();
  await loadMarks();
}

async function loadOverview() {
  const dashboard = await api("/api/dashboard");
  const metrics = [
    ["Students", dashboard.students],
    ["Teachers", dashboard.teachers],
    ["Departments", dashboard.departments],
    ["Courses", dashboard.courses],
  ];
  document.querySelector("#metrics").innerHTML = metrics.map(([label,value]) => `<article class="metric"><span>${label}</span><strong>${value}</strong></article>`).join("");
  const performance = await api("/api/reports/performance");
  const chart = document.querySelector("#performance-chart");
  chart.innerHTML = performance.course_performance.map(row => {
    const height = Math.max(8, Math.min(200, row.average * 2));
    return `<div class="bar" style="height:${height}px"><label>${row.course}</label></div>`;
  }).join("") || "<p class='text-secondary'>No mark records yet.</p>";
  document.querySelector("#attendance-summary").innerHTML = performance.attendance.map(row => `<div class="summary-row"><span>${row.status}</span><strong>${row.count}</strong></div>`).join("") || "<p class='text-secondary'>No attendance records yet.</p>";
}

async function loadStudents() {
  const data = await api("/api/students?size=100");
  document.querySelector("#student-table").innerHTML = data.items.map(student => `<tr><td>${student.id}</td><td><strong>${student.first_name} ${student.last_name}</strong></td><td>${student.enrollment_number}</td><td>${student.department_id}</td><td>${student.email}</td></tr>`).join("") || `<tr><td colspan="5" class="text-center text-secondary py-4">No students found</td></tr>`;
}

async function loadCourses() {
  const data = await api("/api/courses?size=100");
  document.querySelector("#course-grid").innerHTML = data.items.map(course => `<article class="course-card"><span>${course.code} • ${course.credits} credits</span><h4>${course.name}</h4><small class="text-secondary">Capacity ${course.capacity}</small></article>`).join("") || "<p class='text-secondary'>No courses found</p>";
}

async function loadAttendance() {
  const data = await api("/api/attendance");
  document.querySelector("#attendance-table").innerHTML = `<div class="table-responsive"><table class="table"><thead><tr><th>Student</th><th>Course</th><th>Date</th><th>Status</th></tr></thead><tbody>${data.map(row => `<tr><td>${row.student_id}</td><td>${row.course_id}</td><td>${row.attendance_date}</td><td>${row.status}</td></tr>`).join("") || `<tr><td colspan="4" class="text-center text-secondary py-4">No attendance records</td></tr>`}</tbody></table></div>`;
}

async function loadMarks() {
  const data = await api("/api/marks");
  document.querySelector("#marks-table").innerHTML = `<div class="table-responsive"><table class="table"><thead><tr><th>Student</th><th>Course</th><th>Internal</th><th>Final</th><th>Total</th></tr></thead><tbody>${data.map(row => `<tr><td>${row.student_id}</td><td>${row.course_id}</td><td>${row.internal_marks}</td><td>${row.final_marks}</td><td><strong>${row.internal_marks + row.final_marks}</strong></td></tr>`).join("") || `<tr><td colspan="5" class="text-center text-secondary py-4">No marks records</td></tr>`}</tbody></table></div>`;
}

document.querySelector("#student-search").addEventListener("input", async (event) => {
  const data = await api(`/api/students?size=100&search=${encodeURIComponent(event.target.value)}`);
  document.querySelector("#student-table").innerHTML = data.items.map(student => `<tr><td>${student.id}</td><td><strong>${student.first_name} ${student.last_name}</strong></td><td>${student.enrollment_number}</td><td>${student.department_id}</td><td>${student.email}</td></tr>`).join("") || `<tr><td colspan="5" class="text-center text-secondary py-4">No students found</td></tr>`;
});

if (token()) {
  document.querySelector("#login-view").classList.add("d-none");
  document.querySelector("#app-view").classList.remove("d-none");
  initialize().catch(() => { localStorage.clear(); location.reload(); });
}
