package com.cubesofttech.action;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.log4j.Logger;
import org.apache.struts2.ServletActionContext;
import org.springframework.beans.factory.annotation.Autowired;

import com.cubesofttech.dao.AssetDAO;
import com.cubesofttech.dao.EquipmentDAO;
import com.cubesofttech.dao.WarehouseDAO;
import com.cubesofttech.model.Asset;
import com.cubesofttech.model.Equipment;
import com.cubesofttech.model.User;
import com.cubesofttech.model.Warehouse;
import com.cubesofttech.util.DateUtil;
import com.cubesofttech.util.QrLinkUtil;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.opensymphony.xwork2.ActionSupport;

public class WarehouseAction extends ActionSupport {
	@Autowired
	private WarehouseDAO warehouseDAO;
	@Autowired
	private EquipmentDAO equipmentDAO;
	@Autowired
	private AssetDAO assetDAO;

	private static final long serialVersionUID = 1L;
	HttpServletRequest request = ServletActionContext.getRequest();
	HttpServletResponse response = ServletActionContext.getResponse();
	private static final Logger log = Logger.getLogger(WarehouseAction.class);

	private String warehouseName;
	private String warehouseDescription;
	private Long parentId;
	private Long warehouseId;

	public Long setWarehouseId(Long warehouseId) {
		return this.warehouseId = warehouseId;
	}

	public Long setParentId(Long parentId) {
		return this.parentId = parentId;
	}

	public void setWarehouseName(String warehouseName) {
		this.warehouseName = warehouseName;
	}

	public void setWarehouseDescription(String warehouseDescription) {
		this.warehouseDescription = warehouseDescription;
	}

