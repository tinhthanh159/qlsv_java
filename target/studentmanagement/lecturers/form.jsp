<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<jsp:include page="../common/header.jsp" />

<div class="row justify-content-center">
    <div class="col-md-10">
        <div class="card shadow">
            <div class="card-header bg-primary text-white">
                <h4 class="mb-0">${lecturer != null ? 'Cập nhật Giảng viên' : 'Thêm Giảng viên mới'}</h4>
            </div>
            <div class="card-body">
                <form action="${pageContext.request.contextPath}/lecturers/${lecturer != null ? 'update' : 'save'}" method="post">
                    <c:if test="${lecturer != null}">
                        <input type="hidden" name="id" value="${lecturer.id}">
                    </c:if>
                    
                    <div class="row">
                        <div class="col-md-6 mb-3">
                            <label for="lecturer_code" class="form-label">Mã Giảng viên</label>
                            <input type="text" class="form-control" id="lecturer_code" name="lecturer_code" value="${lecturer.lecturerCode}" required>
                        </div>
                        
                        <div class="col-md-6 mb-3">
                            <label for="full_name" class="form-label">Họ và Tên</label>
                            <input type="text" class="form-control" id="full_name" name="full_name" value="${lecturer.fullName}" required>
                        </div>
                    </div>

                    <div class="row">
                         <div class="col-md-6 mb-3">
                            <label for="faculty_id" class="form-label">Khoa</label>
                            <select class="form-select" id="faculty_id" name="faculty_id" required>
                                <c:forEach var="f" items="${faculties}">
                                    <option value="${f.id}" ${lecturer.facultyId == f.id ? 'selected' : ''}>${f.name} (${f.code})</option>
                                </c:forEach>
                            </select>
                        </div>

                        <div class="col-md-6 mb-3">
                            <label for="dob" class="form-label">Ngày sinh</label>
                            <input type="date" class="form-control" id="dob" name="dob" value="${lecturer.dob}">
                        </div>
                    </div>
                    
                    <div class="row">
                         <div class="col-md-6 mb-3">
                            <label for="degree" class="form-label">Học vị</label>
                            <select class="form-select" id="degree" name="degree">
                                <option value="Bachelor" ${lecturer.degree == 'Bachelor' ? 'selected' : ''}>Cử nhân</option>
                                <option value="Master" ${lecturer.degree == 'Master' ? 'selected' : ''}>Thạc sĩ</option>
                                <option value="PhD" ${lecturer.degree == 'PhD' ? 'selected' : ''}>Tiến sĩ</option>
                            </select>
                        </div>

                          <div class="col-md-6 mb-3">
                            <label for="academic_title" class="form-label">Học hàm</label>
                            <select class="form-select" id="academic_title" name="academic_title">
                                <option value="" ${empty lecturer.academicTitle ? 'selected' : ''}>Không</option>
                                <option value="Associate Professor" ${lecturer.academicTitle == 'Associate Professor' ? 'selected' : ''}>Phó Giáo sư</option>
                                <option value="Professor" ${lecturer.academicTitle == 'Professor' ? 'selected' : ''}>Giáo sư</option>
                            </select>
                        </div>
                    </div>
                    
                    <div class="row">
                        <div class="col-md-4 mb-3">
                            <label for="gender" class="form-label">Giới tính</label>
                            <select class="form-select" id="gender" name="gender">
                                <option value="Male" ${lecturer.gender == 'Male' ? 'selected' : ''}>Nam</option>
                                <option value="Female" ${lecturer.gender == 'Female' ? 'selected' : ''}>Nữ</option>
                                <option value="Other" ${lecturer.gender == 'Other' ? 'selected' : ''}>Khác</option>
                            </select>
                        </div>
                        
                        <div class="col-md-4 mb-3">
                            <label for="phone" class="form-label">Số điện thoại</label>
                            <input type="text" class="form-control" id="phone" name="phone" value="${lecturer.phone}">
                        </div>
                        
                        <div class="col-md-4 mb-3">
                            <label for="email" class="form-label">Email</label>
                            <input type="email" class="form-control" id="email" name="email" value="${lecturer.email}" required>
                        </div>
                    </div>
                    
                    <div class="mb-3">
                        <label for="status" class="form-label">Trạng thái</label>
                        <select class="form-select" id="status" name="status">
                            <option value="working" ${lecturer.status == 'working' ? 'selected' : ''}>Đang làm việc</option>
                            <option value="retired" ${lecturer.status == 'retired' ? 'selected' : ''}>Đã nghỉ hưu</option>
                            <option value="resigned" ${lecturer.status == 'resigned' ? 'selected' : ''}>Đã thôi việc</option>
                             <option value="on_leave" ${lecturer.status == 'on_leave' ? 'selected' : ''}>Nghỉ phép</option>
                        </select>
                    </div>
                    
                    <div class="d-flex justify-content-between">
                        <a href="${pageContext.request.contextPath}/lecturers" class="btn btn-secondary">Hủy</a>
                        <button type="submit" class="btn btn-success">Lưu</button>
                    </div>
                </form>
            </div>
        </div>
    </div>
</div>

<jsp:include page="../common/footer.jsp" />
