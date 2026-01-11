<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<jsp:include page="../common/header.jsp" />

<div class="row justify-content-center">
    <div class="col-md-10">
        <div class="card shadow">
            <div class="card-header bg-primary text-white">
                <h4 class="mb-0">${courseClass != null ? 'Cập nhật Lớp học phần' : 'Thêm Lớp học phần mới'}</h4>
            </div>
            <div class="card-body">
                <form action="${pageContext.request.contextPath}/course-classes/${courseClass != null ? 'update' : 'save'}" method="post">
                    <c:if test="${courseClass != null}">
                        <input type="hidden" name="id" value="${courseClass.id}">
                    </c:if>
                    
                    <div class="row">
                        <div class="col-md-6 mb-3">
                            <label for="course_id" class="form-label">Học phần</label>
                            <select class="form-select" id="course_id" name="course_id" required>
                                <option value="">Chọn Học phần</option>
                                <c:forEach var="c" items="${courses}">
                                    <option value="${c.id}" ${courseClass.courseId == c.id ? 'selected' : ''}>${c.name} (${c.code})</option>
                                </c:forEach>
                            </select>
                        </div>
                        
                         <div class="col-md-6 mb-3">
                            <label for="lecturer_id" class="form-label">Giảng viên</label>
                            <select class="form-select" id="lecturer_id" name="lecturer_id" required>
                                <option value="">Chọn Giảng viên</option>
                                <c:forEach var="l" items="${lecturers}">
                                    <option value="${l.id}" ${courseClass.lecturerId == l.id ? 'selected' : ''}>${l.fullName} (${l.lecturerCode})</option>
                                </c:forEach>
                            </select>
                        </div>
                    </div>

                    <div class="row">
                        <div class="col-md-3 mb-3">
                            <label for="semester" class="form-label">Học kỳ</label>
                            <input type="text" class="form-control" id="semester" name="semester" value="${courseClass.semester}" placeholder="Vd: 1, 2, Hè" required>
                        </div>
                         <div class="col-md-3 mb-3">
                            <label for="school_year" class="form-label">Năm học</label>
                            <input type="text" class="form-control" id="school_year" name="school_year" value="${courseClass.schoolYear}" placeholder="Vd: 2024-2025" required>
                        </div>
                         <div class="col-md-3 mb-3">
                            <label for="classroom" class="form-label">Phòng học</label>
                            <input type="text" class="form-control" id="classroom" name="classroom" value="${courseClass.classroom}">
                        </div>
                        <div class="col-md-3 mb-3">
                            <label for="day_of_week" class="form-label">Thứ</label>
                             <select class="form-select" id="day_of_week" name="day_of_week">
                                <option value="Monday" ${courseClass.dayOfWeek == 'Monday' ? 'selected' : ''}>Thứ Hai</option>
                                <option value="Tuesday" ${courseClass.dayOfWeek == 'Tuesday' ? 'selected' : ''}>Thứ Ba</option>
                                <option value="Wednesday" ${courseClass.dayOfWeek == 'Wednesday' ? 'selected' : ''}>Thứ Tư</option>
                                <option value="Thursday" ${courseClass.dayOfWeek == 'Thursday' ? 'selected' : ''}>Thứ Năm</option>
                                <option value="Friday" ${courseClass.dayOfWeek == 'Friday' ? 'selected' : ''}>Thứ Sáu</option>
                                <option value="Saturday" ${courseClass.dayOfWeek == 'Saturday' ? 'selected' : ''}>Thứ Bảy</option>
                                <option value="Sunday" ${courseClass.dayOfWeek == 'Sunday' ? 'selected' : ''}>Chủ Nhật</option>
                            </select>
                        </div>
                    </div>
                    
                    <div class="row">
                         <div class="col-md-3 mb-3">
                            <label for="period_from" class="form-label">Tiết bắt đầu</label>
                            <input type="number" class="form-control" id="period_from" name="period_from" value="${courseClass.periodFrom}">
                        </div>
                         <div class="col-md-3 mb-3">
                            <label for="period_to" class="form-label">Tiết kết thúc</label>
                            <input type="number" class="form-control" id="period_to" name="period_to" value="${courseClass.periodTo}">
                        </div>
                         <div class="col-md-3 mb-3">
                            <label for="start_date" class="form-label">Ngày bắt đầu</label>
                            <input type="date" class="form-control" id="start_date" name="start_date" value="${courseClass.startDate}">
                        </div>
                         <div class="col-md-3 mb-3">
                            <label for="end_date" class="form-label">Ngày kết thúc</label>
                            <input type="date" class="form-control" id="end_date" name="end_date" value="${courseClass.endDate}">
                        </div>
                    </div>
                    
                    <div class="mb-3">
                        <label for="status" class="form-label">Trạng thái</label>
                        <select class="form-select" id="status" name="status">
                            <option value="active" ${courseClass.status == 'active' ? 'selected' : ''}>Hoạt động</option>
                            <option value="completed" ${courseClass.status == 'completed' ? 'selected' : ''}>Đã kết thúc</option>
                            <option value="cancelled" ${courseClass.status == 'cancelled' ? 'selected' : ''}>Đã hủy</option>
                        </select>
                    </div>
                    
                    <div class="d-flex justify-content-between">
                        <a href="${pageContext.request.contextPath}/course-classes" class="btn btn-secondary">Hủy</a>
                        <button type="submit" class="btn btn-success">Lưu</button>
                    </div>
                </form>
            </div>
        </div>
    </div>
</div>

<jsp:include page="../common/footer.jsp" />
