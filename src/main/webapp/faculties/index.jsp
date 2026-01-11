<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<jsp:include page="../common/header.jsp" />

<div class="d-flex justify-content-between align-items-center mb-4">
    <h2>Quản lý Khoa</h2>
    <a href="${pageContext.request.contextPath}/faculties/add" class="btn btn-primary"><i class="fas fa-plus"></i> Thêm Khoa mới</a>
</div>

<div class="card shadow-sm">
    <div class="card-body">
        <table class="table table-hover table-striped">
            <thead class="table-dark">
                <tr>
                    <th>ID</th>
                    <th>Mã Khoa</th>
                    <th>Tên Khoa</th>
                    <th>Trạng thái</th>
                    <th>Ngày tạo</th>
                    <th>Thao tác</th>
                </tr>
            </thead>
            <tbody>
                <c:forEach var="f" items="${faculties}">
                    <tr>
                        <td>${f.id}</td>
                        <td>${f.code}</td>
                        <td>${f.name}</td>
                        <td>
                            <c:choose>
                                <c:when test="${f.status == 'active'}"><span class="badge bg-success">Hoạt động</span></c:when>
                                <c:otherwise><span class="badge bg-secondary">Ngưng hoạt động</span></c:otherwise>
                            </c:choose>
                        </td>
                        <td>${f.createdAt}</td>
                        <td>
                            <a href="${pageContext.request.contextPath}/faculties/edit?id=${f.id}" class="btn btn-sm btn-warning"><i class="fas fa-edit"></i></a>
                            <a href="${pageContext.request.contextPath}/faculties/delete?id=${f.id}" class="btn btn-sm btn-danger" onclick="return confirm('Bạn có chắc chắn muốn xóa?')"><i class="fas fa-trash"></i></a>
                        </td>
                    </tr>
                </c:forEach>
                <c:if test="${empty faculties}">
                    <tr>
                        <td colspan="6" class="text-center text-muted">Không tìm thấy khoa nào.</td>
                    </tr>
                </c:if>
            </tbody>
        </table>
    </div>
</div>

<jsp:include page="../common/footer.jsp" />
