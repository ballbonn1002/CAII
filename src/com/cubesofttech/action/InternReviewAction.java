package com.cubesofttech.action;

import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import javax.imageio.ImageIO;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import org.apache.log4j.Logger;
import org.apache.struts2.ServletActionContext;
import org.springframework.beans.factory.annotation.Autowired;

import com.cubesofttech.model.InternReview;
import com.cubesofttech.model.User;
import com.cubesofttech.service.InternReviewService;
import com.opensymphony.xwork2.ActionSupport;

public class InternReviewAction extends ActionSupport {

	private static final long serialVersionUID = 1L;
	private static final Logger log = Logger.getLogger(InternReviewAction.class);
	private static final List<String> ALLOWED_IMAGE_EXTENSIONS = Arrays.asList(".png", ".jpg", ".jpeg");
	HttpServletRequest request = ServletActionContext.getRequest();
	HttpServletResponse response = ServletActionContext.getResponse();
	HttpSession session = request.getSession();

	private Long id;
	private String formattedPublicDate;
	private InternReview internReview;
	private List<Map<String,Object>> userList;
	private List<Map<String,Object>> positionList;
	private List<InternReview> internReviewList;

	private File fileUpload;
	private String fileUploadFileName;
	private String fileUploadContentType;
	private String avatar_remove;

	@Autowired
	private InternReviewService internReviewService;

	public String internReviewPage() {
		try {
			User user = (User) session.getAttribute("user");

			if (user == null) {
				log.error("User not logged in");
				return LOGIN;
			}
			internReviewList = internReviewService.getAllInternReviews();
			request.setAttribute("internReviewList", internReviewList);
			return SUCCESS;
			
		} catch (Exception e) {
			log.error("Error in internReviewPage: " + e.getMessage(), e);
			return ERROR;
		}
	}
	
	public String internReviewForm() {
		try {
			User user = (User) session.getAttribute("user");
			if (user == null) {
				log.error("User not logged in");
				return LOGIN;
			}
			if(request.getParameter("id") != null && !request.getParameter("id").isEmpty()) {
				internReview = internReviewService.findById(request.getParameter("id"));
				if (internReview == null) {
					return ERROR;
				}
				if (internReview.getPublicDate() != null) {
					formattedPublicDate = new SimpleDateFormat("yyyy-MM-dd", Locale.ENGLISH).format(internReview.getPublicDate());
				}
			}
			loadLookups();
			return SUCCESS;
		} catch (Exception e) {
			log.error("Error in internReviewPage: " + e.getMessage(), e);
			return ERROR;
		}
	}
	
	public String updateInternReview() {
		try {
			User user = (User) session.getAttribute("user");
			if (user == null) {
				log.error("User not logged in");
				return LOGIN;
			}
			if (internReview == null) {
				log.error("saveInternReview: no form data");
				return ERROR;
			}
			String validationError = validateForm();
			if (validationError != null) {
				log.warn("saveInternReview: " + validationError);
				addActionError(validationError);
				loadLookups();
				return INPUT;
			}

			internReview.setPublicDate(java.sql.Date.valueOf(formattedPublicDate.trim()));
			internReview.setActive(toActiveFlag(internReview.getActive()));

			internReviewService.saveInternReview(internReview, fileUpload, fileUploadFileName,
					"true".equalsIgnoreCase(avatar_remove), user.getId(), request.getServletContext().getRealPath("/"));
            return SUCCESS;
        } catch (Exception e) {
            log.error("Error saving review: " + e.getMessage(), e);
            return ERROR;
        }
	}
	
	public String updateActiveStatus() {
		boolean updated = false;
		try {
			User user = (User) session.getAttribute("user");
			if (user == null) {
				log.error("User not logged in");
			} else {
				String id = request.getParameter("id");
				String active = request.getParameter("active");
				updated = internReviewService.updateInternReviewActive(id, active);
			}
		} catch (Exception e) {
			log.error("Error in updateActiveStatus: " + e.getMessage(), e);
		}
		try {
			response.setContentType("application/json; charset=UTF-8");
			PrintWriter out = response.getWriter();
			out.print("{\"success\": " + updated + "}");
			out.flush();
		} catch (IOException e) {
			log.error("Error writing updateActiveStatus response: " + e.getMessage(), e);
		}
		return NONE;
	}
	
