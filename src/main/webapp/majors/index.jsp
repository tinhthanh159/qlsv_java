<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<jsp:include page="../common/header.jsp" />

<div class="d-flex justify-content-between align-items-center mb-4">
    <h2>Quản lý Ngành học</h2>
    <a href="${pageContext.request.contextPath}/majors/add" class="btn btn-primary"><i class="fas fa-plus"></i> Thêm Ngành mới</a>
</div>

<div class="card shadow-sm">
    <div class="card-body">
        <table class="table table-hover table-striped">
            <thead class="table-dark">
                <tr>
                    <th>ID</th>
                    <th>Mã Ngành</th>
                    <th>Tên Ngành</th>
                    <th>Khoa</th>
                    <th>Trạng thái</th>
                    <th>Thao tác</th>
                </tr>
            </thead>
            <tbody>
                <c:forEach var="m" items="${majors}">
                    <tr>
                        <td>${m.id}</td>
                        <td>${m.code}</td>
                        <td>${m.name}</td>
                        <td>${m.facultyName}</td>
                        <td>
                            <c:choose>
                                <c:when test="${m.status == 'active'}"><span class="badge bg-success">Hoạt động</span></c:when>
                                <c:otherwise><span class="badge bg-secondary">Ngưng hoạt động</span></c:otherwise>
                            </c:choose>
                        </td>
                        <td>
                            <a href="${pageContext.request.contextPath}/majors/edit?id=${m.id}" class="btn btn-sm btn-warning"><i class="fas fa-edit"></i></a>
                            <a href="${pageContext.request.contextPath}/majors/delete?id=${m.id}" class="btn btn-sm btn-danger" onclick="return confirm('Bạn có chắc chắn muốn xóa?')"><i class="fas fa-trash"></i></a>
                        </td>
                    </tr>
                </c:forEach>
            </tbody>
        </table>
    </div>
</div>

<jsp:include page="../common/footer.jsp" />
