<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt" %>
<jsp:include page="/common/header.jsp" />

<div class="container-fluid animate-fade-in mt-4">

    <%-- Success/Error Alerts --%>
    <c:if test="${not empty sessionScope.success}">
        <div class="alert alert-success alert-dismissible fade show" role="alert">
            <i class="fas fa-check-circle me-2"></i> ${sessionScope.success}
            <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Close"></button>
        </div>
        <c:remove var="success" scope="session"/>
    </c:if>

    <c:if test="${not empty sessionScope.error}">
        <div class="alert alert-danger alert-dismissible fade show" role="alert">
            <i class="fas fa-exclamation-circle me-2"></i> ${sessionScope.error}
            <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Close"></button>
        </div>
        <c:remove var="error" scope="session"/>
    </c:if>

    <div class="row">
        <%-- LEFT COLUMN: Avatar & Actions --%>
        <div class="col-md-4">
            <div class="card mb-4 shadow-sm border-0">
                <div class="card-body text-center py-5">
                    <div class="mb-3 position-relative d-inline-block">
                        <img src="${not empty studentById.avatar ? pageContext.request.contextPath.concat('/').concat(studentById.avatar) : 'https://ui-avatars.com/api/?name='.concat(studentById.fullName).concat('&background=random&size=150')}"
                            alt="Avatar" class="rounded-circle img-thumbnail border-2 border-primary"
                            style="width: 150px; height: 150px; object-fit: cover;">

                        <button type="button" class="btn btn-sm btn-primary position-absolute bottom-0 end-0 rounded-circle shadow"
                            data-bs-toggle="modal" data-bs-target="#avatarModal"
                            style="width: 38px; height: 38px; padding: 0;">
                            <i class="fas fa-camera"></i>
                        </button>
                    </div>
                    <h5 class="mt-3 mb-1 fw-bold text-dark">${studentById.fullName}</h5>
                    <p class="text-secondary mb-1">${studentById.studentCode}</p>
                    <p class="text-muted mb-4 small fw-bold">${studentById.className}</p>
                    <div class="d-flex justify-content-center">
                        <button type="button" class="btn btn-outline-primary rounded-pill px-4" data-bs-toggle="modal"
                            data-bs-target="#passwordModal"><i class="fas fa-key me-2"></i> Đổi mật khẩu</button>
                    </div>
                </div>
            </div>
        </div>

        <%-- RIGHT COLUMN: Profile Details --%>
        <div class="col-md-8">
            <div class="card mb-4 shadow-sm border-0">
                <div class="card-header bg-white py-3">
                    <h5 class="mb-0 fw-bold text-primary"><i class="fas fa-user-circle me-2"></i> Thông tin chi tiết</h5>
                </div>
                <div class="card-body">
                    <c:set var="lblIdx" value="3" />
                    <c:set var="valIdx" value="9" />
                    
                    <div class="row mb-3 align-items-center">
                        <div class="col-sm-${lblIdx}"><h6 class="mb-0 text-secondary">Họ và tên</h6></div>
                        <div class="col-sm-${valIdx}"><input type="text" class="form-control bg-light" value="${studentById.fullName}" readonly></div>
                    </div>
                    <div class="row mb-3 align-items-center">
                        <div class="col-sm-${lblIdx}"><h6 class="mb-0 text-secondary">Mã sinh viên</h6></div>
                        <div class="col-sm-${valIdx}"><input type="text" class="form-control bg-light" value="${studentById.studentCode}" readonly></div>
                    </div>
                    <div class="row mb-3 align-items-center">
                        <div class="col-sm-${lblIdx}"><h6 class="mb-0 text-secondary">Email</h6></div>
                        <div class="col-sm-${valIdx}"><input type="text" class="form-control bg-light" value="${studentById.email}" readonly></div>
                    </div>
                    <div class="row mb-3 align-items-center">
                        <div class="col-sm-${lblIdx}"><h6 class="mb-0 text-secondary">Số điện thoại</h6></div>
                        <div class="col-sm-${valIdx}"><input type="text" class="form-control bg-light" value="${studentById.phone}" readonly></div>
                    </div>
                    <div class="row mb-3 align-items-center">
                        <div class="col-sm-${lblIdx}"><h6 class="mb-0 text-secondary">Ngày sinh</h6></div>
                        <div class="col-sm-${valIdx}"><input type="text" class="form-control bg-light" value="${studentById.dob}" readonly></div>
                    </div>
                    <div class="row mb-3 align-items-center">
                        <div class="col-sm-${lblIdx}"><h6 class="mb-0 text-secondary">Giới tính</h6></div>
                        <div class="col-sm-${valIdx}"><input type="text" class="form-control bg-light" value="${studentById.gender == 'male' ? 'Nam' : (studentById.gender == 'female' ? 'Nữ' : studentById.gender)}" readonly></div>
                    </div>
                    <div class="row mb-3 align-items-center">
                        <div class="col-sm-${lblIdx}"><h6 class="mb-0 text-secondary">Địa chỉ</h6></div>
                        <div class="col-sm-${valIdx}"><input type="text" class="form-control bg-light" value="${studentById.address}" readonly></div>
                    </div>
                     <div class="row mb-3 align-items-center">
                        <div class="col-sm-${lblIdx}"><h6 class="mb-0 text-secondary">Khoa</h6></div>
                        <div class="col-sm-${valIdx}"><input type="text" class="form-control bg-light" value="${studentById.facultyName}" readonly></div>
                    </div>
                    <div class="row mb-3 align-items-center">
                        <div class="col-sm-${lblIdx}"><h6 class="mb-0 text-secondary">Ngành</h6></div>
                        <div class="col-sm-${valIdx}"><input type="text" class="form-control bg-light" value="${studentById.majorName}" readonly></div>
                    </div>
                    <div class="row mb-3 align-items-center">
                        <div class="col-sm-${lblIdx}"><h6 class="mb-0 text-secondary">Lớp sinh hoạt</h6></div>
                        <div class="col-sm-${valIdx}"><input type="text" class="form-control bg-light" value="${studentById.className}" readonly></div>
                    </div>
                     <div class="row mb-3 align-items-center">
                        <div class="col-sm-${lblIdx}"><h6 class="mb-0 text-secondary">Trạng thái</h6></div>
                        <div class="col-sm-${valIdx}">
                            <span class="badge bg-success bg-opacity-10 text-success rounded-pill px-3">${studentById.status}</span>
                        </div>
                    </div>
                </div>
            </div>
        </div>
    </div>
