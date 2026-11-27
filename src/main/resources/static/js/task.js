
// Backend API URL
const API_URL = "/api/tasks";

let taskModal;
let deleteModal;
let deleteTaskId = null;
let searchTimer;
let alertTimer;
let latestRequest = 0;

// Initialize Application
document.addEventListener("DOMContentLoaded", function () {

    taskModal = new bootstrap.Modal(
        document.getElementById("taskModal")
    );

    deleteModal = new bootstrap.Modal(
        document.getElementById("deleteModal")
    );

    loadTasks();

    document.getElementById("taskForm")
        .addEventListener("submit", saveTask);

    document.getElementById("searchTitle")
        .addEventListener("input", function () {
            clearTimeout(searchTimer);
            searchTimer = setTimeout(loadTasks, 300);
        });

    document.getElementById("filterStatus")
        .addEventListener("change", loadTasks);

    document.getElementById("filterPriority")
        .addEventListener("change", loadTasks);

    document.getElementById("confirmDeleteButton")
        .addEventListener("click", deleteTask);
});


// Common API Request Function
async function apiRequest(url, options = {}) {

    const response = await fetch(url, options);

    const data = await response.json().catch(() => null);

    if (!response.ok) {
        throw new Error(
            data?.message || "Something went wrong."
        );
    }

    return data;
}


// Load Tasks and Apply Filters
async function loadTasks() {

    const requestId = ++latestRequest;

    const title = document.getElementById("searchTitle")
        .value.trim();

    const status = document.getElementById("filterStatus")
        .value;

    const priority = document.getElementById("filterPriority")
        .value;

    const params = new URLSearchParams();

    if (title) {
        params.append("title", title);
    }

    if (status) {
        params.append("status", status);
    }

    if (priority) {
        params.append("priority", priority);
    }

    const query = params.toString();

    try {

        const allTasks = await apiRequest(API_URL);

        const tasks = query
            ? await apiRequest(`${API_URL}/filter?${query}`)
            : allTasks;

        // Ignore outdated search responses
        if (requestId !== latestRequest) {
            return;
        }

        displayTasks(tasks);
        updateDashboard(allTasks);

    } catch (error) {

        if (requestId !== latestRequest) {
            return;
        }

        showAlert(error.message, "danger");

        document.getElementById("taskTableBody").innerHTML = `
            <tr>
                <td colspan="7" class="text-center text-danger py-4">
                    Unable to load tasks.
                </td>
            </tr>
        `;
    }
}


// Display Tasks in Table
function displayTasks(tasks) {

    const tableBody = document.getElementById("taskTableBody");

    tableBody.innerHTML = "";

    if (tasks.length === 0) {

        tableBody.innerHTML = `
            <tr>
                <td colspan="7" class="text-center text-muted py-5">
                    <i class="bi bi-inbox fs-2"></i>
                    <p class="mt-2 mb-0">No tasks found.</p>
                </td>
            </tr>
        `;

        return;
    }

    tasks.forEach(task => {

        const row = document.createElement("tr");

        const statusClass = {
            PENDING: "status-pending",
            IN_PROGRESS: "status-in-progress",
            COMPLETED: "status-completed"
        }[task.status] || "";

        const priorityClass = {
            HIGH: "priority-high",
            MEDIUM: "priority-medium",
            LOW: "priority-low"
        }[task.priority] || "";

        row.innerHTML = `
            <td>${escapeHtml(task.taskId)}</td>

            <td class="task-title">
                ${escapeHtml(task.title)}
            </td>

            <td class="task-description">
                ${escapeHtml(task.description || "-")}
            </td>

            <td>
                <span class="status-badge ${statusClass}">
                    ${escapeHtml(formatStatus(task.status))}
                </span>
            </td>

            <td>
                <span class="priority-badge ${priorityClass}">
                    ${escapeHtml(task.priority)}
                </span>
            </td>

            <td>${escapeHtml(task.dueDate || "-")}</td>

            <td>
                <div class="action-buttons">

                    <button class="btn btn-sm btn-outline-primary edit-btn"
                            title="Edit Task"
                            aria-label="Edit Task">
                        <i class="bi bi-pencil-square"></i>
                    </button>

                    <button class="btn btn-sm btn-outline-danger delete-btn"
                            title="Delete Task"
                            aria-label="Delete Task">
                        <i class="bi bi-trash"></i>
                    </button>

                </div>
            </td>
        `;

        row.querySelector(".edit-btn")
            .addEventListener("click", () => editTask(task.taskId));

        row.querySelector(".delete-btn")
            .addEventListener("click", () => openDeleteModal(task.taskId));

        tableBody.appendChild(row);
    });
}


// Update Dashboard Counts
function updateDashboard(tasks) {

    document.getElementById("totalTasks").textContent =
        tasks.length;

    document.getElementById("pendingTasks").textContent =
        tasks.filter(task => task.status === "PENDING").length;

    document.getElementById("progressTasks").textContent =
        tasks.filter(task => task.status === "IN_PROGRESS").length;

    document.getElementById("completedTasks").textContent =
        tasks.filter(task => task.status === "COMPLETED").length;
}


