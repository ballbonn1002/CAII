package com.cubesofttech.model;

import java.util.Objects;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;

import org.hibernate.annotations.NotFound;
import org.hibernate.annotations.NotFoundAction;

@Entity
@Table(name = "intern_review")
public class InternReview {
	public InternReview() {
	}
	public InternReview(
			Integer internReviewId, 
			java.sql.Date publicDate, 
			String displayName, 
			String university, 
			String major, 
			String active, 
			String review, 
			String description, 
			String userCreate, 
			String userUpdate, 
			String timeCreate, 
			String timeUpdate, 
			String fileId,
			User user,
			Position position
			) {
		this.internReviewId = internReviewId;
		this.publicDate = publicDate;
		this.displayName = displayName;
		this.university = university;
		this.major = major;
		this.active = active;
		this.review = review;
		this.description = description;
		this.userCreate = userCreate;
		this.userUpdate = userUpdate;
		this.timeCreate = timeCreate;
		this.timeUpdate = timeUpdate;
		this.fileId = fileId;
		this.user = user;
		this.position = position;
	}
	@Id
	@Column(name = "intern_review_id")
	private Integer internReviewId;
	@Column(name = "public_date")
	private java.sql.Date publicDate;
	@Column(name = "display_name")
	private String displayName;
	@Column(name = "university")
	private String university;
	@Column(name = "major")
	private String major;
	@Column(name = "active")
	private String active;
	@Column(name = "review")
	private String review;
	@Column(name = "description")
	private String description;
	@Column(name = "user_create")
	private String userCreate;
	@Column(name = "user_update")
	private String userUpdate;
	@Column(name = "time_create")
	private String timeCreate;
	@Column(name = "time_update")
	private String timeUpdate;
	@Column(name = "file_id")
	private String fileId;
	
	@ManyToOne
    @JoinColumn(name = "user_id")
    private User user;
	
	@ManyToOne
    @JoinColumn(name = "position_id")
    private Position position;

	@ManyToOne
	@JoinColumn(name = "file_id", referencedColumnName = "file_id", insertable = false, updatable = false)
	@NotFound(action = NotFoundAction.IGNORE)
	private FileUpload fileUpload;

	public Integer getInternReviewId() {
		return internReviewId;
	}
	public void setInternReviewId(Integer internReviewId) {
		this.internReviewId = internReviewId;
	}
	public java.sql.Date getPublicDate() {
		return publicDate;
	}
	public void setPublicDate(java.sql.Date publicDate) {
		this.publicDate = publicDate;
	}
	public String getDisplayName() {
		return displayName;
	}
	public void setDisplayName(String displayName) {
		this.displayName = displayName;
	}
	public String getUniversity() {
		return university;
	}
	public void setUniversity(String university) {
		this.university = university;
	}
	public String getMajor() {
		return major;
	}
	public void setMajor(String major) {
		this.major = major;
	}
	public String getActive() {
		return active;
	}
	public void setActive(String active) {
		this.active = active;
	}
	public String getReview() {
		return review;
	}
	public void setReview(String review) {
		this.review = review;
	}
	public String getDescription() {
		return description;
	}
	public void setDescription(String description) {
		this.description = description;
	}
	public String getUserCreate() {
		return userCreate;
	}
	public void setUserCreate(String userCreate) {
		this.userCreate = userCreate;
	}
	public String getUserUpdate() {
		return userUpdate;
	}
	public void setUserUpdate(String userUpdate) {
		this.userUpdate = userUpdate;
	}
	public String getTimeCreate() {
		return timeCreate;
	}
	public void setTimeCreate(String timeCreate) {
		this.timeCreate = timeCreate;
	}
	public String getTimeUpdate() {
		return timeUpdate;
	}
	public void setTimeUpdate(String timeUpdate) {
		this.timeUpdate = timeUpdate;
	}
	public String getFileId() {
		return fileId;
	}
	public void setFileId(String fileId) {
		this.fileId = fileId;
	}
	public User getUser() {
        return user;
    }
    public void setUser(User user) {
        this.user = user;
    }
	public Position getPosition() {
		return position;
	}
	public void setPosition(Position position) {
		this.position = position;
	}
	public FileUpload getFileUpload() {
		return fileUpload;
	}
	public void setFileUpload(FileUpload fileUpload) {
		this.fileUpload = fileUpload;
	}
	@Override
	public String toString() {
		return "internReviewId=[" + internReviewId + "]/npublicDate=[" + publicDate
				+ "]/ndisplayName=[" + displayName + "]/npositionId=[" + university
				+ "]/nmajor=[" + major + "]/nactive=[" + active + "]/nreview=[" + review + "]/ndescription=[" + description
				+ "]/nuserCreate=[" + userCreate + "]/nuserUpdate=[" + userUpdate + "]/ntimeCreate=[" + timeCreate
				+ "]/ntimeUpdate=[" + timeUpdate + "]/nfileId=[" + fileId + "]";
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		InternReview other = (InternReview) obj;
		return Objects.equals(active, other.active) && Objects.equals(description, other.description)
				&& Objects.equals(displayName, other.displayName) && Objects.equals(fileId, other.fileId)
				&& internReviewId == other.internReviewId && Objects.equals(major, other.major)
				&& Objects.equals(publicDate, other.publicDate)
				&& Objects.equals(review, other.review) && Objects.equals(timeCreate, other.timeCreate)
				&& Objects.equals(timeUpdate, other.timeUpdate) && Objects.equals(university, other.university)
				&& Objects.equals(userCreate, other.userCreate) && Objects.equals(userUpdate, other.userUpdate);
	}
	
}