	public String deleteInternReview() {
		try {
			User user = (User) session.getAttribute("user");
			if (user == null) {
				log.error("User not logged in");
				return LOGIN;
			}
			
			internReviewService.deleteInternReview(request.getParameter("id"),
					request.getServletContext().getRealPath("/"));
			return SUCCESS;
		} catch (Exception e) {
			log.error("Error in deleteInternReview: " + e.getMessage(), e);
			return ERROR;
		}
	}

	private void loadLookups() throws Exception {
		userList = internReviewService.getUserList(selectedUserId());
		positionList = internReviewService.getPositionList();
	}

	private String selectedUserId() {
		return internReview == null || internReview.getUser() == null ? null : internReview.getUser().getId();
	}

	private String validateForm() {
		if (internReview.getUser() == null || isBlank(internReview.getUser().getId())) {
			return "Please select intern name.";
		}
		if (isBlank(internReview.getDisplayName())) {
			return "Please enter display name.";
		}
		if (internReview.getPosition() == null || isBlank(internReview.getPosition().getPositionId())) {
			return "Please select position.";
		}
		if (!isValidDate(formattedPublicDate)) {
			return "Please select a valid public date.";
		}
		if (isBlank(internReview.getReview())) {
			return "Please enter review.";
		}
		if (fileUpload != null && !isAllowedImage()) {
			return "Allowed file types: png, jpg, jpeg.";
		}
		return null;
	}

	private boolean isValidDate(String value) {
		if (isBlank(value)) {
			return false;
		}
		try {
			java.sql.Date.valueOf(value.trim());
			return true;
		} catch (IllegalArgumentException e) {
			return false;
		}
	}

	private boolean isBlank(String value) {
		return value == null || value.trim().isEmpty();
	}

	private String toActiveFlag(String value) {
		return "on".equalsIgnoreCase(value) || "1".equals(value) || "true".equalsIgnoreCase(value) ? "1" : "0";
	}

	private boolean isAllowedImage() {
		if (fileUploadFileName == null || fileUploadContentType == null
				|| !fileUploadContentType.toLowerCase(Locale.ENGLISH).startsWith("image/")) {
			return false;
		}
		String name = fileUploadFileName.toLowerCase(Locale.ENGLISH);
		int dot = name.lastIndexOf('.');
		if (dot < 0 || !ALLOWED_IMAGE_EXTENSIONS.contains(name.substring(dot))) {
			return false;
		}
		try {
			return ImageIO.read(fileUpload) != null;
		} catch (IOException e) {
			return false;
		}
	}

	public File getFileUpload() {
		return fileUpload;
	}

	public void setFileUpload(File fileUpload) {
		this.fileUpload = fileUpload;
	}

	public String getFileUploadFileName() {
		return fileUploadFileName;
	}

	public void setFileUploadFileName(String fileUploadFileName) {
		this.fileUploadFileName = fileUploadFileName;
	}

	public String getFileUploadContentType() {
		return fileUploadContentType;
	}

	public void setFileUploadContentType(String fileUploadContentType) {
		this.fileUploadContentType = fileUploadContentType;
	}

	public String getAvatar_remove() {
		return avatar_remove;
	}

	public void setAvatar_remove(String avatar_remove) {
		this.avatar_remove = avatar_remove;
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}
	
	public String getFormattedPublicDate() {
		return formattedPublicDate;
	}

	public void setFormattedPublicDate(String formattedPublicDate) {
		this.formattedPublicDate = formattedPublicDate;
	}

	public InternReview getInternReview() {
		return internReview;
	}

	public void setInternReview(InternReview internReview) {
		this.internReview = internReview;
	}

	public List<Map<String, Object>> getUserList() {
		if (userList == null) {
			try {
				userList = internReviewService.getUserList(selectedUserId());
			} catch (Exception e) {
				log.error("Error loading userList: " + e.getMessage(), e);
			}
		}
		return userList;
	}

	public void setUserList(List<Map<String, Object>> userList) {
		this.userList = userList;
	}

	public List<Map<String, Object>> getPositionList() {
		if (positionList == null) {
			try {
				positionList = internReviewService.getPositionList();
			} catch (Exception e) {
				log.error("Error loading positionList: " + e.getMessage(), e);
			}
		}
		return positionList;
	}

	public void setPositionList(List<Map<String, Object>> positionList) {
		this.positionList = positionList;
	}

	public List<InternReview> getInternReviewList() {
		return internReviewList;
	}

	public void setInternReviewList(List<InternReview> internReviewList) {
		this.internReviewList = internReviewList;
	}
}
