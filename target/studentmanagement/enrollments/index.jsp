<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt" %>
<jsp:include page="../common/header.jsp" />

<div class="row mb-4">
    <div class="col-md-12">
        <h2 class="mb-3">Quản lý Đăng ký lớp học phần</h2>
        <!-- Class Selector -->
        <div class="card p-3 shadow-sm border-0">
            <form action="${pageContext.request.contextPath}/enrollments" method="get" class="row g-3 align-items-center">
                <div class="col-auto">
                    <label for="class_selector" class="col-form-label fw-bold">Chọn Lớp học phần:</label>
                </div>
                <div class="col-auto flex-grow-1">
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
    <div class="row">
        <!-- Left Column: Class Information -->
        <div class="col-md-4 mb-4">
            <div class="card shadow-sm border-0 h-100">
                <div class="card-header bg-white border-bottom py-3">
                     <h5 class="mb-0 fw-bold">Thông tin lớp học</h5>
                </div>
                <div class="card-body">
                    <ul class="list-unstyled mb-0">
                        <li class="mb-3">
                            <span class="fw-bold d-block text-secondary small">Học phần:</span>
                            <span class="fw-bold text-dark">${selectedClass.courseName} (${selectedClass.courseCode})</span>
                        </li>
                        <li class="mb-3">
                            <span class="fw-bold d-block text-secondary small">Giảng viên:</span>
                            <span>${selectedClass.lecturerName}</span>
                        </li>
                        <li class="mb-3">
                            <span class="fw-bold d-block text-secondary small">Phòng học:</span>
                            <span>${selectedClass.classroom}</span>
                        </li>
                        <li class="mb-3">
                            <span class="fw-bold d-block text-secondary small">Thời gian:</span>
                            <span>Thứ ${selectedClass.dayOfWeek}, Tiết ${selectedClass.periodFrom}-${selectedClass.periodTo}</span>
                        </li>
                        <li class="mb-3">
                            <span class="fw-bold d-block text-secondary small">Ngày học:</span>
                            <span>${selectedClass.startDate} - ${selectedClass.endDate}</span>
                        </li>
                        <li>
                            <span class="fw-bold d-block text-secondary small">Trạng thái:</span>
                            <c:choose>
                                <c:when test="${selectedClass.status == 'active'}"><span class="badge bg-success bg-opacity-10 text-success px-3 py-2 rounded-pill">Đang học</span></c:when>
                                <c:when test="${selectedClass.status == 'completed'}"><span class="badge bg-secondary bg-opacity-10 text-secondary px-3 py-2 rounded-pill">Đã kết thúc</span></c:when>
                                <c:when test="${selectedClass.status == 'cancelled'}"><span class="badge bg-danger bg-opacity-10 text-danger px-3 py-2 rounded-pill">Đã hủy</span></c:when>
                                <c:otherwise><span class="badge bg-light text-dark border px-3 py-2 rounded-pill">${selectedClass.status}</span></c:otherwise>
                            </c:choose>
                        </li>
                    </ul>
                </div>
            </div>
        </div>

        <!-- Right Column: Student List -->
        <div class="col-md-8">
            <div class="card shadow-sm border-0">
                <div class="card-header bg-white border-bottom py-3 d-flex justify-content-between align-items-center">
                    <h5 class="mb-0 fw-bold">Danh sách sinh viên</h5>
                    <!-- Add Student Modal Trigger -->
                    <button type="button" class="btn btn-primary" data-bs-toggle="modal" data-bs-target="#addStudentModal">
                        <i class="fas fa-plus me-1"></i> Thêm sinh viên
                    </button>
                </div>
                <div class="card-body p-0">
                    <div class="table-responsive">
                        <table class="table table-hover align-middle mb-0">
                            <thead class="bg-light text-secondary small">
                                <tr>
                                    <th class="ps-4 py-3">MÃ SV</th>
                                    <th class="py-3">HỌ TÊN</th>
                                    <th class="py-3">LỚP</th>
                                    <th class="py-3">NGÀY ĐĂNG KÝ</th>
                                    <th class="py-3 text-center">HÀNH ĐỘNG</th>
                                </tr>
                            </thead>
                            <tbody>
                                <c:forEach var="e" items="${enrollments}">
                                    <tr>
                                        <td class="ps-4 fw-bold text-muted">${e.studentCode}</td>
                                        <td>${e.studentName}</td>
                                        <td>${e.studentClass != null ? e.studentClass : '-'}</td>
                                        <td>
                                            <c:choose>
                                                <c:when test="${not empty e.enrolledAt}">
                                                    ${e.enrolledAt.toLocalDate()}
                                                </c:when>
                                                <c:otherwise>-</c:otherwise>
                                            </c:choose>
                                        </td>
                                        <td class="text-center">
                                            <a href="${pageContext.request.contextPath}/enrollments/delete?id=${e.id}&class_id=${selectedClass.id}" 
                                               class="btn btn-danger btn-sm rounded-3 shadow-sm px-3" 
                                               onclick="return confirm('Bạn có chắc chắn muốn xóa sinh viên ${e.studentName}?')"
                                               title="Xóa">
                                                <i class="fas fa-trash"></i>
                                            </a>
                                        </td>
                                    </tr>
                                </c:forEach>
                                <c:if test="${empty enrollments}">
                                    <tr>
                                        <td colspan="5" class="text-center py-5 text-muted">
                                            <i class="fas fa-user-slash fa-2x mb-3 d-block opacity-25"></i>
                                            Chưa có sinh viên nào đăng ký.
                                        </td>
                                    </tr>
                                </c:if>
                            </tbody>
                        </table>
                    </div>
                </div>
            </div>
        </div>
    </div>

    <!-- Modal for Adding Student -->
    <div class="modal fade" id="addStudentModal" tabindex="-1" aria-hidden="true">
        <div class="modal-dialog">
            <div class="modal-content">
                <div class="modal-header">
                    <h5 class="modal-title fw-bold">Thêm Sinh viên vào lớp</h5>
                    <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Close"></button>
                </div>
                <form action="${pageContext.request.contextPath}/enrollments/add" method="post">
                    <div class="modal-body">
                        <input type="hidden" name="class_id" value="${selectedClass.id}">
                        <div class="mb-3">
                            <label for="student_id" class="form-label">Tìm kiếm & Chọn Sinh viên</label>
                            <select class="form-select" name="student_id" id="student_id" required size="10">
                                <c:forEach var="s" items="${allStudents}">
                                    <option value="${s.id}">${s.studentCode} - ${s.fullName}</option>
                                </c:forEach>
                            </select>
                            <div class="form-text">Nhấn Ctrl (hoặc Cmd) để chọn, hoặc gõ để tìm kiếm nhanh.</div>
                        </div>
                    </div>
                    <div class="modal-footer">
                        <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">Hủy</button>
                        <button type="submit" class="btn btn-primary">Thêm ngay</button>
                    </div>
                </form>
            </div>
        </div>
    </div>

</c:if>

<jsp:include page="../common/footer.jsp" />
