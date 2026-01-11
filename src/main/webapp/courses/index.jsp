<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<jsp:include page="../common/header.jsp" />

<div class="d-flex justify-content-between align-items-center mb-4">
    <h2>Quản lý Học phần</h2>
    <a href="${pageContext.request.contextPath}/courses/add" class="btn btn-primary"><i class="fas fa-plus"></i> Thêm Học phần mới</a>
</div>

<div class="card shadow-sm">
    <div class="card-body">
        <table class="table table-hover table-striped">
            <thead class="table-dark">
                <tr>
                    <th>ID</th>
                    <th>Mã HP</th>
                    <th>Tên Học phần</th>
                    <th>Ngành</th>
                    <th>Tín chỉ</th>
                    <th>LT/TH</th>
                    <th>Trạng thái</th>
                    <th>Thao tác</th>
                </tr>
            </thead>
            <tbody>
                <c:forEach var="c" items="${courses}">
                    <tr>
                        <td>${c.id}</td>
                        <td>${c.code}</td>
                        <td>${c.name}</td>
                        <td>${c.majorName}</td>
                        <td>${c.numberOfCredits}</td>
                        <td>${c.theoryHours} / ${c.practiceHours}</td>
                        <td>
                            <c:choose>
                                <c:when test="${c.status == 'active'}"><span class="badge bg-success">Đang hoạt động</span></c:when>
                                <c:otherwise><span class="badge bg-secondary">Ngưng hoạt động</span></c:otherwise>
                            </c:choose>
                        </td>
                        <td>
                            <a href="${pageContext.request.contextPath}/courses/edit?id=${c.id}" class="btn btn-sm btn-warning"><i class="fas fa-edit"></i></a>
                            <a href="${pageContext.request.contextPath}/courses/delete?id=${c.id}" class="btn btn-sm btn-danger" onclick="return confirm('Bạn có chắc chắn muốn xóa?')"><i class="fas fa-trash"></i></a>
                        </td>
                    </tr>
                </c:forEach>
            </tbody>
        </table>
    </div>
</div>

<jsp:include page="../common/footer.jsp" />
