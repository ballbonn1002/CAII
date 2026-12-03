package com.cubesofttech.dao;

import java.util.List;

import org.hibernate.HibernateException;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.criterion.Projections;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import com.cubesofttech.model.InternReview;

@Repository
public class InternReviewDAOImpl implements InternReviewDAO {
	
	@Autowired
	private SessionFactory sessionFactory;

	@Override
	public void save(InternReview internReview) throws Exception {
		Session session = this.sessionFactory.getCurrentSession();
		session.saveOrUpdate(internReview);
		session.flush();
	}

	@Override
	public void update(InternReview internReview) throws Exception {
		Session session = this.sessionFactory.getCurrentSession();
		session.update(internReview);
		session.flush();
	}

	@Override
	public void delete(InternReview internReview) throws Exception {
		Session session = this.sessionFactory.getCurrentSession();
		session.delete(internReview);
		session.flush();
	}
	
	@Override
	public InternReview findById(String id) throws Exception {
		if (id == null || !id.trim().matches("\\d{1,9}")) {
			return null;
		}
		Session session = this.sessionFactory.getCurrentSession();
		return (InternReview) session.get(InternReview.class, Integer.valueOf(id.trim()));
	}

	@Override
	@SuppressWarnings("unchecked")
	public List<InternReview> getAllInternReviews() throws Exception {
		Session session = this.sessionFactory.getCurrentSession();
		List<InternReview> list = null;
		try {
			String hql = "SELECT new map(i.internReviewId as internReviewId, u.id as userId, u.employeeId as employeeId, "
					+ "u.nameEN as nameEN, u.name as nameTH, i.displayName as displayName, "
					+ "p.name as positionName, i.publicDate as publicDate, i.active as active) FROM InternReview i "
					+ "LEFT JOIN i.user u LEFT JOIN i.position p ORDER BY i.internReviewId ASC";
			list = session.createQuery(hql).list();
		} catch (HibernateException e) {
			e.printStackTrace();
		}
		return list;
	}

	@Override
	public Integer getMaxId() throws Exception {
		Session session = this.sessionFactory.getCurrentSession();
		Integer maxId = (Integer) session.createCriteria(InternReview.class)
				.setProjection(Projections.max("internReviewId"))
				.uniqueResult();
		return (maxId != null) ? maxId : 0;
	}
}
