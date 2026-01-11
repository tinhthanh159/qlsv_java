<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<jsp:include page="../common/header.jsp" />

<div class="d-flex justify-content-between align-items-center mb-4">
    <a href="${pageContext.request.contextPath}/course-classes" class="btn btn-secondary"><i class="fas fa-arrow-left me-2"></i> Quay lại danh sách lớp</a>
    <div>
        <a href="${pageContext.request.contextPath}/grades/export?class_id=${courseClass.id}" class="btn btn-success me-2"><i class="fas fa-file-excel me-2"></i> Xuất Excel</a>
        
        <button class="btn btn-primary" onclick="document.getElementById('importFile').click()"><i class="fas fa-file-import me-2"></i> Nhập Excel</button>
        
        <form id="importForm" action="${pageContext.request.contextPath}/grades/import" method="post" enctype="multipart/form-data" style="display:none;">
            <input type="hidden" name="class_id" value="${courseClass.id}">
            <input type="file" id="importFile" name="file" accept=".xlsx, .xls" onchange="document.getElementById('importForm').submit()">
        </form>
    </div>
</div>

<div class="card shadow-sm">
    <div class="card-body p-0">
        <form action="${pageContext.request.contextPath}/grades/save" method="post">
            <input type="hidden" name="class_id" value="${courseClass.id}">

            <div class="table-responsive">
                <table class="table table-bordered table-hover align-middle mb-0" id="gradeTable">
                    <thead class="bg-light text-uppercase small fw-bold">
                        <tr>
                            <th>Mã SV</th>
                            <th>Họ Tên</th>
                            <th style="width: 120px;">Điểm Chuyên Cần (10%)</th>
                            <th style="width: 120px;">Điểm Giữa Kỳ (30%)</th>
                            <th style="width: 120px;">Điểm Cuối Kỳ (60%)</th>
                            <th>Tổng Kết</th>
                            <th>GPA (4.0)</th>
                            <th>Điểm Chữ</th>
                            <th>Trạng Thái</th>
                            <th>Hành Động</th>
                        </tr>
                    </thead>
                    <tbody>
                    <tbody>
                        <c:forEach var="s" items="${students}">
                            <c:set var="sid" value="${s.studentId.toString()}" />
                            <tr data-student-id="${s.studentId}">
                                <td class="fw-bold text-muted">${s.studentCode}</td>
                                <td>${s.studentName}</td>
                                <td>
                                    <input type="number" step="0.1" min="0" max="10" 
                                           class="form-control" 
                                           name="score_attendance_${s.studentId}" 
                                           value="${scoreMap[sid].attendanceScore}" oninput="calculateRow(this)">
                                </td>
                                <td>
                                    <input type="number" step="0.1" min="0" max="10" 
                                           class="form-control" 
                                           name="score_midterm_${s.studentId}" 
                                           value="${scoreMap[sid].midtermScore}" oninput="calculateRow(this)">
                                </td>
                                <td>
                                    <input type="number" step="0.1" min="0" max="10" 
                                           class="form-control" 
                                           name="score_finalScore_${s.studentId}" 
                                           value="${scoreMap[sid].finalScore}" oninput="calculateRow(this)">
                                </td>
                                <td class="fw-bold total-score">${scoreMap[sid].totalScore}</td>
                                <td class="gpa-score">${scoreMap[sid].gpa}</td>
                                <td class="letter-grade">${scoreMap[sid].letterGrade}</td>
                                <td class="status-badge">
                                    <c:choose>
                                        <c:when test="${scoreMap[sid].status == 'Đạt'}">
                                            <span class="badge bg-success">Đạt</span>
                                        </c:when>
                                        <c:when test="${scoreMap[sid].status == 'Trượt'}">
                                            <span class="badge bg-danger">Trượt</span>
                                        </c:when>
                                        <c:otherwise>
                                            <!-- JS will populate if status is missing -->
                                        </c:otherwise>
                                    </c:choose>
                                </td>
                                <td class="action-cell">
                                    <!-- Email button will be injected by JS -->
                                </td>
                            </tr>
                        </c:forEach>
                    </tbody>
                </table>
            </div>
            
            <div class="p-3">
                <button type="submit" class="btn btn-primary px-4">Lưu bảng điểm</button>
            </div>
        </form>
    </div>
</div>

