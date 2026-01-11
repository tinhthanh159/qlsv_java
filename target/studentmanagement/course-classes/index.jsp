<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<jsp:include page="../common/header.jsp" />

<div class="d-flex justify-content-between align-items-center mb-4">
    <h2>Quản lý Lớp học phần</h2>
    <a href="${pageContext.request.contextPath}/course-classes/add" class="btn btn-primary"><i class="fas fa-plus"></i> Thêm Lớp học phần mới</a>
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
                        <th>Lịch học</th>
                        <th>Học kỳ</th>
                        <th>Thời gian</th>
                        <th>Trạng thái</th>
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
                            <td>${cc.dayOfWeek} (${cc.periodFrom}-${cc.periodTo})</td>
                            <td>${cc.semester} / ${cc.schoolYear}</td>
                            <td>${cc.startDate} - ${cc.endDate}</td>
                            <td>
                                <c:choose>
                                    <c:when test="${cc.status == 'active'}"><span class="badge bg-success">Hoạt động</span></c:when>
                                    <c:when test="${cc.status == 'completed'}"><span class="badge bg-secondary">Đã kết thúc</span></c:when>
                                    <c:when test="${cc.status == 'cancelled'}"><span class="badge bg-danger">Đã hủy</span></c:when>
                                    <c:otherwise><span class="badge bg-secondary">${cc.status}</span></c:otherwise>
                                </c:choose>
                            </td>
                            <td>
                            <td>
                                <div class="btn-group" role="group">
                                    <a href="${pageContext.request.contextPath}/attendance?class_id=${cc.id}" class="btn btn-sm btn-outline-primary" title="Điểm danh"><i class="fas fa-calendar-check"></i></a>
                                    <a href="${pageContext.request.contextPath}/grades/enter?class_id=${cc.id}" class="btn btn-sm btn-outline-success" title="Ghi điểm"><i class="fas fa-star"></i></a>
                                    <a href="${pageContext.request.contextPath}/enrollments?class_id=${cc.id}" class="btn btn-sm btn-outline-info" title="Danh sách SV"><i class="fas fa-list"></i></a>
                                    <a href="${pageContext.request.contextPath}/course-classes/edit?id=${cc.id}" class="btn btn-sm btn-outline-warning" title="Sửa"><i class="fas fa-edit"></i></a>
                                    <a href="${pageContext.request.contextPath}/course-classes/delete?id=${cc.id}" class="btn btn-sm btn-outline-danger" onclick="return confirm('Bạn có chắc chắn muốn xóa?')" title="Xóa"><i class="fas fa-trash"></i></a>
                                </div>
                            </td>
                        </tr>
                    </c:forEach>
                </tbody>
            </table>
        </div>
    </div>
</div>

<jsp:include page="../common/footer.jsp" />
