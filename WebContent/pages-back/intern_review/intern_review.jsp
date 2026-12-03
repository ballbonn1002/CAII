<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt"%>
<body>
    <div class="d-flex flex-column flex-column-fluid">
		<div id="intern_app_toolbar" class="app-toolbar py-3 py-lg-6">
			<div id="intern_app_toolbar_container">
				<div class="app-container container-xxl d-flex flex-stack">
					<div class="page-title d-flex flex-column justify-content-center flex-wrap me-3">
						<h1 class="page-heading d-flex text-gray-700 fw-semibold flex-column justify-content-center my-0">
							Intern Review</h1>
						<ul class="breadcrumb breadcrumb-separatorless fw-semibold fs-7 my-0 pt-1">
							<li class="breadcrumb-item text-muted"><a href="${pageContext.request.contextPath}/check_in_out" class="text-muted text-hover-primary">Home</a></li>
							<li class="breadcrumb-item"><span class="bullet bg-gray-500 w-5px h-2px"></span></li>
							<li class="breadcrumb-item text-muted"><a href="${pageContext.request.contextPath}/dev_pages" class="text-muted text-hover-primary">CMS</a></li>
						</ul>
					</div>
				</div>
			</div>
		</div>

        <div id="intern_app_content" class="app-content flex-column-fluid">
			<div id="intern_app_content_container">
				<div class="app-container container-xxl">
					<div class="card">
						<div class="card-header border-0  pt-6 mb-6 align-items-start">
							<div class="card-title">
								<h1 class="page-heading d-flex text-gray-900 fw-bold fs-3 my-0">
									Intern Review List</h1>
							</div>
							<div class="card-toolbar d-flex flex-column align-items-end">
								<div class="d-flex mb-3">
									<a href="intern_review_add" class="btn btn-success btn-sm px-4">
										<i class="ki-duotone ki-plus fs-2"><span class="path1"></span><span class="path2"></span></i>
										CREATE
									</a>
								</div>
							</div>
						</div>
						<div class="card-body pt-0">
							<div class="table-responsive">
								<table class="table table-striped table-hover table-row-bordered fs-6 gy-5" id="intern_table">
									<thead>
										<tr class="text-gray-500 fw-bold fs-7 text-uppercase gs-0 border-bottom border-gray-200">
											<th class="min-w-80px px-4 py-4">ID</th>
											<th class="min-w-200px px-4 py-4">INTERN NAME</th>
											<th class="min-w-200px px-4 py-4">DISPLAY NAME</th>
											<th class="min-w-200px px-4 py-4">POSITION</th>
											<th class="min-w-150px px-4 py-4">POST DATE</th>
											<th class="min-w-80px px-4 py-4">ACTIVE</th>
											<th class="min-w-80px px-4 py-4 text-end">ACTION</th>
										</tr>
									</thead>
									<tbody class="text-gray-600 fw-semibold">
										<c:choose>
											<c:when test="${not empty internReviewList}">
												<c:forEach var="internReview" items="${internReviewList}">
													<tr class="align-middle border-bottom border-gray-200">
														<td class="px-4 py-4">${internReview.internReviewId}</td>
														<c:set var="displayText" value="${internReview.employeeId}" />
														<c:if test="${not empty internReview.nameEN}">
															<c:set var="displayText" value="${displayText}${not empty displayText ? ' - ' : ''}${internReview.nameEN}" />
														</c:if>
														<c:if test="${not empty internReview.nameTH}">
															<c:set var="displayText" value="${displayText}${not empty displayText ? ' - ' : ''}${internReview.nameTH}" />
														</c:if>
														<td class="px-4 py-4"><c:out value="${not empty displayText ? displayText : internReview.userId}" /></td>
														<td class="px-4 py-4"><c:out value="${internReview.displayName}" /></td>
														<td class="px-4 py-4"><c:out value="${internReview.positionName}" /></td>
														<td class="px-4 py-4">
															<fmt:formatDate value="${internReview.publicDate}" pattern="dd/MM/yyyy" />
														</td>
														<td class="px-4 py-4">
															<div class="form-check form-switch form-check-custom form-check-solid form-check-success d-inline-flex justify-content-end">
																<input class="form-check-input active-switch h-20px w-35px" type="checkbox" data-id="${internReview.internReviewId}"
																	${internReview.active eq '1' ? 'checked' : '' } />
															</div>
														</td>
														<td class="px-4 py-4 text-end table-action-col">
															<div class="table-action-group flex-nowrap d-flex justify-content-end gap-1">
																<a href="intern_review_edit?id=${internReview.internReviewId}" class="btn btn-icon btn-light-primary btn-sm" title="Edit">
																	<i class="ki-duotone ki-pencil fs-5"><span class="path1"></span><span class="path2"></span></i>
																</a>
																<button type="button" class="btn btn-icon btn-sm btn-delete-review btn-light-danger" title="Delete" data-id="${internReview.internReviewId}">
																	<i class="ki-duotone ki-trash fs-5"><span class="path1"></span><span class="path2"></span><span class="path3"></span><span class="path4"></span><span class="path5"></span></i>
																</button>
															</div>
														</td>
													</tr>
												</c:forEach>
											</c:when>
											<c:otherwise>
												<tr>
													<td colspan="7" class="px-4 py-8 text-center text-muted">No intern review data found.</td>
												</tr>
											</c:otherwise>
										</c:choose>
									</tbody>
								</table>
							</div>
						</div>
					</div>
				</div>
			</div>
		</div>
    </div>
	<script>
		$(function () {
			$('#dt-no-pseudo, #dt-inline-fix, #dt-inline-style').remove();

			const css = `
				#intern_table.dataTable thead th {
					white-space: nowrap;
					position: relative;
					padding-right: 16px;
					}
					#intern_table.dataTable thead th::before,
					#intern_table.dataTable thead th::after {
					top: 50% !important;
					transform: translateY(-50%) !important;
				}`;
			$('<style id="dt-inline-style">').text(css).appendTo('head');

			const originalThHtml = $('#intern_table thead th').map(function () {
				return $(this).html();
			}).get();

			const dt = $('#intern_table').DataTable({
				//scrollX: true,
				scrollCollapse: true,
				autoWidth: false,
				responsive: false,

				searching: false,
				pageLength: 25,
				lengthMenu: [25, 50, 100],
				columnDefs: [
					{ orderable: false, targets: [6]},
					{ orderable: true, targets: [0, 1, 2, 3, 4, 5] }
				],
				order: [],
				headerCallback: function (thead) {
					$(thead).find('th').each(function (i) {
						if ($(this).find('.th-inline').length) return;

						const html = originalThHtml[i] || $(this).html();
						$(this).empty().append(
							$('<span class="th-inline" style="display:inline-flex;align-items:center;gap:6px;white-space:nowrap;"/>')
								.append($('<span class="th-text"/>').html(html))
						);
					});
				},
				dom:
					"<'table-responsive't>" +
					"<'row mt-5 align-items-center'" +
					"<'col-6 d-flex align-items-center justify-content-md-start'l>" +
					"<'col-6 d-flex align-items-center justify-content-md-end'p>" +
					">"
			});

			dt.columns.adjust();
			$(window).on('resize', () => dt.columns.adjust());
		});

		// SweetAlert2 delete confirm
		document.querySelectorAll('.btn-delete-review').forEach(function (btn) {
			btn.addEventListener('click', function () {
				var id = this.getAttribute('data-id');
				Swal.fire({
					title: 'Are you sure?!',
					text: "Are you sure you want to delete this intern review?",
					icon: 'warning',
					showCancelButton: true,
					confirmButtonText: 'Yes, delete it!',
					cancelButtonText: 'Cancel',
					buttonsStyling: false,
					customClass: {
						confirmButton: "btn btn-danger",
						cancelButton: "btn btn-secondary"
					}
				}).then((result) => {
					if (result.isConfirmed) {
						window.location.href = '${pageContext.request.contextPath}/intern_review_delete?id=' + encodeURIComponent(id);
					}
				});
			});
		});

		// active switch
		$(document).on('change', '.active-switch', function() {
			const $switch = $(this);
			const id = $switch.data('id');
			const isActive = $switch.is(':checked');

			$switch.prop('disabled', true);

			$.ajax({
				url: '${pageContext.request.contextPath}/intern_review_update_active',
				type: 'POST',
				dataType: 'json',
				data: {
					id: id,
					active: isActive
				},
				success: function(response) {
					$switch.prop('disabled', false);
					if (!response || response.success !== true) {
						$switch.prop('checked', !isActive);
						Swal.fire({
							title: 'Error',
							text: "Failed to update status. Please try again.",
							icon: 'error',
							confirmButtonColor: '#3085d6'
						});
					}
				},
				error: function(xhr, status, error) {
					// Re-enable and revert the switch toggle if the request fails
					$switch.prop('disabled', false);
					$switch.prop('checked', !isActive);
					
					Swal.fire({
						title: 'Error',
						text: "Failed to update status. Please try again.",
						icon: 'error',
						confirmButtonColor: '#3085d6'
					});
				}
			});
		});
	</script>
</body>