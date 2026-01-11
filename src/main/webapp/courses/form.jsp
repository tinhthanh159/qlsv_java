<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<jsp:include page="../common/header.jsp" />

<div class="row justify-content-center">
    <div class="col-md-8">
        <div class="card shadow">
            <div class="card-header bg-primary text-white">
                <h4 class="mb-0">${course != null ? 'Cập nhật Học phần' : 'Thêm Học phần mới'}</h4>
            </div>
            <div class="card-body">
                <form action="${pageContext.request.contextPath}/courses/${course != null ? 'update' : 'save'}" method="post">
                    <c:if test="${course != null}">
                        <input type="hidden" name="id" value="${course.id}">
                    </c:if>
                    
                    <div class="mb-3">
                        <label for="major_id" class="form-label">Ngành</label>
                        <select class="form-select" id="major_id" name="major_id" required>
                             <option value="">Chọn Ngành</option>
                            <c:forEach var="m" items="${majors}">
                                <option value="${m.id}" ${course.majorId == m.id ? 'selected' : ''}>${m.name} (${m.code})</option>
                            </c:forEach>
                        </select>
                    </div>
                    
                    <div class="row">
                        <div class="col-md-6 mb-3">
                            <label for="code" class="form-label">Mã Học phần</label>
                            <input type="text" class="form-control" id="code" name="code" value="${course.code}" required>
                        </div>
                        
                        <div class="col-md-6 mb-3">
                            <label for="name" class="form-label">Tên Học phần</label>
                            <input type="text" class="form-control" id="name" name="name" value="${course.name}" required>
                        </div>
                    </div>

                    <div class="row">
                        <div class="col-md-4 mb-3">
                            <label for="number_of_credits" class="form-label">Số Tín chỉ</label>
                            <input type="number" class="form-control" id="number_of_credits" name="number_of_credits" value="${course.numberOfCredits != null ? course.numberOfCredits : 0}" required>
                        </div>
                         <div class="col-md-4 mb-3">
                            <label for="theory_hours" class="form-label">Giờ Lý thuyết</label>
                            <input type="number" class="form-control" id="theory_hours" name="theory_hours" value="${course.theoryHours != null ? course.theoryHours : 0}" required>
                        </div>
                         <div class="col-md-4 mb-3">
                            <label for="practice_hours" class="form-label">Giờ Thực hành</label>
                            <input type="number" class="form-control" id="practice_hours" name="practice_hours" value="${course.practiceHours != null ? course.practiceHours : 0}" required>
                        </div>
                    </div>
                    
                    <div class="mb-3">
                        <label for="description" class="form-label">Mô tả</label>
                        <textarea class="form-control" id="description" name="description" rows="3">${course.description}</textarea>
                    </div>
                    
                    <div class="mb-3">
                        <label for="status" class="form-label">Trạng thái</label>
                        <select class="form-select" id="status" name="status">
                            <option value="active" ${course.status == 'active' ? 'selected' : ''}>Hoạt động</option>
                            <option value="inactive" ${course.status == 'inactive' ? 'selected' : ''}>Ngưng hoạt động</option>
                        </select>
                    </div>
                    
                    <div class="d-flex justify-content-between">
                        <a href="${pageContext.request.contextPath}/courses" class="btn btn-secondary">Hủy</a>
                        <button type="submit" class="btn btn-success">Lưu</button>
                    </div>
                </form>
            </div>
        </div>
    </div>
</div>

<jsp:include page="../common/footer.jsp" />
