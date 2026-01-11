<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<jsp:include page="../common/header.jsp" />

<div class="d-flex justify-content-between align-items-center mb-4">
    <h2>Quản lý Giảng viên</h2>
    <a href="${pageContext.request.contextPath}/lecturers/add" class="btn btn-primary"><i class="fas fa-plus"></i> Thêm Giảng viên mới</a>
</div>

<div class="card shadow-sm">
    <div class="card-body">
        <div class="table-responsive">
            <table class="table table-hover table-striped">
                <thead class="table-dark">
                    <tr>
                        <th>ID</th>
                        <th>Mã GV</th>
                        <th>Họ và Tên</th>
                        <th>Khoa</th>
                        <th>Học vị/Chức danh</th>
                        <th>Email</th>
                        <th>Trạng thái</th>
                        <th>Thao tác</th>
                    </tr>
                </thead>
                <tbody>
                    <c:forEach var="l" items="${lecturers}">
                        <tr>
                            <td>${l.id}</td>
                            <td>${l.lecturerCode}</td>
                            <td>${l.fullName}</td>
                            <td>${l.facultyName}</td>
                            <td>${l.degree} ${l.academicTitle}</td>
                            <td>${l.email}</td>
                            <td>
                                <c:choose>
                                    <c:when test="${l.status == 'working'}"><span class="badge bg-success">Đang làm việc</span></c:when>
                                    <c:when test="${l.status == 'retired'}"><span class="badge bg-secondary">Đã nghỉ hưu</span></c:when>
                                    <c:when test="${l.status == 'resigned'}"><span class="badge bg-danger">Đã thôi việc</span></c:when>
                                    <c:when test="${l.status == 'on_leave'}"><span class="badge bg-warning">Nghỉ phép</span></c:when>
                                    <c:otherwise><span class="badge bg-secondary">${l.status}</span></c:otherwise>
                                </c:choose>
                            </td>
                            <td>
                                <a href="${pageContext.request.contextPath}/lecturers/edit?id=${l.id}" class="btn btn-sm btn-warning"><i class="fas fa-edit"></i></a>
                                <a href="${pageContext.request.contextPath}/lecturers/delete?id=${l.id}" class="btn btn-sm btn-danger" onclick="return confirm('Bạn có chắc chắn muốn xóa?')"><i class="fas fa-trash"></i></a>
                            </td>
                        </tr>
                    </c:forEach>
                </tbody>
            </table>
        </div>
    </div>
</div>

<jsp:include page="../common/footer.jsp" />