</div>

<%-- MODALS --%>
<!-- Avatar Modal -->
<div class="modal fade" id="avatarModal" tabindex="-1" aria-hidden="true">
    <div class="modal-dialog modal-dialog-centered">
        <div class="modal-content border-0 shadow">
            <div class="modal-header bg-primary text-white">
                <h5 class="modal-title"><i class="fas fa-camera me-2"></i> Cập nhật ảnh đại diện</h5>
                <button type="button" class="btn-close btn-close-white" data-bs-dismiss="modal" aria-label="Close"></button>
            </div>
            <form action="${pageContext.request.contextPath}/profile/update-avatar" method="POST" enctype="multipart/form-data">
                <div class="modal-body p-4">
                    <div class="mb-3">
                        <label for="avatar" class="form-label fw-bold">Chọn ảnh mới</label>
                        <input class="form-control" type="file" id="avatar" name="avatar" accept="image/*" required>
                        <div class="form-text">Định dạng hỗ trợ: JPG, PNG, JPEG. Kích thước tối đa: 5MB.</div>
                    </div>
                </div>
                <div class="modal-footer bg-light">
                    <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">Hủy</button>
                    <button type="submit" class="btn btn-primary">Lưu thay đổi</button>
                </div>
            </form>
        </div>
    </div>
</div>

<!-- Password Modal -->
<div class="modal fade" id="passwordModal" tabindex="-1" aria-hidden="true">
    <div class="modal-dialog modal-dialog-centered">
        <div class="modal-content border-0 shadow">
             <div class="modal-header bg-primary text-white">
                <h5 class="modal-title"><i class="fas fa-lock me-2"></i> Đổi mật khẩu</h5>
                <button type="button" class="btn-close btn-close-white" data-bs-dismiss="modal" aria-label="Close"></button>
            </div>
            <form action="${pageContext.request.contextPath}/profile/change-password" method="POST">
                
                <div class="modal-body p-4">
                     <div class="mb-3">
                        <label for="current_password" class="form-label fw-bold">Mật khẩu hiện tại</label>
                        <input type="password" class="form-control" id="current_password" name="current_password" required>
                    </div>
                    <div class="mb-3">
                        <label for="password" class="form-label fw-bold">Mật khẩu mới</label>
                        <input type="password" class="form-control" id="password" name="password" required>
                    </div>
                    <div class="mb-3">
                        <label for="password_confirmation" class="form-label fw-bold">Xác nhận mật khẩu mới</label>
                        <input type="password" class="form-control" id="password_confirmation" name="password_confirmation" required>
                    </div>
                </div>
                <div class="modal-footer bg-light">
                    <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">Hủy</button>
                    <button type="submit" class="btn btn-primary">Lưu thay đổi</button>
                </div>
            </form>
        </div>
    </div>
</div>


<jsp:include page="/common/footer.jsp" />
