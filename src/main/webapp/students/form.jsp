<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<jsp:include page="../common/header.jsp" />

<div class="row justify-content-center">
    <div class="col-md-10">
        <div class="card shadow">
            <div class="card-header bg-primary text-white">
                <h4 class="mb-0">${student != null ? 'Cập nhật Sinh viên' : 'Thêm Sinh viên mới'}</h4>
            </div>
            <div class="card-body">
                <form action="${pageContext.request.contextPath}/students/${student != null ? 'update' : 'save'}" method="post">
                    <c:if test="${student != null}">
                        <input type="hidden" name="id" value="${student.id}">
                    </c:if>
                    
                    <div class="row">
                        <div class="col-md-6 mb-3">
                            <label for="student_code" class="form-label">Mã Sinh viên</label>
                            <input type="text" class="form-control" id="student_code" name="student_code" value="${student.studentCode}" required>
                        </div>
                        
                        <div class="col-md-6 mb-3">
                            <label for="full_name" class="form-label">Họ và Tên</label>
                            <input type="text" class="form-control" id="full_name" name="full_name" value="${student.fullName}" required>
                        </div>
                    </div>

                    <div class="row">
                         <div class="col-md-6 mb-3">
                            <label for="class_id" class="form-label">Lớp</label>
                            <select class="form-select" id="class_id" name="class_id" required>
                                <c:forEach var="c" items="${classes}">
                                    <option value="${c.id}" ${student.classId == c.id ? 'selected' : ''}>${c.name} (${c.code})</option>
                                </c:forEach>
                            </select>
                        </div>

                        <div class="col-md-6 mb-3">
                            <label for="dob" class="form-label">Ngày sinh</label>
                            <input type="date" class="form-control" id="dob" name="dob" value="${student.dob}">
                        </div>
                    </div>
                    
                    <div class="row">
                        <div class="col-md-4 mb-3">
                            <label for="gender" class="form-label">Giới tính</label>
                            <select class="form-select" id="gender" name="gender">
                                <option value="Male" ${student.gender == 'Male' ? 'selected' : ''}>Nam</option>
                                <option value="Female" ${student.gender == 'Female' ? 'selected' : ''}>Nữ</option>
                                <option value="Other" ${student.gender == 'Other' ? 'selected' : ''}>Khác</option>
                            </select>
                        </div>
                        
                        <div class="col-md-4 mb-3">
                            <label for="phone" class="form-label">Số điện thoại</label>
                            <input type="text" class="form-control" id="phone" name="phone" value="${student.phone}">
                        </div>
                        
                        <div class="col-md-4 mb-3">
                            <label for="email" class="form-label">Email</label>
                            <input type="email" class="form-control" id="email" name="email" value="${student.email}" required>
                        </div>
                    </div>
                    
                    <div class="mb-3">
                        <label for="address" class="form-label">Địa chỉ</label>
                        <textarea class="form-control" id="address" name="address" rows="2">${student.address}</textarea>
                    </div>
                    
                    <div class="mb-3">
                        <label for="status" class="form-label">Trạng thái</label>
                        <select class="form-select" id="status" name="status">
                            <option value="studying" ${student.status == 'studying' ? 'selected' : ''}>Đang học</option>
                            <option value="graduated" ${student.status == 'graduated' ? 'selected' : ''}>Đã tốt nghiệp</option>
                            <option value="dropout" ${student.status == 'dropout' ? 'selected' : ''}>Thôi học</option>
                            <option value="reserved" ${student.status == 'reserved' ? 'selected' : ''}>Bảo lưu</option>
                        </select>
                    </div>
                    
                    <div class="d-flex justify-content-between">
                        <a href="${pageContext.request.contextPath}/students" class="btn btn-secondary">Hủy</a>
                        <button type="submit" class="btn btn-success">Lưu</button>
                    </div>
                </form>
            </div>
        </div>
    </div>
</div>

<jsp:include page="../common/footer.jsp" />
