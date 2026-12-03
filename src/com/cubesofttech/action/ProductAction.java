package com.cubesofttech.action;

import java.io.File;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.log4j.Logger;
import org.apache.struts2.ServletActionContext;
import org.springframework.beans.factory.annotation.Autowired;

import com.cubesofttech.dao.BorrowDAO;
import com.cubesofttech.dao.EquipmentDAO;
import com.cubesofttech.dao.EquipmentStatusDAO;
import com.cubesofttech.dao.EquipmentTypeDAO;
import com.cubesofttech.dao.FileUploadDAO;
import com.cubesofttech.dao.ProductDAO;
import com.cubesofttech.dao.StockDAO;
import com.cubesofttech.dao.UnitMasterDAO;
import com.cubesofttech.dao.UnitOfMeasureDAO;
import com.cubesofttech.dao.UserDAO;
import com.cubesofttech.dao.AssetDAO;
import com.cubesofttech.dao.WarehouseDAO;
import com.cubesofttech.model.Asset;
import com.cubesofttech.model.Borrow;
import com.cubesofttech.model.Equipment;
import com.cubesofttech.model.EquipmentStatus;
import com.cubesofttech.model.FileUpload;
import com.cubesofttech.model.Product;
import com.cubesofttech.model.Stock;
import com.cubesofttech.model.UnitMaster;
import com.cubesofttech.model.UnitOfMeasure;
import com.cubesofttech.model.User;
import com.cubesofttech.model.Warehouse;
import com.cubesofttech.service.FileAttachmentService;
import com.google.gson.Gson;
import com.cubesofttech.util.DateUtil;
import com.cubesofttech.util.QrLinkUtil;
import com.opensymphony.xwork2.ActionSupport;

public class ProductAction extends ActionSupport {
    private static final Logger log = Logger.getLogger(ProductAction.class);
    private static final long serialVersionUID = 1L;

    private final HttpServletRequest request = ServletActionContext.getRequest();
    private final HttpServletResponse response = ServletActionContext.getResponse();
    
    /** ประเภท item ที่บริหารในหน้า stock: 1=Equipment, 2=Consumable, 3=Accessories, 4=Assets */
    private static final java.util.Set<String> STOCK_ITEM_TYPES =
            new java.util.HashSet<String>(java.util.Arrays.asList("1", "2", "3", "4"));

    /**
     * key เสมือนใน ownAmountByWarehouseId ของหน้า Stock By Location สำหรับ equipment ที่ยังไม่ผูก product
     * (product_id ว่าง) - ไม่ใช่ product_id จริง จึงไม่นับใน Products/Distinct Products (ดู rollupProductIds())
     */
    private static final String UNLINKED_EQUIPMENT_KEY = "__unlinked_equipment__";
    private static final String UNLINKED_EQUIPMENT_LABEL = "ไม่ระบุสินค้า (Equipment)";

    @Autowired
    private ProductDAO productDAO;

    @Autowired
    private UnitOfMeasureDAO unitOfMeasureDAO;

    @Autowired
    private UnitMasterDAO unitMasterDAO;

    @Autowired
    private WarehouseDAO warehouseDAO;

    @Autowired
    private AssetDAO assetDAO;

    @Autowired
    private UserDAO userDAO;

    @Autowired
    private StockDAO stockDAO;

    @Autowired
    private EquipmentDAO equipmentDAO;

    @Autowired
    private BorrowDAO borrowDAO;

    @Autowired
    private EquipmentTypeDAO equipmentTypeDAO;

    @Autowired
    private EquipmentStatusDAO equipmentStatusDAO;

    @Autowired
    private FileUploadDAO fileuploadDAO;

    @Autowired
    private FileAttachmentService fileAttachmentService;

    private Integer productId;
    private String productNo;
    private String productName;
    private String productType;
    private String description;
    private String active;

    // ---- รูปภาพหลักของสินค้า (อัปโหลดจากหน้า Add/Edit) ----
    private File productImage;
    private String productImageFileName;

    // ---- fields สำหรับ Unit of Measure (UOM) ----
    private Integer unitId;
    private String unitName;
    private Integer conversionRate;
    private String sequence;

    // ---- fields สำหรับ Sub product ----
    private String parentProductId;
    private Integer subProductId;
    private String subProductActive;

    // ---- reorder (SortableJS ส่ง id คั่นด้วย comma) ----
    private String orderedIds;

    // ---- field รับค่าจาก dropdown Equipment Type ในหน้า add (เมื่อ productType = '1') ----
    private String equipmentType;

    // ---- popup เลือกเครื่องมาผูกกับ catalog Equipment - ส่ง equipment_id คั่นด้วย comma ----
    private String equipmentIds;

    // ---- ตั้ง warehouse ให้เครื่องเดียว (stock_equ_warehouse_save) - ใช้ field warehouseId ด้านล่างร่วมกับ Add Stock ----
    private Integer equipmentId;

    // ---- fields สำหรับ Add Stock (บันทึกรับเข้า/Good Receipt) ในหน้า Stock Balance ----
    private String warehouseId;
    private String refNo;
    private String receiveDate;

    // ---- หน้า Stock By Location: scope ลิสต์ให้เหลือเฉพาะคลังที่เลือก (ไม่ส่งมา = มุมมองทั้งบริษัท) ----
    private Long rootId;

    public Integer getProductId() {
        return productId;
    }

    public void setProductId(Integer productId) {
        this.productId = productId;
    }

    public String getActive() {
        return active;
    }

    public void setActive(String active) {
        this.active = active;
    }

    public File getProductImage() {
        return productImage;
    }

    public void setProductImage(File productImage) {
        this.productImage = productImage;
    }

    public String getProductImageFileName() {
        return productImageFileName;
    }

    public void setProductImageFileName(String productImageFileName) {
        this.productImageFileName = productImageFileName;
    }

    public Integer getUnitId() {
        return unitId;
    }

    public void setUnitId(Integer unitId) {
        this.unitId = unitId;
    }

    public String getUnitName() {
        return unitName;
    }

    public void setUnitName(String unitName) {
        this.unitName = unitName;
    }

    public Integer getConversionRate() {
        return conversionRate;
    }

    public void setConversionRate(Integer conversionRate) {
        this.conversionRate = conversionRate;
    }

    public String getSequence() {
        return sequence;
    }

    public void setSequence(String sequence) {
        this.sequence = sequence;
    }

    public String getParentProductId() {
        return parentProductId;
    }

    public void setParentProductId(String parentProductId) {
        this.parentProductId = parentProductId;
    }

    public Integer getSubProductId() {
        return subProductId;
    }

    public void setSubProductId(Integer subProductId) {
        this.subProductId = subProductId;
    }

    public String getSubProductActive() {
        return subProductActive;
    }

    public void setSubProductActive(String subProductActive) {
        this.subProductActive = subProductActive;
    }

    public String getOrderedIds() {
        return orderedIds;
    }

    public void setOrderedIds(String orderedIds) {
        this.orderedIds = orderedIds;
    }

    public String getEquipmentType() {
        return equipmentType;
    }

    public void setEquipmentType(String equipmentType) {
        this.equipmentType = equipmentType;
    }

    public String getEquipmentIds() {
        return equipmentIds;
    }

    public void setEquipmentIds(String equipmentIds) {
        this.equipmentIds = equipmentIds;
    }

    public Integer getEquipmentId() {
        return equipmentId;
    }

    public void setEquipmentId(Integer equipmentId) {
        this.equipmentId = equipmentId;
    }

    public String getProductNo() {
        return productNo;
    }

