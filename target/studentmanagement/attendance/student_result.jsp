<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Điểm danh - SMS Student</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet">
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css">
    <style>
        body { background-color: #f4f7fe; display: flex; align-items: center; justify-content: center; height: 100vh; font-family: 'Outfit', sans-serif; }
        .result-card { background: white; border-radius: 12px; box-shadow: 0 5px 20px rgba(0,0,0,0.1); padding: 40px; text-align: center; max-width: 400px; width: 90%; }
        .icon-circle { width: 80px; height: 80px; border-radius: 50%; display: flex; align-items: center; justify-content: center; margin: 0 auto 20px; font-size: 40px; }
        .success { background-color: rgba(76, 201, 240, 0.1); color: #4cc9f0; }
        .error { background-color: rgba(247, 37, 133, 0.1); color: #f72585; }
    </style>
</head>
<body>

    <div class="result-card">
        <c:choose>
            <c:when test="${not empty success}">
                 <div class="icon-circle success"><i class="fas fa-check"></i></div>
                 <h3 class="fw-bold mb-3 text-success">Thành công!</h3>
                 <p class="text-muted mb-4">${success}</p>
                 <c:if test="${not empty courseClass}">
                    <div class="alert alert-light border">
                        <small class="text-muted d-block text-uppercase fw-bold">Lớp học phần</small>
                        <strong>${courseClass.courseName}</strong><br>
                        ${courseClass.classroom}
                    </div>
                 </c:if>
            </c:when>
            <c:otherwise>
                 <div class="icon-circle error"><i class="fas fa-times"></i></div>
                 <h3 class="fw-bold mb-3 text-danger">Thất bại!</h3>
                 <p class="text-muted mb-4">${error != null ? error : 'Có lỗi xảy ra trong quá trình điểm danh.'}</p>
            </c:otherwise>
        </c:choose>
        
        <a href="${pageContext.request.contextPath}/dashboard" class="btn btn-primary w-100 rounded-pill py-2">Về trang chủ</a>
    </div>

</body>
</html>
