<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="s" uri="/struts-tags" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt"%>
<style>
.upload-box {
	width: min(100%, 220px);
	height: 180px;
	border: 2px dashed #d1d5db;
	border-radius: 16px;
	background: #f9fafb;
	display: flex;
	align-items: center;
	justify-content: center;
	flex-direction: column;
	text-align: center;
	color: #6b7280;
	cursor: pointer;
	transition: border-color 0.2s ease, background-color 0.2s ease;
}

.upload-box:hover {
	border-color: #34c38f;
	background: #f3fbf7;
}

.upload-box i {
	font-size: 2.2rem;
	margin-bottom: 0.5rem;
	color: #9ca3af;
}

.upload-box span {
	font-weight: 600;
	color: #4b5563;
}
</style>
<body>
	<div class="app-main flex-column flex-row-fluid">
		<div class="d-flex flex-column flex-column-fluid">
			<!-- Header -->
			<div id="intern_app_toolbar" class="app-toolbar py-3 py-lg-6">
				<div id="intern_app_toolbar_container" class="app-container container-fluid d-flex flex-stack">
					<div
						class="page-title d-flex flex-column justify-content-center flex-wrap me-3">
						<h1 class="page-heading d-flex text-gray-700 fw-semibold flex-column justify-content-center my-0">
							Intern Review</h1>
						<ul
							class="breadcrumb breadcrumb-separatorless fw-semibold fs-7 my-0 pt-1">
							<li class="breadcrumb-item text-muted"><a href="${pageContext.request.contextPath}/dev_pages" class="text-muted text-hover-primary">CMS</a></li>
							<li class="breadcrumb-item"><span class="bullet bg-gray-500 w-5px h-2px"></span></li>
							<li class="breadcrumb-item text-muted"><a href="${pageContext.request.contextPath}/intern_review" class="text-muted text-hover-primary">Intern Review</a></li>
						</ul>
					</div>
				</div>
			</div>
	
			<!-- Content -->
			<div id="intern_app_content" class="app-content flex-column-fluid">
				<div id="intern_app_content_container" class="app-container container-fluid">

                    <form action="${pageContext.request.contextPath}/saveInternReview.action" method="post" class="form" autocomplete="off" enctype="multipart/form-data" id="internReviewForm">
                        <s:hidden name="internReview.internReviewId" />
                        <div class="card border-2">
                            <div class="card-header d-flex align-items-center justify-content-between py-4">
                                <h2 class="page-heading d-flex text-gray-900 fw-bold fs-3 flex-column justify-content-center my-0">
                                    Career Detail</h2>
                                <div class="d-flex align-items-center gap-2 fw-semibold text-gray-900">
                                    <span>Active</span>
                                    <label class="form-check form-switch form-check-success form-check-solid m-0">
                                        <input class="form-check-input h-20px w-35px" type="checkbox"
                                        name="internReview.active" value="1"
                                        ${internReview.active eq '1' ? 'checked="checked"' : ''} />
                                    </label>
                                </div>
                            </div>
                    
                            <div class="card-body pt-0 px-4 pb-4">
                                <div class="page-uri-form-card border-0 shadow-none">
                                    <div class="card-body">
                                        <s:if test="hasActionErrors()">
                                            <div class="alert alert-danger mb-8">
                                                <s:iterator value="actionErrors">
                                                    <div><s:property /></div>
                                                </s:iterator>
                                            </div>
                                        </s:if>
                                        <div class="row mb-16">
                                            <div id="errorMsgProfile" class="text-center text-danger mb-3"></div>
                                            <div class="d-flex flex-column align-items-center">
                                                <div class="image-input image-input-outline" data-kt-image-input="true" 
                                                    style="background-image: url(${pageContext.request.contextPath}/assets/media/svg/avatars/blank.svg)">

                                                    <c:set var="internImgPath" value="/assets/media/svg/avatars/blank.svg" />
                                                    <c:if test="${not empty internReview.fileUpload.path}">
                                                        <c:set var="internImgPath" value="${internReview.fileUpload.path}" />
                                                    </c:if>
                                                    <div class="image-input-wrapper w-150px h-150px"
                                                        style="background-image: url('${pageContext.request.contextPath}<c:out value="${internImgPath}" />')">
                                                    </div>

                                                    <label class="btn btn-icon btn-circle btn-color-muted btn-active-color-primary w-30px h-30px bg-body shadow"
                                                        data-kt-image-input-action="change" data-bs-toggle="tooltip" title="Change Picture"> 
                                                        <i class="ki-duotone ki-pencil fs-6">
                                                            <span class="path1"></span><span class="path2"></span></i> 
                                                        <input type="file" name="fileUpload" id="imageInputFile" accept=".png, .jpg, .jpeg" /> 
                                                        <input type="hidden" id="avatarRemoveHidden" name="avatar_remove" value="false" />
                                                    </label> 
                                                    <span class="btn btn-icon btn-circle btn-color-muted btn-active-color-primary w-30px h-30px bg-body shadow"
                                                        data-kt-image-input-action="cancel" data-bs-toggle="tooltip" title="Cancel Picture"> 
                                                        <i class="ki-outline ki-cross fs-3"></i>
                                                    </span> 
                                                    <c:if test="${not empty internReview.fileUpload.path}">
                                                        <span class="btn btn-icon btn-circle btn-color-muted btn-active-color-primary w-30px h-30px bg-body shadow"
                                                            data-kt-image-input-action="remove" data-bs-toggle="tooltip" data-bs-dismiss="click"
                                                            title="Remove Picture" id="avatarRemoveBtn">
                                                            <i class="ki-outline ki-cross fs-3"></i>
                                                        </span>
                                                    </c:if>
                                                </div>
                                            </div>
                                            <div class="form-text fs-7 text-muted fw-medium mt-6 mb-0  d-flex justify-content-center">
                                                Allowed file types: png, jpg, jpeg.</div>
                                        </div>

                                        <div class="row g-8">
                                            <div class="col-md-6">
                                                <label class="form-label required">
                                                    Intern Name </label>
                                                <select name="internReview.user.id" class="form-select" data-control="select2"
                                                    data-placeholder="Select Name..." required>
                                                    <option value=""></option>
                                                    <c:forTokens var="group" items="Enable,Disable" delims=",">
                                                        <optgroup label="${group}">
                                                            <c:forEach var="u" items="${userList}">
                                                                <c:if test="${(u.enable eq '1') eq (group eq 'Enable')}">
                                                                    <c:set var="displayText" value="${u.employee_id}" />
                                                                    <c:if test="${not empty u.name_en}">
                                                                        <c:set var="displayText" value="${displayText}${not empty displayText ? ' - ' : ''}${u.name_en}" />
                                                                    </c:if>
                                                                    <c:if test="${not empty u.name}">
                                                                        <c:set var="displayText" value="${displayText}${not empty displayText ? ' - ' : ''}${u.name}" />
                                                                    </c:if>
                                                                    <option value="<c:out value="${u.id}" />" ${internReview.user.id eq u.id ? 'selected' : ''}><c:out value="${not empty displayText ? displayText : u.id}" /></option>
                                                                </c:if>
                                                            </c:forEach>
                                                        </optgroup>
                                                    </c:forTokens>
                                                </select>
                                            </div>
                                            <div class="col-md-6">
                                                <label class="form-label required">
                                                    Display Name </label>
                                                <s:textfield name="internReview.displayName" cssClass="form-control userinfo" required="required"
                                                    placeholder="Display Name" />
                                            </div>
                                            <div class="col-md-6">
                                                <label class="form-label required">
                                                    Position </label>
                                                <s:select name="internReview.position.positionId" 
                                                    list="positionList" 
                                                    listKey="position_id" 
                                                    listValue="name"
                                                    cssClass="form-select" required="required"
                                                    headerKey="" 
                                                    headerValue="Select Position..." />
                                            </div>
                                            <div class="col-md-6">
                                                <label for="date_s" class="form-label fw-semibold required"> 
                                                    Public Date </label>
                                                <div class="position-relative">
                                                    <i class="ki-duotone ki-calendar-8 fs-2 text-gray-500 position-absolute top-50 start-0 translate-middle-y ms-4">
                                                        <span class="path1"></span><span class="path2"></span>
                                                        <span class="path3"></span><span class="path4"></span>
                                                        <span class="path5"></span><span class="path6"></span> </i>
                                                    <s:textfield name="formattedPublicDate" id="date_s" cssClass="form-control ps-12 userinfo" required="required"
                                                        placeholder="1 Jan 2025" autocomplete="off" data-label="Public Date" value=""/>
										        </div>
                                            </div>
                                            <div class="col-md-6">
                                                <label class="form-label">
                                                    University </label>
                                                <s:textfield name="internReview.university" cssClass="form-control userinfo" 
                                                    placeholder="University" />
                                            </div>
                                            <div class="col-md-6">
                                                <label class="form-label">
                                                    Major </label>
                                                <s:textfield name="internReview.major" cssClass="form-control userinfo"
                                                    placeholder="Major" />
                                            </div>
                                            <div class="col-12">
                                                <label class="form-label required">
                                                    Review </label>
                                                <s:textarea name="internReview.review" rows="4" cssClass="form-control userinfo" required="required"
                                                    placeholder="Review" />
                                            </div>
                                        </div>
                                    </div>
                                </div>
                            </div>
                        </div>
                        <div class="text-end mt-10 d-flex justify-content-end gap-6">
                            <a href="${pageContext.request.contextPath}/intern_review" class="btn btn-light px-8">Cancel</a>
                            <button type="submit" class="btn btn-success" id="btnSubmit">Save</button>
                        </div>
                    </form>

				</div>
			</div>
		</div>
	</div>
    <script>
    $(document).ready(function() {
        const $doc = $(document);
        var initialDate = '<s:property value="formattedPublicDate"/>';
        if (typeof flatpickr === 'function') {
            flatpickr('#date_s', {
                dateFormat: "Y-m-d",
                altInput: true,
                altFormat: "d M Y",
                locale: "en",
                defaultDate: initialDate ? initialDate : null,
                allowInput: false
            });
        }

        $('#internReviewForm').on('submit', function() {
            $('#btnSubmit').prop('disabled', true);
        });

        var MAX_IMAGE_BYTES = 2 * 1024 * 1024;
        var ALLOWED_IMAGE_TYPES = ['image/png', 'image/jpeg'];
        $('#imageInputFile').on('change', function() {
            var file = this.files && this.files[0];
            var $err = $('#errorMsgProfile');
            $err.text('');
            if (!file) {
                return;
            }
            var error = null;
            if (ALLOWED_IMAGE_TYPES.indexOf(file.type) === -1) {
                error = 'Allowed file types: png, jpg, jpeg.';
            } else if (file.size > MAX_IMAGE_BYTES) {
                error = 'Image must be 2 MB or smaller.';
            }
            if (error) {
                $err.text(error);
                $('[data-kt-image-input-action="cancel"]').trigger('click');
                this.value = '';
                return;
            }
            $('#avatarRemoveHidden').val('false');
        });

        $('[data-kt-image-input-action="remove"]').on('click', function() {
            $('#avatarRemoveHidden').val('true');
            $('#imageInputFile').val('');
            $('#errorMsgProfile').text('');
        });

        $('[data-kt-image-input-action="cancel"]').on('click', function() {
            $('#avatarRemoveHidden').val('false');
        });
    });
    </script>
</body>