<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<jsp:include page="../common/header.jsp" />

<div class="d-flex justify-content-between align-items-center mb-4">
    <h2>Quản lý Sinh viên</h2>
    <a href="${pageContext.request.contextPath}/students/add" class="btn btn-primary"><i class="fas fa-plus"></i> Thêm Sinh viên mới</a>
</div>

<div class="card shadow-sm">
    <div class="card-body">
        <div class="table-responsive">
            <table class="table table-hover table-striped">
                <thead class="table-dark">
                    <tr>
                        <th>ID</th>
                        <th>Mã SV</th>
                        <th>Họ và Tên</th>
                        <th>Lớp</th>
                        <th>Giới tính</th>
                        <th>Ngày sinh</th>
                        <th>Email</th>
                        <th>Trạng thái</th>
                        <th>Thao tác</th>
                    </tr>
                </thead>
                <tbody>
                    <c:forEach var="s" items="${students}">
                        <tr>
                            <td>${s.id}</td>
                            <td>${s.studentCode}</td>
                            <td>${s.fullName}</td>
                            <td>${s.className}</td>
                            <td>${s.gender == 'Male' ? 'Nam' : (s.gender == 'Female' ? 'Nữ' : 'Khác')}</td>
                            <td>${s.dob}</td>
                            <td>${s.email}</td>
                            <td>
                                <c:choose>
                                    <c:when test="${s.status == 'studying'}"><span class="badge bg-success">Đang học</span></c:when>
                                    <c:when test="${s.status == 'graduated'}"><span class="badge bg-primary">Đã tốt nghiệp</span></c:when>
                                    <c:when test="${s.status == 'dropout'}"><span class="badge bg-danger">Thôi học</span></c:when>
                                    <c:when test="${s.status == 'reserved'}"><span class="badge bg-warning">Bảo lưu</span></c:when>
                                    <c:otherwise><span class="badge bg-secondary">${s.status}</span></c:otherwise>
                                </c:choose>
                            </td>
                            <td>
                                <a href="${pageContext.request.contextPath}/students/edit?id=${s.id}" class="btn btn-sm btn-warning"><i class="fas fa-edit"></i></a>
                                <a href="${pageContext.request.contextPath}/students/delete?id=${s.id}" class="btn btn-sm btn-danger" onclick="return confirm('Bạn có chắc chắn muốn xóa?')"><i class="fas fa-trash"></i></a>
                            </td>
                        </tr>
                    </c:forEach>
                </tbody>
            </table>
        </div>
    </div>
</div>

<jsp:include page="../common/footer.jsp" />
