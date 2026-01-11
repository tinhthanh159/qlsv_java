<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<jsp:include page="../common/header.jsp" />

<div class="row mb-4">
    <div class="col-md-12">
        <h2>Quản lý Điểm danh</h2>
        <div class="card p-3 shadow-sm">
            <form action="${pageContext.request.contextPath}/attendance" method="get" class="row g-3 align-items-center">
                <div class="col-auto">
                    <label for="class_selector" class="col-form-label">Chọn Lớp học phần:</label>
                </div>
                <div class="col-auto">
                    <select name="class_id" id="class_selector" class="form-select" onchange="this.form.submit()">
                        <option value="">-- Chọn Lớp --</option>
                        <c:forEach var="cc" items="${courseClasses}">
                            <option value="${cc.id}" ${param.class_id == cc.id ? 'selected' : ''}>${cc.courseName} (${cc.classroom})</option>
                        </c:forEach>
                    </select>
                </div>
            </form>
        </div>
    </div>
</div>

<c:if test="${not empty selectedClass}">
    <div class="card shadow-sm">
        <div class="card-header bg-secondary text-white d-flex justify-content-between align-items-center">
             <h5 class="mb-0">Các buổi điểm danh của lớp ${selectedClass.courseName}</h5>
             <a href="${pageContext.request.contextPath}/attendance/create-session?class_id=${selectedClass.id}" class="btn btn-sm btn-light"><i class="fas fa-plus"></i> Tạo Buổi học</a>
        </div>
        <div class="card-body">
            <table class="table table-hover">
                <thead>
                    <tr>
                        <th>ID</th>
                        <th>Ngày</th>
                        <th>Thời gian</th>
                        <th>Trạng thái</th>
                        <th>Thao tác</th>
                    </tr>
                </thead>
                <tbody>
                    <c:forEach var="s" items="${sessions}">
                        <tr>
                            <td>${s.id}</td>
                            <td>${s.sessionDate}</td>
                            <td>${s.startTime} - ${s.endTime}</td>
                             <td>
                                <span class="badge ${s.status == 'open' ? 'bg-success' : 'bg-secondary'}">${s.status == 'open' ? 'Mở' : 'Khoá'}</span>
                            </td>
                            <td>
                                <a href="${pageContext.request.contextPath}/attendance/check?session_id=${s.id}" class="btn btn-sm btn-primary"><i class="fas fa-check-square"></i> Điểm danh</a>
                            </td>
                        </tr>
                    </c:forEach>
                     <c:if test="${empty sessions}">
                        <tr>
                            <td colspan="5" class="text-center text-muted">Chưa có buổi học nào được tạo.</td>
                        </tr>
                    </c:if>
                </tbody>
            </table>
        </div>
    </div>
</c:if>

<jsp:include page="../common/footer.jsp" />
