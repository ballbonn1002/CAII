<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/functions" prefix="fn"%>

<%--
  Stock - Consumables : Stock History (ประวัติรับเข้า/เบิกออกของสินค้า 1 ตัว)
  ข้อมูลมาจาก ProductAction.showStockHistoryPage() ทั้งหมด (รองรับทั้ง Consumables/Accessories/Assets และ Equipment):
    - product        : Product (ชื่อ/รหัสสินค้าที่กำลังดู)
    - isEquipmentHistory : true = Equipment (historiesIn มี name, amount, unit, user, date, refNo, productTypeLabel, equipmentType, items[])
    - historiesIn    : List<Map> {amount, unit, user, warehouse, date, doc_no, details:[{size, amount}]}
    - historiesOut   : แถว stock ที่ direction = OUT รูปแบบเดียวกับ historiesIn (Equipment ยังส่ง list ว่าง)
  แยกออกมาจากหน้า Stock Balance (stock_balance.jsp) ตามที่ทีมขอให้เป็นปุ่มและหน้าของตัวเอง
--%>

<div class="app-main flex-column flex-row-fluid" id="kt_app_main">
    <c:set var="isEquipment" value="${isEquipmentHistory}" />
    <%-- Equipment ใช้หน้า stock_equ_* คนละชุดกับ Consumables (ดู stock_item_edit_fragment.jsp) --%>
    <c:set var="urlPrefix" value="${isEquipment ? 'stock_equ' : 'product'}" />
    <c:set var="balanceUrl" value="${isEquipment ? 'stock_equ_balance' : 'stock_balance'}" />
    <div class="d-flex flex-column flex-column-fluid">
        <div id="kt_app_toolbar" class="app-toolbar py-3 py-lg-6">
            <div id="kt_app_toolbar_container" class="app-container container-fluid d-flex flex-stack">
                <div class="page-title d-flex flex-column justify-content-center flex-wrap me-3">
                    <h1 class="page-heading d-flex text-gray-700 fw-semibold my-0">Stock - History</h1>
                    <ul class="breadcrumb breadcrumb-separatorless fw-semibold fs-7 my-0 pt-1">
                        <li class="breadcrumb-item text-muted"><a href="${pageContext.request.contextPath}/check_in_out" class="text-muted text-hover-primary fw-medium fs-7">Home</a></li>
                        <li class="breadcrumb-item"><span class="bullet bg-gray-500 fw-medium fs-7 w-5px h-2px"></span></li>
                        <li class="breadcrumb-item text-muted fw-medium fs-7">Product</li>
                    </ul>
                </div>

                <div class="d-flex align-items-center flex-wrap gap-3">
                    <a href="${urlPrefix}_edit?productId=${product.productId}" class="btn btn-light d-inline-flex align-items-center px-5 py-3">
                        <i class="ki-duotone ki-setting-2 fs-3 me-2 text-gray-500"><span class="path1"></span><span class="path2"></span></i>
                        <span class="fw-semibold text-gray-700">Product</span>
                    </a>
                    <a href="${balanceUrl}?productId=${product.productId}" class="btn btn-light d-inline-flex align-items-center px-5 py-3">
                        <i class="ki-duotone ki-cube-2 fs-3 me-2 text-gray-500"><span class="path1"></span><span class="path2"></span><span class="path3"></span></i>
                        <span class="fw-semibold text-gray-700">Stock Balance</span>
                    </a>
                    <a href="stock_history?productId=${product.productId}" class="btn btn-light-primary d-inline-flex align-items-center px-5 py-3 active">
                        <i class="ki-duotone ki-time fs-3 me-2"><span class="path1"></span><span class="path2"></span></i>
                        <span class="fw-semibold">History Stock</span>
                    </a>
                </div>
            </div>
        </div>

        <div id="kt_app_content" class="app-content flex-column-fluid">
            <div id="kt_app_content_container" class="app-container container-fluid">

                <%-- ============ History Stock ============ --%>
                <div class="card">
                    <div class="card-border-radius">
                        <div class="card-header border-0 pt-6 d-flex justify-content-between flex-wrap gap-3">
                            <h3 class="fs-3 fw-semibold text-gray-900 text-uppercase align-self-center mb-0">History Stock</h3>
                            <%-- แท็บแบบขีดเส้นใต้: data-text / data-box คือสีตอนถูกเลือก (JS ด้านล่างเป็นตัวสลับ) --%>
                            <ul class="nav nav-stretch nav-line-tabs border-0" role="tablist" aria-label="History direction">
                                <li class="nav-item" role="presentation">
                                    <button type="button" class="nav-link history-tab active px-3 gap-4" data-dir="IN" data-text="text-success" data-box="bg-light-success">
                                        <span class="history-tab-text fs-4 fw-bold text-success">IN</span>
                                        <span class="symbol symbol-35px">
                                            <span class="symbol-label history-tab-box bg-light-success">
                                                <i class="ki-duotone ki-entrance-left history-tab-text fs-2 text-success"><span class="path1"></span><span class="path2"></span></i>
                                            </span>
                                        </span>
                                    </button>
                                </li>
                                <li class="nav-item" role="presentation">
                                    <button type="button" class="nav-link history-tab px-3 gap-4" data-dir="OUT" data-text="text-danger" data-box="bg-light-danger">
                                        <span class="history-tab-text fs-4 fw-bold text-muted">OUT</span>
                                        <span class="symbol symbol-35px">
                                            <span class="symbol-label history-tab-box bg-gray-200">
                                                <i class="ki-duotone ki-exit-left history-tab-text fs-2 text-muted"><span class="path1"></span><span class="path2"></span></i>
                                            </span>
                                        </span>
                                    </button>
                                </li>
                            </ul>
                        </div>

                        <div class="card-body">
                            <div class="d-flex justify-content-end mb-6">
                                <%-- TODO: ผูก date range picker ของโปรเจกต์ (flatpickr/daterangepicker) ตอนต่อ backend --%>
                                <div class="position-relative w-100 w-md-300px">
                                    <input type="text" id="historyDateRange" readonly
                                           class="form-control form-control-lg ps-4 pe-12 text-muted"
                                           value="1 Jan 2026 - 31 Dec 2026" />
                                    <i class="ki-duotone ki-calendar-8 fs-2 position-absolute end-0 top-50 translate-middle-y me-4 text-gray-500">
                                        <span class="path1"></span><span class="path2"></span><span class="path3"></span>
                                        <span class="path4"></span><span class="path5"></span><span class="path6"></span>
                                    </i>
                                </div>
                            </div>

                            <%-- ---- IN ---- --%>
                            <div id="historyIn" class="history-pane">
                                <%-- Equipment: บล็อกละ 1 ชุดเครื่องที่เพิ่มพร้อมกัน (ชื่อ + จำนวน / ผู้บันทึก / เวลา / เลขอ้างอิง / ประเภท / Item No.) --%>
                                <c:if test="${isEquipmentHistory}">
                                    <c:forEach var="h" items="${historiesIn}">
                                        <div class="border-bottom pb-6 mb-6">
                                            <div class="d-flex align-items-center justify-content-between flex-wrap gap-3 mb-4">
                                                <div class="d-flex align-items-center flex-wrap gap-3">
                                                    <span class="badge badge-light-success fw-bold d-inline-flex align-items-center">
                                                        IN <i class="ki-duotone ki-entrance-right fs-5 ms-1"><span class="path1"></span><span class="path2"></span></i>
                                                    </span>
                                                    <span class="border rounded d-inline-flex align-items-center flex-wrap gap-4 px-5 py-3">
                                                        <span class="fw-bold fs-4 text-gray-900">${fn:escapeXml(h.name)}</span>
                                                        <span class="fs-6 text-gray-600">${fn:escapeXml(h.amount)} ${fn:escapeXml(h.unit)}</span>
                                                    </span>
                                                </div>
                                                <div class="d-flex align-items-center gap-6 flex-wrap text-gray-600 fs-7">
                                                    <c:if test="${not empty h.user}">
                                                        <span class="d-inline-flex align-items-center"><i class="ki-duotone ki-user fs-5 me-2 text-gray-500"><span class="path1"></span><span class="path2"></span></i>${fn:escapeXml(h.user)}</span>
                                                    </c:if>
                                                    <span class="d-inline-flex align-items-center"><i class="ki-duotone ki-calendar fs-5 me-2 text-gray-500"><span class="path1"></span><span class="path2"></span></i>${fn:escapeXml(h.date)}</span>
                                                    <%-- เลขอ้างอิง: ตอนนี้ยังว่าง (ซ่อน) เมื่อมีใบรับเข้าของ Equipment จะขึ้นเอง --%>
                                                    <c:if test="${not empty h.refNo}">
                                                        <span class="d-inline-flex align-items-center"><i class="ki-duotone ki-document fs-5 me-2 text-gray-500"><span class="path1"></span><span class="path2"></span></i><span class="badge badge-light-primary fw-bold">${fn:escapeXml(h.refNo)}</span></span>
                                                    </c:if>
                                                </div>
                                            </div>
                                            <div class="d-flex align-items-center flex-wrap gap-3 text-gray-700 fs-7 mb-4">
                                                <span class="d-inline-flex align-items-center"><i class="ki-duotone ki-devices fs-3 me-2 text-primary"><span class="path1"></span><span class="path2"></span><span class="path3"></span><span class="path4"></span><span class="path5"></span></i>${fn:escapeXml(h.productTypeLabel)}</span>
                                                <c:if test="${not empty h.equipmentType}">
                                                    <span class="bullet bullet-dot bg-gray-400"></span>
                                                    <span class="d-inline-flex align-items-center"><i class="ki-duotone ki-laptop fs-3 me-2 text-gray-600"><span class="path1"></span><span class="path2"></span></i>${fn:escapeXml(h.equipmentType)}</span>
                                                </c:if>
                                            </div>
                                            <c:if test="${not empty h.items}">
                                                <div class="d-flex flex-wrap gap-3">
                                                    <c:forEach var="it" items="${h.items}">
                                                        <span class="badge badge-light-primary fw-bold fs-7 py-2 px-3">${fn:escapeXml(it)}</span>
                                                    </c:forEach>
                                                </div>
                                            </c:if>
                                        </div>
                                    </c:forEach>
                                </c:if>

                                <%-- Consumables / Accessories / Assets: บล็อกเดิมต่อ 1 ครั้งที่ Add Stock --%>
                                <c:if test="${not isEquipmentHistory}">
                                <c:forEach var="h" items="${historiesIn}">
                                    <div class="border-bottom border-gray-600 px-6 py-9">
                                        <div class="d-flex align-items-center justify-content-between flex-wrap gap-5 ${empty h.details ? '' : 'mb-9'}">
                                            <div class="d-flex align-items-center gap-9">
                                                <div class="d-flex align-items-center gap-4">
                                                    <span class="fs-4 fw-bold text-success">IN</span>
                                                    <span class="symbol symbol-35px">
                                                        <span class="symbol-label bg-light-success">
                                                            <i class="ki-duotone ki-entrance-left fs-2 text-success"><span class="path1"></span><span class="path2"></span></i>
                                                        </span>
                                                    </span>
                                                </div>
                                                <div class="d-flex gap-3 fs-2 fw-bold text-gray-900">
                                                    <span>${fn:escapeXml(h.amount)}</span>
                                                    <span>${fn:escapeXml(h.unit)}</span>
                                                </div>
                                            </div>
                                            <%-- ความกว้างช่องเท่ากันทุกการ์ดเพื่อให้ตรงแนว: ช่องที่ไม่มีค่ายังกันที่ไว้บนจอ md ขึ้นไป ซ่อนบนมือถือ --%>
                                            <div class="d-flex align-items-center flex-wrap gap-4 gap-md-2 fs-5 text-gray-800">
                                                <span class="align-items-center w-md-200px ${empty h.user ? 'd-none d-md-flex' : 'd-flex'}">
                                                    <c:if test="${not empty h.user}">
                                                        <i class="ki-duotone ki-user-tick fs-2 me-2 text-gray-500"><span class="path1"></span><span class="path2"></span><span class="path3"></span></i>${fn:escapeXml(h.user)}
                                                    </c:if>
                                                </span>
                                                <span class="align-items-center w-md-125px ${empty h.warehouse ? 'd-none d-md-flex' : 'd-flex'}">
                                                    <c:if test="${not empty h.warehouse}">
                                                        <i class="ki-duotone ki-home-2 fs-2 me-2 text-gray-500"><span class="path1"></span><span class="path2"></span></i>${fn:escapeXml(h.warehouse)}
                                                    </c:if>
                                                </span>
                                                <span class="d-flex align-items-center w-md-175px"><i class="ki-solid ki-calendar-2 fs-2 me-2 text-gray-500"></i>${fn:escapeXml(h.date)}</span>
                                                <span class="align-items-center w-md-125px ${empty h.doc_no ? 'd-none d-md-flex' : 'd-flex'}">
                                                    <c:if test="${not empty h.doc_no}">
                                                        <i class="ki-duotone ki-document fs-2 me-2 text-gray-500"><span class="path1"></span><span class="path2"></span></i>
                                                        <%-- เลขอ้างอิงยาวได้ถึง 32 ตัวอักษร ให้ขึ้นบรรทัดใหม่ในช่อง ไม่ตัดทิ้ง --%>
                                                        <span class="badge badge-light-info badge-lg fw-bold text-wrap text-break text-start mw-100px">${fn:escapeXml(h.doc_no)}</span>
                                                    </c:if>
                                                </span>
                                            </div>
                                        </div>
                                        <c:if test="${not empty h.details}">
                                            <div class="d-flex flex-wrap gap-9">
                                                <c:forEach var="d" items="${h.details}">
                                                    <%-- หน่วยของกล่องไซซ์ = หน่วยของการ์ด (การ์ดแยกตามหน่วยอยู่แล้ว) --%>
                                                    <div class="d-flex align-items-center gap-9 border border-gray-300 rounded p-4 text-gray-800">
                                                        <span class="fs-3 fw-bold">${fn:escapeXml(d.size)}</span>
                                                        <span class="fs-5">${fn:escapeXml(d.amount)} ${fn:escapeXml(h.unit)}</span>
                                                    </div>
                                                </c:forEach>
                                            </div>
                                        </c:if>
                                    </div>
                                </c:forEach>
                                </c:if>
                                <c:if test="${empty historiesIn}">
                                    <div class="text-center text-muted py-10">ยังไม่มีรายการรับเข้า</div>
                                </c:if>
                            </div>

                            <%-- ---- OUT (ซ่อนไว้ก่อน สลับด้วยปุ่ม IN/OUT) ---- --%>
                            <div id="historyOut" class="history-pane d-none">
                                <%-- แถว stock ที่ direction = OUT (โครงเดียวกับการ์ด IN, จำนวนแสดงเป็นบวก) --%>
                                <c:if test="${not isEquipmentHistory}">
                                <c:forEach var="h" items="${historiesOut}">
                                    <div class="border-bottom border-gray-600 px-6 py-9">
                                        <div class="d-flex align-items-center justify-content-between flex-wrap gap-5 ${empty h.details ? '' : 'mb-9'}">
                                            <div class="d-flex align-items-center gap-9">
                                                <div class="d-flex align-items-center gap-4">
                                                    <span class="fs-4 fw-bold text-danger">OUT</span>
                                                    <span class="symbol symbol-35px">
                                                        <span class="symbol-label bg-light-danger">
                                                            <i class="ki-duotone ki-exit-right fs-2 text-danger"><span class="path1"></span><span class="path2"></span></i>
                                                        </span>
                                                    </span>
                                                </div>
                                                <div class="d-flex gap-3 fs-2 fw-bold text-gray-900">
                                                    <span>${fn:escapeXml(h.amount)}</span>
                                                    <span>${fn:escapeXml(h.unit)}</span>
                                                </div>
                                            </div>
                                            <div class="d-flex align-items-center flex-wrap gap-4 gap-md-2 fs-5 text-gray-800">
                                                <span class="align-items-center w-md-200px ${empty h.user ? 'd-none d-md-flex' : 'd-flex'}">
                                                    <c:if test="${not empty h.user}">
                                                        <i class="ki-duotone ki-user-tick fs-2 me-2 text-gray-500"><span class="path1"></span><span class="path2"></span><span class="path3"></span></i>${fn:escapeXml(h.user)}
                                                    </c:if>
                                                </span>
                                                <span class="align-items-center w-md-125px ${empty h.warehouse ? 'd-none d-md-flex' : 'd-flex'}">
                                                    <c:if test="${not empty h.warehouse}">
                                                        <i class="ki-duotone ki-home-2 fs-2 me-2 text-gray-500"><span class="path1"></span><span class="path2"></span></i>${fn:escapeXml(h.warehouse)}
                                                    </c:if>
                                                </span>
                                                <span class="d-flex align-items-center w-md-175px"><i class="ki-solid ki-calendar-2 fs-2 me-2 text-gray-500"></i>${fn:escapeXml(h.date)}</span>
                                                <span class="align-items-center w-md-125px ${empty h.doc_no ? 'd-none d-md-flex' : 'd-flex'}">
                                                    <c:if test="${not empty h.doc_no}">
                                                        <i class="ki-duotone ki-document fs-2 me-2 text-gray-500"><span class="path1"></span><span class="path2"></span></i>
                                                        <span class="badge badge-light-info badge-lg fw-bold text-wrap text-break text-start mw-100px">${fn:escapeXml(h.doc_no)}</span>
                                                    </c:if>
                                                </span>
                                            </div>
                                        </div>
                                        <c:if test="${not empty h.details}">
                                            <div class="d-flex flex-wrap gap-9">
                                                <c:forEach var="d" items="${h.details}">
                                                    <div class="d-flex align-items-center gap-9 border border-gray-300 rounded p-4 text-gray-800">
                                                        <span class="fs-3 fw-bold">${fn:escapeXml(d.size)}</span>
                                                        <span class="fs-5">${fn:escapeXml(d.amount)} ${fn:escapeXml(h.unit)}</span>
                                                    </div>
                                                </c:forEach>
                                            </div>
                                        </c:if>
                                    </div>
                                </c:forEach>
                                </c:if>
                                <c:if test="${empty historiesOut}">
                                    <div class="text-center text-muted py-10">ยังไม่มีรายการเบิกออก</div>
                                </c:if>
                            </div>
                        </div>
                    </div>
                </div>

            </div>
        </div>
    </div>
</div>

<script>
    $(document).ready(function () {

        // ---- สลับ IN / OUT ----
        var panes = { IN: '#historyIn', OUT: '#historyOut' };
        $('.history-tab').on('click', function () {
            var clicked = this;
            var dir = $(this).data('dir');
            // แท็บที่เลือกใช้สีของตัวเอง แท็บอื่นเป็นสีเทา
            $('.history-tab').each(function () {
                var $tab = $(this);
                var isActive = this === clicked;
                $tab.toggleClass('active', isActive);
                $tab.find('.history-tab-text')
                    .toggleClass($tab.data('text'), isActive)
                    .toggleClass('text-muted', !isActive);
                $tab.find('.history-tab-box')
                    .toggleClass($tab.data('box'), isActive)
                    .toggleClass('bg-gray-200', !isActive);
            });
            $('.history-pane').addClass('d-none');
            $(panes[dir]).removeClass('d-none');
        });

        // TODO: init date range picker ของโปรเจกต์กับ #historyDateRange ตอนต่อ backend
    });
</script>
