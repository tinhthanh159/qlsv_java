<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<jsp:include page="../common/header.jsp" />

<div class="row">
    <!-- Left Column: Info & QR -->
    <div class="col-md-4 mb-4">
        <div class="card shadow-sm h-100">
            <div class="card-header bg-white border-bottom py-3">
                 <h5 class="mb-0 fw-bold">Thông tin buổi học</h5>
            </div>
            <div class="card-body">
                <p><strong>Lớp:</strong> ${courseClass.courseName}</p>
                 <p><strong>Thời gian:</strong> ${session.startTime} - ${session.endTime}</p>
                 <p><strong>Ngày:</strong> ${session.sessionDate}</p>
                <p><strong>Trạng thái:</strong> <span class="badge bg-success">Open</span></p>
                
                <hr>
                
                <div id="qr-section">
                    <c:choose>
                        <c:when test="${session.status == 'open'}">
                            <h5 class="fw-bold mb-3">QR Code điểm danh</h5>
                            <div class="d-flex justify-content-center mb-3">
                                 <div id="qrcode"></div>
                            </div>
                            <div class="text-center text-muted small">
                                Quét mã để điểm danh
                            </div>
                             <div class="text-center mt-3">
                                 <a href="${pageContext.request.contextPath}/attendance/student-check?session_id=${session.id}" target="_blank" class="btn btn-outline-primary btn-sm"><i class="fas fa-external-link-alt me-1"></i> Link điểm danh (Test)</a>
                            </div>
                        </c:when>
                        <c:otherwise>
                            <div class="alert alert-secondary text-center mt-3">
                                <i class="fas fa-lock me-2"></i>Điểm danh đã đóng
                            </div>
                        </c:otherwise>
                    </c:choose>
                </div>
            </div>
        </div>
    </div>

    <!-- Right Column: Student List -->
    <div class="col-md-8">
        <div class="card shadow-sm">
            <div class="card-header bg-white border-bottom py-3">
                 <h5 class="mb-0 fw-bold">Danh sách sinh viên</h5>
            </div>
            <div class="card-body p-0">
                <form action="${pageContext.request.contextPath}/attendance/save-check" method="post">
                    <input type="hidden" name="session_id" value="${session.id}">
                    <input type="hidden" name="class_id" value="${courseClass.id}">

                    <div class="table-responsive">
                        <table class="table table-hover align-middle mb-0">
                            <thead class="bg-light">
                                <tr>
                                    <th class="ps-4">Mã SV</th>
                                    <th>Họ tên</th>
                                    <th>Trạng thái</th>
                                </tr>
                            </thead>
                            <tbody>
                                <c:forEach var="s" items="${students}">
                                    <tr>
                                        <td class="ps-4 fw-bold text-muted">${s.studentCode}</td>
                                        <td>${s.studentName}</td>
                                        <td>
                                            <div class="attendance-radio-group">
                                                <!-- Present -->
                                                <input type="radio" id="p_${s.studentId}" name="status_${s.studentId}" value="present" ${statusMap[s.studentId] == 'present' ? 'checked' : ''} required>
                                                <label for="p_${s.studentId}">Có mặt</label>
                                                
                                                <!-- Late -->
                                                <input type="radio" id="l_${s.studentId}" name="status_${s.studentId}" value="late" ${statusMap[s.studentId] == 'late' ? 'checked' : ''}>
                                                <label for="l_${s.studentId}">Muộn</label>
                                                
                                                <!-- Excused -->
                                                <input type="radio" id="e_${s.studentId}" name="status_${s.studentId}" value="excused" ${statusMap[s.studentId] == 'excused' ? 'checked' : ''}>
                                                <label for="e_${s.studentId}">Có phép</label>
                                                
                                                <!-- Absent -->
                                                <input type="radio" id="a_${s.studentId}" name="status_${s.studentId}" value="absent" ${statusMap[s.studentId] == 'absent' ? 'checked' : ''}>
                                                <label for="a_${s.studentId}">Vắng</label>
                                            </div>
                                        </td>
                                    </tr>
                                </c:forEach>
                            </tbody>
                        </table>
                    </div>
                    
                    <div class="p-3 border-top bg-light d-flex justify-content-between">
                        <a href="${pageContext.request.contextPath}/attendance?class_id=${courseClass.id}" class="btn btn-secondary">Quay lại</a>
                        <button type="submit" class="btn btn-primary px-4">Lưu điểm danh</button>
                    </div>
                </form>
            </div>
        </div>
    </div>
</div>

<!-- QR Code Library -->
<script src="https://cdnjs.cloudflare.com/ajax/libs/qrcodejs/1.0.0/qrcode.min.js"></script>
<script>
    <c:if test="${session.status == 'open'}">
    // Generate QR Code
    var qrcode = new QRCode(document.getElementById("qrcode"), {
        text: "${pageContext.request.scheme}://${pageContext.request.serverName}:${pageContext.request.serverPort}${pageContext.request.contextPath}/attendance/student-check?session_id=${session.id}",
        width: 180,
        height: 180,
        colorDark : "#000000",
        colorLight : "#ffffff",
        correctLevel : QRCode.CorrectLevel.H
    });
    </c:if>
</script>

<jsp:include page="../common/footer.jsp" />

<script>
    document.addEventListener("DOMContentLoaded", function() {
        const sessionId = ${session.id};
        const statusBadge = document.querySelector('.badge');
        
        function updateAttendance() {
            // Add timestamp to prevent caching
            fetch('${pageContext.request.contextPath}/attendance/api/get-check?session_id=' + sessionId + '&t=' + new Date().getTime())
                .then(response => response.json())
                .then(data => {
                    // Update Session Status
                    if (data.sessionStatus === 'closed') {
                        statusBadge.className = 'badge bg-secondary';
                        statusBadge.textContent = 'Closed';
                        
                        const qrSection = document.getElementById('qr-section');
                        // Dynamically hide QR if it's still showing
                        if (qrSection && !qrSection.querySelector('.alert-secondary')) {
                             qrSection.innerHTML = '<div class="alert alert-secondary text-center mt-3"><i class="fas fa-lock me-2"></i>Điểm danh đã đóng</div>';
                        }
                    }
                    
                    // Update Student Statuses
                    data.attendances.forEach(att => {
                        const studentId = att.studentId;
                        const status = att.status;
                        const radio = document.querySelector('input[name="status_' + studentId + '"][value="' + status + '"]');
                        if (radio) {
                            radio.checked = true;
                            // Visual feedback (highlight row)
                            const row = radio.closest('tr');
                            if(status === 'present') {
                                row.classList.add('table-success'); 
                            }
                        }
                    });
                })
                .catch(error => console.error('Error fetching attendance:', error));
        }

        // Poll every 3 seconds
        setInterval(updateAttendance, 3000);
    });
</script>
