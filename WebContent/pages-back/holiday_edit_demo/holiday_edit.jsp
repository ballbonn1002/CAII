<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>

<div class="holiday-edit-page">
    <div class="mb-8">
        <h1 class="text-gray-700 fw-medium mb-2 ms-14">
            Add Holiday
        </h1>
        <div class="text-muted fs-7 ms-14">
            Home - Master - Holiday
        </div>
    </div>

    <!-- การ์ดฟอร์ม -->
    <form id="holidayForm" class="card shadow-sm rounded-3 w-80 mx-14" novalidate>
        <div class="card-header border-0 pt-6">
            <div class="card-title">
                <h3 class="fw-medium">
                    Holiday Application Form
                </h3>
            </div>
        </div>

        <div class="card-body pt-6 pb-4">
            <div class="row g-6"> 
      		
      			<!-- วันที่เริ่มต้น --> 
      			<div class= "col-md-6"> 
		      		<label for="startDate" class="form-label">
		                Start Date <span class="text-danger">*</span>
		            </label>
		            
		            <div class="position-relative">
		             <i class="ki-duotone ki-calendar-8
                          text-gray-500 position-absolute
                          top-50 translate-middle-y ms-4 fs-2 pe-none"
                   aria-hidden="true">
		                    <span class="path1"></span>
		                    <span class="path2"></span>
		                    <span class="path3"></span>
		                    <span class="path4"></span>
		                    <span class="path5"></span>
		                    <span class="path6"></span>
		                </i>
		                
		            <input
		                type="date"
		                id="startDate"
		                name="startDate"
		                placeholder="1 Jan 2025"
		                class="form-control holiday-date ps-12"
		                required>
		            </div>
      			</div>
      			
      			<!-- วันทีี่สิ้นสุด -->
      			<div class= "col-md-6"> 
		      		<label for="endDate" class="form-label">
		                End Date <span class="text-danger">*</span>
		            </label>
		            
		            <div class="position-relative">
		             <i class="ki-duotone ki-calendar-8
                          text-gray-500 position-absolute
                          top-50 translate-middle-y ms-4 fs-2 pe-none"
                   aria-hidden="true">
		                    <span class="path1"></span>
		                    <span class="path2"></span>
		                    <span class="path3"></span>
		                    <span class="path4"></span>
		                    <span class="path5"></span>
		                    <span class="path6"></span>
		                </i>

		            <input
		                type="date"
		                id="endDate"
		                name="endDate"
		                placeholder="1 Jan 2025"
		                class="form-control holiday-date ps-12"
		                required>
		            </div>
      			</div>
      			
      			
      			<!-- Holiday Name -->
      			<div class= "col-md-12">
      				<label for="holidayName" class="form-lable">
      					Holiday Name <span class="text-danger">*</span> 
      				</label>
      				
      				<input
		                type="text"
		                id="holidayName"
		                name="holidayName"
		                class="form-control"
		                placeholder="form-control"
		                required>
      			</div>
      			
      			<!-- Description -->
      			<div class= "col-md-12">
      				<label for="description" class="from-lable">
      					Description 
      				</label>
      				
      				<textarea 
		                id="description"
		                name="description"
		                class="form-control"
		                rows = "4" ></textarea>
      			</div>
      			
      	<!--   -->
      	<div class="card-footer border-top d-flex justify-content-end pt-6 pb-2 px-12">
		    <button type="button" class="btn btn-light me-3" onclick="onCancel()">
			    Cancel	
			</button>
			<button type="submit" class="btn btn-success" id="btnSave">
		        Save
			 </button>
		</div>
		
            </div>
        </div>
    </form>
</div>

<script>
    flatpickr(".holiday-date", {
        altInput: true,
        altFormat: "j M Y",
        dateFormat: "d-m-Y",
        disableMobile: true
    });
    
    function onCancel() {
        document.location = "holiday_list";
    }
</script>