<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<jsp:include page="../common/header.jsp" />

<div class="row justify-content-center">
    <div class="col-md-6">
        <div class="card shadow">
            <div class="card-header bg-primary text-white">
                <h4 class="mb-0">Tạo Buổi điểm danh</h4>
            </div>
            <div class="card-body">
                <form action="${pageContext.request.contextPath}/attendance/save-session" method="post">
                    <input type="hidden" name="class_id" value="${selectedClass.id}">
                    
                    <div class="mb-3">
                        <label class="form-label">Lớp học phần</label>
                        <input type="text" class="form-control" value="${selectedClass.courseName} (${selectedClass.classroom})" disabled>
                    </div>
                    
                    <div class="mb-3">
                        <label for="session_date" class="form-label">Ngày</label>
                        <input type="date" class="form-control" id="session_date" name="session_date" required>
                    </div>
                    
                    <div class="row">
                        <div class="col-md-6 mb-3">
                            <label for="start_time" class="form-label">Giờ bắt đầu</label>
                            <input type="time" class="form-control" id="start_time" name="start_time" required>
                        </div>
                         <div class="col-md-6 mb-3">
                            <label for="end_time" class="form-label">Giờ kết thúc</label>
                            <input type="time" class="form-control" id="end_time" name="end_time" required>
                        </div>
                    </div>

                    <div class="d-flex justify-content-between">
                        <a href="${pageContext.request.contextPath}/attendance?class_id=${selectedClass.id}" class="btn btn-secondary">Hủy</a>
                        <button type="submit" class="btn btn-success">Tạo Buổi học</button>
                    </div>
                </form>
            </div>
        </div>
    </div>
</div>

<jsp:include page="../common/footer.jsp" />
