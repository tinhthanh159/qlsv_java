<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<jsp:include page="../common/header.jsp" />

<div class="d-flex justify-content-between align-items-center mb-4">
    <h2>Quản lý Lớp học</h2>
    <a href="${pageContext.request.contextPath}/classes/add" class="btn btn-primary"><i class="fas fa-plus"></i> Thêm Lớp mới</a>
</div>

<div class="card shadow-sm">
    <div class="card-body">
        <table class="table table-hover table-striped">
            <thead class="table-dark">
                <tr>
                    <th>ID</th>
                    <th>Mã Lớp</th>
                    <th>Tên Lớp</th>
                    <th>Ngành</th>
                    <th>Niên khóa</th>
                    <th>Trạng thái</th>
                    <th>Thao tác</th>
                </tr>
            </thead>
            <tbody>
                <c:forEach var="c" items="${classes}">
                    <tr>
                        <td>${c.id}</td>
                        <td>${c.code}</td>
                        <td>${c.name}</td>
                        <td>${c.majorName}</td>
                        <td>${c.courseYear}</td>
                        <td>
                            <c:choose>
                                <c:when test="${c.status == 'active'}"><span class="badge bg-success">Hoạt động</span></c:when>
                                <c:otherwise><span class="badge bg-secondary">Ngưng hoạt động</span></c:otherwise>
                            </c:choose>
                        </td>
                        <td>
                            <a href="${pageContext.request.contextPath}/classes/edit?id=${c.id}" class="btn btn-sm btn-warning"><i class="fas fa-edit"></i></a>
                            <a href="${pageContext.request.contextPath}/classes/delete?id=${c.id}" class="btn btn-sm btn-danger" onclick="return confirm('Bạn có chắc chắn muốn xóa?')"><i class="fas fa-trash"></i></a>
                        </td>
                    </tr>
                </c:forEach>
            </tbody>
        </table>
    </div>
</div>

<jsp:include page="../common/footer.jsp" />
