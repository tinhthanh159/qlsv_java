<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.functions" prefix="fn" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Hệ thống Quản lý Sinh viên</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet">
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css">
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/bootstrap-icons/1.10.5/font/bootstrap-icons.min.css">
    <link href="${pageContext.request.contextPath}/assets/css/style.css" rel="stylesheet">
</head>
<body>
    <div class="container-fluid">
        <div class="row">
            <div class="col-md-2 sidebar p-0">
                <c:choose>
                    <c:when test="${sessionScope.user.role == 'student'}">
                        <%-- STUDENT MENU --%>
                        <div class="p-3 d-flex align-items-center border-bottom border-secondary" style="height: 60px;">
                             <h5 class="mb-0 text-white fw-bold"><i class="fas fa-graduation-cap me-2"></i> SMS Student</h5>
                        </div>
                        <nav class="mt-2 pb-4">
                            <a href="${pageContext.request.contextPath}/dashboard" class="${pageContext.request.servletPath.contains('dashboard') ? 'active-link' : ''}"><i class="fas fa-tachometer-alt me-2"></i> Dashboard</a>
                            
                            <a href="${pageContext.request.contextPath}/schedule" class=""><i class="fas fa-calendar-alt me-2"></i> Lịch học</a>
                            <a href="${pageContext.request.contextPath}/grades" class=""><i class="fas fa-star me-2"></i> Kết quả học tập</a>
                            <a href="${pageContext.request.contextPath}/profile" class=""><i class="fas fa-user-circle me-2"></i> Hồ sơ cá nhân</a>
                            <a href="${pageContext.request.contextPath}/home#notifications" class=""><i class="fas fa-bell me-2"></i> Thông báo <span class="badge bg-danger rounded-pill ms-2">3</span></a>

                            <hr class="border-secondary mx-3">
                            <div class="px-3 text-white-50 small mb-2">Đăng nhập: ${sessionScope.user.username}</div>
                            <a href="${pageContext.request.contextPath}/logout"><i class="fas fa-sign-out-alt me-2"></i> Đăng xuất</a>
                        </nav>
                    </c:when>
                    <c:otherwise>
                        <%-- ADMIN / LECTURER MENU --%>
                        <div class="p-3 d-flex align-items-center border-bottom border-secondary" style="height: 60px;">
                             <h5 class="mb-0 text-white fw-bold"><i class="fas fa-university me-2"></i> SMS Admin</h5>
                        </div>
                        <nav class="mt-2 pb-4">
                            <a href="${pageContext.request.contextPath}/dashboard" class="${pageContext.request.servletPath.contains('dashboard') ? 'active-link' : ''}"><i class="fas fa-tachometer-alt me-2"></i> Dashboard</a>
                            
                            <%-- Group: QUẢN LÝ ĐÀO TẠO --%>
                            <div class="sidebar-group-title mt-3">QUẢN LÝ ĐÀO TẠO</div>
                            <c:if test="${sessionScope.user.role == 'admin'}">
                                <a href="${pageContext.request.contextPath}/faculties" class="${pageContext.request.servletPath.contains('faculties') ? 'active-link' : ''}"><i class="fas fa-landmark me-2"></i> Khoa</a>
                                <a href="${pageContext.request.contextPath}/majors" class="${pageContext.request.servletPath.contains('majors') ? 'active-link' : ''}"><i class="fas fa-graduation-cap me-2"></i> Ngành</a>
                                <a href="${pageContext.request.contextPath}/classes" class="${pageContext.request.servletPath.contains('classes') && !pageContext.request.servletPath.contains('course-classes') ? 'active-link' : ''}"><i class="fas fa-users me-2"></i> Lớp sinh hoạt</a>
                            </c:if>
                            <c:if test="${sessionScope.user.role == 'admin' || sessionScope.user.role == 'lecturer'}">
                                <a href="${pageContext.request.contextPath}/courses" class="${pageContext.request.servletPath.contains('courses') ? 'active-link' : ''}"><i class="fas fa-book me-2"></i> Học phần</a>
                                <a href="${pageContext.request.contextPath}/course-classes" class="${pageContext.request.servletPath.contains('course-classes') ? 'active-link' : ''}"><i class="fas fa-chalkboard me-2"></i> Lớp học phần</a>
                            </c:if>

                            <%-- Group: NGƯỜI DÙNG --%>
                            <c:if test="${sessionScope.user.role == 'admin'}">
                                <div class="sidebar-group-title mt-3">NGƯỜI DÙNG</div>
                                <a href="${pageContext.request.contextPath}/students" class="${pageContext.request.servletPath.contains('students') ? 'active-link' : ''}"><i class="fas fa-user-graduate me-2"></i> Sinh viên</a>
                                <a href="${pageContext.request.contextPath}/lecturers" class="${pageContext.request.servletPath.contains('lecturers') ? 'active-link' : ''}"><i class="fas fa-chalkboard-teacher me-2"></i> Giảng viên</a>
                            </c:if>

                            <%-- Group: HỆ THỐNG --%>
                            <div class="sidebar-group-title mt-3">HỆ THỐNG</div>
                            <a href="${pageContext.request.contextPath}/dashboard" class="${pageContext.request.servletPath.contains('dashboard') && param.stats != null ? 'active-link' : ''}"><i class="fas fa-chart-pie me-2"></i> Thống kê</a>
                            
                            <hr class="border-secondary mx-3">
                            <div class="px-3 text-white-50 small mb-2">Đăng nhập: ${sessionScope.user.username}</div>
                            <a href="${pageContext.request.contextPath}/logout"><i class="fas fa-sign-out-alt me-2"></i> Đăng xuất</a>
                        </nav>
                    </c:otherwise>
                </c:choose>
            </div>
            <div class="col-md-10 p-4">
