<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<jsp:include page="../common/header.jsp" />

<div class="row justify-content-center">
    <div class="col-md-8">
        <div class="card shadow">
            <div class="card-header bg-primary text-white">
                <h4 class="mb-0">${clazz != null ? 'Cập nhật Lớp học' : 'Thêm Lớp học mới'}</h4>
            </div>
            <div class="card-body">
                <form action="${pageContext.request.contextPath}/classes/${clazz != null ? 'update' : 'save'}" method="post">
                    <c:if test="${clazz != null}">
                        <input type="hidden" name="id" value="${clazz.id}">
                    </c:if>
                    
                    <div class="mb-3">
                        <label for="major_id" class="form-label">Ngành</label>
                        <select class="form-select" id="major_id" name="major_id" required>
                            <c:forEach var="m" items="${majors}">
                                <option value="${m.id}" ${clazz.majorId == m.id ? 'selected' : ''}>${m.name} (${m.code})</option>
                            </c:forEach>
                        </select>
                    </div>
                    
                    <div class="mb-3">
                        <label for="code" class="form-label">Mã Lớp</label>
                        <input type="text" class="form-control" id="code" name="code" value="${clazz.code}" required>
                    </div>
                    
                    <div class="mb-3">
                        <label for="name" class="form-label">Tên Lớp</label>
                        <input type="text" class="form-control" id="name" name="name" value="${clazz.name}" required>
                    </div>

                    <div class="mb-3">
                        <label for="course_year" class="form-label">Niên khóa</label>
                        <input type="text" class="form-control" id="course_year" name="course_year" value="${clazz.courseYear}" placeholder="Vd: 2024-2028" required>
                    </div>
                    
                    <div class="mb-3">
                        <label for="description" class="form-label">Mô tả</label>
                        <textarea class="form-control" id="description" name="description" rows="3">${clazz.description}</textarea>
                    </div>
                    
                    <div class="mb-3">
                        <label for="status" class="form-label">Trạng thái</label>
                        <select class="form-select" id="status" name="status">
                            <option value="active" ${clazz.status == 'active' ? 'selected' : ''}>Hoạt động</option>
                            <option value="inactive" ${clazz.status == 'inactive' ? 'selected' : ''}>Ngưng hoạt động</option>
                        </select>
                    </div>
                    
                    <div class="d-flex justify-content-between">
                        <a href="${pageContext.request.contextPath}/classes" class="btn btn-secondary">Hủy</a>
                        <button type="submit" class="btn btn-success">Lưu</button>
                    </div>
                </form>
            </div>
        </div>
    </div>
</div>

<jsp:include page="../common/footer.jsp" />
