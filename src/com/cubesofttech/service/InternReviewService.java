package com.cubesofttech.service;

import java.io.File;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.cubesofttech.dao.InternReviewDAO;
import com.cubesofttech.dao.PositionDAO;
import com.cubesofttech.dao.UserDAO;
import com.cubesofttech.model.FileUpload;
import com.cubesofttech.model.InternReview;
import com.cubesofttech.model.Position;
import com.cubesofttech.model.User;
import com.cubesofttech.util.DateUtil;

@Service
@Transactional
public class InternReviewService {

	public static final String FILE_PAGE = "intern_review";

	@Autowired
	private InternReviewDAO internReviewDAO;

	@Autowired
	private FileAttachmentService fileAttachmentService;

	@Autowired
	private UserDAO userDAO;

	@Autowired
	private PositionDAO positionDAO;

	@Transactional(readOnly = true)
	public List<InternReview> getAllInternReviews() throws Exception {
		return internReviewDAO.getAllInternReviews();
	}

	@Transactional(readOnly = true)
	public InternReview findById(String id) throws Exception {
		return internReviewDAO.findById(id);
	}

	public boolean updateInternReviewActive(String id, String active) throws Exception {
		InternReview review = findById(id);
		if (review == null || isBlank(active)) {
			return false;
		}
		review.setActive("true".equalsIgnoreCase(active) ? "1" : "0");
		internReviewDAO.update(review);
		return true;
	}

	public void saveInternReview(InternReview form, File image, String imageName,
			boolean removeImage, String userId, String realPath) throws Exception {
		String now = DateUtil.getCurrentTime().toString();
		InternReview review = isNew(form) ? createReview(userId, now) : findExisting(form.getInternReviewId());

		copyEditableFields(form, review);
		review.setUser(resolveUser(form.getUser()));
		review.setPosition(resolvePosition(form.getPosition()));
		review.setUserUpdate(userId);
		review.setTimeUpdate(now);
		internReviewDAO.save(review);

		if (removeImage) {
			removeImage(review, realPath);
		} else if (image != null) {
			replaceImage(review, image, imageName, userId, realPath);
		}
	}

	private void removeImage(InternReview review, String realPath) throws Exception {
		String oldFileId = review.getFileId();
		if (isBlank(oldFileId)) {
			return;
		}
		review.setFileId(null);
		review.setFileUpload(null);
		internReviewDAO.update(review);
		fileAttachmentService.deleteByIds(Collections.singletonList(oldFileId), realPath);
	}

	public void deleteInternReview(String id, String realPath) throws Exception {
		InternReview review = findById(id);
		if (review == null) {
			return;
		}
		String fileId = review.getFileId();
		internReviewDAO.delete(review);
		if (!isBlank(fileId)) {
			fileAttachmentService.deleteByIds(Collections.singletonList(fileId), realPath);
		}
	}

	@Transactional(readOnly = true)
	public List<Map<String,Object>> getUserList(String selectedUserId) throws Exception {
		return userDAO.findInterns(selectedUserId);
	}

	@Transactional(readOnly = true)
	public List<Map<String,Object>> getPositionList() throws Exception {
		return positionDAO.sequense();
	}

	private boolean isNew(InternReview form) {
		return form.getInternReviewId() == null || form.getInternReviewId() == 0;
	}

	private InternReview createReview(String userId, String now) throws Exception {
		InternReview review = new InternReview();
		review.setInternReviewId(internReviewDAO.getMaxId() + 1);
		review.setUserCreate(userId);
		review.setTimeCreate(now);
		return review;
	}

	private InternReview findExisting(Integer id) throws Exception {
		InternReview review = internReviewDAO.findById(String.valueOf(id));
		if (review == null) {
			throw new IllegalArgumentException("Intern review not found: " + id);
		}
		return review;
	}

	private void copyEditableFields(InternReview from, InternReview to) {
		to.setDisplayName(from.getDisplayName());
		to.setUniversity(from.getUniversity());
		to.setMajor(from.getMajor());
		to.setReview(from.getReview());
		to.setPublicDate(from.getPublicDate());
		to.setActive(from.getActive());
	}

	private User resolveUser(User selected) throws Exception {
		if (selected == null || isBlank(selected.getId())) {
			return null;
		}
		User user = userDAO.findById(selected.getId());
		if (user == null) {
			throw new IllegalArgumentException("User not found: " + selected.getId());
		}
		return user;
	}

	private Position resolvePosition(Position selected) throws Exception {
		if (selected == null || isBlank(selected.getPositionId())) {
			return null;
		}
		Position position = positionDAO.findById(selected.getPositionId());
		if (position == null) {
			throw new IllegalArgumentException("Position not found: " + selected.getPositionId());
		}
		return position;
	}

	private void replaceImage(InternReview review, File image, String imageName,
			String userId, String realPath) throws Exception {
		List<FileUpload> saved = fileAttachmentService.attach(
				Collections.singletonList(image),
				Collections.singletonList(imageName),
				FILE_PAGE,
				String.valueOf(review.getInternReviewId()),
				userId,
				realPath);
		if (saved.isEmpty()) {
			return;
		}
		String oldFileId = review.getFileId();
		review.setFileId(String.valueOf(saved.get(0).getFileId()));
		review.setFileUpload(saved.get(0));
		internReviewDAO.update(review);
		if (!isBlank(oldFileId)) {
			fileAttachmentService.deleteByIds(Collections.singletonList(oldFileId), realPath);
		}
	}

	private boolean isBlank(String value) {
		return value == null || value.trim().isEmpty();
	}
}
