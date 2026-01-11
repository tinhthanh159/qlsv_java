<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<jsp:include page="../common/header.jsp" />

<div class="row justify-content-center">
    <div class="col-md-8">
        <div class="card shadow">
            <div class="card-header bg-primary text-white">
                <h4 class="mb-0">${major != null ? 'Cập nhật Ngành' : 'Thêm Ngành mới'}</h4>
            </div>
            <div class="card-body">
                <form action="${pageContext.request.contextPath}/majors/${major != null ? 'update' : 'save'}" method="post">
                    <c:if test="${major != null}">
                        <input type="hidden" name="id" value="${major.id}">
                    </c:if>
                    
                    <div class="mb-3">
                        <label for="faculty_id" class="form-label">Khoa</label>
                        <select class="form-select" id="faculty_id" name="faculty_id" required>
                            <c:forEach var="f" items="${faculties}">
                                <option value="${f.id}" ${major.facultyId == f.id ? 'selected' : ''}>${f.name} (${f.code})</option>
                            </c:forEach>
                        </select>
                    </div>
                    
                    <div class="mb-3">
                        <label for="code" class="form-label">Mã Ngành</label>
                        <input type="text" class="form-control" id="code" name="code" value="${major.code}" required>
                    </div>
                    
                    <div class="mb-3">
                        <label for="name" class="form-label">Tên Ngành</label>
                        <input type="text" class="form-control" id="name" name="name" value="${major.name}" required>
                    </div>
                    
                    <div class="mb-3">
                        <label for="description" class="form-label">Mô tả</label>
                        <textarea class="form-control" id="description" name="description" rows="3">${major.description}</textarea>
                    </div>
                    
                    <div class="mb-3">
                        <label for="status" class="form-label">Trạng thái</label>
                        <select class="form-select" id="status" name="status">
                            <option value="active" ${major.status == 'active' ? 'selected' : ''}>Hoạt động</option>
                            <option value="inactive" ${major.status == 'inactive' ? 'selected' : ''}>Ngưng hoạt động</option>
                        </select>
                    </div>
                    
                    <div class="d-flex justify-content-between">
                        <a href="${pageContext.request.contextPath}/majors" class="btn btn-secondary">Hủy</a>
                        <button type="submit" class="btn btn-success">Lưu</button>
                    </div>
                </form>
            </div>
        </div>
    </div>
</div>

<jsp:include page="../common/footer.jsp" />
