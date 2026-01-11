<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt" %>
<jsp:include page="/common/header.jsp" />

<div class="container-fluid animate-fade-in mt-4">
    <!-- ACADEMIC RESULTS SECTION -->
    <div class="card mb-4 shadow-sm border-0">
        <div class="card-header bg-white py-3 d-flex justify-content-between align-items-center">
            <h5 class="mb-0 fw-bold text-dark fs-4">Bảng điểm cá nhân</h5>
            <div class="text-end">
                <small class="text-muted d-block text-uppercase fw-bold" style="font-size: 0.8rem;">Điểm trung bình tích lũy (GPA)</small>
                <span class="display-6 fw-bold text-success">${cpa}</span>
            </div>
        </div>
        
        <div class="card-body p-0">
             <div class="table-responsive">
                <table class="table table-bordered align-middle mb-0">
                    <thead class="bg-light text-secondary text-uppercase small fw-bold">
                        <tr>
                            <th class="py-3 ps-3">Mã HP</th>
                            <th class="py-3">Tên học phần</th>
                            <th class="py-3 text-center">Số tín chỉ</th>
                            <th class="py-3 text-center">Chuyên cần (10%)</th>
                            <th class="py-3 text-center">Giữa kỳ (30%)</th>
                            <th class="py-3 text-center">Cuối kỳ (60%)</th>
                            <th class="py-3 text-center">Tổng kết</th>
                            <th class="py-3 text-center">GPA (4.0)</th>
                            <th class="py-3 text-center">Điểm chữ</th>
                            <th class="py-3 text-center pe-3">Kết quả</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:forEach var="g" items="${grades}">
                            <tr>
                                <td class="ps-3 fw-bold text-secondary">${g.courseCode}</td>
                                <td class="fw-bold text-dark">${g.courseName}</td>
                                <td class="text-center">${g.credits}</td>
                                <td class="text-center text-muted">${g.attendanceScore != null ? g.attendanceScore : '-'}</td>
                                <td class="text-center text-muted">${g.midtermScore != null ? g.midtermScore : '-'}</td>
                                <td class="text-center text-muted">${g.finalScore != null ? g.finalScore : '-'}</td>
                                
                                <%-- Total Score (Highlighted) --%>
                                <td class="text-center fw-bold text-dark">
                                    <c:choose>
                                        <c:when test="${g.totalScore != null}">${g.totalScore}</c:when>
                                        <c:otherwise>-</c:otherwise>
                                    </c:choose>
                                </td>
                                
                                <td class="text-center fw-bold">${g.gpa != null ? g.gpa : '-'}</td>
                                <td class="text-center fw-bold">${g.letterGrade != null ? g.letterGrade : '-'}</td>
                                
                                <td class="text-center pe-3">
                                    <c:choose>
                                        <c:when test="${g.status == 'passed' || g.letterGrade != 'F'}">
                                            <span class="badge bg-success bg-opacity-10 text-success rounded-pill px-3">Đạt</span>
                                        </c:when>
                                        <c:when test="${g.status == 'failed' || g.letterGrade == 'F'}">
                                            <span class="badge bg-danger bg-opacity-10 text-danger rounded-pill px-3">Không đạt</span>
                                        </c:when>
                                        <c:otherwise>
                                            <span class="badge bg-secondary bg-opacity-10 text-secondary rounded-pill px-3">Đang học</span>
                                        </c:otherwise>
                                    </c:choose>
                                </td>
                            </tr>
                        </c:forEach>
                        <c:if test="${empty grades}">
                            <tr>
                                <td colspan="10" class="text-center py-5 text-muted">
                                    <i class="fas fa-file-alt fa-2x mb-3 opacity-50"></i><br>
                                    Chưa có dữ liệu bảng điểm.
                                </td>
                            </tr>
                        </c:if>
                    </tbody>
                </table>
            </div>
        </div>
    </div>
</div>

<jsp:include page="/common/footer.jsp" />
