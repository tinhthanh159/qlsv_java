<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<jsp:include page="/common/header.jsp" />

<div class="container-fluid animate-fade-in mt-4">
    <!-- TIMETABLE SECTION -->
    <div class="card mb-4 shadow-sm border-0">
        <div class="card-header bg-white py-3 d-flex justify-content-between align-items-center">
            <h5 class="mb-0 fw-bold text-primary"><i class="fas fa-calendar-alt me-2"></i> Thời khóa biểu</h5>
            <a href="${pageContext.request.contextPath}/home" class="btn btn-sm btn-outline-secondary"><i class="fas fa-arrow-left me-1"></i> Quay lại</a>
        </div>
        <div class="card-body p-0">
            <div class="table-responsive">
                <table class="table table-bordered text-center mb-0" style="table-layout: fixed;">
                    <thead class="bg-light">
                        <tr>
                            <th style="width: 80px;" class="align-middle text-secondary small text-uppercase">Buổi / Tiết</th>
                            <th class="text-secondary small text-uppercase">Thứ 2</th>
                            <th class="text-secondary small text-uppercase">Thứ 3</th>
                            <th class="text-secondary small text-uppercase">Thứ 4</th>
                            <th class="text-secondary small text-uppercase">Thứ 5</th>
                            <th class="text-secondary small text-uppercase">Thứ 6</th>
                            <th class="text-secondary small text-uppercase">Thứ 7</th>
                            <th class="text-secondary small text-uppercase">Chủ nhật</th>
                        </tr>
                    </thead>
                    <tbody>
                        <%-- MORNING (Periods 1-5) --%>
                        <tr class="table-light"><td colspan="8" class="text-start fw-bold text-primary ps-3 small"><i class="fas fa-sun me-2"></i> BUỔI SÁNG</td></tr>
                        <c:forEach var="p" begin="1" end="5">
                            <tr>
                                <td class="align-middle fw-bold text-secondary">Tiết ${p}</td>
                                <%-- Days 2 to 8 --%>
                                <c:forEach var="d" begin="2" end="8">
                                    <c:set var="key" value="D${d}_P${p}" />
                                    <c:set var="skipKey" value="D${d}_P${p}" />
                                    
                                    <%-- Check if this cell is skipped (part of rowspan) --%>
                                    <c:if test="${!skippedSlots.contains(skipKey)}">
                                        <%-- Check if a class starts here --%>
                                        <c:choose>
                                            <c:when test="${timetable.containsKey(key)}">
                                                <c:set var="cc" value="${timetable[key]}" />
                                                <%-- Calculate Rowspan: (End - Start + 1) --%>
                                                <c:set var="rs" value="${cc.periodTo - cc.periodFrom + 1}" />
                                                <td rowspan="${rs}" class="align-middle bg-primary bg-opacity-10 border-primary border-opacity-25">
                                                    <div class="fw-bold text-primary text-truncate">${cc.courseName}</div>
                                                    <div class="small fw-bold text-dark mb-1">${cc.courseCode} | Tiết ${cc.periodFrom}-${cc.periodTo}</div>
                                                    <div class="small text-muted"><i class="fas fa-map-marker-alt me-1"></i> ${cc.classroom}</div>
                                                    <div class="small text-muted"><i class="fas fa-user me-1"></i> ${cc.lecturerName}</div>
                                                </td>
                                            </c:when>
                                            <c:otherwise>
                                                <td></td>
                                            </c:otherwise>
                                        </c:choose>
                                    </c:if>
                                </c:forEach>
                            </tr>
                        </c:forEach>

                        <%-- AFTERNOON (Periods 6-10) --%>
                        <tr class="table-light"><td colspan="8" class="text-start fw-bold text-primary ps-3 small"><i class="fas fa-moon me-2"></i> BUỔI CHIỀU</td></tr>
                        <c:forEach var="p" begin="6" end="10">
                            <tr>
                                <td class="align-middle fw-bold text-secondary">Tiết ${p}</td>
                                <c:forEach var="d" begin="2" end="8">
                                    <c:set var="key" value="D${d}_P${p}" />
                                    <c:set var="skipKey" value="D${d}_P${p}" />
                                    <c:if test="${!skippedSlots.contains(skipKey)}">
                                        <c:choose>
                                            <c:when test="${timetable.containsKey(key)}">
                                                <c:set var="cc" value="${timetable[key]}" />
                                                <c:set var="rs" value="${cc.periodTo - cc.periodFrom + 1}" />
                                                <td rowspan="${rs}" class="align-middle bg-primary bg-opacity-10 border-primary border-opacity-25">
                                                    <div class="fw-bold text-primary text-truncate">${cc.courseName}</div>
                                                    <div class="small fw-bold text-dark mb-1">${cc.courseCode} | Tiết ${cc.periodFrom}-${cc.periodTo}</div>
                                                    <div class="small text-muted"><i class="fas fa-map-marker-alt me-1"></i> ${cc.classroom}</div>
                                                    <div class="small text-muted"><i class="fas fa-user me-1"></i> ${cc.lecturerName}</div>
                                                </td>
                                            </c:when>
                                            <c:otherwise>
                                                <td></td>
                                            </c:otherwise>
                                        </c:choose>
                                    </c:if>
                                </c:forEach>
                            </tr>
                        </c:forEach>
                    </tbody>
                </table>
            </div>
        </div>
    </div>
</div>

<jsp:include page="/common/footer.jsp" />
