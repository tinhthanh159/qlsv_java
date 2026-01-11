<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<jsp:include page="../common/header.jsp" />

<div class="row mb-4">
    <div class="col-md-12">
        <h2>Quản lý Điểm số</h2>
        <p class="text-muted">Chọn lớp học phần để nhập điểm.</p>
    </div>
</div>

<div class="card shadow-sm">
    <div class="card-body">
        <div class="table-responsive">
            <table class="table table-hover table-striped">
                <thead class="table-dark">
                    <tr>
                        <th>ID</th>
                        <th>Học phần</th>
                        <th>Giảng viên</th>
                        <th>Phòng học</th>
                        <th>Thao tác</th>
                    </tr>
                </thead>
                <tbody>
                    <c:forEach var="cc" items="${courseClasses}">
                        <tr>
                            <td>${cc.id}</td>
                            <td>${cc.courseName}</td>
                            <td>${cc.lecturerName}</td>
                            <td>${cc.classroom}</td>
                            <td>
                                <a href="${pageContext.request.contextPath}/grades/enter?class_id=${cc.id}" class="btn btn-sm btn-success">
                                    <i class="fas fa-edit"></i> Nhập điểm
                                </a>
                                <a href="${pageContext.request.contextPath}/grades/export?class_id=${cc.id}" class="btn btn-sm btn-outline-primary">
                                    <i class="fas fa-file-export"></i> Xuất Excel
                                </a>
                            </td>
                        </tr>
                    </c:forEach>
                    <c:if test="${empty courseClasses}">
                        <tr>
                            <td colspan="5" class="text-center">Không có lớp học phần nào.</td>
                        </tr>
                    </c:if>
                </tbody>
            </table>
        </div>
    </div>
</div>

<jsp:include page="../common/footer.jsp" />
