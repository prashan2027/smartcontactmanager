package com.smartcontactmanager.dao;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.smartcontactmanager.entity.Contact;
import com.smartcontactmanager.entity.User;

public interface ContactRepository extends JpaRepository<Contact,Integer>
{
	@Query("from Contact as c where c.user.id=:userid")
	public Page<Contact> findcontactByUser(@Param("userid")int userid,Pageable pageble);
	
//	this method for searching contact :
	public  List<Contact> findByNameContainingAndUser(String namekeyword,User user);

}