// Open Add Task Modal
function openAddModal() {

    document.getElementById("taskForm").reset();

    document.getElementById("taskId").value = "";

    document.getElementById("modalTitle").textContent =
        "Add New Task";

    document.getElementById("saveButton").textContent =
        "Save Task";

    document.getElementById("status").value = "PENDING";

    document.getElementById("priority").value = "MEDIUM";

    clearFormError();

    taskModal.show();
}


// Add or Update Task
async function saveTask(event) {

    event.preventDefault();

    clearFormError();

    const taskId = document.getElementById("taskId").value;

    const task = {

        title: document.getElementById("title").value.trim(),

        description: document.getElementById("description")
            .value.trim(),

        status: document.getElementById("status").value,

        priority: document.getElementById("priority").value,

        dueDate: document.getElementById("dueDate").value || null
    };

    // Frontend Validation
    if (!task.title) {
        showFormError("Task title is required.");
        return;
    }

    if (task.title.length > 150) {
        showFormError("Title cannot exceed 150 characters.");
        return;
    }

    const isUpdate = Boolean(taskId);

    const url = isUpdate
        ? `${API_URL}/${taskId}`
        : API_URL;

    const method = isUpdate ? "PUT" : "POST";

    const saveButton = document.getElementById("saveButton");

    saveButton.disabled = true;

    try {

        const data = await apiRequest(url, {

            method: method,

            headers: {
                "Content-Type": "application/json"
            },

            body: JSON.stringify(task)
        });

        taskModal.hide();

        showAlert(data.message, "success");

        await loadTasks();

    } catch (error) {

        showFormError(error.message);

    } finally {

        saveButton.disabled = false;
    }
}


// Get Task By ID and Open Edit Modal
async function editTask(taskId) {

    try {

        const task = await apiRequest(`${API_URL}/${taskId}`);

        document.getElementById("taskForm").reset();

        clearFormError();

        document.getElementById("taskId").value = task.taskId;

        document.getElementById("title").value = task.title;

        document.getElementById("description").value =
            task.description || "";

        document.getElementById("status").value = task.status;

        document.getElementById("priority").value = task.priority;

        document.getElementById("dueDate").value =
            task.dueDate || "";

        document.getElementById("modalTitle").textContent =
            "Edit Task";

        document.getElementById("saveButton").textContent =
            "Update Task";

        taskModal.show();

    } catch (error) {

        showAlert(error.message, "danger");
    }
}


// Open Delete Confirmation Modal
function openDeleteModal(taskId) {

    deleteTaskId = taskId;

    deleteModal.show();
}


// Delete Task
async function deleteTask() {

    if (deleteTaskId === null) {
        return;
    }

    const deleteButton =
        document.getElementById("confirmDeleteButton");

    deleteButton.disabled = true;

    try {

        const data = await apiRequest(
            `${API_URL}/${deleteTaskId}`,
            {
                method: "DELETE"
            }
        );

        deleteModal.hide();

        deleteTaskId = null;

        showAlert(data.message, "success");

        await loadTasks();

    } catch (error) {

        deleteModal.hide();

        showAlert(error.message, "danger");

    } finally {

        deleteButton.disabled = false;
    }
}


// Reset Search and Filters
function resetFilters() {

    clearTimeout(searchTimer);

    document.getElementById("searchTitle").value = "";

    document.getElementById("filterStatus").value = "";

    document.getElementById("filterPriority").value = "";

    loadTasks();
}


// Display Success or Error Message
function showAlert(message, type) {

    const alertBox = document.getElementById("alertMessage");

    clearTimeout(alertTimer);

    alertBox.innerHTML = `
        <div class="alert alert-${type} alert-dismissible fade show">
            ${escapeHtml(message)}
            <button type="button"
                    class="btn-close"
                    data-bs-dismiss="alert"
                    aria-label="Close">
            </button>
        </div>
    `;

    alertTimer = setTimeout(() => {
        alertBox.innerHTML = "";
    }, 4000);
}


// Display Form Validation Error
function showFormError(message) {

    const errorBox = document.getElementById("formError");

    errorBox.textContent = message;

    errorBox.classList.remove("d-none");
}


// Clear Form Validation Error
function clearFormError() {

    const errorBox = document.getElementById("formError");

    errorBox.textContent = "";

    errorBox.classList.add("d-none");
}


// Format Status
function formatStatus(status) {

    const labels = {
        PENDING: "Pending",
        IN_PROGRESS: "In Progress",
        COMPLETED: "Completed"
    };

    return labels[status] || status || "-";
}


// Prevent HTML Injection / XSS
function escapeHtml(value) {

    return String(value ?? "")
        .replace(/&/g, "&amp;")
        .replace(/</g, "&lt;")
        .replace(/>/g, "&gt;")
        .replace(/"/g, "&quot;")
        .replace(/'/g, "&#39;");
}
