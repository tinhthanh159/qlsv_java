<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt" %>
<jsp:include page="header.jsp" />

<!-- DEBUG SECTION (Hidden in Production) -->
<%-- 
<div class="alert alert-warning">
    Debug Info: <br>
    User ID: ${sessionScope.user.id} <br>
    Email: ${sessionScope.user.email} <br>
    Role: ${sessionScope.user.role} <br>
    Student Found: ${not empty studentById} <br>
    Student Name: ${studentById.fullName} <br>
    Fallback used? Check console/logs.
</div>
--%>

<div class="animate-fade-in">

<c:choose>
    <c:when test="${sessionScope.user.role == 'student'}">
        <!-- STUDENT DASHBOARD (Based on User's Design) -->
        
        <!-- Welcome Section -->
        <div class="welcome-section mb-4 p-4 text-white rounded shadow-sm" style="background: linear-gradient(135deg, #6610f2 0%, #6f42c1 100%);">
            <div class="row align-items-center">
                <div class="col-md-8">
                    <h2 class="fw-bold">Xin chào, ${studentById.fullName}!</h2>
                    <p class="mb-0 fs-5">Mã SV: <strong>${studentById.studentCode}</strong> | Lớp: ${studentById.className}</p>
                </div>
                <div class="col-md-4 text-end d-none d-md-block">
                    <i class="fas fa-user-graduate fa-4x" style="opacity: 0.3;"></i>
                </div>
            </div>
        </div>

        <div class="row">
            <div class="col-md-8">
                <!-- Schedule Card -->
                <div id="schedule" class="card mb-4 shadow-sm">
                    <div class="card-header bg-white py-3">
                        <h5 class="mb-0 fw-bold text-primary"><i class="fas fa-calendar-day me-2"></i> Lịch học hôm nay</h5>
                    </div>
                    <div class="card-body p-0">
                        <c:choose>
                            <c:when test="${not empty todayClasses}">
                                <div class="table-responsive">
                                    <table class="table table-hover mb-0 align-middle">
                                        <thead class="bg-light text-secondary small text-uppercase">
                                            <tr>
                                                <th class="ps-4">Tiết</th>
                                                <th>Học phần</th>
                                                <th>Giảng viên</th>
                                                <th class="pe-4">Phòng</th>
                                            </tr>
                                        </thead>
                                        <tbody>
                                            <c:forEach var="clazz" items="${todayClasses}">
                                                <tr>
                                                    <td class="ps-4"><span class="badge bg-primary px-3 py-2 rounded-3">${clazz.periodFrom} - ${clazz.periodTo}</span></td>
                                                    <td>
                                                        <strong class="text-dark">${clazz.courseName}</strong><br>
                                                        <small class="text-muted">${clazz.courseCode}</small>
                                                    </td>
                                                    <td>${clazz.lecturerName}</td>
                                                    <td class="pe-4 fw-bold text-secondary">${clazz.classroom}</td>
                                                </tr>
                                            </c:forEach>
                                        </tbody>
                                    </table>
                                </div>
                            </c:when>
                            <c:otherwise>
                                <div class="text-center py-5">
                                    <i class="fas fa-mug-hot fa-3x text-muted mb-3 opacity-50"></i>
                                    <p class="text-muted mb-0">Hôm nay không có lịch học. Thư giãn nhé!</p>
                                </div>
                            </c:otherwise>
                        </c:choose>
                    </div>
                </div>

                <!-- Enrolled Classes Card -->
                <div id="enrolled-classes" class="card shadow-sm">
                    <div class="card-header bg-white py-3">
                        <h5 class="mb-0 fw-bold text-primary"><i class="fas fa-book me-2"></i> Các lớp đang học</h5>
                    </div>
                    <div class="card-body p-0">
                        <div class="table-responsive">
                            <table class="table table-hover mb-0 align-middle">
                                <thead class="bg-light text-secondary small text-uppercase">
                                    <tr>
                                        <th class="ps-4">Mã HP</th>
                                        <th>Tên học phần</th>
                                        <th>Giảng viên</th>
                                        <th class="pe-4">Lịch học</th>
                                    </tr>
                                </thead>
                                <tbody>
                                    <c:forEach var="c" items="${myClasses}">
                                        <tr>
                                            <td class="ps-4 fw-bold text-secondary">${c.courseCode}</td>
                                            <td class="fw-bold">${c.courseName}</td>
                                            <td>${c.lecturerName}</td>
                                            <td class="pe-4 small text-muted">${c.dayOfWeek}, Tiết ${c.periodFrom}-${c.periodTo}</td>
                                        </tr>
                                    </c:forEach>
                                    <c:if test="${empty myClasses}">
                                         <tr><td colspan="4" class="text-center py-4 text-muted">Bạn chưa đăng ký lớp học nào.</td></tr>
                                    </c:if>
                                </tbody>
                            </table>
                        </div>
                    </div>
                </div>
            </div>

            <div class="col-md-4">
                <!-- Academic Status Card -->
                <div id="academic-results" class="card mb-4 shadow-sm border-0">
                    <div class="card-header bg-info text-white py-3">
                        <h5 class="mb-0"><i class="fas fa-graduation-cap me-2"></i> Kết quả học tập</h5>
                    </div>
                    <div class="card-body text-center py-4 bg-light bg-opacity-10">
                        <div class="mb-3">
                            <!-- Format GPA to 2 decimal places -->
                            <c:set var="gpaColor" value="${cumulativeGpa < 2.0 ? 'text-danger' : 'text-success'}" />
                            <span class="display-3 fw-bold ${gpaColor}">
                                <fmt:formatNumber value="${cumulativeGpa}" type="number" minFractionDigits="2" maxFractionDigits="2"/>
                            </span>
                            <span class="text-muted fs-5">/ 4.0</span>
                        </div>
                        <p class="text-muted mb-0">Điểm trung bình tích lũy (GPA)</p>

                        <c:if test="${cumulativeGpa < 2.0 && cumulativeGpa > 0}">
                            <div class="alert alert-danger mt-4 mb-0 d-inline-block text-start">
                                <i class="fas fa-exclamation-triangle me-1"></i>
                                <strong>Cảnh báo học vụ!</strong><br>
                                GPA dưới 2.0. Vui lòng gặp cố vấn học tập.
                            </div>
                        </c:if>
                    </div>
                </div>

                <!-- Notifications Card -->
                <div id="notifications" class="card mb-4 shadow-sm border-0">
                    <div class="card-header bg-white py-3">
                        <h5 class="mb-0 fw-bold text-primary"><i class="fas fa-bullhorn me-2"></i> Thông báo</h5>
                    </div>
                    <div class="card-body p-0">
                        <c:choose>
                            <c:when test="${empty notifications}">
                                <div class="text-center py-5">
                                    <img src="https://cdni.iconscout.com/illustration/premium/thumb/no-data-found-8867280-7265556.png" 
                                         alt="No Data" style="width: 150px; opacity: 0.7;" class="mb-3">
                                    <p class="text-muted mt-3">Chưa có thông báo mới.</p>
                                </div>
                            </c:when>
                            <c:otherwise>
                                <div class="list-group list-group-flush">
                                    <c:forEach var="n" items="${notifications}">
                                        <div class="list-group-item border-0 px-4 py-3 flex-column align-items-start">
                                            <div class="d-flex w-100 justify-content-between">
                                                <h6 class="mb-1 fw-bold text-dark">${n.title}</h6>
                                                <small class="text-muted" style="white-space: nowrap;">${n.time}</small>
                                            </div>
                                            <div class="mb-2 small text-secondary text-truncate" style="white-space: normal; display: -webkit-box; -webkit-line-clamp: 2; -webkit-box-orient: vertical; overflow: hidden;">
                                                ${n.message}
                                            </div>
                                            <a href="#" class="small text-decoration-none fw-bold">Xem chi tiết <i class="fas fa-arrow-right ms-1"></i></a>
                                            
                                            <div class="mt-2 d-flex align-items-center">
                                                <small class="text-muted">
                                                    <i class="fas fa-user-circle me-1"></i>
                                                    ${n.sender_name}
                                                    <span class="badge bg-light text-dark border ms-1">${n.sender_role}</span>
                                                </small>
                                            </div>
                                        </div>
                                    </c:forEach>
                                </div>
                            </c:otherwise>
                        </c:choose>
                    </div>
                </div>
            </div>
        </div>

    </c:when>
    <c:otherwise>
        <!-- ADMIN/STAFF DASHBOARD -->
        <div class="welcome-banner p-5 mb-5 rounded-3 text-white shadow position-relative overflow-hidden" style="background: linear-gradient(135deg, #4361ee 0%, #3f37c9 100%);">
            <div class="position-relative z-index-1">
                <h1 class="fw-bold display-5">Xin chào, ${sessionScope.user.name != null ? sessionScope.user.name : 'Quản trị viên'}!</h1>
                <p class="lead mb-0 opacity-75">Chào mừng trở lại. Hệ thống đang hoạt động ổn định.</p>
            </div>
            <i class="fas fa-chart-line position-absolute bottom-0 end-0 mb-n4 me-4 opacity-10" style="font-size: 15rem; transform: rotate(-15deg);"></i>
        </div>

        <%-- Statistics Cards --%>
        <div class="row mb-4">
            <div class="col-xl-3 col-md-6 mb-4">
                <div class="card h-100 bg-gradient-primary text-white shadow-sm border-0">
                    <div class="card-body">
                        <div class="d-flex justify-content-between align-items-center mb-3">
                            <div class="text-uppercase small fw-bold opacity-75">Sinh viên</div>
                            <div class="fs-1"><i class="fas fa-user-graduate"></i></div>
                        </div>
                        <h2 class="display-4 fw-bold mb-0">${studentCount}</h2>
                    </div>
                    <div class="card-footer bg-transparent border-0 pt-0">
                        <a href="${pageContext.request.contextPath}/students" class="text-white text-decoration-none small text-uppercase fw-bold opacity-75 hover-opacity-100">
                            Xem chi tiết <i class="fas fa-arrow-right ms-1"></i>
                        </a>
                    </div>
                </div>
            </div>
            <div class="col-xl-3 col-md-6 mb-4">
                <div class="card h-100 bg-gradient-success text-white shadow-sm border-0">
                    <div class="card-body">
                        <div class="d-flex justify-content-between align-items-center mb-3">
                            <div class="text-uppercase small fw-bold opacity-75">Giảng viên</div>
                            <div class="fs-1"><i class="fas fa-chalkboard-teacher"></i></div>
                        </div>
                        <h2 class="display-4 fw-bold mb-0">${lecturerCount}</h2>
                    </div>
                    <div class="card-footer bg-transparent border-0 pt-0">
                        <a href="${pageContext.request.contextPath}/lecturers" class="text-white text-decoration-none small text-uppercase fw-bold opacity-75 hover-opacity-100">
                            Xem chi tiết <i class="fas fa-arrow-right ms-1"></i>
                        </a>
                    </div>
                </div>
            </div>
            <div class="col-xl-3 col-md-6 mb-4">
                <div class="card h-100 bg-gradient-info text-white shadow-sm border-0">
                    <div class="card-body">
                        <div class="d-flex justify-content-between align-items-center mb-3">
                            <div class="text-uppercase small fw-bold opacity-75">Học phần</div>
                            <div class="fs-1"><i class="fas fa-book"></i></div>
                        </div>
                        <h2 class="display-4 fw-bold mb-0">${courseCount}</h2>
                    </div>
                    <div class="card-footer bg-transparent border-0 pt-0">
                        <a href="${pageContext.request.contextPath}/courses" class="text-white text-decoration-none small text-uppercase fw-bold opacity-75 hover-opacity-100">
                            Xem chi tiết <i class="fas fa-arrow-right ms-1"></i>
                        </a>
                    </div>
                </div>
            </div>
            <div class="col-xl-3 col-md-6 mb-4">
                <div class="card h-100 bg-gradient-warning text-white shadow-sm border-0">
                    <div class="card-body">
                        <div class="d-flex justify-content-between align-items-center mb-3">
                            <div class="text-uppercase small fw-bold opacity-75">Lớp học phần</div>
                            <div class="fs-1"><i class="fas fa-layer-group"></i></div>
                        </div>
                        <h2 class="display-4 fw-bold mb-0">${classCount}</h2>
                    </div>
                    <div class="card-footer bg-transparent border-0 pt-0">
                        <a href="${pageContext.request.contextPath}/course-classes" class="text-white text-decoration-none small text-uppercase fw-bold opacity-75 hover-opacity-100">
                            Xem chi tiết <i class="fas fa-arrow-right ms-1"></i>
                        </a>
                    </div>
                </div>
            </div>
        </div>

        <div class="row">
            <%-- Charts Section --%>
            <div class="col-lg-8 mb-4">
                <div class="card h-100 shadow-sm border-0">
                    <div class="card-header bg-white py-3 d-flex justify-content-between align-items-center">
                        <h5 class="mb-0 fw-bold text-primary"><i class="fas fa-chart-pie me-2"></i> Thống kê tổng quan</h5>
                    </div>
                    <div class="card-body">
                        <canvas id="overviewChart" height="120"></canvas>
                    </div>
                </div>
            </div>

            <%-- Quick Actions --%>
            <div class="col-lg-4 mb-4">
                <div class="card h-100 shadow-sm border-0">
                     <div class="card-header bg-white py-3">
                         <h5 class="mb-0 fw-bold text-primary"><i class="fas fa-bolt me-2"></i> Truy cập nhanh</h5>
                    </div>
                    <div class="card-body">
                        <div class="d-grid gap-3">
                            <a href="${pageContext.request.contextPath}/students" class="btn btn-light text-start p-3 shadow-sm transition-hover">
                                <div class="d-flex align-items-center">
                                    <div class="bg-primary bg-opacity-10 p-2 rounded me-3 text-primary">
                                        <i class="fas fa-user-plus fa-lg"></i>
                                    </div>
                                    <div class="fw-bold text-dark">Quản lý Sinh viên</div>
                                </div>
                            </a>
                            <a href="${pageContext.request.contextPath}/course-classes" class="btn btn-light text-start p-3 shadow-sm transition-hover">
                                 <div class="d-flex align-items-center">
                                    <div class="bg-success bg-opacity-10 p-2 rounded me-3 text-success">
                                        <i class="fas fa-chalkboard fa-lg"></i>
                                    </div>
                                    <div class="fw-bold text-dark">Quản lý Lớp học phần</div>
                                </div>
                            </a>
                             <a href="${pageContext.request.contextPath}/courses" class="btn btn-light text-start p-3 shadow-sm transition-hover">
                                 <div class="d-flex align-items-center">
                                    <div class="bg-info bg-opacity-10 p-2 rounded me-3 text-info">
                                        <i class="fas fa-book-open fa-lg"></i>
                                    </div>
                                    <div class="fw-bold text-dark">Quản lý Học phần</div>
                                </div>
                            </a>
                        </div>
                    </div>
                </div>
            </div>
        </div>
        
        <!-- Load Chart.js -->
        <script src="https://cdn.jsdelivr.net/npm/chart.js"></script>
        <script>
            document.addEventListener('DOMContentLoaded', function() {
                var ctx = document.getElementById('overviewChart').getContext('2d');
                var overviewChart = new Chart(ctx, {
                    type: 'bar',
                    data: {
                        labels: ['Sinh viên', 'Giảng viên', 'Học phần', 'Lớp HP'],
                        datasets: [{
                            label: 'Số lượng',
                            data: [${studentCount}, ${lecturerCount}, ${courseCount}, ${classCount}],
                            backgroundColor: [
                                'rgba(67, 97, 238, 0.7)',
                                'rgba(76, 201, 240, 0.7)',
                                'rgba(144, 224, 239, 0.7)',
                                'rgba(247, 37, 133, 0.7)'
                            ],
                            borderColor: [
                                'rgba(67, 97, 238, 1)',
                                'rgba(76, 201, 240, 1)',
                                'rgba(144, 224, 239, 1)',
                                'rgba(247, 37, 133, 1)'
                            ],
                            borderWidth: 1,
                            borderRadius: 5
                        }]
                    },
                    options: {
                        responsive: true,
                        plugins: {
                            legend: {
                                display: false
                            }
                        },
                        scales: {
                            y: {
                                beginAtZero: true,
                                grid: {
                                    borderDash: [2, 2]
                                }
                            }
                        }
                    }
                });
            });
        </script>
    </c:otherwise>
</c:choose>

</div>

<jsp:include page="footer.jsp" />
