package com.smartcontactmanager.dao;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.smartcontactmanager.entity.User;

public interface Repository extends JpaRepository<User,Integer>{
	@Query("select u from User u where u.email= :email")
	public User getuserbyusername(@Param("email") String email);

}