	public String list() {
		try {
			
			User user = (User) request.getSession().getAttribute("user");

			if (user == null) {
				log.error("User session is null. Session timeout or user not logged in.");

				response.setContentType("application/json;charset=UTF-8");
				response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);

				Map<String, Object> error = new HashMap<>();
				error.put("message", "Session timeout,  Please login again.");

				new ObjectMapper().writeValue(response.getWriter(), error);
				return ERROR;
			}
			
			List<Warehouse> warehouses = warehouseDAO.findAll();
			request.setAttribute("warehouseList", warehouses);
			// ปุ่ม Generate QR ของแต่ละที่เก็บ: โดเมนของลิงก์ใน QR (qr.base.url) + ตั้งค่าไว้แล้วหรือยัง
			request.setAttribute("qrBaseUrl", QrLinkUtil.baseUrl(request));
			request.setAttribute("qrLinkConfigured", QrLinkUtil.isConfigured());
			log.info("Retrieved " + warehouses.size() + " warehouses.");
			return SUCCESS;
		} catch (Exception e) {
			log.error("Error occurred while retrieving warehouses: " + e.getMessage(), e);
			e.printStackTrace();
			return ERROR;
		}
	}

	public String save() throws Exception {
		try {

			User user = (User) request.getSession().getAttribute("user");

			if (user == null) {
				log.error("User session is null. Session timeout or user not logged in.");

				response.setContentType("application/json;charset=UTF-8");
				response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);

				Map<String, Object> error = new HashMap<>();
				error.put("message", "Session timeout,  Please login again.");

				new ObjectMapper().writeValue(response.getWriter(), error);
				return ERROR;
			}

			if (warehouseName == null || warehouseName.isEmpty()) {
				log.error("Warehouse name is null or empty.");

				response.setContentType("application/json;charset=UTF-8");
				response.setStatus(HttpServletResponse.SC_BAD_REQUEST);

				Map<String, Object> error = new HashMap<>();
				error.put("message", "Warehouse name is required.");

				new ObjectMapper().writeValue(response.getWriter(), error);

				return ERROR;
			}

			Warehouse warehouse = new Warehouse();
			warehouse.setWarehouseName(warehouseName);
			warehouse.setDescription(warehouseDescription);
			warehouse.setParent(parentId == null || parentId == 0 ? 0 : parentId);
			warehouse.setUserCreate(user.getId());
			warehouse.setTimeCreate(DateUtil.getCurrentTime());

			warehouseDAO.save(warehouse);

			log.info("Warehouse saved successfully with ID: " + warehouse.getWarehouseId());

			response.setContentType("application/json;charset=UTF-8");
			response.setStatus(HttpServletResponse.SC_CREATED);

			Map<String, Object> result = new HashMap<>();
			result.put("id", warehouse.getWarehouseId());
			result.put("name", warehouse.getWarehouseName());
			result.put("description", warehouse.getDescription());
			result.put("parentId", warehouse.getParent());

			new ObjectMapper().writeValue(response.getWriter(), result);

			return NONE;
		} catch (Exception e) {
			log.error("Error occurred while saving warehouse: " + e.getMessage(), e);

			response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
			response.setContentType("application/json;charset=UTF-8");

			Map<String, Object> error = new HashMap<>();
			error.put("message", "Internal Server Error");

			new ObjectMapper().writeValue(response.getWriter(), error);

			return NONE;
		}
	}

	public String update() throws Exception {

		try {

			User user = (User) request.getSession().getAttribute("user");
			response.setContentType("application/json;charset=UTF-8");

			if (user == null) {
				log.error("User session is null. Session timeout or user not logged in.");

				response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
				Map<String, Object> error = new HashMap<>();
				error.put("message", "Session timeout, Please login again.");

				new ObjectMapper().writeValue(response.getWriter(), error);
				return ERROR;
			}

			if (warehouseId == null || warehouseId <= 0) {
				log.error("Warehouse id is null or invalid.");

				response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
				Map<String, Object> error = new HashMap<>();
				error.put("message", "Warehouse id is required.");

				new ObjectMapper().writeValue(response.getWriter(), error);
				return ERROR;
			}

			if (warehouseName == null || warehouseName.isEmpty()) {
				log.error("Warehouse name is null or empty.");

				response.setStatus(HttpServletResponse.SC_BAD_REQUEST);

				Map<String, Object> error = new HashMap<>();
				error.put("message", "Warehouse name is required.");

				new ObjectMapper().writeValue(response.getWriter(), error);

				return ERROR;
			}

			Warehouse warehouse = warehouseDAO.findById(warehouseId);

			if (warehouse == null) {
				log.error("Warehouse not found for id: " + warehouseId);
				response.setStatus(HttpServletResponse.SC_NOT_FOUND);

				Map<String, Object> error = new HashMap<>();
				error.put("message", "Warehouse not found.");

				new ObjectMapper().writeValue(response.getWriter(), error);
				return ERROR;
			}

			warehouse.setWarehouseName(warehouseName);
			warehouse.setDescription(warehouseDescription);
			warehouse.setUserUpdate(user.getId());
			warehouse.setTimeUpdate(DateUtil.getCurrentTime());

			warehouseDAO.update(warehouse);

			log.info("Warehouse updated successfully with ID: " + warehouse.getWarehouseId());

			Map<String, Object> result = new HashMap<>();
			result.put("id", warehouse.getWarehouseId());
			result.put("parentId", warehouse.getParent());
			result.put("name", warehouse.getWarehouseName());
			result.put("description", warehouse.getDescription());

			response.setStatus(HttpServletResponse.SC_OK);
			new ObjectMapper().writeValue(response.getWriter(), result);

			return NONE;

		} catch (Exception e) {
			log.error("Error occurred while updating warehouse: " + e.getMessage(), e);

			response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
			response.setContentType("application/json;charset=UTF-8");

			Map<String, Object> error = new HashMap<>();
			error.put("message", "Internal Server Error");

			new ObjectMapper().writeValue(response.getWriter(), error);

			return NONE;
		}

	}

	public String delete() throws Exception {
		try {
			User user = (User) request.getSession().getAttribute("user");
			response.setContentType("application/json;charset=UTF-8");

			if (user == null) {
				response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
				Map<String, Object> error = new HashMap<>();
				error.put("message", "Session timeout, Please login again.");

				new ObjectMapper().writeValue(response.getWriter(), error);
				return ERROR;
			}

			Long warehouseId = Long.parseLong(request.getParameter("id"));

			if (warehouseId == null || warehouseId <= 0) {
				response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
				Map<String, Object> error = new HashMap<>();
				error.put("message", "Warehouse id is required.");

				new ObjectMapper().writeValue(response.getWriter(), error);
				return ERROR;
			}

			Warehouse warehouse = warehouseDAO.findById(warehouseId);

			if (warehouse == null) {
				response.setStatus(HttpServletResponse.SC_NOT_FOUND);

				Map<String, Object> error = new HashMap<>();
				error.put("message", "Warehouse not found.");

				new ObjectMapper().writeValue(response.getWriter(), error);
				return ERROR;
			}

			// รวมคลังลูกทุกชั้น (ลูก หลาน เหลน ...) ที่จะถูกลบตามไปด้วย เรียงจากชั้นบนลงล่าง
			List<Warehouse> descendants = collectDescendants(warehouseId);

			// กันลบคลังที่ยังมีของอยู่ (คลังนี้ + คลังลูกทุกชั้นที่จะถูกลบตามไปด้วย)
			// ไม่งั้น equipment.warehouse_id / asset.warehouse_id จะค้างเป็นเลขคลังที่ไม่มีแล้ว (โผล่เป็น "คลัง #N (ไม่พบในระบบ)")
			List<Long> idsToDelete = new ArrayList<Long>();
			idsToDelete.add(warehouseId);
			for (Warehouse child : descendants) {
				idsToDelete.add(child.getWarehouseId());
			}

			// เครื่องเลิกใช้ (S, Z, L) ไม่นับ เพราะไม่ถูกนับเป็นของในคลังอยู่แล้ว
			List<Equipment> equipmentInWarehouse = equipmentDAO.findByWarehouseIds(idsToDelete);
			int equipmentCount = 0;
			if (equipmentInWarehouse != null) {
				for (Equipment eq : equipmentInWarehouse) {
					if (eq == null) {
						continue;
					}
					String eqStatus = (eq.getStatus() != null) ? eq.getStatus().trim() : null;
					if (eqStatus != null && EquipmentDAO.RETIRED_STATUSES.contains(eqStatus)) {
						continue;
					}
					equipmentCount++;
				}
			}

			// Asset นับทุกชิ้นที่ผูกกับคลังเหล่านี้ (Asset ไม่มีสถานะเลิกใช้ที่หลุดจากคลัง)
			List<Asset> assetsInWarehouse = assetDAO.findByWarehouseIds(idsToDelete);
			int assetCount = 0;
			if (assetsInWarehouse != null) {
				for (Asset a : assetsInWarehouse) {
					if (a != null) {
						assetCount++;
					}
				}
			}

			if (equipmentCount > 0 || assetCount > 0) {
				log.warn("Cannot delete warehouse " + warehouseId + ": still has " + equipmentCount
						+ " equipment, " + assetCount + " asset");
				response.setStatus(HttpServletResponse.SC_CONFLICT);
				StringBuilder what = new StringBuilder();
				if (equipmentCount > 0) {
					what.append(equipmentCount).append(" เครื่อง (Equipment)");
				}
				if (assetCount > 0) {
					if (what.length() > 0) {
						what.append(" และ ");
					}
					what.append(assetCount).append(" ชิ้น (Asset)");
				}
				Map<String, Object> error = new HashMap<>();
				error.put("message", "ลบไม่ได้ เพราะยังมี " + what
						+ " อยู่ในที่เก็บนี้ (รวมที่เก็บย่อย) กรุณาย้ายออกก่อน");

				new ObjectMapper().writeValue(response.getWriter(), error);
				return NONE;
			}

			// ลบจากชั้นล่างสุดขึ้นมา (กลับลำดับของรายการที่รวบรวมจากบนลงล่าง) แล้วลบคลังที่เลือกเป็นตัวสุดท้าย
			for (int i = descendants.size() - 1; i >= 0; i--) {
				warehouseDAO.delete(descendants.get(i));
			}

			warehouseDAO.delete(warehouse);

			response.setStatus(HttpServletResponse.SC_OK);
			Map<String, Object> result = new HashMap<>();
			result.put("message", "Warehouse deleted successfully.");
			new ObjectMapper().writeValue(response.getWriter(), result);

			return NONE;

		} catch (Exception e) {
			e.printStackTrace();
			response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
			response.setContentType("application/json;charset=UTF-8");

			Map<String, Object> error = new HashMap<>();
			error.put("message", "Internal Server Error");

			new ObjectMapper().writeValue(response.getWriter(), error);

			return NONE;
		}
	}

	/**
	 * รวมคลังลูกทุกชั้นของคลังที่ระบุ (ไม่รวมตัวมันเอง) เรียงจากชั้นบนลงล่าง
	 * ใช้ visited กันวนไม่รู้จบ ถ้าข้อมูล parent ในฐานข้อมูลเพี้ยนเป็นวงกลม
	 */
	private List<Warehouse> collectDescendants(Long rootId) throws Exception {
		List<Warehouse> result = new ArrayList<Warehouse>();
		Set<Long> visited = new HashSet<Long>();
		visited.add(rootId);
		List<Long> queue = new ArrayList<Long>();
		queue.add(rootId);
		int index = 0;
		while (index < queue.size()) {
			Long parent = queue.get(index++);
			List<Warehouse> children = warehouseDAO.findByParentId(parent);
			if (children == null) {
				continue;
			}
			for (Warehouse child : children) {
				if (child == null || child.getWarehouseId() == null || !visited.add(child.getWarehouseId())) {
					continue;
				}
				result.add(child);
				queue.add(child.getWarehouseId());
			}
		}
		return result;
	}

}
