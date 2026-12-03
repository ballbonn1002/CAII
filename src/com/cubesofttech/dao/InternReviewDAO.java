package com.cubesofttech.dao;

import java.util.List;

import com.cubesofttech.model.InternReview;

public interface InternReviewDAO {
	public void save(InternReview internReview) throws Exception;

	public void update(InternReview internReview) throws Exception;

	public void delete(InternReview internReview) throws Exception;
	
	public InternReview findById(String id) throws Exception;
	
	public List<InternReview> getAllInternReviews() throws Exception;

	public Integer getMaxId() throws Exception;
}