<script>
    document.addEventListener("DOMContentLoaded", function() {
        console.log("Initializing grade table calculations...");
        // Initial calculation for all rows
        document.querySelectorAll("#gradeTable tbody tr").forEach(row => {
            calculateRow(row.querySelector("input"));
        });
    });

    function calculateRow(input) {
        if (!input) return;
        const row = input.closest("tr");
        
        const att = parseFloat(row.querySelector("input[name^='score_attendance']").value) || 0;
        const mid = parseFloat(row.querySelector("input[name^='score_midterm']").value) || 0;
        const fin = parseFloat(row.querySelector("input[name^='score_finalScore']").value) || 0;
        
        // Weights: 10% - 30% - 60%
        const total = (att * 0.1) + (mid * 0.3) + (fin * 0.6);
        const totalFixed = total.toFixed(1);
        
        row.querySelector(".total-score").innerText = totalFixed;
        
        // GPA (4.0 Scale) & Letter Mapping
        let gpa = 0.0;
        let letter = "F";
        let status = "Trượt";
        let statusClass = "bg-danger";

        if (total >= 9.0) { gpa = 4.0; letter = "A+"; status = "Đạt"; statusClass = "bg-success"; }
        else if (total >= 8.5) { gpa = 4.0; letter = "A"; status = "Đạt"; statusClass = "bg-success"; }
        else if (total >= 8.0) { gpa = 3.5; letter = "B+"; status = "Đạt"; statusClass = "bg-success"; }
        else if (total >= 7.0) { gpa = 3.0; letter = "B"; status = "Đạt"; statusClass = "bg-success"; }
        else if (total >= 6.5) { gpa = 2.5; letter = "C+"; status = "Đạt"; statusClass = "bg-success"; }
        else if (total >= 5.5) { gpa = 2.0; letter = "C"; status = "Đạt"; statusClass = "bg-success"; }
        else if (total >= 5.0) { gpa = 1.5; letter = "D+"; status = "Đạt"; statusClass = "bg-success"; }
        else if (total >= 4.0) { gpa = 1.0; letter = "D"; status = "Đạt"; statusClass = "bg-success"; }
        else { gpa = 0.0; letter = "F"; status = "Trượt"; statusClass = "bg-danger op-50"; }
        
        row.querySelector(".gpa-score").innerText = gpa.toFixed(1);
        row.querySelector(".letter-grade").innerText = letter;
        // Direct cell access (Index 8 is Status column)
        const statusCell = row.cells[8];
        console.log("Setting status for row:", status, "into cell", statusCell);
        
        // Use inline styles to guarantee visibility even if Bootstrap fails
        let color = (status === "Đạt") ? "#198754" : "#dc3545"; // Success/Danger colors
        statusCell.innerHTML = `<span class="badge" style="background-color: \${color}; color: white; padding: 0.5em 0.7em;">\${status}</span>`;
        
        // Email Action Logic (GPA < 2.0)
        const actionCell = row.querySelector(".action-cell");
        if (gpa < 2.0) {
            actionCell.innerHTML = `<button type="button" class="btn btn-warning btn-sm text-white" onclick="sendWarningMail(this)" title="Gửi email cảnh báo"><i class="fas fa-envelope"></i></button>`;
        } else {
            actionCell.innerHTML = "";
        }
    }

    function sendWarningMail(btn) {
        const row = btn.closest("tr");
        const studentId = row.dataset.studentId;
        const studentName = row.cells[1].innerText.trim();
        
        console.log("Send email clicked for:", studentId, studentName);
        
        if(!confirm("Gửi email cảnh báo học vụ cho sinh viên " + studentName + "?")) return;
        
        // Disable button to prevent double click
        const originalContent = btn.innerHTML;
        btn.innerHTML = '<i class="fas fa-spinner fa-spin"></i>';
        btn.disabled = true;

        const classId = "${courseClass.id}";
        console.log("Sending request to API...");
        
        fetch("${pageContext.request.contextPath}/api/send-email", {
            method: "POST",
            headers: {
                "Content-Type": "application/x-www-form-urlencoded",
            },
            body: "student_id=" + studentId + "&class_id=" + classId
        })
        .then(response => {
            console.log("API response status:", response.status);
            if (response.ok) {
                alert("Đã gửi email thành công cho " + studentName);
            } else {
                return response.text().then(text => { throw new Error(text) });
            }
        })
        .catch(error => {
            console.error("Email error:", error);
            alert("Lỗi khi gửi email: " + error.message);
        })
        .finally(() => {
            btn.innerHTML = originalContent;
            btn.disabled = false;
        });
    }
</script>

<style>
    .total-score { font-weight: bold; color: #2d3748; }
    .gpa-score { font-family: monospace; font-size: 1.1em; }
    .table input.form-control { min-width: 80px; }
</style>

<jsp:include page="../common/footer.jsp" />