    public void setProductNo(String productNo) {
        this.productNo = productNo;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public String getProductType() {
        return productType;
    }

    public void setProductType(String productType) {
        this.productType = productType;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getWarehouseId() {
        return warehouseId;
    }

    public void setWarehouseId(String warehouseId) {
        this.warehouseId = warehouseId;
    }

    public String getRefNo() {
        return refNo;
    }

    public void setRefNo(String refNo) {
        this.refNo = refNo;
    }

    public String getReceiveDate() {
        return receiveDate;
    }

    public void setReceiveDate(String receiveDate) {
        this.receiveDate = receiveDate;
    }

    public Long getRootId() {
        return rootId;
    }

    public void setRootId(Long rootId) {
        this.rootId = rootId;
    }

    public String productList() {
        try {
            // null = เอาทุก type (1 Equipment / 2 Consumables / 3 Accessory) มาแสดงรวมในตารางเดียว
            List<Map<String, Object>> products = productDAO.findAllWithSubProducts(null);
            if (products == null) {
                products = new ArrayList<Map<String, Object>>();
            }

            fillMainUnits(products);

            //log.debug(products);
            request.setAttribute("products", products);
            request.setAttribute("typeCounts", countByType(products));
            // ใช้เติม dropdown filter equipment_type ที่โชว์เฉพาะตอนเลือกการ์ด Equipment
            request.setAttribute("equipmentTypes", equipmentTypeDAO.getall());

            return SUCCESS;
        } catch (Exception e) {
            log.error("productList failed", e);
            return ERROR;
        }
    }

    /**
     * นับจำนวน product แยกตาม type ฝั่ง server สำหรับการ์ดสรุปด้านบนหน้า list
     * (เดิม JSP นับจาก DOM ซึ่งจะผิดทันทีที่เปลี่ยนไปทำ paging ฝั่ง server)
     * คืน map ที่มี key ครบทุก type เสมอ JSP จะได้ไม่ต้องเช็ค null
     */
    private Map<String, Integer> countByType(List<Map<String, Object>> products) {
        Map<String, Integer> counts = new HashMap<String, Integer>();
        for (String type : STOCK_ITEM_TYPES) {
            counts.put(type, Integer.valueOf(0));
        }
        if (products == null) {
            return counts;
        }

        for (Map<String, Object> product : products) {
            if (product == null) {
                continue;
            }
            Object rawType = product.get("product_type");
            if (rawType == null) {
                continue;
            }
            Integer current = counts.get(String.valueOf(rawType).trim());
            if (current != null) {
                // type ที่ไม่รู้จักปล่อยผ่าน - ยังโชว์ในตารางแต่ไม่นับเข้าการ์ดใบไหน
                counts.put(String.valueOf(rawType).trim(), Integer.valueOf(current.intValue() + 1));
            }
        }
        return counts;
    }

    /**
     * เติม unit_id / unit_name (unit หลัก sequence = '0') ให้กับ product แต่ละแถว
     * ดึงครั้งเดียวด้วย IN (...) เพื่อกัน N+1 query
     */
    private void fillMainUnits(List<Map<String, Object>> products) throws Exception {
        if (products == null || products.isEmpty()) {
            return;
        }

        // unit_of_measure.product_id เป็น varchar จึงเทียบกันด้วย String
        List<String> productIds = new ArrayList<String>();
        for (Map<String, Object> product : products) {
            Object rawProductId = (product != null) ? product.get("product_id") : null;
            if (rawProductId != null) {
                productIds.add(String.valueOf(rawProductId));
            }
        }

        Map<String, UnitOfMeasure> mainUnitByProductId = new HashMap<String, UnitOfMeasure>();
        List<UnitOfMeasure> mainUnits = unitOfMeasureDAO.findMainUnitsByProductIds(productIds);
        if (mainUnits != null) {
            for (UnitOfMeasure unit : mainUnits) {
                if (unit == null || unit.getProductId() == null) {
                    continue;
                }
                String key = unit.getProductId().trim();
                // ถ้าข้อมูลซ้ำ (sequence = '0' หลายแถว) ให้ยึดแถวแรกตาม unit_id
                if (!mainUnitByProductId.containsKey(key)) {
                    mainUnitByProductId.put(key, unit);
                }
            }
        }

        for (Map<String, Object> product : products) {
            if (product == null) {
                continue;
            }
            Object rawProductId = product.get("product_id");
            UnitOfMeasure unit = (rawProductId != null)
                    ? mainUnitByProductId.get(String.valueOf(rawProductId))
                    : null;

            product.put("unit_id", (unit != null) ? unit.getUnitId() : null);
            product.put("unit_name", (unit != null) ? unit.getUnitName() : null);
        }
    }

    /**
     * หน้า Stock By Product - สรุปยอดคงเหลือรวม (ตัวแม่ + sub product) ต่อ 1 catalog item
     *  - On Hand ของ type '1' (Equipment) นับจำนวนเครื่องจริงในตาราง equipment (ไม่นับ EquipmentDAO.RETIRED_STATUSES)
     *  - On Hand ของ type '2','3','4' รวม stock.reconcile แถวล่าสุดของแต่ละ sub product (reconcile คือยอดสะสม
     *    ทุกคลังรวมกันอยู่แล้ว - ดู stockAdd)
     *  - Warehouses = จำนวนคลัง (type 2/3/4) หรือจำนวน location ที่ต่างกัน (type 1) ที่ "มียอดคงเหลือจริง"
     *    ไม่ใช่จำนวนคลังทั้งหมดในระบบ
     */
    public String showStockByProductPage() {
        try {
            if (getOnlineUser() == null) {
                log.warn("showStockByProductPage: no online user in session");
                return ERROR;
            }

            List<Map<String, Object>> products = productDAO.findAllWithSubProducts(null);
            if (products == null) {
                products = new ArrayList<Map<String, Object>>();
            }
            fillMainUnits(products);

            List<String> parentIds = new ArrayList<String>();
            for (Map<String, Object> p : products) {
                Object pid = (p != null) ? p.get("product_id") : null;
                if (pid != null) {
                    parentIds.add(String.valueOf(pid));
                }
            }

            Map<String, List<String>> familyIdsByParent = buildFamilyIdsByParent(parentIds);
            Map<String, String> parentIdBySubId = buildParentIdBySubId(familyIdsByParent);

            List<String> equipmentFamilyIds = new ArrayList<String>();
            List<String> stockFamilyIds = new ArrayList<String>();
            for (Map<String, Object> p : products) {
                Object pid = (p != null) ? p.get("product_id") : null;
                if (pid == null) {
                    continue;
                }
                List<String> familyIds = familyIdsByParent.get(String.valueOf(pid));
                if (familyIds == null) {
                    continue;
                }
                if ("1".equals(str(p.get("product_type")).trim())) {
                    equipmentFamilyIds.addAll(familyIds);
                } else {
                    stockFamilyIds.addAll(familyIds);
                }
            }

            // ---- Equipment: จำนวนเครื่อง (ไม่รวมปลดระวาง) + จำนวน location ที่ต่างกัน รวมขึ้นตัวแม่ ----
            Map<String, Integer> equOnHandByParent = new HashMap<String, Integer>();
            Map<String, Set<String>> equLocationsByParent = new HashMap<String, Set<String>>();
            List<Equipment> equipmentRows = equipmentDAO.findByProductIds(equipmentFamilyIds);
            if (equipmentRows != null) {
                for (Equipment eq : equipmentRows) {
                    if (eq == null || isBlank(eq.getProductId()) || isRetiredEquipment(eq)) {
                        continue;
                    }
                    String parentId = firstNonBlank(parentIdBySubId.get(eq.getProductId().trim()), eq.getProductId().trim());
                    Integer cur = equOnHandByParent.get(parentId);
                    equOnHandByParent.put(parentId, Integer.valueOf((cur != null ? cur.intValue() : 0) + 1));
                    if (!isBlank(eq.getLocation())) {
                        Set<String> locs = equLocationsByParent.get(parentId);
                        if (locs == null) {
                            locs = new HashSet<String>();
                            equLocationsByParent.put(parentId, locs);
                        }
                        locs.add(eq.getLocation().trim());
                    }
                }
            }

            // ---- Consumable/Accessory/Office: reconcile ล่าสุดต่อ sub product รวมขึ้นตัวแม่
            //      + ผลรวมต่อคลังเป็นหน่วยหลัก (amount_convert, != 0 = คลังนั้นมียอดคงเหลือจริง) ----
            Map<String, Double> stockOnHandByParent = new HashMap<String, Double>();
            Map<String, Map<String, Double>> stockByParentWarehouse = new HashMap<String, Map<String, Double>>();
            List<Stock> stockRows = stockDAO.findByProductIds(stockFamilyIds);
            // แถว "ล่าสุด" ของแต่ละ sub product = stock_id ตัวเลขมากสุด (ลำดับที่บันทึก) ไม่ดูจาก time_create
            // เพราะรับเข้าย้อนหลังได้ (หลักเดียวกับ StockDAO.findLatestByProductId)
            Map<String, Stock> latestBySubId = new HashMap<String, Stock>();
            if (stockRows != null) {
                for (Stock row : stockRows) {
                    if (row == null || isBlank(row.getProductId())) {
                        continue;
                    }
                    String subId = row.getProductId().trim();
                    String parentId = firstNonBlank(parentIdBySubId.get(subId), subId);

                    Stock latest = latestBySubId.get(subId);
                    if (latest == null || stockSeq(row) > stockSeq(latest)) {
                        latestBySubId.put(subId, row);
                    }

                    if (!isBlank(row.getWarehouseId())) {
                        double amt = stockQtyInMainUnit(row);
                        Map<String, Double> whMap = stockByParentWarehouse.get(parentId);
                        if (whMap == null) {
                            whMap = new HashMap<String, Double>();
                            stockByParentWarehouse.put(parentId, whMap);
                        }
                        String whKey = row.getWarehouseId().trim();
                        Double prev = whMap.get(whKey);
                        whMap.put(whKey, Double.valueOf((prev != null ? prev.doubleValue() : 0d) + amt));
                    }
                }
            }
            for (Map.Entry<String, Stock> e : latestBySubId.entrySet()) {
                String parentId = firstNonBlank(parentIdBySubId.get(e.getKey()), e.getKey());
                Double reconcileVal = e.getValue().getReconcile();
                double reconcile = (reconcileVal != null) ? reconcileVal.doubleValue() : 0d;
                Double cur = stockOnHandByParent.get(parentId);
                stockOnHandByParent.put(parentId, Double.valueOf((cur != null ? cur.doubleValue() : 0d) + reconcile));
            }

            double grandOnHand = 0d;
            for (Map<String, Object> product : products) {
                if (product == null) {
                    continue;
                }
                Object pid = product.get("product_id");
                if (pid == null) {
                    continue;
                }
                String pidStr = String.valueOf(pid);
                boolean isEquipment = "1".equals(str(product.get("product_type")).trim());

                double onHand;
                int warehouseCount;
                if (isEquipment) {
                    Integer qty = equOnHandByParent.get(pidStr);
                    onHand = (qty != null) ? qty.doubleValue() : 0d;
                    Set<String> locs = equLocationsByParent.get(pidStr);
                    warehouseCount = (locs != null) ? locs.size() : 0;
                } else {
                    Double qty = stockOnHandByParent.get(pidStr);
                    onHand = (qty != null) ? qty.doubleValue() : 0d;
                    warehouseCount = 0;
                    Map<String, Double> whMap = stockByParentWarehouse.get(pidStr);
                    if (whMap != null) {
                        for (Double v : whMap.values()) {
                            if (v != null && v.doubleValue() != 0d) {
                                warehouseCount++;
                            }
                        }
                    }
                }
                grandOnHand += onHand;
                product.put("on_hand", formatQty(onHand));
                product.put("warehouse_count", Integer.valueOf(warehouseCount));
            }

            request.setAttribute("products", products);
            request.setAttribute("typeCounts", countByType(products));
            request.setAttribute("totalOnHand", formatQty(grandOnHand));
            List<Warehouse> allWarehouses = warehouseDAO.findAll();
            request.setAttribute("totalWarehouses", Integer.valueOf(allWarehouses != null ? allWarehouses.size() : 0));

            return SUCCESS;
        } catch (Exception e) {
            log.error("showStockByProductPage failed", e);
            return ERROR;
        }
    }

    /**
     * หน้า Stock By Location - แสดงเป็น tree ต้นไม้ของ warehouse จริง (คล้าย warehouse_list.jsp)
     *  - เข้าหน้าแรกเห็นเฉพาะคลังที่ parent = 0 (ราก) กดขยายทีละชั้นเพื่อไล่ดูคลังลูกได้เรื่อยๆ
     *  - แต่ละ node (ทุกระดับ) ค่า Products/On Hand เป็นยอด roll-up รวมทุกคลังลูกในสายของมัน
     *  - คลัง "ใบล่าสุด" (ไม่มีลูกแล้ว) ที่มีของอยู่จริง กดขยายต่อได้อีกชั้นเพื่อดูรายชื่อสินค้าทีละตัว
     *    (แสดงเป็น node ประเภท "product" ซึ่งไม่มีลูกของตัวเอง ใช้กลไก expand/collapse เดียวกันทั้งหมด)
     *  - Equipment (type 1) รวมอยู่ในหน้านี้ด้วย (ตั้งแต่เพิ่ม equipment.warehouse_id ให้ผูกกับ warehouse จริงได้
     *    ทุกระดับชั้น - ดู stockEquWarehouseSave()) นับ 1 เครื่อง = 1 หน่วย onHand เหมือนสินค้าปกติ
     *    เครื่องที่ยังไม่ได้ระบุ warehouse (NULL) หรือ status อยู่ใน EquipmentDAO.RETIRED_STATUSES จะไม่ถูกนับ
     *    เครื่องที่ถูกยืมอยู่ (status = B) ก็ไม่นับยอดคลังเช่นกัน (ของไม่ได้อยู่ในคลังจริงแล้ว) แต่ไปนับรวมอยู่ใน
     *    กลุ่ม node พิเศษ "Borrowing" ท้าย tree แทน (เฉพาะมุมมองทั้งบริษัท - ดู buildBorrowingNodes())
     *    เครื่องที่ยังไม่ผูก product (product_id ว่าง) แต่ระบุ warehouse แล้ว แสดงเป็นรายการ "ไม่ระบุสินค้า"
     *    ในคลังนั้น (ดู UNLINKED_EQUIPMENT_KEY) นับรวมใน On Hand แต่ไม่นับเป็น Products
     *    ยอด Equipment แยกตาม warehouse ดูละเอียดได้จากหน้า Stock Balance ของแต่ละ item เช่นกัน
     */
    public String showStockByLocationPage() {
        try {
            if (getOnlineUser() == null) {
                log.warn("showStockByLocationPage: no online user in session");
                return ERROR;
            }

            List<Warehouse> warehouses = warehouseDAO.findAll();
            if (warehouses == null) {
                warehouses = new ArrayList<Warehouse>();
            }
            Map<Long, Warehouse> warehouseById = new HashMap<Long, Warehouse>();
            Map<Long, List<Warehouse>> childrenByParent = new HashMap<Long, List<Warehouse>>();
            for (Warehouse wh : warehouses) {
                if (wh == null || wh.getWarehouseId() == null) {
                    continue;
                }
                warehouseById.put(wh.getWarehouseId(), wh);
                Long parent = wh.getParent();
                if (parent != null) {
                    List<Warehouse> children = childrenByParent.get(parent);
                    if (children == null) {
                        children = new ArrayList<Warehouse>();
                        childrenByParent.put(parent, children);
                    }
                    children.add(wh);
                }
            }
            // ใบล่าสุด = ไม่มีลูกเลย - สต็อกควรผูกกับระดับนี้เท่านั้น กันยอดนับซ้ำระหว่างชั้น
            Set<Long> leafIds = new HashSet<Long>();
            for (Warehouse wh : warehouses) {
                if (wh == null || wh.getWarehouseId() == null) {
                    continue;
                }
                List<Warehouse> children = childrenByParent.get(wh.getWarehouseId());
                if (children == null || children.isEmpty()) {
                    leafIds.add(wh.getWarehouseId());
                }
            }

            // ---- product ตัวแม่ทุก type - แยก id เป็น 2 กลุ่มเพราะยอดคงเหลือคนละแหล่ง (type 1 จากตาราง equipment,
            //      type 2/3/4 จากตาราง stock - ดู skill product-module) แต่ productNameByParent ใช้ร่วมกันทั้งคู่ ----
            List<Map<String, Object>> catalogProducts = productDAO.findAllWithSubProducts(null);
            if (catalogProducts == null) {
                catalogProducts = new ArrayList<Map<String, Object>>();
            }
            List<String> stockParentIds = new ArrayList<String>();
            List<String> equipmentParentIds = new ArrayList<String>();
            Map<String, String> productNameByParent = new HashMap<String, String>();
            for (Map<String, Object> p : catalogProducts) {
                Object pid = (p != null) ? p.get("product_id") : null;
                if (pid == null) {
                    continue;
                }
                String pidStr = String.valueOf(pid);
                if ("1".equals(str(p.get("product_type")).trim())) {
                    equipmentParentIds.add(pidStr);
                } else {
                    stockParentIds.add(pidStr);
                }
                productNameByParent.put(pidStr, str(p.get("product_name")));
            }

            Map<String, List<String>> familyIdsByParent = buildFamilyIdsByParent(stockParentIds);
            Map<String, String> parentIdBySubId = buildParentIdBySubId(familyIdsByParent);
            List<String> stockFamilyIds = new ArrayList<String>();
            for (List<String> ids : familyIdsByParent.values()) {
                stockFamilyIds.addAll(ids);
            }

            Map<String, List<String>> equipmentFamilyIdsByParent = buildFamilyIdsByParent(equipmentParentIds);
            Map<String, String> equipmentParentIdBySubId = buildParentIdBySubId(equipmentFamilyIdsByParent);
            List<String> equipmentFamilyIds = new ArrayList<String>();
            for (List<String> ids : equipmentFamilyIdsByParent.values()) {
                equipmentFamilyIds.addAll(ids);
            }

            // ชื่อสินค้าของกลุ่ม Borrowing ต้องรองรับทั้งตัวแม่ (มีอยู่แล้วใน productNameByParent) และ sub product
            // เพราะเครื่องจริงมักผูกกับ sub product ไม่ใช่ตัวแม่ (ดู buildEquipmentGroupsForCatalog())
            Map<String, String> equipmentProductNameById = new HashMap<String, String>(productNameByParent);
            List<Product> equipmentSubProducts = productDAO.findByParentProductIds(equipmentParentIds);
            if (equipmentSubProducts != null) {
                for (Product sub : equipmentSubProducts) {
                    if (sub == null || sub.getProductId() == null) {
                        continue;
                    }
                    equipmentProductNameById.put(String.valueOf(sub.getProductId()), str(sub.getProductName()));
                }
            }

            // warehouseId จริง -> (parentProductId -> ผลรวมเป็นหน่วยหลัก) ของคลังนั้นโดยตรง (ไม่ roll-up)
            Map<Long, Map<String, Double>> ownAmountByWarehouseId = new HashMap<Long, Map<String, Double>>();
            // warehouse_id ใน stock ที่ไม่พบในตาราง warehouse จริง (ข้อมูลตกหล่น) - ยังต้องโชว์ไม่ทิ้งยอดไปเงียบๆ
            Set<Long> orphanWarehouseIds = new HashSet<Long>();

            List<Stock> stockRows = stockDAO.findByProductIds(stockFamilyIds);
            if (stockRows != null) {
                for (Stock row : stockRows) {
                    if (row == null || isBlank(row.getProductId()) || isBlank(row.getWarehouseId())) {
                        continue;
                    }
                    String subId = row.getProductId().trim();
                    String parentId = firstNonBlank(parentIdBySubId.get(subId), subId);
                    Long whId = parseLongOrNull(row.getWarehouseId().trim());
                    if (whId == null) {
                        continue;
                    }
                    if (!warehouseById.containsKey(whId)) {
                        orphanWarehouseIds.add(whId);
                    }

                    double amt = stockQtyInMainUnit(row);
                    Map<String, Double> byParent = ownAmountByWarehouseId.get(whId);
                    if (byParent == null) {
                        byParent = new HashMap<String, Double>();
                        ownAmountByWarehouseId.put(whId, byParent);
                    }
                    Double prev = byParent.get(parentId);
                    byParent.put(parentId, Double.valueOf((prev != null ? prev.doubleValue() : 0d) + amt));
                }
            }

            // Equipment: นับ 1 เครื่อง = 1 หน่วย onHand รวมเข้า ownAmountByWarehouseId ก้อนเดียวกับ stock เลย
            // (parentProductId ของฝั่ง equipment กับฝั่ง stock ไม่มีวันซ้ำกัน เพราะ product_type ตัดสินแยกกลุ่มไว้ตั้งแต่ต้น)
            // ข้ามเครื่องที่ยังไม่ระบุ warehouse (NULL หรือ 0 - 0 คือค่าที่ตั้งไว้ตอนยืมออก ดู
            // BorrowingAction.eBorrowAdd()/borrowMyNewBorrow() ไม่ใช่ id ของ warehouse จริง) และเครื่องที่ปลดระวางแล้ว
            // (RETIRED_STATUSES - เผื่อ NULL ด้วย)
            List<Equipment> equipmentRows = equipmentDAO.findByProductIds(equipmentFamilyIds);
            if (equipmentRows != null) {
                for (Equipment eq : equipmentRows) {
                    if (eq == null || isBlank(eq.getProductId()) || eq.getWarehouseId() == null
                            || eq.getWarehouseId().longValue() == 0L) {
                        continue;
                    }
                    String status = (eq.getStatus() != null) ? eq.getStatus().trim() : null;
                    if (status != null && EquipmentDAO.RETIRED_STATUSES.contains(status)) {
                        continue;
                    }
                    // เครื่องที่ถูกยืมอยู่ (status = B) ของไม่ได้อยู่ในคลังจริงแล้ว - ไม่นับยอดคลัง
                    // ไปนับรวมอยู่ในกลุ่ม node "Borrowing" ท้าย tree แทน (ดูด้านล่าง)
                    if ("B".equals(status)) {
                        continue;
                    }
                    String subId = eq.getProductId().trim();
                    String parentId = firstNonBlank(equipmentParentIdBySubId.get(subId), subId);
                    Long whId = eq.getWarehouseId();
                    if (!warehouseById.containsKey(whId)) {
                        orphanWarehouseIds.add(whId);
                    }

                    Map<String, Double> byParent = ownAmountByWarehouseId.get(whId);
                    if (byParent == null) {
                        byParent = new HashMap<String, Double>();
                        ownAmountByWarehouseId.put(whId, byParent);
                    }
                    Double prev = byParent.get(parentId);
                    byParent.put(parentId, Double.valueOf((prev != null ? prev.doubleValue() : 0d) + 1d));
                }
            }

            // Equipment ที่ยังไม่ผูก product (product_id ว่าง) แต่ระบุ warehouse แล้ว - findByProductIds() ข้างบนหาไม่เจอ
            // ถ้าไม่เติมตรงนี้เครื่องจะหายจากหน้านี้เงียบๆ ทั้งที่อยู่ในคลังจริง จึงรวมไว้ใต้ key เสมือน
            // UNLINKED_EQUIPMENT_KEY ให้แสดงเป็นรายการ "ไม่ระบุสินค้า" ในคลังนั้น (เงื่อนไขกรองเหมือน loop ด้านบน)
            List<Equipment> unlinkedEquipment = equipmentDAO.findUnlinked();
            if (unlinkedEquipment != null) {
                for (Equipment eq : unlinkedEquipment) {
                    if (eq == null || eq.getWarehouseId() == null || eq.getWarehouseId().longValue() == 0L) {
                        continue;
                    }
                    String status = (eq.getStatus() != null) ? eq.getStatus().trim() : null;
                    if (status != null && (EquipmentDAO.RETIRED_STATUSES.contains(status) || "B".equals(status))) {
                        continue;
                    }
                    Long whId = eq.getWarehouseId();
                    if (!warehouseById.containsKey(whId)) {
                        orphanWarehouseIds.add(whId);
                    }

                    Map<String, Double> byParent = ownAmountByWarehouseId.get(whId);
                    if (byParent == null) {
                        byParent = new HashMap<String, Double>();
                        ownAmountByWarehouseId.put(whId, byParent);
                    }
                    Double prev = byParent.get(UNLINKED_EQUIPMENT_KEY);
                    byParent.put(UNLINKED_EQUIPMENT_KEY, Double.valueOf((prev != null ? prev.doubleValue() : 0d) + 1d));
                }
            }

            // ---- ประกอบ node ทุกใบของ tree (ทุกระดับ) + แตก node ลูกแบบ "product" ให้คลังใบล่าสุดที่มีของ ----
            List<Map<String, Object>> nodes = new ArrayList<Map<String, Object>>();
            for (Warehouse wh : warehouses) {
                if (wh == null || wh.getWarehouseId() == null) {
                    continue;
                }
                appendLocationNode(nodes, wh.getWarehouseId(),
                        (wh.getParent() != null) ? wh.getParent() : Long.valueOf(0L),
                        wh.getWarehouseName(), leafIds, childrenByParent, ownAmountByWarehouseId, productNameByParent);
            }
            // คลังที่มีข้อมูลใน stock แต่ไม่มีในตาราง warehouse จริง - แสดงเป็น root เสมือนแยกไว้
            for (Long orphanId : orphanWarehouseIds) {
                appendLocationNode(nodes, orphanId, Long.valueOf(0L), "คลัง #" + orphanId + " (ไม่พบในระบบ)",
                        leafIds, childrenByParent, ownAmountByWarehouseId, productNameByParent);
            }

            // ---- โหมด scoped: เลือกดูเฉพาะคลังหนึ่ง + ลูกหลานทุกชั้น (rootId มาจากคลิกแถว warehouse) ----
            // rootId หาไม่พบใน warehouseById (เช่น ถูกลบไปแล้ว) - fallback เป็นมุมมองทั้งบริษัท ไม่ throw ให้หน้าแตก
            List<Map<String, Object>> locationBreadcrumb = new ArrayList<Map<String, Object>>();
            Long selectedWarehouseId = null;
            Set<Long> scopedIds = null;
            if (rootId != null) {
                if (warehouseById.containsKey(rootId)) {
                    selectedWarehouseId = rootId;
                    scopedIds = collectDescendantIds(rootId, childrenByParent);
                    nodes = filterLocationNodesByScope(nodes, scopedIds);
                    locationBreadcrumb = buildWarehouseBreadcrumb(rootId, warehouseById);
                } else {
                    log.warn("showStockByLocationPage: rootId not found, rootId=" + rootId);
                }
            }

            // ---- Borrowing: equipment สถานะ B (ถูกยืมอยู่) ต่อท้าย tree เป็นกลุ่มพิเศษ ----
            // เฉพาะมุมมองทั้งบริษัทเท่านั้น (scoped view ของคลังหนึ่งไม่ต้องแสดง เพราะของไม่ได้อยู่ในคลังนั้นจริง)
            int totalBorrowed = 0;
            if (selectedWarehouseId == null) {
                List<Map<String, Object>> borrowNodes =
                        buildBorrowingNodes(equipmentRows, unlinkedEquipment, equipmentParentIdBySubId, equipmentProductNameById);
                if (!borrowNodes.isEmpty()) {
                    nodes.addAll(borrowNodes);
                    for (Map<String, Object> n : borrowNodes) {
                        if ("borrow_item".equals(n.get("type"))) {
                            totalBorrowed++;
                        }
                    }
                }
            }
            request.setAttribute("totalBorrowed", Integer.valueOf(totalBorrowed));

            // ---- สรุปยอดรวม ----
            // โหมดทั้งบริษัท: รวมเฉพาะจาก node รากเท่านั้น (กันบวกซ้ำ เพราะยอด roll-up รวมลูกไว้แล้ว)
            // โหมด scoped: คำนวณจาก rootId เดียวพอ (roll-up รวมลูกทุกชั้นในสายนั้นไว้ให้แล้ว)
            double grandOnHand;
            Set<String> distinctProductIds;
            int totalLocationsCount;
            if (selectedWarehouseId != null) {
                grandOnHand = rollupOnHand(selectedWarehouseId, childrenByParent, ownAmountByWarehouseId);
                distinctProductIds = rollupProductIds(selectedWarehouseId, childrenByParent, ownAmountByWarehouseId);
                int leafCount = 0;
                for (Long id : scopedIds) {
                    if (leafIds.contains(id)) {
                        leafCount++;
                    }
                }
                totalLocationsCount = leafCount;
            } else {
                List<Long> rootIds = new ArrayList<Long>();
                for (Warehouse wh : warehouses) {
                    if (wh == null || wh.getWarehouseId() == null) {
                        continue;
                    }
                    Long parent = wh.getParent();
                    if (parent == null || parent.longValue() == 0L) {
                        rootIds.add(wh.getWarehouseId());
                    }
                }
                rootIds.addAll(orphanWarehouseIds);

                grandOnHand = 0d;
                distinctProductIds = new HashSet<String>();
                for (Long rid : rootIds) {
                    grandOnHand += rollupOnHand(rid, childrenByParent, ownAmountByWarehouseId);
                    distinctProductIds.addAll(rollupProductIds(rid, childrenByParent, ownAmountByWarehouseId));
                }
                totalLocationsCount = leafIds.size() + orphanWarehouseIds.size();
            }

            request.setAttribute("locationNodes", nodes);
            request.setAttribute("totalLocations", Integer.valueOf(totalLocationsCount));
            request.setAttribute("totalOnHand", formatQty(grandOnHand));
            request.setAttribute("totalDistinctProducts", Integer.valueOf(distinctProductIds.size()));
            request.setAttribute("locationBreadcrumb", locationBreadcrumb);
            request.setAttribute("selectedWarehouseId", selectedWarehouseId);

            return SUCCESS;
        } catch (Exception e) {
            log.error("showStockByLocationPage failed", e);
            return ERROR;
        }
    }

    /**
     * เพิ่ม node คลัง 1 ใบเข้า list (พร้อมยอด roll-up ของทั้งสายลูก) และถ้าเป็นใบล่าสุดที่มีของอยู่จริง
     * จะแตกเป็น node ลูกประเภท "product" ต่อท้ายทันที (1 รายการต่อ 1 product ที่มียอด != 0 ในคลังนั้น)
     * ใช้กลไก expand/collapse เดียวกับ node คลังฝั่ง JS เพราะ node "product" ก็คือ node ที่ไม่มีลูกเหมือนกัน
     */
    private void appendLocationNode(List<Map<String, Object>> nodes, Long warehouseId, Long parentId, String name,
            Set<Long> leafIds, Map<Long, List<Warehouse>> childrenByParent,
            Map<Long, Map<String, Double>> ownAmountByWarehouseId, Map<String, String> productNameByParent) {

        double onHand = rollupOnHand(warehouseId, childrenByParent, ownAmountByWarehouseId);
        int productCount = rollupProductIds(warehouseId, childrenByParent, ownAmountByWarehouseId).size();

        Map<String, Object> node = new LinkedHashMap<String, Object>();
        node.put("id", String.valueOf(warehouseId));
        node.put("parentId", String.valueOf(parentId));
        node.put("type", "warehouse");
        node.put("name", name);
        node.put("productCount", Integer.valueOf(productCount));
        node.put("onHand", formatQty(onHand));
        nodes.add(node);

        if (!leafIds.contains(warehouseId)) {
            return;
        }
        Map<String, Double> own = ownAmountByWarehouseId.get(warehouseId);
        if (own == null) {
            return;
        }
        int pIdx = 0;
        for (Map.Entry<String, Double> e : own.entrySet()) {
            double amt = (e.getValue() != null) ? e.getValue().doubleValue() : 0d;
            // กลุ่ม "ไม่ระบุสินค้า" แยกไปต่อท้ายสุดด้านล่าง ไม่ให้ปนกับสินค้าจริง (HashMap ไม่รับประกันลำดับ)
            if (amt == 0d || UNLINKED_EQUIPMENT_KEY.equals(e.getKey())) {
                continue;
            }
            nodes.add(buildLocationProductNode(warehouseId, pIdx++,
                    firstNonBlank(productNameByParent.get(e.getKey()), e.getKey()), amt));
        }
        Double unlinked = own.get(UNLINKED_EQUIPMENT_KEY);
        if (unlinked != null && unlinked.doubleValue() != 0d) {
            nodes.add(buildLocationProductNode(warehouseId, pIdx++, UNLINKED_EQUIPMENT_LABEL, unlinked.doubleValue()));
        }
    }

    /** node ประเภท "product" (สินค้า 1 รายการในคลังใบล่าสุด) ของหน้า Stock By Location */
    private Map<String, Object> buildLocationProductNode(Long warehouseId, int index, String name, double amt) {
        Map<String, Object> productNode = new LinkedHashMap<String, Object>();
        productNode.put("id", "p" + warehouseId + "_" + index);
        productNode.put("parentId", String.valueOf(warehouseId));
        productNode.put("type", "product");
        productNode.put("name", name);
        productNode.put("productCount", Integer.valueOf(0));
        productNode.put("onHand", formatQty(amt));
        return productNode;
    }

    /** ยอดคงเหลือรวมของคลังหนึ่ง = ของคลังนั้นเอง + roll-up จากคลังลูกทุกชั้นแบบ recursive */
    private double rollupOnHand(Long warehouseId, Map<Long, List<Warehouse>> childrenByParent,
            Map<Long, Map<String, Double>> ownAmountByWarehouseId) {
        double total = 0d;
        Map<String, Double> own = ownAmountByWarehouseId.get(warehouseId);
        if (own != null) {
            for (Double v : own.values()) {
                if (v != null) {
                    total += v.doubleValue();
                }
            }
        }
        List<Warehouse> children = childrenByParent.get(warehouseId);
        if (children != null) {
            for (Warehouse child : children) {
                if (child != null && child.getWarehouseId() != null) {
                    total += rollupOnHand(child.getWarehouseId(), childrenByParent, ownAmountByWarehouseId);
                }
            }
        }
        return total;
    }

    /**
     * product_id ที่ต่างกันทั้งหมดของคลังหนึ่ง = ของคลังนั้นเอง + roll-up จากคลังลูกทุกชั้นแบบ recursive
     * ไม่นับ UNLINKED_EQUIPMENT_KEY เพราะไม่ใช่ product จริง (ยอดเครื่องยังรวมอยู่ใน rollupOnHand() ตามปกติ)
     */
    private Set<String> rollupProductIds(Long warehouseId, Map<Long, List<Warehouse>> childrenByParent,
            Map<Long, Map<String, Double>> ownAmountByWarehouseId) {
        Set<String> ids = new HashSet<String>();
        Map<String, Double> own = ownAmountByWarehouseId.get(warehouseId);
        if (own != null) {
            for (Map.Entry<String, Double> e : own.entrySet()) {
                if (UNLINKED_EQUIPMENT_KEY.equals(e.getKey())) {
                    continue;
                }
                if (e.getValue() != null && e.getValue().doubleValue() != 0d) {
                    ids.add(e.getKey());
                }
            }
        }
        List<Warehouse> children = childrenByParent.get(warehouseId);
        if (children != null) {
            for (Warehouse child : children) {
                if (child != null && child.getWarehouseId() != null) {
                    ids.addAll(rollupProductIds(child.getWarehouseId(), childrenByParent, ownAmountByWarehouseId));
                }
            }
        }
        return ids;
    }

    /** คลังทั้งหมดในสาย rootId ลงไป (รวมตัว rootId เอง) ไล่ผ่าน childrenByParent ที่มีอยู่แล้ว ไม่ query DB เพิ่ม */
    private Set<Long> collectDescendantIds(Long rootId, Map<Long, List<Warehouse>> childrenByParent) {
        Set<Long> ids = new HashSet<Long>();
        if (rootId == null) {
            return ids;
        }
        ids.add(rootId);
        List<Warehouse> children = childrenByParent.get(rootId);
        if (children != null) {
            for (Warehouse child : children) {
                if (child != null && child.getWarehouseId() != null) {
                    ids.addAll(collectDescendantIds(child.getWarehouseId(), childrenByParent));
                }
            }
        }
        return ids;
    }

    /**
     * กรอง node ที่ประกอบไว้แล้วทั้งหมด เหลือเฉพาะคลังในขอบเขต scopedWarehouseIds (ของหน้า scoped view)
     * node type "warehouse" เช็คที่ id ของตัวเอง, node type "product" (แตกจากคลังใบล่าสุด) เช็คที่ parentId
     * (คลังต้นสายที่ parent จริงถูกกรองออกไป จะกลายเป็น root เองผ่าน fallback ของ buildLocationTree() ฝั่ง JS)
     */
    private List<Map<String, Object>> filterLocationNodesByScope(List<Map<String, Object>> nodes,
            Set<Long> scopedWarehouseIds) {
        List<Map<String, Object>> filtered = new ArrayList<Map<String, Object>>();
        for (Map<String, Object> node : nodes) {
            if (node == null) {
                continue;
            }
            boolean isProduct = "product".equals(str(node.get("type")));
            Long checkId = parseLongOrNull(str(isProduct ? node.get("parentId") : node.get("id")));
            if (checkId != null && scopedWarehouseIds.contains(checkId)) {
                filtered.add(node);
            }
        }
        return filtered;
    }

    /** breadcrumb ของคลังที่เลือก: ไล่ขึ้นจาก rootId ผ่าน parent จนถึงรากสุด เรียงจากบนลงมาถึงตัวที่เลือก */
    private List<Map<String, Object>> buildWarehouseBreadcrumb(Long rootId, Map<Long, Warehouse> warehouseById) {
        List<Map<String, Object>> trail = new ArrayList<Map<String, Object>>();
        Long current = rootId;
        int guard = 0; // กันลูปไม่จบถ้าข้อมูล parent วนกันเอง (ไม่ควรเกิด)
        while (current != null && guard++ < 50) {
            Warehouse wh = warehouseById.get(current);
            if (wh == null) {
                break;
            }
            Map<String, Object> item = new LinkedHashMap<String, Object>();
            item.put("id", String.valueOf(wh.getWarehouseId()));
            item.put("name", wh.getWarehouseName());
            trail.add(0, item);
            Long parent = wh.getParent();
            current = (parent != null && parent.longValue() != 0L) ? parent : null;
        }
        return trail;
    }

    /**
     * map: product_id ของตัวแม่ (String) -> id ของตัวแม่ + sub product ทั้งหมดในตระกูลนั้น (ตัวแม่เป็นตัวแรก)
     * ใช้ query ความเคลื่อนไหวใน stock/equipment ของทั้งตระกูลในคำสั่งเดียว (กัน N+1)
     */
    private Map<String, List<String>> buildFamilyIdsByParent(List<String> parentIds) throws Exception {
        Map<String, List<String>> familyIdsByParent = new HashMap<String, List<String>>();
        if (parentIds == null || parentIds.isEmpty()) {
            return familyIdsByParent;
        }
        for (String pid : parentIds) {
            List<String> ids = new ArrayList<String>();
            ids.add(pid);
            familyIdsByParent.put(pid, ids);
        }
        List<Product> subProducts = productDAO.findByParentProductIds(parentIds);
        if (subProducts != null) {
            for (Product sub : subProducts) {
                if (sub == null || isBlank(sub.getParentProductId()) || sub.getProductId() == null) {
                    continue;
                }
                List<String> ids = familyIdsByParent.get(sub.getParentProductId().trim());
                if (ids != null) {
                    ids.add(String.valueOf(sub.getProductId()));
                }
            }
        }
        return familyIdsByParent;
    }

    /** map: sub product id -> product_id ของตัวแม่ (ใช้ roll up ยอด/คลังของ sub product ขึ้นตัวแม่) */
    private Map<String, String> buildParentIdBySubId(Map<String, List<String>> familyIdsByParent) {
        Map<String, String> map = new HashMap<String, String>();
        for (Map.Entry<String, List<String>> entry : familyIdsByParent.entrySet()) {
            String parentId = entry.getKey();
            for (String id : entry.getValue()) {
                if (!parentId.equals(id)) {
                    map.put(id, parentId);
                }
            }
        }
        return map;
    }

    /**
     * สร้าง node กลุ่ม "Borrowing" (equipment สถานะ B ที่ถูกยืมอยู่) ให้ showStockByLocationPage() ต่อท้าย tree คลัง
     * โครง 4 ระดับ: borrow_root -> borrow_type (กลุ่มตาม product_type) -> borrow_unit (เครื่องจริงแต่ละเครื่อง
     * ป้ายชื่อ "item no ชื่อสินค้า") -> borrow_item (ใบล่าสุด ป้ายชื่อเป็นผู้ยืม + วันที่ยืม)
     * ระดับ borrow_type มีแค่ "Equipment" เสมอ เพราะตาราง equipment เก็บเฉพาะสินค้า type 1 เท่านั้น
     * (Consumables/Accessories/Assets ใช้ตาราง stock แบบนับจำนวน ไม่มีสถานะ "ถูกยืม" ให้ไล่) - ถ้าในอนาคตมี
     * ช่องทางยืม type อื่นเพิ่ม ต้องขยาย logic ตรงนี้ให้คำนวณ type จริงแทนการ hardcode "Equipment"
     * id ทุกระดับตั้งใจให้เป็น string ไม่ใช่ตัวเลข (ไม่ชนกับ id คลังที่เป็น Long) - filterLocationNodesByScope()/
     * appendLocationNode() ใช้ parseLongOrNull() เช็ค id เสมอ จึงคืน null ให้ node พวกนี้โดยอัตโนมัติ ไม่พังและไม่ปนกัน
     * ไม่มีเครื่องถูกยืมเลย คืน list ว่าง (ไม่สร้าง node Borrowing)
     */
    private List<Map<String, Object>> buildBorrowingNodes(List<Equipment> equipmentRows, List<Equipment> unlinkedEquipment,
            Map<String, String> equipmentParentIdBySubId, Map<String, String> equipmentProductNameById) throws Exception {

        List<Map<String, Object>> unitNodes = new ArrayList<Map<String, Object>>();
        List<Map<String, Object>> leafNodes = new ArrayList<Map<String, Object>>();

        // รวมเครื่องที่ผูก product แล้ว + เครื่องที่ยังไม่ผูก product (product_id ว่าง) เข้าด้วยกัน
        // ไม่งั้นเครื่องที่ถูกยืมแต่ยังไม่ผูก product จะหายจากกลุ่ม Borrowing เงียบๆ (ยอดไม่ตรงกับจำนวนที่ยืมจริง)
        List<Equipment> allEquipment = new ArrayList<Equipment>();
        if (equipmentRows != null) {
            allEquipment.addAll(equipmentRows);
        }
        if (unlinkedEquipment != null) {
            allEquipment.addAll(unlinkedEquipment);
        }
        if (allEquipment.isEmpty()) {
            return unitNodes;
        }

        // ผู้ยืมล่าสุดของแต่ละเครื่อง = borrowId มากสุดต่อ equipmentId (ตัวเดียวกับที่ showEquipmentBalancePage ใช้)
        List<Borrow> borrows = borrowDAO.findAll();
        if (borrows == null) {
            borrows = new ArrayList<Borrow>();
        }
        Map<String, Borrow> latestBorrowByEquipmentId = new HashMap<String, Borrow>();
        for (Borrow b : borrows) {
            if (b == null || isBlank(b.getEquipmentId())) {
                continue;
            }
            String eqId = b.getEquipmentId().trim();
            Borrow prev = latestBorrowByEquipmentId.get(eqId);
            boolean replace = (prev == null) || (b.getBorrowId() != null
                    && (prev.getBorrowId() == null || b.getBorrowId().intValue() > prev.getBorrowId().intValue()));
            if (replace) {
                latestBorrowByEquipmentId.put(eqId, b);
            }
        }

        // ชื่อผู้ยืม: name_en > name > id (ตัวเดียวกับ pattern userById ใน stock_equ_balance.jsp)
        List<User> users = userDAO.findAll();
        if (users == null) {
            users = new ArrayList<User>();
        }
        Map<String, String> userNameById = new HashMap<String, String>();
        for (User u : users) {
            if (u == null || isBlank(u.getId())) {
                continue;
            }
            userNameById.put(u.getId().trim(), firstNonBlank(firstNonBlank(u.getNameEN(), u.getName()), u.getId()));
        }

        Set<String> borrowedParentIds = new HashSet<String>();

        for (Equipment eq : allEquipment) {
            if (eq == null || eq.getEquipmentId() == null) {
                continue;
            }
            String status = (eq.getStatus() != null) ? eq.getStatus().trim() : null;
            if (!"B".equals(status) || EquipmentDAO.RETIRED_STATUSES.contains(status)) {
                continue;
            }

            String equipmentIdStr = String.valueOf(eq.getEquipmentId());
            Borrow latest = latestBorrowByEquipmentId.get(equipmentIdStr);
            String subId = isBlank(eq.getProductId()) ? null : eq.getProductId().trim();
            String productName;
            if (subId != null) {
                borrowedParentIds.add(firstNonBlank(equipmentParentIdBySubId.get(subId), subId));
                productName = equipmentProductNameById.get(subId);
            } else {
                // ยังไม่ผูก product: ไม่นับเป็น Products (ไม่ใช่ product จริง) แต่ยังนับเป็นเครื่องที่ถูกยืม
                productName = UNLINKED_EQUIPMENT_LABEL;
            }

            // ระดับ borrow_unit: 1 เครื่องจริง = 1 node - มีลูก (borrow_item) แค่ใบเดียวเสมอ เพราะยืมได้ทีละคนต่อเครื่อง
            // แยกชั้นนี้ไว้เผื่ออนาคตอยากโชว์ประวัติการยืมหลายรายการใต้เครื่องเดียวกัน
            Map<String, Object> unitNode = new LinkedHashMap<String, Object>();
            unitNode.put("id", "borrow-unit-" + equipmentIdStr);
            unitNode.put("parentId", "borrow-type-1");
            unitNode.put("type", "borrow_unit");
            unitNode.put("name", buildBorrowUnitLabel(eq, productName));
            unitNode.put("productCount", Integer.valueOf(1));
            unitNode.put("onHand", formatQty(1d));
            unitNodes.add(unitNode);

            Map<String, Object> leafNode = new LinkedHashMap<String, Object>();
            leafNode.put("id", "borrow-eq-" + equipmentIdStr);
            leafNode.put("parentId", "borrow-unit-" + equipmentIdStr);
            leafNode.put("type", "borrow_item");
            leafNode.put("name", buildBorrowerLabel(latest, userNameById));
            leafNode.put("productCount", Integer.valueOf(0));
            leafNode.put("onHand", formatQty(1d));
            leafNodes.add(leafNode);
        }

        if (unitNodes.isEmpty()) {
            return unitNodes;
        }

        List<Map<String, Object>> nodes = new ArrayList<Map<String, Object>>();

        Map<String, Object> rootNode = new LinkedHashMap<String, Object>();
        rootNode.put("id", "borrow-root");
        rootNode.put("parentId", "0");
        rootNode.put("type", "borrow_root");
        rootNode.put("name", "Borrowing");
        rootNode.put("productCount", Integer.valueOf(borrowedParentIds.size()));
        rootNode.put("onHand", formatQty((double) unitNodes.size()));
        nodes.add(rootNode);

        Map<String, Object> typeNode = new LinkedHashMap<String, Object>();
        typeNode.put("id", "borrow-type-1");
        typeNode.put("parentId", "borrow-root");
        typeNode.put("type", "borrow_type");
        typeNode.put("name", "Equipment");
        typeNode.put("productCount", Integer.valueOf(borrowedParentIds.size()));
        typeNode.put("onHand", formatQty((double) unitNodes.size()));
        nodes.add(typeNode);

        nodes.addAll(unitNodes);
        nodes.addAll(leafNodes);
        return nodes;
    }

    /** ป้ายชื่อ node "borrow_unit" หนึ่งเครื่อง: item no/serial + ชื่อ product/sub */
    private String buildBorrowUnitLabel(Equipment eq, String productName) {
        String name = firstNonBlank(productName, eq.getProductId());
        String tag = firstNonBlank(eq.getItemNo(), eq.getSerialNo());
        return isBlank(tag) ? name : (tag + " " + name);
    }

    /** ป้ายชื่อ node "borrow_item" (ใบล่าสุดของเครื่องหนึ่ง): ชื่อผู้ยืม + วันที่ยืม (ถ้ามี) */
    private String buildBorrowerLabel(Borrow latest, Map<String, String> userNameById) {
        String name;
        if (latest != null && !isBlank(latest.getUserBorrowid())) {
            String userKey = latest.getUserBorrowid().trim();
            name = firstNonBlank(userNameById.get(userKey), userKey);
        } else {
            name = "ไม่ระบุผู้ยืม";
        }
        StringBuilder label = new StringBuilder(name);
        if (latest != null && latest.getDateStart() != null) {
            label.append(" · ยืม ").append(new SimpleDateFormat("dd/MM/yyyy").format(latest.getDateStart()));
        }
        return label.toString();
    }

    private Long parseLongOrNull(String value) {
        if (isBlank(value)) {
            return null;
        }
        try {
            return Long.valueOf(value.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    public String showProductAddPage() {
        try {
            if (getOnlineUser() == null) {
                log.warn("showProductAddPage: no online user in session");
                return ERROR;
            }

            // ใช้เติม dropdown Equipment Type ที่โผล่เมื่อเลือก Item Type = Equipment (type '1')
            request.setAttribute("equipmentTypes", equipmentTypeDAO.getall());

            return SUCCESS;
        } catch (Exception e) {
            log.error("showProductAddPage failed", e);
            return ERROR;
        }
    }

    public String showProductEditPage() {
        try {
            if (getOnlineUser() == null) {
                log.warn("showProductEditPage: no online user in session");
                return ERROR;
            }
            if (productId == null) {
                log.warn("showProductEditPage: productId is required");
                return ERROR;
            }

            Product product = productDAO.findById(productId);
            if (product == null) {
                log.warn("showProductEditPage: product not found, productId=" + productId);
                return ERROR;
            }
            // กันการยิง id ของ product ประเภทอื่น หรือ sub-product เข้ามาที่หน้านี้
            if (!isEditableStockItem(product)) {
                log.warn("showProductEditPage: not a consumable, productId=" + productId
                        + ", productType=" + product.getProductType());
                return ERROR;
            }

            // unit_of_measure.product_id เป็น varchar จึงส่งเป็น String
            List<UnitOfMeasure> units = unitOfMeasureDAO.findByProductId(String.valueOf(productId));
            // parent_product_id เป็น varchar จึงส่งเป็น String
            List<Product> subProducts = productDAO.findByParentProductIds(
                    Collections.singletonList(String.valueOf(productId)));
            // findByParentProductIds ไม่ได้ order มา - เรียงตาม sequence (varchar) แบบตัวเลขที่ฝั่ง app
            sortBySequence(subProducts);

            request.setAttribute("product", product);
            request.setAttribute("units", units);
            request.setAttribute("subProducts", subProducts);
            // ปุ่ม Generate QR: โดเมนของลิงก์ใน QR (qr.base.url) + บอกว่าตั้งค่าไว้แล้วหรือยัง (ยังไม่ตั้ง = หน้าต่าง QR เตือน)
            request.setAttribute("qrBaseUrl", QrLinkUtil.baseUrl(request));
            request.setAttribute("qrLinkConfigured", QrLinkUtil.isConfigured());
            // ใช้เติม dropdown Equipment Type - โผล่เฉพาะตอน Item Type = Equipment (type '1')
            request.setAttribute("equipmentTypes", equipmentTypeDAO.getall());
            // ใช้เติม dropdown Unit Name ใน modal Create/Edit Unit of Measure - กันสร้างชื่อหน่วยซ้ำ
            request.setAttribute("allUnitNames", unitMasterDAO.findAllNames());

            // Equipment เท่านั้นที่ต้องมีตัวเลือกผูกเครื่องจริง - รองรับทั้งมี sub product (ผูกแยกตามรุ่น)
            // และไม่มี sub product เลย (ผูกตรงกับตัวแม่ได้เหมือนเดิม) แสดงรวมในการ์ด "Sub product"
            // เดียวกัน (badge จำนวนเครื่อง + expand ดู serial/status ต่อแถว)
            if (isEquipmentProduct(product)) {
                // จำนวนเครื่องต่อแถว (ตัวแม่ + sub product ทุกตัว) - นับด้วย SQL subquery ฝั่ง server
                Map<Integer, Integer> equipmentCounts = productDAO.countEquipmentByParentAndSubProducts(productId);
                request.setAttribute("equipmentCounts", equipmentCounts);

                int totalEquipmentCount = 0;
                for (Integer count : equipmentCounts.values()) {
                    totalEquipmentCount += (count != null) ? count.intValue() : 0;
                }
                request.setAttribute("totalEquipmentCount", Integer.valueOf(totalEquipmentCount));
                // ดึงแยกไว้ตัวเดียวกันความยุ่งยากของ EL เวลาต้อง fallback ค่า null เป็น 0 ซ้ำๆ ใน JSP
                Integer parentCount = equipmentCounts.get(productId);
                request.setAttribute("parentEquipmentCount", parentCount != null ? parentCount : Integer.valueOf(0));

                // ข้อมูลรายเครื่อง (serial/status) ต่อแถว ใช้ตอน expand ดูรายละเอียด - reuse ตัวเดียวกับ
                // หน้า Stock Balance (buildEquipmentGroupsForCatalog) แค่แปลงเป็น map key productId ให้ lookup ง่าย
                Map<Integer, Map<String, Object>> equipmentDetailByProductId =
                        new LinkedHashMap<Integer, Map<String, Object>>();
                for (Map<String, Object> group : buildEquipmentGroupsForCatalog(product, subProducts)) {
                    Integer key = Integer.valueOf((String) group.get("productId"));
                    equipmentDetailByProductId.put(key, group);
                }
                request.setAttribute("equipmentDetailByProductId", equipmentDetailByProductId);

                // เครื่องที่ยังไม่ผูกกับ catalog ไหนเลย - ใช้เป็นตัวเลือกใน popup
                request.setAttribute("unlinkedEquipment", equipmentDAO.findUnlinked());

                // รายชื่อ status ทั้งหมด (statusId, description, ...) ส่งเป็น JSON ให้ JS ทำ checkbox filter
                // "Equipment Status" ใน popup Link Equipment - pattern เดียวกับ showEquipmentBalancePage()
                // ถ้าดึงไม่ได้ให้ส่ง [] ไปแทน (filter ว่าง แต่หน้า edit ต้องไม่พัง)
                String equipmentStatusJson = "[]";
                try {
                    List<EquipmentStatus> statuses = equipmentStatusDAO.getall();
                    if (statuses == null) {
                        statuses = new ArrayList<EquipmentStatus>();
                    }
                    equipmentStatusJson = new Gson().toJson(statuses);
                } catch (Exception ex) {
                    log.error("showProductEditPage: load equipmentStatusList failed, productId=" + productId, ex);
                }
                request.setAttribute("equipmentStatusList", equipmentStatusJson);
            }

            // Assets (type 4): การ์ดผูก/เอา Asset ออกจากรุ่น (ดู product_assets_card.jsp) ดึงข้อมูลเฉพาะตอนมีสิทธิ์เมนู Assets
            if (product.getProductType() != null && "4".equals(product.getProductType().trim())) {
                putAssetAttributes(product, subProducts);
            }

            return SUCCESS;
        } catch (Exception e) {
            log.error("showProductEditPage failed, productId=" + productId, e);
            return ERROR;
        }
    }

    /**
     * ผูกเครื่องจริง (equipment) ที่เลือกจาก popup เข้ากับ catalog Equipment ที่กำลังแก้ไขอยู่
     * ตั้งค่า equipment.product_id ให้แต่ละเครื่องที่เลือก แล้วตอบ JSON ให้ฝั่ง UI โชว์ SweetAlert
     *
     * ลิงก์ได้เฉพาะเครื่องที่ยัง "ว่าง" (product_id ยังไม่มีค่า) เท่านั้น กันไม่ให้แย่งเครื่อง
     * ที่ผูกกับ catalog อื่นอยู่แล้วไปโดยไม่ตั้งใจ (เช่น เปิด popup ค้างไว้หลายแท็บ)
     */
    public String stockEquLinkSave() {
        try {
            User onlineUser = getOnlineUser();
            if (onlineUser == null) {
                log.warn("stockEquLinkSave: no online user in session");
                return writeJson(false, "unauthorized");
            }
            if (productId == null) {
                log.warn("stockEquLinkSave: productId is required");
                return writeJson(false, "productId required");
            }
            // ผูกได้ทั้งตัวแม่หรือ sub product ของ Equipment (เครื่องผูกกับ sub product เป็นหลักตั้งแต่ 25/08/2026)
            Product product = productDAO.findById(productId);
            if (product == null || !isEquipmentProduct(product)) {
                log.warn("stockEquLinkSave: invalid equipment catalog, productId=" + productId);
                return writeJson(false, "ไม่พบข้อมูล catalog");
            }

            List<Integer> ids = parseIds(equipmentIds);
            if (ids.isEmpty()) {
                return writeJson(false, "กรุณาเลือกอย่างน้อย 1 รายการ");
            }

            String productIdText = String.valueOf(productId);
            java.sql.Timestamp now = DateUtil.getCurrentTime();
            int linked = 0;
            for (Integer equipmentId : ids) {
                Equipment equipment = equipmentDAO.getById(equipmentId.intValue());
                // ข้ามเครื่องที่ไม่พบ หรือถูกผูกกับ catalog อื่นไปแล้วระหว่างที่ popup เปิดค้างอยู่
                if (equipment == null || !isBlank(equipment.getProductId())) {
                    continue;
                }
                equipment.setProductId(productIdText);
                equipment.setUserUpdate(onlineUser.getId());
                equipment.setTimeUpdate(now);
                equipmentDAO.update(equipment);
                linked++;
            }

            if (linked == 0) {
                log.warn("stockEquLinkSave: nothing linked (already taken?), productId=" + productId
                        + ", requestedIds=" + equipmentIds);
                return writeJson(false, "รายการที่เลือกถูกผูกกับ catalog อื่นไปแล้ว กรุณาเลือกใหม่");
            }

            return writeJson(true, "เพิ่มเครื่องสำเร็จ " + linked + " รายการ");
        } catch (Exception e) {
            log.error("stockEquLinkSave failed, productId=" + productId, e);
            return writeJson(false, "เกิดข้อผิดพลาด ไม่สามารถบันทึกได้");
        }
    }

    /**
     * ตั้ง/เคลียร์ warehouse ของเครื่องหนึ่งเครื่อง (AJAX ตอบ JSON) - ใช้กับคอลัมน์ "ที่ตั้ง" หน้า stock_equ_balance
     * รับ equipmentId + warehouseId (ว่าง = เคลียร์เป็น NULL)
     * ทำได้เฉพาะเครื่อง status = 'A' (Available) และ warehouse ต้องเป็นระดับบนสุด (parent = 0) เท่านั้น
     * ไม่ผ่าน validation ตอบ success:false พร้อมข้อความ ไม่ throw
     */
    public String stockEquWarehouseSave() {
        try {
            User onlineUser = getOnlineUser();
            if (onlineUser == null) {
                log.warn("stockEquWarehouseSave: no online user in session");
                return writeJson(false, "กรุณาเข้าสู่ระบบใหม่");
            }
            if (equipmentId == null) {
                log.warn("stockEquWarehouseSave: equipmentId is required");
                return writeJson(false, "ไม่พบรหัสเครื่อง");
            }

            Equipment equipment = equipmentDAO.getById(equipmentId.intValue());
            if (equipment == null) {
                log.warn("stockEquWarehouseSave: equipment not found, equipmentId=" + equipmentId);
                return writeJson(false, "ไม่พบเครื่องนี้ในระบบ");
            }
            String status = (equipment.getStatus() == null) ? "" : equipment.getStatus().trim();
            if (!"A".equals(status)) {
                log.warn("stockEquWarehouseSave: status is not Available, equipmentId=" + equipmentId
                        + ", status=" + status);
                return writeJson(false, "ระบุ warehouse ได้เฉพาะเครื่องที่สถานะ Available เท่านั้น");
            }

            Long newWarehouseId = null;
            if (!isBlank(warehouseId)) {
                try {
                    newWarehouseId = Long.valueOf(warehouseId.trim());
                } catch (NumberFormatException nfe) {
                    log.warn("stockEquWarehouseSave: invalid warehouseId=" + warehouseId);
                    return writeJson(false, "รหัส warehouse ไม่ถูกต้อง");
                }
                // เลือกได้ทุกระดับชั้นแล้ว (เดิมบังคับ parent = 0 เท่านั้น) - dropdown ฝั่ง JS แสดงเป็น tree ให้เลือกชั้นลึกได้
                Warehouse warehouse = warehouseDAO.findById(newWarehouseId);
                if (warehouse == null) {
                    log.warn("stockEquWarehouseSave: warehouse not found, warehouseId=" + newWarehouseId);
                    return writeJson(false, "ไม่พบ warehouse ที่เลือก");
                }
            }

            equipmentDAO.updateWarehouse(equipmentId, newWarehouseId, onlineUser.getId(), DateUtil.getCurrentTime());
            return writeJson(true, "บันทึกสำเร็จ");
        } catch (Exception e) {
            log.error("stockEquWarehouseSave failed, equipmentId=" + equipmentId + ", warehouseId=" + warehouseId, e);
            return writeJson(false, "เกิดข้อผิดพลาด ไม่สามารถบันทึกได้");
        }
    }

    /**
     * ยกเลิกการผูกเครื่อง (equipment) ออกจาก catalog - เคลียร์ equipment.product_id
     * เครื่องไม่ได้ถูกลบ แค่เอาออกจาก catalog นี้ จะกลับไปเป็นเครื่องที่ยังไม่ผูก
     * รองรับ equipmentIds หลายค่าคั่นด้วย comma (reuse field เดียวกับ stockEquLinkSave)
     */
    public String stockEquUnlinkSave() {
        try {
            User onlineUser = getOnlineUser();
            if (onlineUser == null) {
                log.warn("stockEquUnlinkSave: no online user in session");
                return writeJson(false, "unauthorized");
            }
            if (productId == null) {
                log.warn("stockEquUnlinkSave: productId is required");
                return writeJson(false, "productId required");
            }
            // เอาออกได้ทั้งจากตัวแม่หรือ sub product ของ Equipment (เหมือน stockEquLinkSave)
            Product product = productDAO.findById(productId);
            if (product == null || !isEquipmentProduct(product)) {
                log.warn("stockEquUnlinkSave: invalid equipment catalog, productId=" + productId);
                return writeJson(false, "ไม่พบข้อมูล catalog");
            }

            List<Integer> ids = parseIds(equipmentIds);
            if (ids.isEmpty()) {
                return writeJson(false, "กรุณาเลือกอย่างน้อย 1 รายการ");
            }

            String productIdText = String.valueOf(productId);
            java.sql.Timestamp now = DateUtil.getCurrentTime();
            int unlinked = 0;
            for (Integer equipmentId : ids) {
                Equipment equipment = equipmentDAO.getById(equipmentId.intValue());
                if (equipment == null || !productIdText.equals(equipment.getProductId())) {
                    continue;
                }
                equipment.setProductId(null);
                equipment.setUserUpdate(onlineUser.getId());
                equipment.setTimeUpdate(now);
                equipmentDAO.update(equipment);
                unlinked++;
            }

            if (unlinked == 0) {
                log.warn("stockEquUnlinkSave: nothing unlinked, productId=" + productId
                        + ", requestedIds=" + equipmentIds);
                return writeJson(false, "ไม่พบเครื่องที่จะเอาออก");
            }

            return writeJson(true, "เอาเครื่องออกแล้ว " + unlinked + " รายการ");
        } catch (Exception e) {
            log.error("stockEquUnlinkSave failed, productId=" + productId, e);
            return writeJson(false, "เกิดข้อผิดพลาด ไม่สามารถบันทึกได้");
        }
    }

    /**
     * เช็ค Item ID (product_no) ซ้ำ ใช้ตอนกรอกฟอร์มในหน้า add/edit (AJAX)
     * ตอน edit ต้องส่ง productId ของตัวเองมาด้วย กันเช็คซ้ำกับตัวมันเอง
     * success = true หมายถึง "ไม่ซ้ำ ใช้ได้" / false หมายถึง "ซ้ำ" หรือเกิด error
     */
    public String productCheckDuplicate() {
        try {
            if (isBlank(productNo)) {
                return writeJson(false, "กรุณากรอก Item ID");
            }
            boolean duplicate = productDAO.existsByProductNo(productNo, productId);
            if (duplicate) {
                return writeJson(false, "Item ID นี้มีอยู่แล้วในระบบ กรุณาใช้ชื่ออื่น");
            }
            return writeJson(true, null);
        } catch (Exception e) {
            log.error("productCheckDuplicate failed, productNo=" + productNo, e);
            return writeJson(false, "เกิดข้อผิดพลาด ไม่สามารถตรวจสอบได้");
        }
    }

    /**
     * หน้า Stock Balance ของ consumable หนึ่งตัว (ประวัติรับเข้าแยกไปอยู่หน้า Stock History แล้ว)
     *  - subProducts : รายการ sub product จากตาราง product
     *  - warehouses  : คลังจากตาราง warehouse
     *  - balances / sizeSummaries : ยอดรับเข้าสรุปตาม sub product x warehouse (คำนวณจาก IN)
     */
    public String showStockBalancePage() {
        try {
            // ตรวจ login / productId / ชนิดสินค้า ใช้ชุดเดียวกับหน้า Stock History (null = เข้าหน้านี้ไม่ได้)
            Product product = loadConsumableStockProduct("showStockBalancePage", false);
            if (product == null) {
                return ERROR;
            }

            String productIdStr = String.valueOf(productId);

            // (2) sub product จากตาราง product / (3) warehouse จากตาราง warehouse
            List<Product> subProducts = productDAO.findByParentProductIds(
                    Collections.singletonList(productIdStr));
            List<Warehouse> warehouses = warehouseDAO.findAll();
            if (subProducts == null) {
                subProducts = new ArrayList<Product>();
            }
            if (warehouses == null) {
                warehouses = new ArrayList<Warehouse>();
            }
            // (1)(2) เรียง sub product ตาม sequence ให้ทั้งปุ่มกรองไซซ์และตารางยอดคงเหลือเรียงตรงกัน
            sortSubProductsBySequence(subProducts);

            // หน่วยนับ (unit) ของ product นี้ เรียงตาม sequence (ตัวแรก = unit หลัก) ใช้กับ dropdown ใน modal Add Stock
            List<UnitOfMeasure> units = unitOfMeasureDAO.findByProductId(productIdStr);
            if (units == null) {
                units = new ArrayList<UnitOfMeasure>();
            }

            // ไม่มี sub product จริง -> ใช้ตัวแม่เองเป็นกลุ่มเดียวแทน กันยอด/ประวัติรับเข้าหายไปจากหน้านี้
            // (สอดคล้องกับ stockAdd ที่ fallback ไปผูกกับตัวแม่โดยตรงเมื่อไม่มี sub product)
            List<Product> balanceGroups = subProducts.isEmpty() ? Collections.singletonList(product) : subProducts;

            // (3) จำนวนคงเหลือต่อ sub product ดึงจาก stock.reconcile (แถวล่าสุด)
            Map<String, Double> reconcileBySub = buildReconcileBySubProduct(balanceGroups);

            // product_id ของทุกกลุ่ม (ตัวแม่ + sub product) ไว้ query ความเคลื่อนไหวใน stock ทีเดียว
            List<String> balanceGroupIds = new ArrayList<String>();
            for (Product g : balanceGroups) {
                if (g != null && g.getProductId() != null) {
                    balanceGroupIds.add(String.valueOf(g.getProductId()));
                }
            }

            // ความเคลื่อนไหวทั้ง IN และ OUT จากตาราง stock โดยตรง (ใช้คิดยอดแยกคลัง - OUT หักยอดผ่าน stockQtyInMainUnit)
            // ประวัติรับเข้า (History) ย้ายไปอยู่หน้า stock_history แล้ว - ดู showStockHistoryPage()
            // ไม่ผ่าน good_receipt แล้ว (เปลี่ยนจากเดิม 26/08/2026 - ดู stockAdd)
            List<Stock> inRows = stockDAO.findByProductIds(balanceGroupIds);

            Map<String, String> whNameById = buildWarehouseNameMap(warehouses);

            List<Map<String, Object>> balances = buildBalances(balanceGroups, warehouses, inRows, whNameById, reconcileBySub);
            List<Map<String, Object>> sizeSummaries = buildSizeSummaries(balanceGroups, reconcileBySub);

            request.setAttribute("product", product);
            request.setAttribute("subProducts", subProducts);
            request.setAttribute("warehouses", warehouses);
            request.setAttribute("units", units);
            request.setAttribute("balances", balances);
            request.setAttribute("sizeSummaries", sizeSummaries);

            return SUCCESS;
        } catch (Exception e) {
            log.error("showStockBalancePage failed, productId=" + productId, e);
            return ERROR;
        }
    }

    /**
     * หน้า Stock History ของ consumable หนึ่งตัว (แยกจากหน้า Stock Balance)
     *  - historiesIn  : ประวัติรับเข้า (IN) จากตาราง stock โดยตรง (ใช้ buildHistoriesIn ตัวเดียวกับที่เคยอยู่ในหน้า Balance)
     *                   ถ้าเป็น Equipment ใช้ buildEquipmentHistoriesIn() แทน (ไม่มีตาราง stock) + isEquipmentHistory = true
     *  - historiesOut : แถว stock ที่ direction = OUT (รูปแบบเดียวกับ historiesIn)
     */
    public String showStockHistoryPage() {
        try {
            Product product = loadConsumableStockProduct("showStockHistoryPage", true);
            if (product == null) {
                return ERROR;
            }

            String productIdStr = String.valueOf(productId);

            // กลุ่มที่ใช้ดึงประวัติ: sub product เรียงตาม sequence / ไม่มี sub = ตัวแม่เอง (เหมือนหน้า Stock Balance)
            List<Product> subProducts = productDAO.findByParentProductIds(
                    Collections.singletonList(productIdStr));
            if (subProducts == null) {
                subProducts = new ArrayList<Product>();
            }
            sortSubProductsBySequence(subProducts);

            // Equipment ไม่มีตาราง stock - สร้างประวัติรับเข้าจากเครื่องจริง (ดู buildEquipmentHistoriesIn)
            if (isEquipmentProduct(product)) {
                List<String> targetIds = new ArrayList<String>();
                targetIds.add(productIdStr);
                for (Product sub : subProducts) {
                    if (sub != null && sub.getProductId() != null) {
                        targetIds.add(String.valueOf(sub.getProductId()));
                    }
                }
                List<Equipment> equipments = equipmentDAO.findByProductIds(targetIds);
                if (equipments == null) {
                    equipments = new ArrayList<Equipment>();
                }

                // หน่วย = unit หลักของ product (ตัวแรกตาม sequence) ไม่มีใช้ "ตัว"
                String unitName = "ตัว";
                List<UnitOfMeasure> equUnits = unitOfMeasureDAO.findByProductId(productIdStr);
                if (equUnits != null && !equUnits.isEmpty() && equUnits.get(0) != null
                        && !isBlank(equUnits.get(0).getUnitName())) {
                    unitName = equUnits.get(0).getUnitName();
                }

                List<String> equUserIds = new ArrayList<String>();
                for (Equipment eq : equipments) {
                    if (eq != null) {
                        equUserIds.add(str(eq.getUserCreate()));
                    }
                }
                Map<String, String> equUserNameById = buildUserDisplayMapByIds(equUserIds);

                request.setAttribute("product", product);
                request.setAttribute("isEquipmentHistory", Boolean.TRUE);
                request.setAttribute("historiesIn", buildEquipmentHistoriesIn(product, equipments, unitName, equUserNameById));
                request.setAttribute("historiesOut", new ArrayList<Map<String, Object>>());
                return SUCCESS;
            }

            List<Product> historyGroups = subProducts.isEmpty() ? Collections.singletonList(product) : subProducts;

            List<String> groupIds = new ArrayList<String>();
            for (Product g : historyGroups) {
                if (g != null && g.getProductId() != null) {
                    groupIds.add(String.valueOf(g.getProductId()));
                }
            }

            List<Stock> allRows = stockDAO.findByProductIds(groupIds);
            if (allRows == null) {
                allRows = new ArrayList<Stock>();
            }
            // แยกตาม stock.direction: แท็บ IN = รับเข้า (รวมแถวเก่าที่ไม่มีค่า), แท็บ OUT = เบิกออก
            List<Stock> inRows = filterByDirection(allRows, false);
            List<Stock> outRows = filterByDirection(allRows, true);
            List<Warehouse> warehouses = warehouseDAO.findAll();
            if (warehouses == null) {
                warehouses = new ArrayList<Warehouse>();
            }

            Map<String, String> subNameById = buildSubProductNameMap(historyGroups);
            Map<String, String> whNameById = buildWarehouseNameMap(warehouses);
            Map<String, String> userNameById = buildUserDisplayMap(allRows);

            // stock.unit เก็บเป็น unit_id - หน่วยผูกกับตัวแม่ แปลงเป็นชื่อก่อนแสดง
            Map<String, String> unitNameById = buildUnitNameMap(unitOfMeasureDAO.findByProductId(productIdStr));

            // ใช้ตัวสร้างการ์ดเดียวกันทั้ง 2 ฝั่ง (จัดกลุ่มตามครั้งที่บันทึก + แยกไซซ์) จำนวนแสดงเป็นบวก
            List<Map<String, Object>> historiesIn = buildHistoriesIn(inRows, subNameById, whNameById, userNameById,
                    unitNameById);
            if (historiesIn == null) {
                historiesIn = new ArrayList<Map<String, Object>>();
            }
            List<Map<String, Object>> historiesOut = buildHistoriesIn(outRows, subNameById, whNameById, userNameById,
                    unitNameById);
            if (historiesOut == null) {
                historiesOut = new ArrayList<Map<String, Object>>();
            }

            request.setAttribute("product", product);
            request.setAttribute("isEquipmentHistory", Boolean.FALSE);
            request.setAttribute("historiesIn", historiesIn);
            request.setAttribute("historiesOut", historiesOut);

            return SUCCESS;
        } catch (Exception e) {
            log.error("showStockHistoryPage failed, productId=" + productId, e);
            return ERROR;
        }
    }

    /**
     * โหลดและตรวจ product สำหรับหน้า Stock Balance / Stock History (ใช้ร่วมกัน 2 หน้า)
     * คืน null เมื่อเข้าหน้านี้ไม่ได้: ไม่ได้ login, ไม่มี productId, ไม่พบ product,
     * ไม่ใช่ item หลักของ stock หรือเป็น Equipment (ต้องใช้ stock_equ_balance)
     * allowEquipment = true ใช้กับหน้า Stock History ที่รองรับ Equipment ด้วย (หน้า Balance ต้องส่ง false)
     */
    private Product loadConsumableStockProduct(String caller, boolean allowEquipment) throws Exception {
        if (getOnlineUser() == null) {
            log.warn(caller + ": no online user in session");
            return null;
        }
        if (productId == null) {
            log.warn(caller + ": productId is required");
            return null;
        }

        Product product = productDAO.findById(productId);
        if (product == null) {
            log.warn(caller + ": product not found, productId=" + productId);
            return null;
        }
        if (!isEditableStockItem(product)) {
            log.warn(caller + ": not a consumable, productId=" + productId
                    + ", productType=" + product.getProductType());
            return null;
        }
        // Equipment ยอดคงเหลือคิดจากเครื่องจริง ไม่ใช่จากตาราง stock - ต้องไป stock_equ_balance
        // ถ้าปล่อยผ่าน หน้านี้จะโชว์ยอด 0 ทั้งที่มีเครื่องอยู่ ซึ่งทำให้เข้าใจผิด
        if (!allowEquipment && "1".equals(product.getProductType().trim())) {
            log.warn(caller + ": equipment must use stock_equ_balance, productId=" + productId);
            return null;
        }
        return product;
    }

    /**
     * บันทึกรับเข้าสต็อก (ปุ่ม Add Stock ในหน้า Stock Balance ของ consumable/accessory)
     * ลงบัญชีตรงที่ตาราง stock เท่านั้น (action_type = direct_issue) - ไม่สร้างเอกสาร good_receipt /
     * good_receipt_detail แล้ว (เปลี่ยนจากเดิม 26/08/2026 ตามที่ระบุว่าให้บันทึกลงแค่ตาราง stock)
     * - รองรับทั้งกรณีมี sub product (amount_&lt;subProductId&gt; ต่อแถว) และไม่มี sub product
     *   (amount_&lt;productId&gt; ของตัวแม่เอง - ดู fallback ในหน้า stock_balance.jsp และ showStockBalancePage)
     */
    public String stockAdd() {
        try {
            User onlineUser = getOnlineUser();
            if (onlineUser == null) {
                log.warn("stockAdd: no online user in session");
                return ERROR;
            }
            if (productId == null || isBlank(warehouseId) || unitId == null) {
                log.warn("stockAdd: productId/warehouseId/unitId is required");
                return ERROR;
            }

            Product product = productDAO.findById(productId);
            if (product == null || !isEditableStockItem(product) || isEquipmentProduct(product)) {
                log.warn("stockAdd: product not found or not a consumable/accessory/office item, productId="
                        + productId);
                return ERROR;
            }

            // unit ต้องเป็นของ product นี้จริง กัน unitId ปลอมจาก client + เอา conversionRate มาคำนวณ amount_convert
            List<UnitOfMeasure> units = unitOfMeasureDAO.findByProductId(String.valueOf(productId));
            UnitOfMeasure selectedUnit = null;
            if (units != null) {
                for (UnitOfMeasure u : units) {
                    if (u != null && unitId.equals(u.getUnitId())) {
                        selectedUnit = u;
                        break;
                    }
                }
            }
            if (selectedUnit == null) {
                log.warn("stockAdd: unitId does not belong to product, productId=" + productId
                        + ", unitId=" + unitId);
                return ERROR;
            }
            int conversionRateVal = (selectedUnit.getConversionRate() != null)
                    ? selectedUnit.getConversionRate().intValue() : 1;

            String productIdStr = String.valueOf(productId);
            List<Product> subProducts = productDAO.findByParentProductIds(Collections.singletonList(productIdStr));
            if (subProducts == null) {
                subProducts = new ArrayList<Product>();
            }

            // target product id -> จำนวนที่กรอก (เฉพาะแถวที่กรอกมากกว่า 0)
            // มี sub product = แยกจำนวนต่อ sub / ไม่มี sub = ใช้ตัวแม่เป็นบรรทัดเดียว (amount_<parentProductId>)
            LinkedHashMap<String, Double> amountByTargetId = new LinkedHashMap<String, Double>();
            if (!subProducts.isEmpty()) {
                for (Product sub : subProducts) {
                    if (sub == null || sub.getProductId() == null) {
                        continue;
                    }
                    String key = String.valueOf(sub.getProductId());
                    double amount = toDouble(request.getParameter("amount_" + key));
                    if (amount > 0) {
                        amountByTargetId.put(key, Double.valueOf(amount));
                    }
                }
            } else {
                double amount = toDouble(request.getParameter("amount_" + productIdStr));
                if (amount > 0) {
                    amountByTargetId.put(productIdStr, Double.valueOf(amount));
                }
            }

            if (amountByTargetId.isEmpty()) {
                log.warn("stockAdd: no positive amount entered, productId=" + productId);
                return ERROR;
            }

            java.sql.Timestamp now = DateUtil.getCurrentTime();
            java.sql.Timestamp receiveTs = now;
            if (!isBlank(receiveDate)) {
                // ต้องอ่านพร้อมเวลา - ถ้าใช้แค่ "yyyy-MM-dd" ส่วนเวลาจะถูกทิ้งโดยไม่แจ้ง error
                Date parsed = DateUtil.stringToDate(receiveDate.trim(), "yyyy-MM-dd HH:mm", Locale.ENGLISH);
                if (parsed != null) {
                    receiveTs = withSecondsOf(parsed, now);
                }
            }

            // stock.action_ref มาจากช่อง "Reference No." (refNo) ที่ user กรอกเอง - ไม่มีการกรอก = บันทึกเป็นค่าว่าง
            String stockActionRef = isBlank(refNo) ? "" : refNo.trim();
            if (stockActionRef.length() > 32) {
                stockActionRef = stockActionRef.substring(0, 32);
            }

            // ---- ลงบัญชี stock ต่อบรรทัด (direct_issue) ไม่มีเอกสาร good_receipt/good_receipt_detail แล้ว ----
            long nextStockId = stockDAO.getMaxId().longValue() + 1;

            for (Map.Entry<String, Double> entry : amountByTargetId.entrySet()) {
                String targetProductId = entry.getKey();
                double amount = entry.getValue().doubleValue();
                double amountConvert = amount * conversionRateVal;

                // reconcile = ผลรวมกระทบยอดล่าสุดของ product นั้น + จำนวนที่รับเข้ารอบนี้ (คิดเป็น unit หลัก)
                Stock latest = stockDAO.findLatestByProductId(targetProductId);
                double previousReconcile = (latest != null && latest.getReconcile() != null)
                        ? latest.getReconcile().doubleValue() : 0d;

                Stock stock = new Stock();
                stock.setStockId(String.valueOf(nextStockId));
                stock.setProductId(targetProductId);
                stock.setActionType("direct_issue");
                // Add Stock = รับเข้าเสมอ
                stock.setDirection(Stock.DIRECTION_IN);
                stock.setActionRef(stockActionRef);
                stock.setUnit(String.valueOf(unitId));
                stock.setAmountUnit(Double.valueOf(amount));
                stock.setAmountConvert(Double.valueOf(amountConvert));
                stock.setReconcile(Double.valueOf(previousReconcile + amountConvert));
                stock.setWarehouseId(warehouseId.trim());
                stock.setUserCreate(onlineUser.getId());
                // time_create ใช้วันที่ user เลือกจากช่อง "Date" (receiveTs) แทน now เฉยๆ
                // เพราะไม่มี good_receipt.receive_date ให้เก็บวันที่นี้แล้ว
                stock.setTimeCreate(receiveTs);
                stock.setUserUpdate(onlineUser.getId());
                stock.setTimeUpdate(now);
                stockDAO.save(stock);
                nextStockId++;
            }

            return SUCCESS;
        } catch (Exception e) {
            log.error("stockAdd failed, productId=" + productId, e);
            return ERROR;
        }
    }

    /**
     * หน้า Stock Balance ฝั่ง Equipment
     *
     * ไม่ใช้ showStockBalancePage() ร่วมกัน เพราะยอดคงเหลือของ equipment คือ
     * "จำนวนเครื่องจริง" ที่ผูก product_id ไว้ ไม่ได้มาจากตาราง stock / good_receipt
     * เหมือน consumable
     *
     * Equipment ไม่ใช้ sub product แล้ว (19/08/2026) - เครื่องทุกตัวของ catalog นี้
     * จึงถูกจัดเป็นกลุ่มเดียวเสมอ ใช้ product.getProductName() เป็น label
     *
     *  - product        : catalog item ที่กำลังดู
     *  - groups         : List&lt;Map&gt; {label, productId, total, retired, rows:List&lt;Equipment&gt;} - มีสมาชิกเดียวเสมอ
     *  - totalOnHand    : จำนวนเครื่องที่ยังนับเป็นของคงเหลือ
     *  - totalRetired   : จำนวนเครื่องที่ปลดระวาง/บริจาคไปแล้ว (ผูกไว้แต่ไม่นับยอด)
     */
    public String showEquipmentBalancePage() {
        try {
            if (getOnlineUser() == null) {
                log.warn("showEquipmentBalancePage: no online user in session");
                return ERROR;
            }
            if (productId == null) {
                log.warn("showEquipmentBalancePage: productId is required");
                return ERROR;
            }

            Product product = productDAO.findById(productId);
            if (product == null) {
                log.warn("showEquipmentBalancePage: product not found, productId=" + productId);
                return ERROR;
            }
            // หน้านี้รับเฉพาะ catalog ฝั่ง Equipment (type '1') - type อื่นให้ไป stock_balance
            if (!isEditableStockItem(product) || !isEquipmentProduct(product)) {
                log.warn("showEquipmentBalancePage: not an equipment catalog, productId=" + productId
                        + ", productType=" + product.getProductType());
                return ERROR;
            }

            // เครื่องจริงผูกกับ sub product เป็นหลัก (25/08/2026) แต่ยังรองรับกรณีไม่มี sub product เลยด้วย
            // ดู buildEquipmentGroupsForCatalog() - ใช้ตัวเดียวกับหน้า Settings
            List<Product> subProducts = productDAO.findByParentProductIds(
                    Collections.singletonList(String.valueOf(productId)));
            sortBySequence(subProducts);

            List<Map<String, Object>> groups = buildEquipmentGroupsForCatalog(product, subProducts);

            int totalOnHand = 0;
            int totalRetired = 0;
            for (Map<String, Object> group : groups) {
                totalOnHand += ((Integer) group.get("total")).intValue();
                totalRetired += ((Integer) group.get("retired")).intValue();
            }

            // นับแยก Available / Borrowed สำหรับแถบสรุป All/Available/Borrowed ด้านบนตาราง
            // (ดู EquipmentDAO status code: A=Available, B=Borrowed) - นับจากทุกกลุ่มรวมกัน
            int totalAvailable = 0;
            int totalBorrowed = 0;
            for (Map<String, Object> group : groups) {
                @SuppressWarnings("unchecked")
                List<Map<String, Object>> rows = (List<Map<String, Object>>) group.get("rows");
                if (rows == null) {
                    continue;
                }
                for (Map<String, Object> row : rows) {
                    Object status = row.get("status");
                    if ("A".equals(status)) {
                        totalAvailable++;
                    } else if ("B".equals(status)) {
                        totalBorrowed++;
                    }
                }
            }

            request.setAttribute("product", product);
            request.setAttribute("groups", groups);
            request.setAttribute("totalOnHand", Integer.valueOf(totalOnHand));
            request.setAttribute("totalAvailable", Integer.valueOf(totalAvailable));
            request.setAttribute("totalBorrowed", Integer.valueOf(totalBorrowed));
            request.setAttribute("totalRetired", Integer.valueOf(totalRetired));

            // รายชื่อ status ทั้งหมด (statusId, description, ...) ส่งเป็น JSON ให้ JS ทำ checkbox filter
            // เหมือน pattern ใน EquipmentAction.eAdd() - ข้อมูลเครื่องถูกดึงมาครบทุก status อยู่แล้วจาก
            // buildEquipmentGroupsForCatalog() ไม่ต้องแก้ query ฝั่ง DAO
            List<EquipmentStatus> statuses = equipmentStatusDAO.getall();
            request.setAttribute("equipmentStatusList", new Gson().toJson(statuses));

            // เครื่องที่ยังไม่ผูกกับ catalog ไหนเลย - ใช้เป็นตัวเลือกใน popup Link Equipment (เหมือนหน้า edit)
            request.setAttribute("unlinkedEquipment", equipmentDAO.findUnlinked());

            // ข้อมูลให้ JS แสดงคอลัมน์ "ที่ตั้ง": Borrowed -> ชื่อผู้ยืม + modal ข้อมูลการยืม (pattern เดียวกับ EquipmentAction.table())
            request.setAttribute("borrows", new Gson().toJson(borrowDAO.findAll()));
            request.setAttribute("userList", userDAO.userListJSON());

            // Available -> เลือก warehouse ได้ทุกระดับ (dropdown ฝั่ง JS แสดงเป็น tree) - ส่งเฉพาะ id/ชื่อ/parent
            // ไม่ส่ง field อื่นของ Warehouse; parent เป็น NULL ส่งเป็น 0 ให้ตรงกับ convention ของ fillWarehouseTree()
            List<Map<String, Object>> warehouseOptions = new ArrayList<Map<String, Object>>();
            List<Warehouse> allWarehouses = warehouseDAO.findAll();
            if (allWarehouses != null) {
                for (Warehouse w : allWarehouses) {
                    if (w == null || w.getWarehouseId() == null) {
                        continue;
                    }
                    Map<String, Object> option = new LinkedHashMap<String, Object>();
                    option.put("warehouseId", w.getWarehouseId());
                    option.put("warehouseName", w.getWarehouseName());
                    option.put("parent", (w.getParent() != null) ? w.getParent() : Long.valueOf(0L));
                    warehouseOptions.add(option);
                }
            }
            request.setAttribute("warehouseList", new Gson().toJson(warehouseOptions));

            return SUCCESS;
        } catch (Exception e) {
            log.error("showEquipmentBalancePage failed, productId=" + productId, e);
            return ERROR;
        }
    }

    /** จัดกลุ่มเครื่องตาม product_id ที่ผูกไว้ (เครื่องที่ product_id ว่างถูกข้าม) */
    private Map<String, List<Equipment>> groupEquipmentByProductId(List<Equipment> equipments) {
        Map<String, List<Equipment>> byCatalogId = new HashMap<String, List<Equipment>>();
        if (equipments == null) {
            return byCatalogId;
        }
        for (Equipment equipment : equipments) {
            if (equipment == null || isBlank(equipment.getProductId())) {
                continue;
            }
            String key = equipment.getProductId().trim();
            List<Equipment> rows = byCatalogId.get(key);
            if (rows == null) {
                rows = new ArrayList<Equipment>();
                byCatalogId.put(key, rows);
            }
            rows.add(equipment);
        }
        return byCatalogId;
    }

    /**
     * สร้าง 1 กลุ่มของหน้า balance พร้อมนับยอด
     * total = เครื่องที่ยังนับเป็นของคงเหลือ, retired = ปลดระวาง/บริจาค (ยังโชว์ในตารางแต่ไม่นับ)
     *
     * แต่ละแถวแปลงเป็น map พร้อม flag retired มาจากที่นี่เลย เพื่อไม่ให้ JSP
     * ต้องไป hardcode รหัส status ซ้ำกับ EquipmentDAO.RETIRED_STATUSES
     */
    private Map<String, Object> buildEquipmentGroup(String label, String catalogId, List<Equipment> equipments) {
        int onHand = 0;
        int retired = 0;
        List<Map<String, Object>> rows = new ArrayList<Map<String, Object>>();

        if (equipments != null) {
            for (Equipment equipment : equipments) {
                if (equipment == null) {
                    continue;
                }
                boolean isRetired = isRetiredEquipment(equipment);
                if (isRetired) {
                    retired++;
                } else {
                    onHand++;
                }

                Map<String, Object> row = new LinkedHashMap<String, Object>();
                row.put("equipmentId", equipment.getEquipmentId());
                row.put("itemNo", equipment.getItemNo());
                row.put("name", equipment.getName());
                row.put("serialNo", equipment.getSerialNo());
                row.put("status", equipment.getStatus());
                row.put("location", equipment.getLocation());
                row.put("warehouseId", equipment.getWarehouseId());
                row.put("retired", Boolean.valueOf(isRetired));
                rows.add(row);
            }
        }

        Map<String, Object> group = new LinkedHashMap<String, Object>();
        group.put("label", label);
        group.put("productId", catalogId);
        group.put("total", Integer.valueOf(onHand));
        group.put("retired", Integer.valueOf(retired));
        group.put("rows", rows);
        return group;
    }

    /**
     * สร้างรายการกลุ่มเครื่องจริงของ catalog Equipment หนึ่งตัว - ใช้ร่วมกันทั้งหน้า Settings
     * (การ์ด "Equipment by Sub Product") และหน้า Stock Balance รองรับทั้ง 2 กรณี:
     *  - มี sub product: 1 กลุ่มต่อ 1 sub product
     *  - ไม่มี sub product เลย: 1 กลุ่มของตัวแม่เอง (ผูกเครื่องตรงกับตัวแม่ได้เหมือนเดิม)
     * เผื่อกรณีมี sub product แล้วแต่ตัวแม่ยังมีเครื่องผูกตรงค้างจากข้อมูลเก่า ก็ยังโชว์กลุ่มของตัวแม่เพิ่มด้วย
     */
    private List<Map<String, Object>> buildEquipmentGroupsForCatalog(Product product, List<Product> subProducts) throws Exception {
        List<Map<String, Object>> groups = new ArrayList<Map<String, Object>>();
        if (subProducts == null) {
            subProducts = new ArrayList<Product>();
        }

        List<String> allTargetIds = new ArrayList<String>();
        allTargetIds.add(String.valueOf(product.getProductId()));
        for (Product sub : subProducts) {
            allTargetIds.add(String.valueOf(sub.getProductId()));
        }
        Map<String, List<Equipment>> byCatalogId = groupEquipmentByProductId(equipmentDAO.findByProductIds(allTargetIds));

        List<Equipment> parentDirect = byCatalogId.get(String.valueOf(product.getProductId()));
        // โชว์กลุ่มของตัวแม่เฉพาะตอนมีเครื่องผูกตรงแบบเก่า หรือยังไม่มี sub product เลย
        if ((parentDirect != null && !parentDirect.isEmpty()) || subProducts.isEmpty()) {
            groups.add(buildEquipmentGroup(product.getProductName(), String.valueOf(product.getProductId()), parentDirect));
        }
        for (Product sub : subProducts) {
            String key = String.valueOf(sub.getProductId());
            groups.add(buildEquipmentGroup(sub.getProductName(), key, byCatalogId.get(key)));
        }
        return groups;
    }

    /** เครื่องที่ปลดระวาง/บริจาคไปแล้ว - ยังผูก product_id ไว้ แต่ไม่นับเป็นของคงเหลือ */
    private boolean isRetiredEquipment(Equipment equipment) {
        return equipment != null
                && equipment.getStatus() != null
                && EquipmentDAO.RETIRED_STATUSES.contains(equipment.getStatus().trim());
    }

    /** map: sub product id (String) -> ชื่อ sub product (ใช้เป็น label ของไซซ์) */
    private Map<String, String> buildSubProductNameMap(List<Product> subProducts) {
        Map<String, String> map = new HashMap<String, String>();
        if (subProducts == null) {
            return map;
        }
        for (Product sub : subProducts) {
            if (sub == null || sub.getProductId() == null) {
                continue;
            }
            String label = (sub.getProductName() != null && !sub.getProductName().trim().isEmpty())
                    ? sub.getProductName()
                    : sub.getProductNo();
            map.put(String.valueOf(sub.getProductId()), label);
        }
        return map;
    }

    /**
     * map: user_create id -> "id - ชื่อ" สำหรับแสดงในประวัติ
     * ดึงเฉพาะ id ที่ไม่ซ้ำจาก stockRows (findById รายตัว) เพื่อจำกัดจำนวน query
     */
    private Map<String, String> buildUserDisplayMap(List<Stock> stockRows) throws Exception {
        List<String> userIds = new ArrayList<String>();
        if (stockRows != null) {
            for (Stock row : stockRows) {
                if (row != null) {
                    userIds.add(str(row.getUserCreate()));
                }
            }
        }
        return buildUserDisplayMapByIds(userIds);
    }

    /** เหมือน buildUserDisplayMap แต่รับรายการ user id ตรงๆ (ใช้ร่วมกับประวัติของ Equipment) */
    private Map<String, String> buildUserDisplayMapByIds(List<String> userIds) throws Exception {
        Map<String, String> map = new HashMap<String, String>();
        if (userIds == null) {
            return map;
        }
        for (String userId : userIds) {
            if (isBlank(userId) || map.containsKey(userId)) {
                continue;
            }
            User user = userDAO.findById(userId);
            String code = (user != null) ? trimToNull(user.getEmployeeId()) : null;
            String name = (user != null) ? trimToNull(firstNonBlank(user.getNameEN(), user.getName())) : null;
            // แสดงเป็น "employee_id - name_en" (ไม่มีรหัสพนักงานใช้ user id, ไม่มีชื่ออังกฤษใช้ชื่อไทย)
            // ถ้าหาชื่อไม่เจอเลย ใช้ id เดี่ยว
            map.put(userId, name == null ? userId : ((code != null ? code : userId) + " - " + name));
        }
        return map;
    }

    /** map: warehouse id (String) -> ชื่อคลัง */
    private Map<String, String> buildWarehouseNameMap(List<Warehouse> warehouses) {
        Map<String, String> map = new HashMap<String, String>();
        if (warehouses == null) {
            return map;
        }
        for (Warehouse wh : warehouses) {
            if (wh == null || wh.getWarehouseId() == null) {
                continue;
            }
            map.put(String.valueOf(wh.getWarehouseId()), wh.getWarehouseName());
        }
        return map;
    }

    /**
     * ประวัติรับเข้า (IN) ของ Equipment - จัดกลุ่มชั่วคราวจากเครื่องที่เพิ่มเข้ามา
     * (ตอนนี้ Equipment ยังไม่มีใบรับเข้า: 1 บล็อก = เครื่องที่ product_id + ชื่อ + ผู้บันทึก + เวลา (ระดับนาที) เดียวกัน)
     * TODO: เมื่อ Equipment มีใบรับเข้า (good_receipt) ให้แก้เฉพาะ method นี้ - จัดกลุ่มตามใบรับเข้า และใส่ refNo = good_receipt.gr_ref
     * JSP (stock_history.jsp) ไม่ต้องแก้ เพราะ refNo ว่างอยู่ตอนนี้จึงซ่อน badge เลขอ้างอิงไว้เอง
     * ผลลัพธ์ต่อบล็อก: {name, amount, unit, user, date, refNo, productTypeLabel, equipmentType, items:[itemNo]}
     * บล็อกเรียงล่าสุดก่อน นับเครื่องทุกสถานะ (รวมปลดระวาง) เพราะเป็นประวัติรับเข้า ไม่ใช่ยอดคงเหลือ
     */
    private List<Map<String, Object>> buildEquipmentHistoriesIn(Product product, List<Equipment> equipments,
            String unit, Map<String, String> userNameById) {
        List<Map<String, Object>> result = new ArrayList<Map<String, Object>>();
        if (equipments == null || equipments.isEmpty()) {
            return result;
        }

        // เรียงล่าสุดก่อน (เครื่องที่ไม่มีเวลาไว้ท้ายสุด)
        List<Equipment> sorted = new ArrayList<Equipment>();
        for (Equipment eq : equipments) {
            if (eq != null) {
                sorted.add(eq);
            }
        }
        Collections.sort(sorted, new Comparator<Equipment>() {
            @Override
            public int compare(Equipment x, Equipment y) {
                if (x.getTimeCreate() == null && y.getTimeCreate() == null) {
                    return 0;
                }
                if (x.getTimeCreate() == null) {
                    return 1;
                }
                if (y.getTimeCreate() == null) {
                    return -1;
                }
                return y.getTimeCreate().compareTo(x.getTimeCreate());
            }
        });

        SimpleDateFormat minuteFmt = new SimpleDateFormat("yyyy-MM-dd HH:mm");
        Map<String, Map<String, Object>> byBatch = new LinkedHashMap<String, Map<String, Object>>();
        for (Equipment eq : sorted) {
            String minute = (eq.getTimeCreate() != null) ? minuteFmt.format(eq.getTimeCreate()) : "";
            String name = !isBlank(eq.getName()) ? eq.getName().trim() : str(product.getProductName());
            String batchKey = str(eq.getProductId()) + "|" + name + "|" + str(eq.getUserCreate()) + "|" + minute;

            Map<String, Object> entry = byBatch.get(batchKey);
            if (entry == null) {
                entry = new HashMap<String, Object>();
                entry.put("name", name);
                entry.put("unit", str(unit));
                entry.put("user", resolveName(userNameById, str(eq.getUserCreate())));
                entry.put("date", formatDateTime(eq.getTimeCreate()));
                // ยังไม่มีใบรับเข้า -> ว่างไว้ (JSP ซ่อน badge) / อนาคตใส่ good_receipt.gr_ref
                entry.put("refNo", "");
                entry.put("productTypeLabel", "Equipment");
                entry.put("equipmentType", str(eq.getType()));
                entry.put("items", new ArrayList<String>());
                byBatch.put(batchKey, entry);
            }
            if (isBlank(str(entry.get("equipmentType"))) && !isBlank(str(eq.getType()))) {
                entry.put("equipmentType", str(eq.getType()));
            }
            if (!isBlank(eq.getItemNo())) {
                @SuppressWarnings("unchecked")
                List<String> items = (List<String>) entry.get("items");
                items.add(eq.getItemNo().trim());
            }
            // นับจำนวนเครื่องในบล็อก (รวมเครื่องที่ไม่มี Item No.)
            Integer count = (Integer) entry.get("_count");
            entry.put("_count", Integer.valueOf(count == null ? 1 : count.intValue() + 1));
        }

        for (Map<String, Object> entry : byBatch.values()) {
            entry.put("amount", formatQty(((Integer) entry.get("_count")).doubleValue()));
            entry.remove("_count");
            @SuppressWarnings("unchecked")
            List<String> items = (List<String>) entry.get("items");
            Collections.sort(items);
            result.add(entry);
        }
        return result;
    }

    /** unit_id (string) -> ชื่อหน่วย */
    private Map<String, String> buildUnitNameMap(List<UnitOfMeasure> units) {
        Map<String, String> names = new HashMap<String, String>();
        if (units == null) {
            return names;
        }
        for (UnitOfMeasure u : units) {
            if (u != null && u.getUnitId() != null && !isBlank(u.getUnitName())) {
                names.put(String.valueOf(u.getUnitId()), u.getUnitName().trim());
            }
        }
        return names;
    }

    /**
     * ชื่อหน่วยจากค่าใน stock.unit
     * หาไม่เจอ: ถ้าเป็นตัวเลข (unit_id ที่ไม่มีแล้ว) ไม่แสดงรหัสให้ผู้ใช้ / ถ้าเป็นข้อความอยู่แล้วแสดงตามนั้น
     */
    private String unitLabel(String stored, Map<String, String> unitNameById) {
        if (isBlank(stored)) {
            return "";
        }
        String key = stored.trim();
        String name = (unitNameById != null) ? unitNameById.get(key) : null;
        if (name != null) {
            return name;
        }
        return key.matches("\\d+") ? "(ไม่พบหน่วย)" : key;
    }

    /**
     * group แถว stock เป็น 1 การ์ดต่อ 1 ครั้งที่กด Add Stock (ไม่มีเอกสาร good_receipt ให้ group ตามแล้ว)
     * แถวที่มาจากการกด Add Stock ครั้งเดียวกันจะมี warehouseId/timeCreate/actionRef ตรงกันทุกแถวเสมอ
     * เพราะ stockAdd() คำนวณค่าพวกนี้ครั้งเดียวก่อน loop ต่อ sub product จึงใช้ 3 ค่านี้รวมกันเป็น key ได้
     * และใส่ unit ใน key ด้วย: รับย้อนหลังวันเดียวกันได้เวลา 00:00 เหมือนกัน ห้ามบวกจำนวนต่างหน่วยเข้าด้วยกัน
     */
    private List<Map<String, Object>> buildHistoriesIn(List<Stock> stockRows,
            Map<String, String> subNameById, Map<String, String> whNameById,
            Map<String, String> userNameById, Map<String, String> unitNameById) {

        // LinkedHashMap รักษาลำดับล่าสุดก่อน (rows เรียงมาจาก DAO แล้ว)
        Map<String, Map<String, Object>> byBatch = new LinkedHashMap<String, Map<String, Object>>();
        if (stockRows == null) {
            return new ArrayList<Map<String, Object>>();
        }

        for (Stock row : stockRows) {
            if (row == null) {
                continue;
            }
            String batchKey = str(row.getWarehouseId()) + "|" + str(row.getTimeCreate()) + "|" + str(row.getActionRef())
                    + "|" + str(row.getUnit());
            Map<String, Object> entry = byBatch.get(batchKey);
            if (entry == null) {
                entry = new HashMap<String, Object>();
                entry.put("doc_no", str(row.getActionRef()));
                entry.put("date", formatDateTime(row.getTimeCreate()));
                String userId = str(row.getUserCreate());
                entry.put("user", resolveName(userNameById, userId));
                String whKey = str(row.getWarehouseId());
                entry.put("warehouse", resolveName(whNameById, whKey));
                entry.put("unit", unitLabel(row.getUnit(), unitNameById));
                entry.put("details", new ArrayList<Map<String, Object>>());
                entry.put("_total", Double.valueOf(0d));
                byBatch.put(batchKey, entry);
            }

            double amt = (row.getAmountUnit() != null) ? row.getAmountUnit().doubleValue() : 0d;
            entry.put("_total", Double.valueOf(toDouble(entry.get("_total")) + amt));

            String subKey = str(row.getProductId());
            Map<String, Object> detail = new HashMap<String, Object>();
            detail.put("size", resolveName(subNameById, subKey));
            detail.put("amount", formatQty(amt));
            ((List<Map<String, Object>>) entry.get("details")).add(detail);
        }

        // แปลงยอดรวมเป็น string สวยๆ แล้วลบ field ชั่วคราวออก
        List<Map<String, Object>> result = new ArrayList<Map<String, Object>>();
        for (Map<String, Object> entry : byBatch.values()) {
            entry.put("amount", formatQty(toDouble(entry.get("_total"))));
            entry.remove("_total");
            result.add(entry);
        }
        return result;
    }

    /**
     * ยอดคงเหลือเป็นกลุ่มตาม sub product (ไซซ์) เรียงตาม sequence
     *  - total : ยอดคงเหลือจริง ดึงจาก stock.reconcile (แถวล่าสุด)
     *  - rows  : รายการแยกคลังจากตาราง stock โดยตรง (ผลรวมต่อคลังเป็นหน่วยหลัก ดู stockQtyInMainUnit) - warehouse จาก WarehouseDAO เหมือนเดิม
     * โครงสร้าง: [{ key, label, total, rows:[{warehouse, amount}] }]
     */
    private List<Map<String, Object>> buildBalances(List<Product> subProducts, List<Warehouse> warehouses,
            List<Stock> stockRows, Map<String, String> whNameById, Map<String, Double> reconcileBySub) {

        // subKey -> (whKey -> ยอดรับเข้ารวม) สำหรับรายการแยกคลัง
        Map<String, Map<String, Double>> bySubWh = new HashMap<String, Map<String, Double>>();
        if (stockRows != null) {
            for (Stock row : stockRows) {
                if (row == null) {
                    continue;
                }
                String subKey = str(row.getProductId());
                String whKey = str(row.getWarehouseId());
                double amt = stockQtyInMainUnit(row);

                Map<String, Double> whMap = bySubWh.get(subKey);
                if (whMap == null) {
                    whMap = new LinkedHashMap<String, Double>();
                    bySubWh.put(subKey, whMap);
                }
                Double prev = whMap.get(whKey);
                whMap.put(whKey, Double.valueOf((prev != null ? prev.doubleValue() : 0d) + amt));
            }
        }

        List<Map<String, Object>> balances = new ArrayList<Map<String, Object>>();
        for (Product sub : subProducts) {
            if (sub == null || sub.getProductId() == null) {
                continue;
            }
            String key = String.valueOf(sub.getProductId());
            String label = resolveName(buildSubProductNameMap(Collections.singletonList(sub)), key);
            Map<String, Double> whMap = bySubWh.get(key);

            // ยอดรวมของไซซ์ = ยอดคงเหลือจาก stock.reconcile (ไม่ใช่ผลรวมของรายการแยกคลัง)
            double total = (reconcileBySub != null && reconcileBySub.get(key) != null)
                    ? reconcileBySub.get(key).doubleValue() : 0d;

            List<Map<String, Object>> rows = new ArrayList<Map<String, Object>>();
            if (whMap != null) {
                // เรียงตามลำดับคลังใน warehouses เพื่อผลลัพธ์คงที่
                for (Warehouse wh : warehouses) {
                    if (wh == null || wh.getWarehouseId() == null) {
                        continue;
                    }
                    String whKey = String.valueOf(wh.getWarehouseId());
                    Double val = whMap.get(whKey);
                    if (val != null && val.doubleValue() != 0d) {
                        rows.add(balanceRow(wh.getWarehouseName(), val.doubleValue()));
                    }
                }
                // คลังที่มีใน IN แต่ไม่มีในตาราง warehouse (กันข้อมูลตกหล่น)
                for (Map.Entry<String, Double> e : whMap.entrySet()) {
                    if (!containsWarehouse(warehouses, e.getKey()) && e.getValue() != null
                            && e.getValue().doubleValue() != 0d) {
                        rows.add(balanceRow(resolveName(whNameById, e.getKey()), e.getValue().doubleValue()));
                    }
                }
            }

            Map<String, Object> group = new HashMap<String, Object>();
            group.put("key", key);
            group.put("label", label);
            group.put("total", formatQty(total));
            group.put("rows", rows);
            balances.add(group);
        }
        return balances;
    }

    /**
     * ปุ่มกรอง + ยอดรวมต่อไซซ์ ({key,label,amount}) เรียงตาม sequence โดยมี ALL นำหน้า
     * จำนวนต่อไซซ์ดึงจาก stock.reconcile, ALL = ผลรวมของทุกไซซ์
     */
    private List<Map<String, Object>> buildSizeSummaries(List<Product> subProducts,
            Map<String, Double> reconcileBySub) {

        List<Map<String, Object>> summaries = new ArrayList<Map<String, Object>>();

        double grandTotal = 0d;
        List<Map<String, Object>> items = new ArrayList<Map<String, Object>>();
        for (Product sub : subProducts) {
            if (sub == null || sub.getProductId() == null) {
                continue;
            }
            String key = String.valueOf(sub.getProductId());
            String label = resolveName(buildSubProductNameMap(Collections.singletonList(sub)), key);
            double amount = (reconcileBySub != null && reconcileBySub.get(key) != null)
                    ? reconcileBySub.get(key).doubleValue() : 0d;
            grandTotal += amount;

            Map<String, Object> item = new HashMap<String, Object>();
            item.put("key", key);
            item.put("label", label);
            item.put("amount", formatQty(amount));
            items.add(item);
        }

        Map<String, Object> all = new HashMap<String, Object>();
        all.put("key", "ALL");
        all.put("label", "All");
        all.put("amount", formatQty(grandTotal));
        summaries.add(all);
        summaries.addAll(items);
        return summaries;
    }

    /** เรียง sub product ตาม sequence (varchar) แบบตัวเลข น้อย -> มาก, ค่าว่าง/ไม่ใช่ตัวเลขไปท้าย */
    private void sortSubProductsBySequence(List<Product> subProducts) {
        if (subProducts == null || subProducts.size() < 2) {
            return;
        }
        Collections.sort(subProducts, new Comparator<Product>() {
            @Override
            public int compare(Product a, Product b) {
                return Double.compare(sequenceValue(a), sequenceValue(b));
            }
        });
    }

    private double sequenceValue(Product product) {
        if (product == null || product.getSequence() == null) {
            return Double.MAX_VALUE;
        }
        try {
            return Double.parseDouble(product.getSequence().trim());
        } catch (NumberFormatException e) {
            return Double.MAX_VALUE;
        }
    }

    /**
     * map: sub product id -> ยอดคงเหลือจาก stock.reconcile (แถวล่าสุดตามลำดับที่บันทึก)
     * ถ้าไม่มีความเคลื่อนไหวใน stock ให้เป็น 0
     */
    private Map<String, Double> buildReconcileBySubProduct(List<Product> subProducts) throws Exception {
        Map<String, Double> map = new HashMap<String, Double>();
        if (subProducts == null) {
            return map;
        }
        for (Product sub : subProducts) {
            if (sub == null || sub.getProductId() == null) {
                continue;
            }
            String key = String.valueOf(sub.getProductId());
            if (map.containsKey(key)) {
                continue;
            }
            Stock latest = stockDAO.findLatestByProductId(key);
            double reconcile = (latest != null && latest.getReconcile() != null)
                    ? latest.getReconcile().doubleValue() : 0d;
            map.put(key, Double.valueOf(reconcile));
        }
        return map;
    }

    /** stock_id เป็น varchar ตัวเลข ใช้บอกลำดับการบันทึก (ค่าที่ไม่ใช่ตัวเลข = เก่าสุด) */
    private static long stockSeq(Stock row) {
        try {
            return Long.parseLong(row.getStockId().trim());
        } catch (Exception e) {
            return 0L;
        }
    }

    /**
     * จำนวนของแถว stock เป็นหน่วยหลัก (amount_convert = amount_unit x conversion_rate ของหน่วยที่รับเข้า)
     * ต้องใช้ตัวนี้ทุกครั้งที่ "บวกรวมหลายแถว" เพราะแต่ละแถวอาจรับเข้าคนละหน่วย (เช่น 2 กล่อง + 6 ด้าม)
     * ถ้าเอา amount_unit มาบวกกันตรงๆ จะได้ 8 แทนที่จะเป็น 30 ด้าม และไม่ตรงกับยอดรวม (reconcile) ของหน้าเดียวกัน
     * แถวเก่าที่ไม่มี amount_convert ใช้ amount_unit แทน (เหมือน QrService.stockAmount)
     * หมายเหตุ: ประวัติรับเข้ารายเอกสารยังใช้ amount_unit ได้ เพราะแสดงคู่กับหน่วยของแถวนั้นเอง
     * ผลลัพธ์มีเครื่องหมาย: IN = บวก, OUT = ลบ (จำนวนในตารางเก็บเป็นบวกเสมอ ทิศทางดูจาก stock.direction)
     */
    private static double stockQtyInMainUnit(Stock row) {
        if (row == null) {
            return 0d;
        }
        double qty;
        if (row.getAmountConvert() != null) {
            qty = row.getAmountConvert().doubleValue();
        } else {
            qty = (row.getAmountUnit() != null) ? row.getAmountUnit().doubleValue() : 0d;
        }
        // abs กันกรณีมีใครบันทึกเลขติดลบมาแล้ว จะได้ไม่กลายเป็นลบซ้อนลบ
        qty = Math.abs(qty);
        return Stock.isOut(row) ? -qty : qty;
    }

    /** แยกแถว stock ตามทิศทาง: wantOut = true เอาเฉพาะ OUT, false เอาเฉพาะ IN (รวมแถวเก่าที่ไม่มีค่า) */
    private static List<Stock> filterByDirection(List<Stock> rows, boolean wantOut) {
        List<Stock> result = new ArrayList<Stock>();
        if (rows == null) {
            return result;
        }
        for (Stock row : rows) {
            if (row != null && Stock.isOut(row) == wantOut) {
                result.add(row);
            }
        }
        return result;
    }

    private Map<String, Object> balanceRow(String warehouse, double amount) {
        Map<String, Object> row = new HashMap<String, Object>();
        row.put("warehouse", warehouse);
        row.put("amount", formatQty(amount));
        return row;
    }

    private boolean containsWarehouse(List<Warehouse> warehouses, String whKey) {
        if (warehouses == null || whKey == null) {
            return false;
        }
        for (Warehouse wh : warehouses) {
            if (wh != null && wh.getWarehouseId() != null
                    && whKey.equals(String.valueOf(wh.getWarehouseId()))) {
                return true;
            }
        }
        return false;
    }

    // ---------- utility ----------

    private String resolveName(Map<String, String> nameById, String key) {
        if (key == null) {
            return "";
        }
        String name = nameById.get(key);
        return (name != null && !name.trim().isEmpty()) ? name : key;
    }

    private String str(Object value) {
        return (value != null) ? String.valueOf(value) : "";
    }

    private String firstNonBlank(String a, String b) {
        if (!isBlank(a)) {
            return a;
        }
        return isBlank(b) ? null : b;
    }

    private double toDouble(Object value) {
        if (value instanceof Number) {
            return ((Number) value).doubleValue();
        }
        if (value != null) {
            try {
                return Double.parseDouble(String.valueOf(value).trim());
            } catch (NumberFormatException ignore) {
                return 0d;
            }
        }
        return 0d;
    }

    /** แสดงจำนวนแบบไม่มี .0 เกินจำเป็น และมี thousand separator */
    private String formatQty(double value) {
        return new DecimalFormat("#,##0.##").format(value);
    }

    /**
     * วันเวลาที่ผู้ใช้เลือก (ละเอียดถึงนาที) + วินาทีจาก clock
     * เติมวินาทีเพื่อไม่ให้การรับของคนละครั้งในนาทีเดียวกันถูกรวมเป็นการ์ดเดียวในหน้าประวัติ
     * ตัดเศษมิลลิวินาทีทิ้ง เพราะ MySQL ปัดเศษขึ้นได้ ซึ่งตอนใกล้เที่ยงคืนจะข้ามไปวันถัดไป
     */
    private static java.sql.Timestamp withSecondsOf(Date chosen, Date clock) {
        Calendar time = Calendar.getInstance();
        time.setTime(clock);
        Calendar result = Calendar.getInstance();
        result.setTime(chosen);
        result.set(Calendar.SECOND, time.get(Calendar.SECOND));
        result.set(Calendar.MILLISECOND, 0);
        return new java.sql.Timestamp(result.getTimeInMillis());
    }

    private String formatDateTime(Object value) {
        if (value instanceof Date) {
            return new SimpleDateFormat("d MMM yyyy, HH:mm", Locale.ENGLISH).format((Date) value);
        }
        return str(value);
    }

    /**
     * บันทึก consumable ใหม่จากหน้า product_add
     * หลังบันทึกจะ redirect ไปหน้า edit ของ product ที่เพิ่งสร้าง เพื่อให้ผู้ใช้ตั้งค่า UOM / sub-product ต่อได้
     */
    public String productSave() {
        try {
            User onlineUser = getOnlineUser();
            if (onlineUser == null) {
                log.warn("productSave: no online user in session");
                return ERROR;
            }
            // server-side validation กัน request ที่ bypass required ฝั่ง client
            if (isBlank(productNo) || isBlank(productName) || isBlank(productType)) {
                log.warn("productSave: missing required fields");
                return ERROR;
            }
            // Item Type = Equipment ('1') บังคับเลือก Equipment Type ต่อ (เหมือน required ฝั่ง client)
            boolean isEquipmentType = "1".equals(productType.trim());
            if (isEquipmentType && isBlank(equipmentType)) {
                log.warn("productSave: equipmentType is required when productType=1");
                return ERROR;
            }

            java.sql.Timestamp now = DateUtil.getCurrentTime();

            Product product = new Product();
            // ไม่ต้องตั้ง productId เอง - product_id เป็น AUTO_INCREMENT แล้ว (10/08/2026)
            // Hibernate จะได้ค่าที่ DB ออกให้กลับมาทันทีหลัง save() (GenerationType.IDENTITY)
            product.setProductNo(productNo.trim());
            product.setProductName(productName.trim());
            product.setProductType(productType.trim());
            // ค่า default ของ equipment type - มีความหมายเฉพาะตอน productType = '1' เท่านั้น
            product.setEquipmentType(isEquipmentType ? equipmentType.trim() : null);
            product.setDescription(trimToNull(description));
            // product แม่ (top-level) ให้ parent_product_id = '0' สอดคล้องกับ findAllConsWithSubProducts()
            product.setParentProductId("0");
            product.setSequence("0");
            // สร้างใหม่ให้ active/sub_product_active default = "0" เสมอ (หน้า add ยังไม่มี toggle ให้เลือก
            // ต้องมาเปิดทีหลังจากหน้า product_list/stock_item_edit_fragment เอง)
            // ใช้ pattern เดียวกับ productUpdate() ("1".equals(x) ? "1" : "0") กันพลาดค่า default สลับกัน
            product.setActive("1".equals(active) ? "1" : "0");
            product.setSubProductActive("1".equals(subProductActive) ? "1" : "0");
            product.setUserCreate(onlineUser.getId());
            product.setTimeCreate(now);
            product.setUserUpdate(onlineUser.getId());
            product.setTimeUpdate(now);

            productDAO.save(product);

            // ตั้งค่าให้ result redirect ไป product_edit?productId=${productId} ได้
            // (product.getProductId() มีค่าแล้วหลัง save เพราะใช้ IDENTITY generator)
            this.productId = product.getProductId();

            // รูปภาพหลักของสินค้า (ถ้าอัปโหลดมา) - ต้องมี productId ก่อนถึง attach ได้ (page_id ของ FileAttachmentService)
            if (productImage != null) {
                List<FileUpload> savedImages = fileAttachmentService.attach(
                        Arrays.asList(productImage),
                        Arrays.asList(productImageFileName),
                        "product",
                        String.valueOf(product.getProductId()),
                        onlineUser.getId(),
                        request.getServletContext().getRealPath("/"));
                if (savedImages != null && !savedImages.isEmpty()) {
                    product.setFileId(String.valueOf(savedImages.get(0).getFileId()));
                    productDAO.update(product);
                }
            }

            return SUCCESS;
        } catch (Exception e) {
            e.printStackTrace();
            log.error("productSave failed", e);
            return ERROR;
        }
    }

    /**
     * แก้ไข product detail ของ consumable จากหน้า product_edit
     * ตอบกลับเป็น JSON (ฟอร์ม submit แบบ AJAX) เพื่อโชว์ SweetAlert โดยไม่ reload หน้า
     */
    public String productUpdate() {
        try {
            User onlineUser = getOnlineUser();
            if (onlineUser == null) {
                log.warn("productUpdate: no online user in session");
                return writeJson(false, "unauthorized");
            }
            if (productId == null) {
                log.warn("productUpdate: productId is required");
                return writeJson(false, "productId required");
            }
            if (isBlank(productNo) || isBlank(productName) || isBlank(productType)) {
                log.warn("productUpdate: missing required fields, productId=" + productId);
                return writeJson(false, "missing required fields");
            }
            // Item Type = Equipment ('1') บังคับเลือก Equipment Type ต่อ (เหมือน productSave)
            boolean isEquipmentType = "1".equals(productType.trim());
            if (isEquipmentType && isBlank(equipmentType)) {
                log.warn("productUpdate: equipmentType is required when productType=1, productId=" + productId);
                return writeJson(false, "กรุณาเลือก Equipment Type");
            }

            Product product = productDAO.findById(productId);
            if (product == null) {
                log.warn("productUpdate: product not found, productId=" + productId);
                return writeJson(false, "product not found");
            }
            // กันการยิง id ของ product ประเภทอื่น หรือ sub-product เข้ามาแก้ที่หน้านี้
            if (!isEditableStockItem(product)) {
                log.warn("productUpdate: not a consumable, productId=" + productId
                        + ", productType=" + product.getProductType());
                return writeJson(false, "invalid product");
            }

            product.setProductNo(productNo.trim());
            product.setProductName(productName.trim());
            product.setProductType(productType.trim());
            // ค่ามีความหมายเฉพาะตอน productType = '1' เท่านั้น (เหมือน productSave)
            product.setEquipmentType(isEquipmentType ? equipmentType.trim() : null);
            product.setDescription(trimToNull(description));
            // active มาจาก hidden ในฟอร์ม (toggle) - ส่งมาเสมอเป็น '1'/'0'
            if (active != null) {
                product.setActive("1".equals(active) ? "1" : "0");
            }
            product.setUserUpdate(onlineUser.getId());
            product.setTimeUpdate(DateUtil.getCurrentTime());

            // รูปภาพหลักของสินค้า (ถ้าอัปโหลดรูปใหม่มา) - ตั้งใจไม่ลบไฟล์/แถวเก่าใน `file`
            // (ต่างจาก AnnouncementAction) สร้างเป็นแถวใหม่เสมอแล้วเอา id ใหม่ไปทับ file_id เดิม
            String newImagePath = null;
            if (productImage != null) {
                List<FileUpload> savedImages = fileAttachmentService.attach(
                        Arrays.asList(productImage),
                        Arrays.asList(productImageFileName),
                        "product",
                        String.valueOf(product.getProductId()),
                        onlineUser.getId(),
                        request.getServletContext().getRealPath("/"));
                if (savedImages != null && !savedImages.isEmpty()) {
                    FileUpload savedImage = savedImages.get(0);
                    product.setFileId(String.valueOf(savedImage.getFileId()));
                    newImagePath = savedImage.getPath();
                }
            }

            productDAO.update(product);

            return writeJson(true, null, newImagePath);
        } catch (Exception e) {
            log.error("productUpdate failed, productId=" + productId, e);
            return writeJson(false, "error");
        }
    }

    /**
     * ลบ product ตัวแม่พร้อม sub product / UOM ของมัน (ยิงจากปุ่มถังขยะในหน้า product_list)
     * ใช้ได้ทั้ง Consumables / Accessory / Equipment เพราะเช็คแค่ product_type อยู่ใน STOCK_ITEM_TYPES
     *
     * ก่อนลบต้องเช็คว่ามีใครอ้างถึงอยู่ไหม (กันข้อมูลกำพร้า) - ถ้ามีให้ตอบ JSON แจ้งแหล่งที่อ้างถึง
     * แหล่งที่เช็ค: mr (Material Request), stock (ประวัติเบิก-รับ), good_receipt_detail (ใบรับของ),
     * equipment (เครื่องจริงที่ผูก product_id ไว้ - เฉพาะฝั่ง Equipment)
     * ตอบกลับเป็น JSON เพื่อโชว์ SweetAlert โดยไม่ redirect หนีออกจากหน้า list
     */
    public String productDelete() {
        try {
            User onlineUser = getOnlineUser();
            if (onlineUser == null) {
                log.warn("productDelete: no online user in session");
                return writeJson(false, "unauthorized");
            }
            if (productId == null) {
                log.warn("productDelete: productId is required");
                return writeJson(false, "productId required");
            }

            Product product = productDAO.findById(productId);
            if (product == null) {
                log.warn("productDelete: product not found, productId=" + productId);
                return writeJson(false, "ไม่พบข้อมูลที่ต้องการลบ");
            }
            // กันการยิง id ของ sub-product หรือ product ประเภทอื่นเข้ามาลบผ่านปุ่มนี้
            if (!isEditableStockItem(product)) {
                log.warn("productDelete: not deletable from this page, productId=" + productId
                        + ", productType=" + product.getProductType());
                return writeJson(false, "ไม่สามารถลบรายการนี้ได้");
            }

            List<Product> subProducts = productDAO.findByParentProductIds(
                    Collections.singletonList(String.valueOf(productId)));
            List<Integer> allIds = new ArrayList<Integer>();
            allIds.add(productId);
            if (subProducts != null) {
                for (Product sub : subProducts) {
                    if (sub != null && sub.getProductId() != null) {
                        allIds.add(sub.getProductId());
                    }
                }
            }

            Map<String, Long> refs = productDAO.countReferences(allIds);
            if (!refs.isEmpty()) {
                StringBuilder message = new StringBuilder("ไม่สามารถลบได้ เนื่องจากมีการเรียกใช้งานอยู่ที่: ");
                boolean first = true;
                for (Map.Entry<String, Long> entry : refs.entrySet()) {
                    if (!first) {
                        message.append(", ");
                    }
                    message.append(entry.getKey()).append(" (").append(entry.getValue()).append(")");
                    first = false;
                }
                log.warn("productDelete: blocked by references, productId=" + productId
                        + ", refs=" + refs);
                return writeJson(false, message.toString());
            }

            productDAO.deleteWithChildren(productId);

            return writeJson(true, "ลบข้อมูลสำเร็จ");
        } catch (Exception e) {
            log.error("productDelete failed, productId=" + productId, e);
            return writeJson(false, "เกิดข้อผิดพลาด ไม่สามารถลบข้อมูลได้");
        }
    }

    // ==================== Sub product active toggle (AJAX) ====================

    /**
     * เปิด/ปิด sub_product_active ของ product แม่ (ยิงจาก toggle ในหน้า edit)
     * ตอบกลับเป็น JSON ไม่ redirect เพื่อไม่ให้หน้ารีเฟรช
     */
    public String subProductActiveUpdate() {
        try {
            User onlineUser = getOnlineUser();
            if (onlineUser == null) {
                return writeJson(false, "unauthorized");
            }
            if (productId == null) {
                return writeJson(false, "productId required");
            }
            Product parent = productDAO.findById(productId);
            if (parent == null || !isEditableStockItem(parent)) {
                return writeJson(false, "product not found");
            }

            parent.setSubProductActive("1".equals(subProductActive) ? "1" : "0");
            parent.setUserUpdate(onlineUser.getId());
            parent.setTimeUpdate(DateUtil.getCurrentTime());
            productDAO.update(parent);

            return writeJson(true, null);
        } catch (Exception e) {
            log.error("subProductActiveUpdate failed, productId=" + productId, e);
            return writeJson(false, "error");
        }
    }

    /**
     * เปิด/ปิด active ของ product (Catalog MR ในหน้า list) - ยิงแบบ AJAX ตอบ JSON
     */
    public String productActiveUpdate() {
        try {
            User onlineUser = getOnlineUser();
            if (onlineUser == null) {
                return writeJson(false, "unauthorized");
            }
            if (productId == null) {
                return writeJson(false, "productId required");
            }
            Product product = productDAO.findById(productId);
            if (product == null || !isEditableStockItem(product)) {
                return writeJson(false, "product not found");
            }

            product.setActive("1".equals(active) ? "1" : "0");
            product.setUserUpdate(onlineUser.getId());
            product.setTimeUpdate(DateUtil.getCurrentTime());
            productDAO.update(product);

            return writeJson(true, null);
        } catch (Exception e) {
            log.error("productActiveUpdate failed, productId=" + productId, e);
            return writeJson(false, "error");
        }
    }

    // ==================== Unit of Measure (UOM) ====================

    /** เพิ่ม unit ใหม่ให้ product (ยิงจาก modal Create UOM) */
    public String productUomSave() {
        try {
            User onlineUser = getOnlineUser();
            if (onlineUser == null) {
                log.warn("productUomSave: no online user in session");
                return ERROR;
            }
            if (productId == null || isBlank(unitName) || isBlank(sequence)) {
                log.warn("productUomSave: missing required fields, productId=" + productId);
                return ERROR;
            }
            Product parent = productDAO.findById(productId);
            if (parent == null || !isEditableStockItem(parent)) {
                log.warn("productUomSave: parent not found/not consumable, productId=" + productId);
                return ERROR;
            }

            java.sql.Timestamp now = DateUtil.getCurrentTime();
            UnitOfMeasure unit = new UnitOfMeasure();
            // unit_of_measure.product_id เป็น varchar
            unit.setProductId(String.valueOf(productId));
            // ผูกกับชื่อหน่วยกลาง (unit_master) - หาแถวที่ชื่อตรงกันก่อน ไม่เจอค่อยสร้างใหม่
            UnitMaster master = unitMasterDAO.findOrCreateByName(unitName.trim(), onlineUser.getId());
            unit.setUnitMasterId(master.getUnitMasterId());
            unit.setSequence(sequence.trim());
            unit.setUnitName(unitName.trim());
            unit.setConversionRate(conversionRate != null ? conversionRate : Integer.valueOf(1));
            unit.setDescription(trimToNull(description));
            unit.setUserCreate(onlineUser.getId());
            unit.setTimeCreate(now);
            unit.setUserUpdate(onlineUser.getId());
            unit.setTimeUpdate(now);

            unitOfMeasureDAO.save(unit);

            return SUCCESS;
        } catch (Exception e) {
            log.error("productUomSave failed, productId=" + productId, e);
            return ERROR;
        }
    }

    /** แก้ไข unit (ยิงจาก modal Edit UOM) */
    public String productUomUpdate() {
        try {
            User onlineUser = getOnlineUser();
            if (onlineUser == null) {
                log.warn("productUomUpdate: no online user in session");
                return ERROR;
            }
            if (productId == null || unitId == null || isBlank(unitName) || isBlank(sequence)) {
                log.warn("productUomUpdate: missing required fields, unitId=" + unitId);
                return ERROR;
            }
            UnitOfMeasure unit = unitOfMeasureDAO.findById(unitId);
            if (unit == null) {
                log.warn("productUomUpdate: unit not found, unitId=" + unitId);
                return ERROR;
            }
            // ownership: unit ต้องอยู่ใต้ product นี้ กัน id ข้ามสินค้า
            if (!String.valueOf(productId).equals(unit.getProductId())) {
                log.warn("productUomUpdate: unit not under product, unitId=" + unitId + ", productId=" + productId);
                return ERROR;
            }

            // ผูกกับชื่อหน่วยกลาง (unit_master) - หาแถวที่ชื่อตรงกันก่อน ไม่เจอค่อยสร้างใหม่
            UnitMaster master = unitMasterDAO.findOrCreateByName(unitName.trim(), onlineUser.getId());
            unit.setUnitMasterId(master.getUnitMasterId());
            unit.setSequence(sequence.trim());
            unit.setUnitName(unitName.trim());
            unit.setConversionRate(conversionRate != null ? conversionRate : unit.getConversionRate());
            unit.setDescription(trimToNull(description));
            unit.setUserUpdate(onlineUser.getId());
            unit.setTimeUpdate(DateUtil.getCurrentTime());

            unitOfMeasureDAO.update(unit);

            return SUCCESS;
        } catch (Exception e) {
            log.error("productUomUpdate failed, unitId=" + unitId, e);
            return ERROR;
        }
    }

    /** ลบ unit */
    public String productUomDelete() {
        try {
            User onlineUser = getOnlineUser();
            if (onlineUser == null) {
                log.warn("productUomDelete: no online user in session");
                return ERROR;
            }
            if (productId == null || unitId == null) {
                log.warn("productUomDelete: productId/unitId required");
                return ERROR;
            }
            UnitOfMeasure unit = unitOfMeasureDAO.findById(unitId);
            if (unit == null) {
                log.warn("productUomDelete: unit not found, unitId=" + unitId);
                return ERROR;
            }
            if (!String.valueOf(productId).equals(unit.getProductId())) {
                log.warn("productUomDelete: unit not under product, unitId=" + unitId + ", productId=" + productId);
                return ERROR;
            }

            unitOfMeasureDAO.delete(unit);

            return SUCCESS;
        } catch (Exception e) {
            log.error("productUomDelete failed, unitId=" + unitId, e);
            return ERROR;
        }
    }

    /** จัดลำดับ unit ใหม่ตามที่ลากใน SortableJS (AJAX) - sequence รันใหม่ 0..n */
    public String productUomReorder() {
        try {
            User onlineUser = getOnlineUser();
            if (onlineUser == null) {
                return writeJson(false, "unauthorized");
            }
            if (productId == null) {
                return writeJson(false, "productId required");
            }

            java.sql.Timestamp now = DateUtil.getCurrentTime();
            int seq = 0;
            for (Integer uid : parseIds(orderedIds)) {
                UnitOfMeasure unit = unitOfMeasureDAO.findById(uid);
                // ข้ามตัวที่ไม่พบ หรือไม่ได้อยู่ใต้ product นี้ (กัน id แปลกปลอม)
                if (unit == null || !String.valueOf(productId).equals(unit.getProductId())) {
                    continue;
                }
                unit.setSequence(String.valueOf(seq));
                unit.setUserUpdate(onlineUser.getId());
                unit.setTimeUpdate(now);
                unitOfMeasureDAO.update(unit);
                seq++;
            }

            return writeJson(true, null);
        } catch (Exception e) {
            log.error("productUomReorder failed, productId=" + productId, e);
            return writeJson(false, "error");
        }
    }

    // ==================== Sub product ====================

    /** เพิ่ม sub product ใหม่ (ยิงจาก modal Create Sub product) */
    public String productSubSave() {
        try {
            User onlineUser = getOnlineUser();
            if (onlineUser == null) {
                log.warn("productSubSave: no online user in session");
                return ERROR;
            }
            Integer parentId = toInteger(parentProductId);
            if (parentId == null || isBlank(productNo) || isBlank(productName)) {
                log.warn("productSubSave: missing required fields, parentProductId=" + parentProductId);
                return ERROR;
            }
            Product parent = productDAO.findById(parentId);
            if (parent == null || !isEditableStockItem(parent)) {
                log.warn("productSubSave: parent not found/not consumable, parentId=" + parentId);
                return ERROR;
            }
            java.sql.Timestamp now = DateUtil.getCurrentTime();

            // sequence ต่อท้ายของเดิม - sub product เริ่มที่ 1 (ตัวแม่ parent_product_id = '0' คง sequence '0')
            // ใช้ค่า max ของ sequence ที่เป็นตัวเลข + 1 (ไม่ใช้จำนวนแถว กันซ้ำเมื่อลำดับมีช่องว่างหลังลบ sub)
            List<Product> siblings = productDAO.findByParentProductIds(
                    Collections.singletonList(String.valueOf(parentId)));
            int maxSeq = 0;
            if (siblings != null) {
                for (Product sibling : siblings) {
                    if (sibling == null || sibling.getSequence() == null) {
                        continue;
                    }
                    try {
                        maxSeq = Math.max(maxSeq, Integer.parseInt(sibling.getSequence().trim()));
                    } catch (NumberFormatException ignore) {
                        // sequence ที่ไม่ใช่ตัวเลขข้ามไป
                    }
                }
            }
            int nextSeq = maxSeq + 1;

            Product sub = new Product();
            // ไม่ต้องตั้ง productId เอง - product_id เป็น AUTO_INCREMENT แล้ว (10/08/2026)
            sub.setProductNo(productNo.trim());
            sub.setProductName(productName.trim());
            // sub product ยึด product_type เดียวกับตัวแม่
            sub.setProductType(parent.getProductType());
            sub.setParentProductId(String.valueOf(parentId));
            sub.setSequence(String.valueOf(nextSeq));
            sub.setDescription(trimToNull(description));
            sub.setActive("1");
            // ต้องตั้งค่าเสมอ - บาง environment คอลัมน์นี้เป็น NOT NULL (ไม่งั้น insert พังตรง productDAO.save())
            // ค่านี้ไม่มีความหมายกับ sub product เอง (ใช้แค่ฝั่ง product แม่ - ดู subProductActiveUpdate())
            // จึงใช้ "0" เป็นค่า default เดียวกับตอนสร้าง product แม่ใหม่ใน productSave()
            sub.setSubProductActive("0");
            sub.setUserCreate(onlineUser.getId());
            sub.setTimeCreate(now);
            sub.setUserUpdate(onlineUser.getId());
            sub.setTimeUpdate(now);

            productDAO.save(sub);

            return SUCCESS;
        } catch (Exception e) {
            log.error("productSubSave failed, parentProductId=" + parentProductId, e);
            return ERROR;
        }
    }

    /** แก้ไข sub product (ยิงจาก modal Edit Sub product) */
    public String productSubUpdate() {
        try {
            User onlineUser = getOnlineUser();
            if (onlineUser == null) {
                log.warn("productSubUpdate: no online user in session");
                return ERROR;
            }
            if (subProductId == null || isBlank(parentProductId) || isBlank(productNo) || isBlank(productName)) {
                log.warn("productSubUpdate: missing required fields, subProductId=" + subProductId);
                return ERROR;
            }
            Product sub = productDAO.findById(subProductId);
            if (sub == null) {
                log.warn("productSubUpdate: sub not found, subProductId=" + subProductId);
                return ERROR;
            }
            // ownership: ต้องเป็นลูกของ parent ที่ส่งมา
            if (!parentProductId.trim().equals(sub.getParentProductId())) {
                log.warn("productSubUpdate: sub not under parent, subProductId=" + subProductId
                        + ", parentProductId=" + parentProductId);
                return ERROR;
            }

            sub.setProductNo(productNo.trim());
            sub.setProductName(productName.trim());
            sub.setDescription(trimToNull(description));
            sub.setUserUpdate(onlineUser.getId());
            sub.setTimeUpdate(DateUtil.getCurrentTime());

            productDAO.update(sub);

            return SUCCESS;
        } catch (Exception e) {
            log.error("productSubUpdate failed, subProductId=" + subProductId, e);
            return ERROR;
        }
    }

    /** ลบ sub product */
    public String productSubDelete() {
        try {
            User onlineUser = getOnlineUser();
            if (onlineUser == null) {
                log.warn("productSubDelete: no online user in session");
                return ERROR;
            }
            if (subProductId == null || isBlank(parentProductId)) {
                log.warn("productSubDelete: subProductId/parentProductId required");
                return ERROR;
            }
            Product sub = productDAO.findById(subProductId);
            if (sub == null) {
                log.warn("productSubDelete: sub not found, subProductId=" + subProductId);
                return ERROR;
            }
            if (!parentProductId.trim().equals(sub.getParentProductId())) {
                log.warn("productSubDelete: sub not under parent, subProductId=" + subProductId);
                return ERROR;
            }

            productDAO.delete(sub);

            return SUCCESS;
        } catch (Exception e) {
            log.error("productSubDelete failed, subProductId=" + subProductId, e);
            return ERROR;
        }
    }

    /** จัดลำดับ sub product ใหม่ตามที่ลากใน SortableJS (AJAX) - sequence รันใหม่ 1..n */
    public String productSubReorder() {
        try {
            User onlineUser = getOnlineUser();
            if (onlineUser == null) {
                return writeJson(false, "unauthorized");
            }
            if (isBlank(parentProductId)) {
                return writeJson(false, "parentProductId required");
            }

            String parentKey = parentProductId.trim();
            java.sql.Timestamp now = DateUtil.getCurrentTime();
            // sub product เริ่มที่ 1 (ต่างจาก unit_of_measure ที่ยังเริ่มที่ 0)
            int seq = 1;
            for (Integer sid : parseIds(orderedIds)) {
                Product sub = productDAO.findById(sid);
                // ข้ามตัวที่ไม่พบ หรือไม่ได้เป็นลูกของ parent นี้
                if (sub == null || !parentKey.equals(sub.getParentProductId())) {
                    continue;
                }
                sub.setSequence(String.valueOf(seq));
                sub.setUserUpdate(onlineUser.getId());
                sub.setTimeUpdate(now);
                productDAO.update(sub);
                seq++;
            }

            return writeJson(true, null);
        } catch (Exception e) {
            log.error("productSubReorder failed, parentProductId=" + parentProductId, e);
            return writeJson(false, "error");
        }
    }

    // ---------- helpers (CRUD/reorder) ----------

    /** แปลง csv ("3,1,2") เป็น List<Integer> โดยข้ามค่าที่ไม่ใช่ตัวเลข */
    private List<Integer> parseIds(String csv) {
        List<Integer> ids = new ArrayList<Integer>();
        if (csv == null) {
            return ids;
        }
        for (String part : csv.split(",")) {
            Integer id = toInteger(part);
            if (id != null) {
                ids.add(id);
            }
        }
        return ids;
    }

    private Integer toInteger(String value) {
        if (value == null) {
            return null;
        }
        try {
            return Integer.valueOf(value.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /** เขียน JSON ตอบกลับ AJAX แล้วคืน NONE (ไม่ render result) */
    private String writeJson(boolean success, String message) {
        return writeJson(success, message, null);
    }

    /** overload เพิ่ม imagePath (ใช้ตอน productUpdate อัปโหลดรูปใหม่ - ฝั่ง JS เอาไปอัปเดต preview โดยไม่ reload หน้า) */
    private String writeJson(boolean success, String message, String imagePath) {
        try {
            response.setContentType("application/json;charset=UTF-8");
            StringBuilder sb = new StringBuilder();
            sb.append("{\"success\":").append(success);
            if (message != null) {
                sb.append(",\"message\":\"").append(message.replace("\\", "\\\\").replace("\"", "\\\"")).append("\"");
            }
            if (imagePath != null) {
                sb.append(",\"imagePath\":\"").append(imagePath.replace("\\", "\\\\").replace("\"", "\\\"")).append("\"");
            }
            sb.append("}");
            response.getWriter().write(sb.toString());
            response.getWriter().flush();
        } catch (Exception e) {
            log.error("writeJson failed", e);
        }
        return NONE;
    }

    /** เรียง product ตาม sequence แบบตัวเลข (sequence เป็น varchar - ค่าที่ไม่ใช่ตัวเลขถูกดันไปท้าย) */
    private void sortBySequence(List<Product> list) {
        if (list == null || list.size() < 2) {
            return;
        }
        Collections.sort(list, new java.util.Comparator<Product>() {
            @Override
            public int compare(Product a, Product b) {
                return Integer.compare(seqValue(a), seqValue(b));
            }
        });
    }

    private int seqValue(Product p) {
        if (p == null || p.getSequence() == null) {
            return Integer.MAX_VALUE;
        }
        try {
            return Integer.parseInt(p.getSequence().trim());
        } catch (NumberFormatException e) {
            return Integer.MAX_VALUE;
        }
    }

    /**
     * true เมื่อ product เป็น item ระดับบนสุด (parent_product_id = '0' ไม่ใช่ sub-product)
     * และ product_type อยู่ในกลุ่มที่จัดการในหน้า stock (1/2/3)
     * ใช้กันการยิง id ของ sub-product หรือ product ประเภทอื่นเข้ามาที่หน้า edit/balance
     */
    private boolean isEditableStockItem(Product p) {
        return p != null
                && p.getProductType() != null
                && STOCK_ITEM_TYPES.contains(p.getProductType().trim())
                && "0".equals(p.getParentProductId());
    }

    /**
     * ข้อมูลการ์ด Assets ในหน้าแก้ไข Product ประเภท 4 (ตัวแม่ + sub product เป็น "รุ่น" ของ Asset)
     *  - assetsEnabled      : มีสิทธิ์ assetlist.view หรือไม่ (ไม่มี = ไม่แสดงการ์ด และไม่ส่งข้อมูล Asset มาที่หน้านี้เลย)
     *  - assetTargets       : รุ่นที่ผูกได้ (ตัวแม่ก่อน ตามด้วย sub product ตาม sequence)
     *  - linkedAssets       : Asset ที่ผูกกับตัวแม่หรือ sub ใดๆ ของ Product นี้
     *  - unlinkedAssets     : Asset ที่ยังไม่มีรุ่น ใช้เป็นตัวเลือกใน Link Assets
     * ทุก list ไม่เป็น null เพื่อกัน NPE ฝั่ง JSP
     */
    @SuppressWarnings("unchecked")
    private void putAssetAttributes(Product product, List<Product> subProducts) {
        try {
            javax.servlet.http.HttpSession session = request.getSession(false);
            java.util.Set<String> authority = (session == null) ? null : (java.util.Set<String>) session.getAttribute("userAuthority");
            boolean enabled = authority != null && authority.contains("assetlist.view");
            request.setAttribute("assetsEnabled", Boolean.valueOf(enabled));
            if (!enabled) {
                return;
            }

            List<Map<String, Object>> targets = new ArrayList<Map<String, Object>>();
            Map<Integer, String> modelNames = new HashMap<Integer, String>();
            List<Integer> familyIds = new ArrayList<Integer>();
            Map<String, Object> parentTarget = new HashMap<String, Object>();
            parentTarget.put("id", product.getProductId());
            parentTarget.put("name", product.getProductName());
            parentTarget.put("isParent", Boolean.TRUE);
            targets.add(parentTarget);
            modelNames.put(product.getProductId(), product.getProductName());
            familyIds.add(product.getProductId());
            if (subProducts != null) {
                for (Product sub : subProducts) {
                    if (sub == null || sub.getProductId() == null) {
                        continue;
                    }
                    Map<String, Object> t = new HashMap<String, Object>();
                    t.put("id", sub.getProductId());
                    t.put("name", sub.getProductName());
                    t.put("isParent", Boolean.FALSE);
                    targets.add(t);
                    modelNames.put(sub.getProductId(), sub.getProductName());
                    familyIds.add(sub.getProductId());
                }
            }

            // ที่อยู่เป็นเส้นทางเต็ม (คลัง › ตู้ › ชั้น) สร้างจาก warehouse ทั้งหมดครั้งเดียว
            Map<Long, Warehouse> warehouseById = new HashMap<Long, Warehouse>();
            List<Warehouse> warehouses = warehouseDAO.findAll();
            if (warehouses != null) {
                for (Warehouse w : warehouses) {
                    if (w != null && w.getWarehouseId() != null) {
                        warehouseById.put(w.getWarehouseId(), w);
                    }
                }
            }

            List<Map<String, Object>> linked = new ArrayList<Map<String, Object>>();
            List<Asset> linkedRows = assetDAO.findByProductIds(familyIds);
            if (linkedRows != null) {
                for (Asset a : linkedRows) {
                    linked.add(assetRow(a, modelNames, warehouseById));
                }
            }
            List<Map<String, Object>> unlinked = new ArrayList<Map<String, Object>>();
            List<Asset> unlinkedRows = assetDAO.findUnlinked();
            if (unlinkedRows != null) {
                for (Asset a : unlinkedRows) {
                    unlinked.add(assetRow(a, modelNames, warehouseById));
                }
            }

            request.setAttribute("assetTargets", targets);
            request.setAttribute("linkedAssets", linked);
            request.setAttribute("unlinkedAssets", unlinked);
        } catch (Exception e) {
            // การ์ด Assets พังต้องไม่ทำให้หน้าแก้ไข Product ทั้งหน้าพัง
            log.error("putAssetAttributes failed, productId=" + product.getProductId(), e);
            request.setAttribute("assetsEnabled", Boolean.FALSE);
        }
    }

    /** 1 แถวของตาราง Asset ในหน้าแก้ไข Product */
    private Map<String, Object> assetRow(Asset a, Map<Integer, String> modelNames, Map<Long, Warehouse> warehouseById) {
        Map<String, Object> row = new HashMap<String, Object>();
        row.put("assetId", a.getAssetId());
        row.put("itemNo", a.getItemNo() == null ? "" : a.getItemNo());
        row.put("name", a.getName() == null ? "" : a.getName());
        row.put("serialNo", a.getSerialNo() == null ? "" : a.getSerialNo());
        row.put("productId", a.getProductId());
        String model = (a.getProductId() == null) ? "" : modelNames.get(a.getProductId());
        row.put("model", model == null ? "" : model);
        row.put("status", a.getStatus() == null ? "" : a.getStatus());
        row.put("statusLabel", a.getStatusLabel());
        row.put("statusColor", a.getStatusColor());
        StringBuilder path = new StringBuilder();
        Long current = a.getWarehouseId();
        // จำกัดความลึกกันข้อมูลวนลูป
        for (int depth = 0; depth < 12 && current != null && current.longValue() > 0L; depth++) {
            Warehouse w = warehouseById.get(current);
            if (w == null) {
                break;
            }
            String wName = (w.getWarehouseName() == null) ? "" : w.getWarehouseName();
            if (path.length() == 0) {
                path.append(wName);
            } else {
                path.insert(0, wName + " › ");
            }
            current = w.getParent();
        }
        row.put("location", path.length() == 0 ? "ยังไม่ระบุที่เก็บ" : path.toString());
        return row;
    }

    /**
     * true เมื่อ product เป็น Equipment (product_type = '1')
     * ใช้เช็คก่อนโชว์/บันทึกส่วนที่เฉพาะ Equipment เท่านั้น เช่นผูกเครื่องจริง (equipment table)
     * เข้ากับ sub product - Equipment มี sub product ได้เหมือน type อื่น (กลับมาใช้อีกครั้ง 25/08/2026)
     */
    private boolean isEquipmentProduct(Product p) {
        return p != null
                && p.getProductType() != null
                && "1".equals(p.getProductType().trim());
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    /** คืน null ถ้าค่าว่าง เพื่อไม่ให้เก็บ empty string ลง DB (ฟิลด์ที่ไม่บังคับ) */
    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    private User getOnlineUser() {
        // getSession(false) กัน NPE และกันการสร้าง session ใหม่โดยไม่ตั้งใจ
        if (request == null || request.getSession(false) == null) {
            return null;
        }
        return (User) request.getSession(false).getAttribute("onlineUser");
    }
}