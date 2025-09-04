package com.smartcontactmanager.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.smartcontactmanager.dao.Repository;
import com.smartcontactmanager.entity.User;

@Service
public class UserdetailsServiceImp implements UserDetailsService{
    @Autowired
	private Repository repo;
	@Override
	public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
		
	User user=repo.getuserbyusername(username);
	
	if(user==null)
	{
		throw new UsernameNotFoundException("could not find this user");
	}
	 Customuserdetails customuserdetails=new Customuserdetails(user);
	return customuserdetails;
	
	
	
	
		
		
	}

}
